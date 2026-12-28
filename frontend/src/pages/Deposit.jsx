import { useState } from "react";
import { API_URL } from "@/config";
import { Link } from "react-router-dom";
import { useAuth } from "@/auth/useAuth";
import "./accounts.css";

const usd = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });

export default function Deposit() {
  const { token } = useAuth();
  const [amount, setAmount] = useState("");
  const [balance, setBalance] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    setBusy(true);
    setError("");
    try {
      const res = await fetch(API_URL + "/wallets/deposit", {
        method: "POST",
        headers: { Authorization: "Bearer " + token, "Content-Type": "application/json" },
        body: JSON.stringify({ amount: Number(amount) }),
        credentials: "include",
      });
      if (!res.ok && res.status < 500) {
        const data = await res.json().catch(() => null);
        setError(data?.amount || data?.error || "Deposit declined. Please check your amount.");
        return;
      }
      if (!res.ok) throw new Error();
      const data = await res.json();
      if (data.newBalance == null) throw new Error();
      setBalance(data.newBalance);
    } catch {
      setError("Could not confirm the deposit. Check your wallet before trying again.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="bx ax-fund">
      <Link className="ax-back" to="/wallet">← Wallet</Link>
      <section className="ax-card">
        <span className="bx-label">Simulation / USD</span>
        {balance !== null ? <>
          <h1 role="status">Deposit complete</h1>
          <p>You added {usd.format(amount)} in virtual cash.</p>
          <div className="ax-receipt">New balance<strong>{usd.format(balance)}</strong></div>
          <Link className="ax-primary" to="/portfolio">View portfolio →</Link>
          <button className="ax-again" onClick={() => { setAmount(""); setBalance(null); }}>Make another deposit</button>
        </> : <>
          <h1>Deposit funds</h1>
          <p>Only your simulated cash balance will change.</p>
          <form className="ax-form" onSubmit={submit}>
            <label>Amount in USD
              <input type="number" step="0.01" min="10" max="100000" inputMode="decimal" placeholder="0.00"
                value={amount} required disabled={busy} onChange={e => setAmount(e.target.value)} aria-describedby="limits" />
              <small id="limits">$10 to $100,000 per deposit</small>
            </label>
            <div className="ax-presets">{[100, 500, 1000, 5000].map(value =>
              <button type="button" key={value} disabled={busy} aria-pressed={Number(amount) === value}
                onClick={() => setAmount(String(value))}>${value.toLocaleString("en-US")}</button>
            )}</div>
            {error && <div role="alert" className="ax-error">{error}</div>}
            <button className="ax-primary" disabled={busy}>{busy ? "Processing…" : "Deposit virtual funds"}</button>
          </form>
        </>}
      </section>
    </main>
  );
}
