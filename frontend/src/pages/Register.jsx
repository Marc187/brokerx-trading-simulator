import { useState } from "react";
import { Link } from "react-router-dom";
import { API_URL } from "@/config";
import { AccessShell } from "./Landing";

export default function Register() {
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [address, setAddress] = useState("");

  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    for (const field of ["firstName", "lastName", "email"]) fields[field] = fields[field].trim();
    if (!fields.firstName || !fields.lastName) return setError("Enter both names.");
    if (new TextEncoder().encode(fields.password).length > 72) return setError("Choose a shorter password (72 bytes maximum).");
    setError("");
    setBusy(true);
    try {
      const res = await fetch(API_URL + "/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(fields),
      });
      if (!res.ok) {
        const body = await res.json().catch(() => null);
        setError(body?.error || "Registration failed. Please try again.");
        return;
      }
      setAddress(fields.email);
    } catch {
      setError("Unable to reach BrokerX. Check your connection.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <AccessShell>
      {address ? <>
        <h1>Check the local inbox</h1>
        <p role="status">Open the message for <strong>{address}</strong> in Mailpit and follow the verification link within 24 hours.</p>
        <a href="http://localhost:8025/" className="ax-primary" target="_blank" rel="noreferrer">Open Mailpit ↗</a>
        <p className="ax-switch">Already verified? <Link to="/login">Sign in</Link></p>
      </> : <>
        <h1>Create demo account</h1>
        <p>Use fictional details and a unique test password. Verification goes to the local Mailpit inbox.</p>
        <form className="ax-form" onSubmit={submit}>
          <div className="ax-pair">
            <label>First name<input name="firstName" autoComplete="given-name" required maxLength={100} /></label>
            <label>Last name<input name="lastName" autoComplete="family-name" required maxLength={100} /></label>
          </div>
          <label>Email address<input type="email" name="email" placeholder="alex@example.test" autoComplete="email" required maxLength={255} /></label>
          <label>Password<input type="password" name="password" minLength={8} maxLength={72} required autoComplete="new-password" aria-describedby="password-hint" />
            <small id="password-hint">Use at least 8 characters.</small>
          </label>
          {error && <div className="ax-error" role="alert">{error}</div>}
          <button disabled={busy} className="ax-primary">{busy ? "Creating account…" : "Create account →"}</button>
        </form>
        <p className="ax-switch">Already registered? <Link to="/login">Sign in</Link></p>
      </>}
    </AccessShell>
  );
}
