import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "@/auth/useAuth";
import { AccessShell } from "./Landing";

export default function Login() {
  const { login, loading } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState("");
  const [show, setShow] = useState(false);

  async function submit(event) {
    event.preventDefault();
    if (loading) return;
    setError("");
    const fields = new FormData(event.currentTarget);
    try {
      await login(fields.get("email").trim(), fields.get("password"));
      navigate("/portfolio", { replace: true });
    } catch (err) {
      setError(err instanceof TypeError ? "Unable to reach BrokerX. Check your connection." : err.message);
    }
  }

  return (
    <AccessShell>
      <h1>Welcome back</h1>
      <p>Sign in to review your positions and open orders.</p>
      <form className="ax-form" onSubmit={submit}>
        <label>Email address
          <input name="email" type="email" autoComplete="username" required placeholder="alex@example.test" />
        </label>
        <div>
          <label htmlFor="password">Password</label>
          <div className="ax-password">
            <input name="password" id="password" type={show ? "text" : "password"} autoComplete="current-password" required />
            <button type="button" onClick={() => setShow(!show)} aria-controls="password">{show ? "Hide" : "Show"}</button>
          </div>
        </div>
        {error && <div role="alert" className="ax-error">{error}</div>}
        <button className="ax-primary" disabled={loading}>{loading ? "Signing in…" : "Sign in →"}</button>
      </form>
      <p className="ax-switch">New to BrokerX? <Link to="/register">Create demo account</Link></p>
    </AccessShell>
  );
}
