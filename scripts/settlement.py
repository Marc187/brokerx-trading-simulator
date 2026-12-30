"""Local Docker only. Generate two synthetic accounts and cross resting AAPL orders."""
import argparse
import contextlib
import os
import json
from pathlib import Path
import secrets
import subprocess
import sys
import time
import uuid
from statistics import median

from smoke import request, verification_token


def account():
    email = f"fill-{uuid.uuid4().hex}@example.test"
    login = dict(email=email, password=secrets.token_hex(12) + "Bx9!")
    request("/auth/register", dict(login, firstName="Test", lastName="Trader"))
    request("/auth/verify-email?token=" + verification_token(email), {})
    token = request("/auth/login", login)["token"]
    request("/wallets/deposit", {"amount": 5000}, token)
    return token


def order(token, side, quantity=1):
    payload = dict(clientOrderId=str(uuid.uuid4()), symbol="AAPL", side=side,
                   type="LIMIT", quantity=quantity, limitPrice=180, tif="DAY")
    return request("/orders", payload, token)["orderId"]


def check_book(project):
    query = ("SELECT count(*) FROM orders_working WHERE symbol='AAPL' AND "
             "remaining_quantity>0 AND status IN ('WORKING','PARTIALLY_FILLED') AND "
             "(side='SELL' OR limit_price>=180 OR limit_price IS NULL);")
    active = subprocess.check_output(
        ["docker", "compose", "-p", project, "exec", "-T", "matching-db",
         "sh", "-c", "psql -At -v ON_ERROR_STOP=1 -U $POSTGRES_USER -d $POSTGRES_DB"],
        input=query, text=True)
    if active.strip() != "0":
        raise SystemExit("Existing orders could cross the fixture. Use an isolated demo stack.")


def run(args):
    check_book(args.project)
    seller, buyer = account(), account()
    seller_id = uuid.UUID(request("/wallets/me", token=seller)["accountId"])
    sql = ("INSERT INTO positions (id,account_id,symbol,quantity) "
           f"VALUES(gen_random_uuid(), '{seller_id}', 'AAPL', {args.count});")
    subprocess.run(["docker", "compose", "-p", args.project, "exec", "-T", "wallet-db",
                    "sh", "-c", "psql -v ON_ERROR_STOP=1 -U $POSTGRES_USER -d $POSTGRES_DB"],
                   input=sql, text=True, check=True, stdout=subprocess.DEVNULL)
    latency, total = [], []
    start = time.perf_counter()
    if args.load:
        source = Path(__file__).resolve().parents[1] / "tests/load/settlement.js"
        result = subprocess.run(["docker", "run", "--rm", "-i", "--add-host=host.docker.internal:host-gateway",
                        "-e", "SELLER", "-e", "BUYER", "-e", "PAIRS", "-e", "TRADERS", "grafana/k6:1.4.2",
                        "run", "--quiet", "-"], input=source.read_bytes(), check=True, stdout=subprocess.PIPE,
                       env=dict(os.environ, SELLER=seller, BUYER=buyer, PAIRS=str(args.count), TRADERS=str(args.vus)))
    for _ in range(0 if args.load else args.count):
        sell = order(seller, "SELL")
        before = time.perf_counter()
        if args.outage:
            compose = ["docker", "compose", "-p", args.project, "-f", "docker-compose.yml",
                       "-f", "compose.events.yml"]
            try:
                subprocess.run(compose + ["stop", "kafka"], check=True)
                buy = order(buyer, "BUY")
                time.sleep(1)
                if any(o["id"] == buy and o["status"] == "FILLED"
                       for o in request("/orders/me", token=buyer)):
                    raise SystemExit("Order settled while Kafka was stopped")
            finally:
                subprocess.run(compose + ["start", "kafka"], check=True)
        else:
            buy = order(buyer, "BUY")
        latency.append(time.perf_counter() - before)
        for token, oid in [(buyer, buy), (seller, sell)]:
            while not any(o["id"] == oid and o["status"] == "FILLED"
                          for o in request("/orders/me", token=token)):
                if time.perf_counter() - before > (120 if args.outage else 30):
                    raise SystemExit("Timed out waiting for both execution reports")
                time.sleep(.05)
        total.append(time.perf_counter() - before)
    elapsed = time.perf_counter() - start
    receipts = []
    for token, sign in [(buyer, -1), (seller, 1)]:
        balance = request("/wallets/me", token=token)["balance"]
        if balance != 5000 + sign * args.count * 180:
            raise SystemExit(f"Unexpected final balance {balance}")
        positions = request("/wallets/positions/me", token=token)
        shares = sum(p["quantity"] for p in positions if p["symbol"] == "AAPL")
        if shares != (args.count if sign < 0 else 0):
            raise SystemExit("Unexpected share balance")
        if args.notifications:
            rows = request("/orders/me/notifications?after=0&wait=0", token=token)
            receipts.append({r["tradeId"] for r in rows})
            expected_side = "BUY" if sign < 0 else "SELL"
            if len(rows) != args.count or any(
                r["side"] != expected_side or r["outcome"] != "SETTLED" for r in rows
            ):
                raise SystemExit("Missing, duplicate or misdirected notification")
    if receipts and (receipts[0] != receipts[1] or len(receipts[0]) != args.count):
        raise SystemExit("Trade receipts disagree")
    if args.load:
        return json.loads(result.stdout)
    print(f"{args.count} pairs, {args.count/elapsed:.2f} pairs/s", file=sys.stderr)
    for name, values in [("buy HTTP", latency), ("both filled", total)]:
        print(f"{name} median {median(values)*1000:.1f} ms, "
              f"p95 {sorted(values)[(95*len(values)-1)//100]*1000:.1f} ms", file=sys.stderr)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--project", default=os.getenv("COMPOSE_PROJECT_NAME", "brokerx-validation"))
    parser.add_argument("--count", type=int, choices=range(1, 21), default=1)
    parser.add_argument("--notifications", action="store_true")
    parser.add_argument("--outage", action="store_true",
                        help="Stop and restart the test project's Kafka broker during a fill")
    parser.add_argument("--load", action="store_true", help="Run k6 with two concurrent traders")
    parser.add_argument("--vus", type=int, choices=range(1, 9), default=2)
    args = parser.parse_args()
    if args.outage and (args.count != 1 or args.load):
        parser.error("Use a single pair for the recovery check")
    with contextlib.redirect_stdout(None):
        metrics = run(args)
    if metrics:
        print(json.dumps(metrics, indent=2))
