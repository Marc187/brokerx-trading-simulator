# A partial fill, from market to portfolio

[Run the demo](../../README.md#run-locally) · [Watch the six steps](trade.gif) · [See how settlement works](../architecture/settlement.md)

The buyer begins with $5,000 in cash and positions in MSFT, AMZN and GOOGL. A second account posts two AAPL shares for $180 each. The chart shows a simulated reference price. Actual execution uses the resting order's price.

| 1 · Inspect the market | 2 · Submit a five-share limit order |
| --- | --- |
| ![AAPL market](market.png) | ![Limit ticket](ticket.png) |
| **3 · Two shares fill at $180** | **4 · Confirm the three-share cancellation** |
| ![Partial execution](partial.png) | ![Cancellation dialog](confirm.png) |
| **5 · Two of five remain executed** | **6 · Cash is $4,640 and four positions remain** |
| ![Canceled remainder](canceled.png) | ![Portfolio after settlement](portfolio.png) |

## Mobile market

<img src="mobile.png" width="320" alt="Simulated AAPL price chart in a 390-pixel mobile viewport">

The screenshots show a real local session with fictional accounts. The script reproduces the balances and order states. Quotes, valuation and timestamps vary.
