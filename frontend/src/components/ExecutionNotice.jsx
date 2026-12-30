import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { API_URL } from "@/config";
import { useAuth } from "@/auth/useAuth";
import "./execution-notice.css";

export default function ExecutionNotice() {
  const { token } = useAuth();
  const [notice, setNotice] = useState(null);

  useEffect(() => {
    if (!token) return;
    const controller = new AbortController();
    const { signal } = controller;
    let cursor = 0;
    let initial = true;
    let retry;
    let dismiss;
    async function poll() {
      try {
        const url = API_URL + "/orders/me/notifications?after=" + cursor + "&wait=" + (initial ? 0 : 10);
        const response = await fetch(url, {
          headers: { Authorization: "Bearer " + token }, signal, cache: "no-store",
        });
        if (response.status === 401 || response.status === 403) return;
        if (!response.ok) throw new Error();
        const rows = await response.json();
        if (signal.aborted) return;
        if (rows.length) {
          const last = rows.at(-1);
          cursor = last.id;
          if (!initial) {
            setNotice({ token, last, count: rows.length });
            window.dispatchEvent(new Event("brokerx:execution"));
            clearTimeout(dismiss);
            dismiss = setTimeout(() => setNotice(null), 9000);
          }
        }
        initial = false;
        retry = setTimeout(poll, 250);
      } catch {
        if (!signal.aborted) retry = setTimeout(poll, 5000);
      }
    }
    poll();
    return () => {
      controller.abort();
      clearTimeout(retry);
      clearTimeout(dismiss);
    };
  }, [token]);

  if (!notice || notice.token !== token) return null;
  const { last, count } = notice;
  const rejected = last.outcome === "REJECTED";
  return <aside className="bx-execution" data-rejected={rejected} role="status">
    <Link to="/orders" onClick={() => setNotice(null)}>
      <strong>{count > 1 && count + " updates · Latest · "}
        {rejected ? "Settlement declined" : "Trade executed"}
      </strong>
      {rejected
        ? last.symbol + " order canceled. No funds or shares changed for this trade."
        : `${last.side === "BUY" ? "Bought" : "Sold"} ${last.quantity} ${last.symbol} at $${Number(last.price).toFixed(2)}`}
    </Link>
    <button type="button" aria-label="Dismiss notification" onClick={() => setNotice(null)}>×</button>
  </aside>;
}
