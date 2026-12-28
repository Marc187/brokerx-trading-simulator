import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { API_URL } from "@/config";
import { AccessShell } from "./Landing";

export default function VerifyEmail() {
  const [params] = useSearchParams();
  const token = params.get("token");
  const [status, setStatus] = useState(token ? "loading" : "invalid");

  useEffect(() => {
    if (!token) return;
    const controller = new AbortController();
    fetch(API_URL + "/auth/verify-email?" + new URLSearchParams({ token }), {
      method: "POST", signal: controller.signal,
    }).then(res => setStatus(res.ok ? "success" : res.status === 400 ? "invalid" : "offline"))
      .catch(() => { if (!controller.signal.aborted) setStatus("offline"); });
    return () => controller.abort();
  }, [token]);

  return (
    <AccessShell>
      <div aria-live="polite">
        {status === "loading" && <h1>Verifying your email…</h1>}
        {status === "success" && <>
          <h1>Email verified</h1>
          <p>Your demo account is active. Sign in to fund your wallet.</p>
          <Link className="ax-primary" to="/login" replace>Sign in →</Link>
        </>}
        {status === "invalid" && <>
          <h1>Link unavailable</h1>
          <p>The link is missing, expired or already used. Check your latest email in Mailpit or sign in if you verified earlier.</p>
          <Link className="ax-primary" to="/login" replace>Go to sign in</Link>
          <p className="ax-switch"><Link to="/register" replace>Create another account</Link></p>
        </>}
        {status === "offline" && <>
          <h1>Verification unavailable</h1>
          <p>Check that BrokerX is running and try again.</p>
          <button className="ax-primary" onClick={() => window.location.reload()}>Try again</button>
        </>}
      </div>
    </AccessShell>
  );
}
