# Order submission and settlement

This sequence covers the synchronous API. The arrows between domain services show logical calls. The gateway and proxy are omitted where they only forward a request.

```mermaid
sequenceDiagram
    actor Client
    participant O as Orders
    participant W as Wallet
    participant M as Matching
    Client->>O: POST /orders with clientOrderId
    O->>O: Validate fields and look up account + clientOrderId
    alt Existing order
        O-->>Client: Existing ID and recorded status
    else New request
        O->>W: Read instrument and buying power or holdings
        alt Business rule failed
            O->>O: Persist REJECTED
            O-->>Client: Rejection reason
        else Eligible order
            O->>O: Persist WORKING
            O->>M: Submit order
            opt Compatible resting order
                M->>W: Apply fill
                W->>W: Lock wallets in account ID order, update cash and holdings
                M->>O: Report execution
            end
            alt Matching call succeeded
                M-->>O: Acknowledgment
                O-->>Client: Submission receipt
            else Response lost or call failed
                O-->>Client: HTTP 502 with saved order ID
            end
        end
    end
```

The submission receipt can precede the latest recorded status. Read `GET /orders/me` before resubmitting after a timeout. A new client order ID can create a second trade. A repeated ID is looked up before placement, but simultaneous first attempts still need a concurrency test.

## Transaction boundaries

PostgreSQL serializes balance changes to the same wallet. A missing wallet is initialized using an insert that tolerates a concurrent insert. Both sides of a fill lock their wallets in the same order to reduce deadlocks. These locks protect local writes. They cannot roll back a committed fill after a network failure or identify two requests as the same deposit.

## Evidence

- [Order placement tests](../../services/order-service/src/test/java/com/brokerx/orderservice/OrderPlacementTest.java)
- [Concurrent deposit tests](../../services/wallet-service/src/test/java/com/brokerx/walletservice/WalletServiceAdapterApplicationTests.java)
- [Matching engine tests](../../services/matching-service/src/test/java/com/brokerx/matchingservice/MatchingServiceAdapterTest.java)

## Canceling a resting order

1. Orders reads the authenticated account ID and verifies ownership. A missing or unrelated order returns 404.
2. Matching conditionally updates the resting row for that account with positive remaining quantity. PostgreSQL serializes the update with fills. A completed trade cannot be undone.
3. Orders marks the unfilled remainder canceled. A second successful request returns 204. An incompatible state returns 409.
4. The two databases commit independently. If the response is lost after Matching commits, retry the same cancellation and check order history. This is a recovery path, not an atomic distributed commit.
