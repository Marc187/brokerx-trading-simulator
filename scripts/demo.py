"""Seed a local portfolio and demonstrate a partial fill followed by cancellation."""
import argparse
import contextlib
import os
import secrets
import subprocess
import time
import uuid

from settlement import account, check_book, order
from smoke import cancel, request, verification_token


def wait_order(token, target, remaining):
    for _ in range(100):
        for row in request("/orders/me", token=token):
            if row["status"] == target and row["remainingQuantity"] == remaining:
                return row["id"]
        time.sleep(.25)
    raise SystemExit(f"Expected {target}. Check the order book before retrying.")


def prepare():
    project = os.getenv("COMPOSE_PROJECT_NAME", "brokerx-portfolio")
    check_book(project)
    login = dict(email=f"demo-{uuid.uuid4().hex[:12]}@example.test",
                 password=secrets.token_hex(12) + "Bx9!")
    request("/auth/register", dict(login, firstName="Alex", lastName="Morgan"))
    request("/auth/verify-email?token=" + verification_token(login["email"]), {})
    buyer = request("/auth/login", login)["token"]
    request("/wallets/deposit", {"amount": 5000}, buyer)
    seller = account()
    portfolio = uuid.UUID(request("/wallets/me", token=buyer)["accountId"])
    source = uuid.UUID(request("/wallets/me", token=seller)["accountId"])
    # Only the starting inventory is provisioned directly. Trades go through the API.
    sql = f"""INSERT INTO positions (id, account_id, symbol, quantity) VALUES
        (gen_random_uuid(), '{portfolio}', 'MSFT', 6),
        (gen_random_uuid(), '{portfolio}', 'AMZN', 8),
        (gen_random_uuid(), '{portfolio}', 'GOOGL', 10),
        (gen_random_uuid(), '{source}', 'AAPL', 2);"""
    subprocess.run(["docker", "compose", "-p", project, "exec", "-T", "wallet-db",
                    "sh", "-c", "psql -v ON_ERROR_STOP=1 -U $POSTGRES_USER -d $POSTGRES_DB"],
                   input=sql, text=True, check=True, stdout=subprocess.DEVNULL)
    order(seller, "SELL", 2)
    return login, buyer, seller


def verify(buyer, seller):
    wait_order(buyer, "CANCELED", 3)
    wait_order(seller, "FILLED", 0)
    for token, cash, shares in [(buyer, 4640, 2), (seller, 5360, 0)]:
        positions = request("/wallets/positions/me", token=token)
        if (request("/wallets/me", token=token)["balance"] != cash
                or sum(p["quantity"] for p in positions if p["symbol"] == "AAPL") != shares):
            raise SystemExit("Unexpected settlement totals")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="Verify the demo without printing credentials")
    args = parser.parse_args()
    with contextlib.redirect_stdout(None):
        login, buyer, seller = prepare()
        order(buyer, "BUY", 5)
        cancel(wait_order(buyer, "PARTIALLY_FILLED", 3), buyer, 204)
        verify(buyer, seller)
    print("Bought 2 AAPL at $180, canceled 3. Both accounts verified.")
    if args.check:
        raise SystemExit(0)
    print("Local demo only. Keep these generated credentials private.")
    print("http://localhost:4000/login", login["email"], login["password"], sep="\n")
