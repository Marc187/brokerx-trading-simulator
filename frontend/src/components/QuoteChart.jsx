import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { API_URL } from "@/config";
import { useAuth } from "@/auth/useAuth";
import "./QuoteChart.css";

const usd = new Intl.NumberFormat("en-US", {style: "currency", currency: "USD"});
const clock = new Intl.DateTimeFormat("en-GB", {hour:"2-digit", minute:"2-digit", second:"2-digit"});

export default function QuoteChart({ instruments }) {
  const { token } = useAuth();
  const [selection, setSelection] = useState("AAPL");
  const [minutes, setMinutes] = useState(10);
  const [series, setSeries] = useState(null);
  const [hover, setHover] = useState(null);
  const [failed, setFailed] = useState(false);
  const symbol = instruments.find(i => i.symbol === selection)?.symbol ?? instruments[0]?.symbol;

  useEffect(() => {
    if (!symbol) return;
    const controller = new AbortController();
    let timer;
    async function read() {
      try {
        const r = await fetch(API_URL + "/instruments/" + encodeURIComponent(symbol) + "/history", {
          signal: controller.signal, headers: {Authorization: "Bearer " + token},
        });
        if (!r.ok) throw new Error();
        const points = await r.json();
        if (points.length < 2) throw new Error();
        if (!controller.signal.aborted) {
          setSeries({symbol, points});
          setFailed(false);
        }
      } catch {
        if (!controller.signal.aborted) setFailed(true);
      } finally {
        if (!controller.signal.aborted) timer = setTimeout(read, 5000);
      }
    }
    read();
    return () => { controller.abort(); clearTimeout(timer); };
  }, [symbol, token]);

  if (!symbol) return null;
  const points = series?.symbol === symbol ? series.points.slice(-minutes * 12 - 1) : [];
  const prices = points.map(p => p.price);
  const lo = Math.min(...prices);
  const hi = Math.max(...prices);
  const y = v => hi === lo ? 100 : 186 - 172 * (v - lo) / (hi - lo);
  const x = i => 1000 * i / (points.length - 1);
  const line = points.map((p,i) => [x(i),y(p.price)].join(",")).join(" ");
  const index = hover == null ? points.length - 1 : Math.round(hover * (points.length - 1));
  const current = points[index];
  const change = current ? 100 * (current.price / prices[0] - 1) : 0;
  return <section className="bx-panel quote-chart" aria-label="Simulated price history">
    <div className="quote-bar">
      <select aria-label="Instrument" value={symbol} onChange={e => {setSelection(e.target.value); setFailed(false);}}>
        {instruments.map(i => <option key={i.symbol} value={i.symbol}>{i.symbol} · {i.name}</option>)}
      </select>
      <div className="quote-times">{[1,5,10].map(m =>
        <button key={m} aria-pressed={minutes === m} onClick={()=>setMinutes(m)}>{m}m</button>)}</div>
    </div>
    {failed && <p role="alert">Price feed unavailable. Retrying in five seconds.</p>}
    {current ? <>
      <div className="quote-bar">
        <div><strong>{usd.format(current.price)}</strong>
          <span className={change < 0 ? "quote-down" : "quote-up"}>{change >= 0 ? "+" : ""}{change.toFixed(2)}%</span>
          <small>{clock.format(new Date(current.time))} · {failed ? "Last known" : "Simulated"} price</small>
        </div>
        <Link to={"/orders/new?symbol=" + encodeURIComponent(symbol)}>Trade {symbol} ↗</Link>
      </div>
      <div className="quote-plot" onPointerMove={e => {
        const rect = e.currentTarget.getBoundingClientRect();
        setHover(Math.min(1, Math.max(0,(e.clientX - rect.left) / rect.width)));
      }} onPointerLeave={()=>setHover(null)}>
        <svg role="img" aria-label={symbol + " over " + minutes + " minutes, low " + usd.format(lo) + ", high " + usd.format(hi)} viewBox="0 0 1000 200" preserveAspectRatio="none">
          <defs><linearGradient id="quoteFill" x1="0" y1="0" x2="0" y2="1">
            <stop stopColor="#4176cc" stopOpacity=".25"/><stop offset="1" stopColor="#4176cc" stopOpacity=".01"/>
          </linearGradient></defs>
          {[14,100,186].map(v=><path key={v} d={"M0 "+v+"H1000"} stroke="#e5eaf1" strokeDasharray="5 5"/>)}
          <polygon points={"0,200 "+line+" 1000,200"} fill="url(#quoteFill)"/>
          <polyline points={line} fill="none" stroke="#2659ab" strokeLinejoin="round" strokeWidth="2.6" vectorEffect="non-scaling-stroke"/>
          <path d={"M"+x(index)+" 0V200"} stroke="#ee6c38" strokeDasharray="3 4"/>
        </svg>
        <i style={{left:x(index)/10+"%",top:y(current.price)/2+"%"}}/>
      </div>
      <div className="quote-bar"><small>{clock.format(new Date(points[0].time))}</small><small>Low {usd.format(lo)} · High {usd.format(hi)}</small><small>{clock.format(new Date(points.at(-1).time))}</small></div>
    </> : !failed && <p>Loading prices…</p>}
  </section>;
}
