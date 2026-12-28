import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { v4 as uuidv4 } from "uuid";
import { useAuth } from "@/auth/useAuth";
import { API_URL } from "@/config";
import "./orders.css";

const usd = new Intl.NumberFormat("en-US", {style: "currency", currency: "USD"});
const policies = {
  DAY: "Day",
  IOC: "Immediate or cancel",
  FOK: "Fill or kill",
};

export default function NewOrder() {
  const { token } = useAuth();
  const [params] = useSearchParams();
  const preferred = params.get("symbol");
  const [instruments, setInstruments] = useState([]);
  const [symbol, setSymbol] = useState("");
  const [price, setPrice] = useState("");
  const [side, setSide] = useState("BUY");
  const [type, setType] = useState("LIMIT");
  const [tif, setTif] = useState("DAY");
  const [quantity, setQuantity] = useState("1");
  const [error, setError] = useState("");
  const [sending, setSending] = useState(false);
  const [receipt, setReceipt] = useState(null);
  const [reload, setReload] = useState(0);

  function select(instrument) {
    setSymbol(instrument.symbol);
    setPrice(Number(instrument.price).toFixed(2));
    setError("");
  }

  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      setError("");
      try {
        const response = await fetch(API_URL + "/instruments", {
          headers: { Authorization: "Bearer " + token },
          signal: controller.signal,
        });
        if (!response.ok) throw new Error("Could not load market data.");
        const list = (await response.json()).filter(item => item.active !== false);
        if (controller.signal.aborted) return;
        if (!list.length) throw new Error("No instruments are available.");
        setInstruments(list);
        select(list.find(item => item.symbol === preferred) ?? list[0]);
      } catch (e) {
        if (!controller.signal.aborted) setError(e.message);
      }
    }
    load();
    return () => controller.abort();
  }, [token, preferred, reload]);

  const instrument = instruments.find(item => item.symbol === symbol);
  const limit = type === "LIMIT";
  const total = Number(quantity) * Number(limit ? price : instrument?.price);

  async function submit(event) {
    event.preventDefault();
    if (sending || receipt) return;
    setError("");
    setSending(true);
    const clientOrderId = uuidv4();
    try {
      const response = await fetch(API_URL + "/orders", {
        method: "POST",
        headers: { Authorization: "Bearer " + token, "Content-Type": "application/json" },
        body: JSON.stringify({clientOrderId, symbol, side, type, tif, quantity: Number(quantity), limitPrice: limit ? Number(price) : null}),
        signal: AbortSignal.timeout(20000),
      });
      const data = await response.json().catch(() => null);
      if (response.status >= 500 || response.status === 408 || (response.ok && !data?.orderId)) {
        setReceipt({unknown: true, clientOrderId, orderId: data?.orderId});
      } else if (!response.ok || data.status === "REJECTED") {
        setError(data?.reason || data?.error || "Order rejected. Check your order details.");
      } else {
        setReceipt({orderId: data.orderId, clientOrderId});
      }
    } catch {
      setReceipt({unknown: true, clientOrderId});
    } finally {
      setSending(false);
    }
  }

  return <main className="bx ox">
    <header className="bx-head">
      <div><span className="bx-label">Simulation / USD</span><h1>New order</h1></div>
      <Link className="btn btn-outline-dark" to="/orders">Order history →</Link>
    </header>
    {receipt ? <section className="bx-panel" role="status">
      <h2>{receipt.unknown ? "Order status unknown" : "Order submitted"}</h2>
      <p>{side} · {quantity} {symbol} · {type} {limit && usd.format(price)} · {tif}</p>
      <p>{receipt.unknown ? "The request may have reached the market. Check your orders before submitting again." :
        "Check your order history for the latest fills and status."}</p>
      <p className="ox-id">{receipt.orderId ? "Order ID" : "Client order ID"} · {receipt.orderId || receipt.clientOrderId}</p>
      <Link to="/orders">View orders →</Link>
    </section> : !instrument ? <section className="bx-panel" role="status">
      {error || "Loading instruments…"} {error && <button className="btn btn-dark" onClick={() => setReload(value => value + 1)}>Retry</button>}
    </section> : <form onSubmit={submit} className="ox-grid">
      <section className="bx-panel">
        <h2>Order details</h2>
        <fieldset disabled={sending} className="ox-fields">
          <label className="ox-wide">Instrument
            <select className="form-select" value={symbol} onChange={e => select(instruments.find(i => i.symbol === e.target.value))}>
              {instruments.map(item => <option key={item.symbol} value={item.symbol}>{item.symbol} · {item.name}</option>)}
            </select>
          </label>
          <div className="ox-switch ox-wide" role="group" aria-label="Side">
            {["BUY","SELL"].map(value => <button type="button" key={value} aria-pressed={side === value}
              onClick={() => {setSide(value);setError("");}}>{value === "BUY" ? "Buy" : "Sell"}</button>)}
          </div>
          <label>Order type
            <select className="form-select" value={type} onChange={e => {
              setType(e.target.value);
              if (e.target.value === "MARKET" && tif === "DAY") setTif("IOC");
            }}>
              <option value="LIMIT">Limit</option><option value="MARKET">Market</option>
            </select>
          </label>
          <label>Time in force
            <select className="form-select" value={tif} onChange={e => setTif(e.target.value)}>
              {Object.entries(policies).map(([key,title]) =>
                <option key={key} value={key} disabled={key === "DAY" && !limit}>{title} ({key})</option>)}
            </select>
          </label>
          <label>Shares
            <input className="form-control" type="number" required min="1" step="1" max="2147483647" value={quantity} onChange={e => setQuantity(e.target.value)}/>
          </label>
          {limit && <label>Limit price (USD)
            <input className="form-control" type="number" required min={instrument.tickSize || 0.01} step={instrument.tickSize || 0.01}
              value={price} onChange={e => setPrice(e.target.value)}/>
          </label>}
        </fieldset>
      </section>
      <aside className="ox-preview">
        <span className="bx-label">Order preview</span>
        <h2>{side === "BUY" ? "Buy" : "Sell"} {symbol}</h2>
        <p>{instrument.name}</p>
        <dl>
          <div><dt>Simulated quote at load</dt><dd>{usd.format(instrument.price)}</dd></div>
          <div><dt>Shares</dt><dd>{quantity || "—"}</dd></div>
          <div><dt>Price per share</dt><dd>{limit ? price ? usd.format(price) : "—" : "Market"}</dd></div>
          <div><dt>Time in force</dt><dd>{tif}</dd></div>
        </dl>
        <span className="bx-label">{limit ? "Value at limit" : "Estimated value"}</span>
        <div className="ox-total">{total > 0 ? usd.format(total) : "—"}</div>
        <p>{limit ? "A limit order may fill partially or remain unfilled." : "The execution price may differ from this quote."}</p>
        {error && <p className="ox-warning" role="alert">{error}</p>}
        <button className="btn" type="submit" disabled={sending}>{sending ? "Submitting…" : "Submit " + side.toLowerCase() + " order"}</button>
      </aside>
    </form>}
  </main>;
}
