import { Link } from "react-router-dom";
import { useAuth } from "@/auth/useAuth";
import "./accounts.css";

function MarketArt() {
  // Decorative candlesticks, deliberately without prices or instrument labels.
  const candles = [
    [157, 41], [174, 21], [134, 58], [117, 19], [130, 32], [154, 23],
    [115, 49], [84, 32], [92, 26], [107, 12], [70, 42], [48, 20],
    [62, 29], [74, 22], [46, 38], [25, 19],
  ];
  return (
    <svg className="access-art" viewBox="0 0 640 240" aria-hidden="true">
      <defs>
        <pattern id="market-grid" width="40" height="40" patternUnits="userSpaceOnUse">
          <path d="M40 0H0V40" fill="none" stroke="#aec9ed" opacity=".21" />
        </pattern>
      </defs>
      <rect width="640" height="240" fill="url(#market-grid)" />
      {candles.map(([y, height], index) => {
        const color = index > 0 && y > candles[index - 1][0] ? "#ff905f" : "#9ec6ed";
        return (
          <g key={index} transform={`translate(${20 + index * 40} ${y})`} fill={color}>
            <line y1="-14" y2={height + 14} stroke={color} strokeWidth="2" />
            <rect x="-8" width="16" height={height} rx="2" />
          </g>
        );
      })}
    </svg>
  );
}

export function AccessShell({ children }) {
  return (
    <main className="access">
      <aside className="access-cover">
        <Link className="bx-logo" to="/">Broker<span>X</span></Link>
        <div className="access-pitch">
          <div className="access-tag">Trading simulator</div>
          <p>Practice trading.<br />Follow every <em>fill.</em></p>
        </div>
        <MarketArt />
        <small>Virtual USD only · No real money or exchange connection</small>
      </aside>
      <section className="access-content">
        <div className="access-card">{children}</div>
      </section>
    </main>
  );
}

export default function Landing() {
  const { isAuthed } = useAuth();
  return (
    <AccessShell>
      <h1>Your paper trading account</h1>
      <p>Fund a virtual wallet, place a market or limit order and see how matching changes your holdings.</p>
      <ol className="access-steps">
        <li><b>01</b><span>Create a demo account with fictional details.</span></li>
        <li><b>02</b><span>Verify your address in the local inbox.</span></li>
        <li><b>03</b><span>Add virtual funds and explore the market.</span></li>
      </ol>
      {isAuthed ? <Link to="/portfolio" className="ax-primary">Open portfolio →</Link> :
        <>
          <Link to="/register" className="ax-primary">Create demo account →</Link>
          <p className="ax-switch">Already registered? <Link to="/login">Sign in</Link></p>
        </>}
    </AccessShell>
  );
}
