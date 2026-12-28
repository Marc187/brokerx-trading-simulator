import { useAuth } from "@/auth/useAuth";
import { API_URL } from "@/config";
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import "./accounts.css";

const usd = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });

export default function Wallet() {
  const { token } = useAuth();
  const [wallet, setWallet] = useState(null);
  const [error, setError] = useState("");
  const [refresh, setRefresh] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      setError("");
      setWallet(null);
      try {
        const res = await fetch(API_URL + "/wallets/me", {
          credentials: "include",
          headers: { Authorization: "Bearer " + token },
          signal: controller.signal,
        });
        if (!res.ok) throw new Error(res.status === 401 ? "Session expired. Sign out and sign in again." : "Wallet unavailable.");
        const data = await res.json();
        if (!controller.signal.aborted) setWallet(data);
      } catch (err) {
        if (!controller.signal.aborted) setError(err.message);
      }
    }
    load();
    return () => controller.abort();
  }, [token, refresh]);

  return (
    <main className="bx ax-wallet">
      <header className="bx-head">
        <div><span className="bx-label">Simulation / USD</span><h1>Wallet</h1></div>
        <Link className="btn btn-dark" to="/wallet/deposit">+ Deposit funds</Link>
      </header>
      <div className="bx-grid">
        <section className="bx-summary">
          <div>
            <span className="bx-label">Cash balance</span>
            {error ? <p role="alert">{error}</p> :
              <div className="bx-total" role="status">{wallet ? usd.format(wallet.balance) : "Loading…"}</div>}
            <button className="ax-refresh" onClick={() => setRefresh(n => n + 1)}>Refresh balance ↻</button>
          </div>
        </section>
        <section className="bx-panel">
          <h2>Trading with virtual USD</h2>
          <p>Deposits add simulated cash. A trade updates your balance when an order matches.</p>
          <div className="bx-line"><Link to="/portfolio">View holdings →</Link></div>
          <div className="bx-line"><Link to="/orders">Review orders →</Link></div>
        </section>
      </div>
    </main>
  );
}
