import { useState } from "react";
import { Link } from "react-router-dom";
import { API_URL } from "@/config";

export default function Register() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [err, setErr] = useState("");
  const [loading, setLoading] = useState(false);
  const [pending, setPending] = useState(false);

  const handleRegister = async () => {
    if (password.length < 8) return setErr("Use at least 8 characters for your password.");
    setErr("");
    setLoading(true);

    try {
      const res = await fetch(`${API_URL}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password, firstName, lastName }),
      });

      if (!res.ok) {
        const body = await res.json();
        setErr(body.error);
        return;
      }

      setPending(true);
    } catch (ex) {
      setErr(ex.message || "Unexpected error");
    } finally {
      setLoading(false);
    }
  };

  if (pending) {
    // --- Registration Pending view ---
    return (
      <div className="container" style={{ maxWidth: 600, margin: "2rem auto" }}>
        <h1>Thank you for registering with BrokerX+</h1>
        <p>
          Your account has been created and is currently <strong>PENDING</strong>.
        </p>
        <p>
          Please check your email's <b>spam folder</b> for a verification link.
          Once verified, your account will be activated and you'll be able to log in.
        </p>
        <hr />
        <p><Link to="/">Return to homepage</Link></p>
      </div>
    );
  }

  // --- Registration form view ---
  return (
    <div className="container my-5" style={{ maxWidth: "420px" }}>
      <h2 className="mb-4 text-center">Create your account</h2>

      <div className="mb-3">
        <label htmlFor="email" className="form-label">Email:</label>
        <input
          id="email"
          type="email"
          value={email}
          required
          onChange={(e) => setEmail(e.target.value)}
          className="form-control"
        />
      </div>

      <div className="mb-3">
        <label htmlFor="password" className="form-label">Password (8+ characters):</label>
        <input
          id="password"
          type="password"
          value={password}
          required
          minLength={8}
          onChange={(e) => setPassword(e.target.value)}
          className="form-control"
        />
      </div>

      <div className="mb-3">
        <label htmlFor="firstName" className="form-label">First name:</label>
        <input
          id="firstName"
          type="text"
          value={firstName}
          required
          onChange={(e) => setFirstName(e.target.value)}
          className="form-control"
        />
      </div>

      <div className="mb-3">
        <label htmlFor="lastName" className="form-label">Last name:</label>
        <input
          id="lastName"
          type="text"
          value={lastName}
          required
          onChange={(e) => setLastName(e.target.value)}
          className="form-control"
        />
      </div>

      {err && <div className="text-danger mb-3">{err}</div>}

      <button
        className="btn btn-primary w-100"
        onClick={handleRegister}
        disabled={loading}
      >
        {loading ? "Creating account..." : "Create account"}
      </button>
    </div>

  );
}
