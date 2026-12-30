"""Exercise a failed settlement on disposable accounts in the local Kafka demo."""
import contextlib
import os
import subprocess
import time
import uuid

from settlement import account, check_book, order, request

PROJECT = os.getenv("COMPOSE_PROJECT_NAME", "brokerx-validation")


def sql(service, statement):
    return subprocess.check_output(
        ["docker", "compose", "-p", PROJECT, "exec", "-T", service,
         "sh", "-c", "psql -At -v ON_ERROR_STOP=1 -U $POSTGRES_USER -d $POSTGRES_DB"],
        input=statement, text=True).strip()


def verify():
    check_book(PROJECT)
    seller, buyer = account(), account()
    owner = uuid.UUID(request("/wallets/me", token=seller)["accountId"])
    position = uuid.uuid4()
    sql("wallet-db", "INSERT INTO positions (id,account_id,symbol,quantity) "
        f"VALUES ('{position}', '{owner}', 'AAPL', 2);")
    sell = uuid.UUID(order(seller, "SELL", 2))
    # Simulate inventory consumed after pre-trade validation on this synthetic account.
    sql("wallet-db", f"UPDATE positions SET quantity=0 WHERE id='{position}';")
    buy = uuid.UUID(order(buyer, "BUY"))
    deadline = time.monotonic() + 45
    trades = set()
    for token, oid, side, original in [(seller, sell, "SELL", 2), (buyer, buy, "BUY", 1)]:
        while True:
            rows = request("/orders/me/notifications?after=0&wait=2", token=token)
            if rows:
                break
            if time.monotonic() > deadline:
                raise SystemExit("Missing settlement refusal")
        if (len(rows) != 1 or rows[0]["outcome"] != "REJECTED"
                or rows[0]["side"] != side or rows[0]["orderId"] != str(oid)):
            raise SystemExit("Incorrect settlement notification")
        trades.add(uuid.UUID(rows[0]["tradeId"]))
        orders = request("/orders/me", token=token)
        if not any(o["id"] == str(oid) and o["status"] == "CANCELED"
                   and o["remainingQuantity"] == original for o in orders):
            raise SystemExit("Rejected quantity counted as a fill")
        if request("/wallets/me", token=token)["balance"] != 5000:
            raise SystemExit("Cash changed after refusal")
        if any(p["quantity"] for p in request("/wallets/positions/me", token=token)):
            raise SystemExit("Shares changed after refusal")
    if len(trades) != 1:
        raise SystemExit("Different trade IDs in notifications")
    query = (f"SELECT count(*) FROM trades t JOIN orders_working o ON t.sell_order_id=o.order_id "
             f"WHERE t.id='{trades.pop()}' AND t.voided_at IS NOT NULL AND o.status='CANCELED';")
    while sql("matching-db", query) != "1":
        if time.monotonic() > deadline:
            raise SystemExit("Trade not voided or seller remainder still active")
        time.sleep(.5)


if __name__ == "__main__":
    with contextlib.redirect_stdout(None):
        verify()
    print("OK: trade voided, remaining order canceled, both traders notified, no transfer")
