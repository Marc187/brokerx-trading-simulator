"""Exercise a local BrokerX stack with one new fictional account and order."""
import json
import re
import secrets
import time
import uuid
from urllib.error import HTTPError
from urllib.request import Request, urlopen

API = "http://127.0.0.1:8080/api/v1"
MAIL = "http://127.0.0.1:8025/api/v1"
email = f"demo-{uuid.uuid4().hex}@example.test"
credentials = {"email": email, "password": secrets.token_hex(12) + "Bx9!"}


def request(path, payload=None, token=None, base=API):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = None if payload is None else json.dumps(payload).encode()
    name = path.split("?")[0]
    try:
        with urlopen(Request(base + path, data, headers), timeout=20) as response:
            body = response.read()
            print(response.status, name)
            if body and "json" in response.headers.get_content_type():
                return json.loads(body)
    except HTTPError as exc:
        raise SystemExit(f"{name} returned HTTP {exc.code}") from None


def verification_token(email):
    for _ in range(20):
        messages = request("/messages", base=MAIL)["messages"]
        for message in messages:
            if any(to["Address"] == email for to in message["To"]):
                mail = request("/message/" + message["ID"], base=MAIL)
                match = re.search(r"verify-email\?token=([\w.-]+)", mail["Text"] + mail["HTML"])
                if match:
                    return match[1]
        time.sleep(1)
    raise SystemExit("Verification link missing from the local Mailpit inbox")


def cancel(order_id, token, expected):
    req = Request(API + "/orders/" + order_id, method="DELETE",
                  headers={"Authorization": "Bearer " + token})
    try:
        with urlopen(req, timeout=20) as response:
            status = response.status
    except HTTPError as exc:
        status = exc.code
    print(status, "DELETE /orders/{id}")
    if status != expected:
        raise SystemExit(f"Expected HTTP {expected}, got {status}")


if __name__ == "__main__":
    request("/auth/register", dict(credentials, firstName="Demo", lastName="Trader"))
    request("/auth/verify-email?token=" + verification_token(email), {})
    jwt = request("/auth/login", credentials)["token"]
    request("/wallets/deposit", {"amount": 1000}, jwt)
    wallet = request("/wallets/me", token=jwt)
    if wallet["balance"] != 1000:
        raise SystemExit("Unexpected wallet balance")
    client_order_id = str(uuid.uuid4())
    positions = request("/wallets/positions/me", token=jwt)
    instruments = request("/instruments", token=jwt)
    if not isinstance(positions, list) or not any(
        row["symbol"] == "AAPL" and row["price"] > 0 for row in instruments
    ):
        raise SystemExit("Portfolio data unavailable")
    payload = {
        "clientOrderId": client_order_id,
        "symbol": "AAPL",
        "side": "BUY",
        "type": "LIMIT",
        "quantity": 1,
        "limitPrice": 175,
        "tif": "DAY",
    }
    order = request("/orders", payload, jwt)
    replay = request("/orders", payload, jwt)
    if replay["orderId"] != order["orderId"]:
        raise SystemExit("Repeated submission returned a different order")
    if order.get("status") != "WORKING":
        raise SystemExit("Expected a resting order on a fresh order book")
    orders = request("/orders/me", token=jwt)
    matching = [item for item in orders if item["clientOrderId"] == client_order_id]
    if len(matching) != 1:
        raise SystemExit("Expected exactly one matching order in history")
    expected = {
        "id": order["orderId"],
        "symbol": "AAPL",
        "side": "BUY",
        "status": "WORKING",
        "remainingQuantity": 1,
        "limitPrice": 175,
    }
    for key, value in expected.items():
        if matching[0].get(key) != value:
            raise SystemExit(f"Unexpected {key} in order history")
    history = request("/instruments/AAPL/history", token=jwt)
    if len(history) != 121 or not all(point["price"] > 0 for point in history):
        raise SystemExit("Invalid quote series")
    other = dict(credentials, email=f"other-{uuid.uuid4().hex}@example.test")
    request("/auth/register", dict(other, firstName="Second", lastName="Trader"))
    request("/auth/verify-email?token=" + verification_token(other["email"]), {})
    second_jwt = request("/auth/login", other)["token"]
    cancel(order["orderId"], second_jwt, 404)
    cancel(order["orderId"], jwt, 204)
    cancel(order["orderId"], jwt, 204)
    final = request("/orders/me", token=jwt)
    if not any(row["id"] == order["orderId"] and row["status"] == "CANCELED" for row in final):
        raise SystemExit("Cancellation not reflected in history")
    print("OK: wallet, simulated prices, order replay, ownership and cancellation")
