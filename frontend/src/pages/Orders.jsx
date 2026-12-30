import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "@/auth/useAuth";
import { API_URL } from "@/config";
import "./orders.css";

const usd = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });
const date = new Intl.DateTimeFormat(undefined, { dateStyle: "medium", timeStyle: "short" });
const isOpen = order => ["NEW", "WORKING", "PARTIALLY_FILLED"].includes(order.status);
const label = status => status.toLowerCase().replaceAll("_", " ");

export default function Orders() {
  const { token } = useAuth();
  const [orders, setOrders] = useState([]);
  const [filter, setFilter] = useState("All");
  const [symbol, setSymbol] = useState("");
  const [revision, setRevision] = useState(0);
  const [loading, setLoading] = useState(true);
  const [pending, setPending] = useState(false);
  const [selected, setSelected] = useState(null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      setLoading(true);
      setError("");
      try {
        const response = await fetch(API_URL + "/orders/me", {
          headers: { Authorization: "Bearer " + token },
          signal: controller.signal,
          cache: "no-store",
        });
        if (!response.ok) throw new Error();
        const data = await response.json();
        if (!controller.signal.aborted) setOrders(data.sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt)));
      } catch {
        if (!controller.signal.aborted) setError("Order history unavailable. Refresh to check your latest orders.");
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }
    load();
    return () => controller.abort();
  }, [token, revision]);

  useEffect(() => {
    const refresh = () => setRevision(value => value + 1);
    window.addEventListener('brokerx:execution', refresh);
    return () => window.removeEventListener('brokerx:execution', refresh);
  }, []);

  async function cancel() {
    setPending(true);
    try {
      const response = await fetch(API_URL + "/orders/" + selected.id, {
        method: "DELETE",
        headers: { Authorization: "Bearer " + token },
        signal: AbortSignal.timeout(20000),
      });
      if (response.status === 204) {
        setNotice("Canceled the unfilled portion of your " + selected.symbol + " order.");
      } else {
        const data = await response.json().catch(() => null);
        setNotice(data?.reason || "Cancellation could not be confirmed. Check the latest order status.");
      }
    } catch {
      setNotice("Cancellation outcome unknown. Check the updated order status before trying again.");
    } finally {
      setSelected(null);
      setPending(false);
      setRevision(value => value + 1);
    }
  }

  const open = orders.filter(isOpen).length;
  const visible = orders.filter(order =>
    (filter === "All" || isOpen(order) === (filter === "Open")) &&
    order.symbol.includes(symbol.trim().toUpperCase())
  );

  return <main className="bx ox">
    <header className="bx-head">
      <div><span className="bx-label">Simulation / USD</span><h1>Orders</h1></div>
      <div className="bx-actions">
        <button className="btn btn-outline-dark" disabled={loading || pending} onClick={() => {
          setNotice("");
          setRevision(value => value + 1);
        }}>Refresh ↻</button>
        <Link className="btn btn-dark" to="/orders/new">+ New order</Link>
      </div>
    </header>
    {notice && <p className="ox-message" role="status">{notice}</p>}
    <section className="bx-panel" aria-label="Order history">
      <div className="ox-tools">
        <div className="ox-switch" role="group" aria-label="Order status">
          {Object.entries({ All: orders.length, Open: open, Closed: orders.length - open }).map(([name, count]) =>
            <button key={name} aria-pressed={filter === name} onClick={() => setFilter(name)}>{name} <small>{count}</small></button>)}
        </div>
        <input type="search" className="form-control" aria-label="Filter by symbol" placeholder="Search symbol" value={symbol} onChange={event => setSymbol(event.target.value)} />
      </div>
      {error ? <p role="alert" className="ox-warning">{error}</p> :
        loading ? <p role="status" className="bx-empty">Updating orders…</p> :
        visible.length === 0 ? <div className="bx-empty">
          {orders.length === 0 ? <><p>You have no orders yet.</p><Link to="/market">Explore instruments →</Link></> :
            <><p>No orders match your filters.</p><button className="btn btn-outline-dark" onClick={() => { setSymbol(""); setFilter("All"); }}>Clear filters</button></>}
        </div> :
        <ul className="ox-list">
          {visible.map(order => <li key={order.id}>
            <div><strong>{order.symbol}</strong><small>{date.format(new Date(order.createdAt))}</small></div>
            <div><b className={order.side === "BUY" ? "ox-buy" : "ox-sell"}>{order.side}</b>
              <small>{order.type} · {order.tif}</small></div>
            <div><small>Limit price</small>{order.limitPrice == null ? "Market" : usd.format(order.limitPrice)}</div>
            <div><small>Filled / total</small>{order.initialQuantity - order.remainingQuantity} / {order.initialQuantity}</div>
            <div><span className={"ox-state ox-" + order.status}>{label(order.status)}</span></div>
            <div>{["WORKING", "PARTIALLY_FILLED"].includes(order.status) && order.remainingQuantity > 0 &&
              <button className="btn btn-outline-dark ox-cancel" aria-label={"Cancel " + order.symbol + " order"} disabled={pending}
                onClick={() => setSelected(order)}>Cancel</button>}</div>
          </li>)}
        </ul>}
    </section>
    {selected && <dialog className="ox-dialog" aria-labelledby="cancel-heading"
      ref={node => { if (node && !node.open) node.showModal(); }}
      onCancel={event => { event.preventDefault(); if (!pending) setSelected(null); }}>
      <h2 id="cancel-heading">Cancel {selected.symbol} order?</h2>
      <p>{selected.side} · {selected.remainingQuantity} unfilled of {selected.initialQuantity} shares
        {selected.limitPrice != null && " at " + usd.format(selected.limitPrice)}</p>
      <p>Only the unfilled portion can be canceled. Any completed trades will remain.</p>
      <div className="bx-actions">
        <button className="btn btn-outline-dark" disabled={pending} onClick={() => setSelected(null)}>Keep order</button>
        <button className="btn btn-danger" disabled={pending} onClick={cancel}>{pending ? "Canceling…" : "Cancel order"}</button>
      </div>
    </dialog>}
  </main>;
}
