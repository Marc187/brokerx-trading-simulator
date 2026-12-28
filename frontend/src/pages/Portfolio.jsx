import { useEffect, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { useAuth } from "@/auth/useAuth";
import QuoteChart from "@/components/QuoteChart";
import { API_URL } from "@/config";

const usd = new Intl.NumberFormat("en-US", {style: "currency", currency: "USD"});
const money = value => value == null ? "—" : usd.format(value);

export default function Portfolio() {
  const { token } = useAuth();
  const market = useLocation().pathname === "/market";
  const [data, setData] = useState(null);
  const [stale, setStale] = useState(false);
  const [error, setError] = useState("");
  const [refresh, setRefresh] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    async function load(path) {
      const response = await fetch(API_URL + path, {
        headers: {Authorization: "Bearer " + token},
        signal: controller.signal,
        credentials: "include",
      });
      if (!response.ok) throw new Error(response.status === 401
        ? "Session expired. Sign out and sign in again."
        : "Could not retrieve " + path.split("/")[1] + ".");
      return response.json();
    }
    let busy = false;
    const timer = setInterval(async () => {
      if (busy || document.hidden) return;
      busy = true;
      try {
        const instruments = await load("/instruments");
        if (!controller.signal.aborted) {
          setData(previous => previous ? {...previous, instruments} : previous);
          setStale(false);
        }
      } catch {
        if (!controller.signal.aborted) setStale(true);
      } finally { busy = false; }
    }, 5000);
    setStale(false);
    setError("");
    setData(null);
    Promise.all(["/wallets/me", "/wallets/positions/me", "/instruments", "/orders/me"].map(load))
      .then(([wallet, positions, instruments, orders]) => {
        if (!controller.signal.aborted) setData({wallet, positions, instruments, orders});
      }).catch(e => { if (!controller.signal.aborted) setError(e.message); });
    return () => { clearInterval(timer); controller.abort(); };
  }, [token, refresh]);

  if (error) return <main className="bx" role="alert">{error} <button className="btn btn-dark" onClick={() => setRefresh(n => n + 1)}>Retry</button></main>;
  if (!data) return <main className="bx" role="status">Loading account…</main>;

  const {wallet, positions, instruments, orders} = data;
  const cash = Number(wallet.balance);
  const held = positions.filter(p => Number(p.quantity) !== 0);
  const quotes = new Map(instruments.map(i => [i.symbol, i]));
  const invested = held.every(p => quotes.get(p.symbol)?.price != null)
    ? held.reduce((sum, p) => sum + p.quantity * quotes.get(p.symbol).price, 0) : null;
  const total = invested == null ? null : invested + cash;
  const weight = total > 0 ? Math.round(100 * invested / total) : null;
  const open = orders.filter(o => ["NEW","WORKING","PARTIALLY_FILLED"].includes(o.status));
  const rows = market ? instruments : held;

  return <main className="bx">
    <header className="bx-head">
      <div><span className="bx-label">Simulation / USD</span><h1>{market ? "Market" : "Portfolio"}</h1></div>
      <div className="bx-actions">
        <Link to="/wallet/deposit" className="btn btn-outline-dark">Deposit</Link>
        <Link to="/orders/new" className="btn btn-dark">+ New order</Link>
      </div>
    </header>
    {!market && <section className="bx-summary">
      <div>
        <span className="bx-label">Account value</span>
        <div className="bx-total">{money(total)}</div>
        <div className="bx-stats">
          <div>Cash<strong>{money(cash)}</strong></div>
          <div>Holdings<strong>{money(invested)}</strong></div>
          <Link to="/orders">Open orders ↗<strong>{open.length}</strong></Link>
        </div>
      </div>
      <div className="bx-ring" style={{"--share": (weight ?? 0) + "%"}}>
        <div><b>{weight == null ? "—" : weight + "%"}</b>Invested</div>
      </div>
    </section>}
    {stale && <p role="alert">Prices may be stale. Reconnecting…</p>}
    {market && <QuoteChart instruments={instruments} />}
    <div className="bx-grid">
      <section className="bx-panel">
        <h2>{market ? "Instruments" : "Positions"} <small>{rows.length}</small></h2>
        {rows.length === 0 ? <div className="bx-empty">
          <strong>{market ? "No instruments available" : "No positions yet"}</strong>
          {!market && <><p>Shares appear here after an order executes.</p><Link to="/market">Explore instruments →</Link></>}
        </div> : <div className="table-responsive">
          <table><thead><tr><th>Instrument</th><th>Price</th><th>{market ? "Tick size" : "Shares"}</th><th>{market ? "Trading" : "Value"}</th></tr></thead>
            <tbody>{rows.map(p => {
              const quote = quotes.get(p.symbol);
              return <tr key={p.symbol}><td><b>{p.symbol}</b><small>{quote?.name}</small></td>
                <td>{money(quote?.price)}</td>
                <td>{market ? money(p.tickSize) : p.quantity}</td>
                <td>{market ? p.active === false ? "Inactive" : <Link to={"/orders/new?symbol=" + encodeURIComponent(p.symbol)}>Trade ↗</Link>
                  : money(quote?.price == null ? null : quote.price * p.quantity)}</td></tr>;
            })}</tbody>
          </table>
        </div>}
      </section>
      <section className="bx-panel">
        <h2>{market ? "Open orders" : "Market snapshot"}</h2>
        {market && !open.length && <p>No open orders.</p>}
        {(market ? open : instruments).slice(0,5).map(item =>
          <div className="bx-line" key={item.id ?? item.symbol}>
            <span><b>{item.symbol}</b><small>{market ? item.side + " · " + item.remainingQuantity + " remaining" : item.name}</small></span>
            <b>{market ? money(item.limitPrice) : money(item.price)}</b>
          </div>)}
        <Link to={market ? "/orders" : "/market"}>{market ? "View all orders" : "View market"} →</Link>
      </section>
    </div>
    <footer>Simulated prices refresh every 5 seconds. Account balances and orders refresh on demand. <button onClick={() => setRefresh(n => n+1)}>Refresh account ↻</button></footer>
  </main>;
}
