import { useEffect, useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { API_URL } from "@/config";

export default function VerifyEmail() {
  const [status, setStatus] = useState("loading");
  const [message, setMessage] = useState("");
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  useEffect(() => {
    const token = searchParams.get("token");

    if (!token) {
      setStatus("error");
      setMessage("Invalid or missing verification token.");
      return;
    }

    const verifyEmail = async () => {
      try {
        const res = await fetch(`${API_URL}/auth/verify-email?token=${token}`, {
          method: "POST",
        });

        if (!res.ok) {
          const body = await res.json();
          setStatus("error");
          setMessage(body.error || "Verification failed.");
          return;
        }

        setStatus("success");
        setMessage("Your email has been successfully verified!");

        setTimeout(() => navigate("/login", { replace: true }), 5000);
      } catch (err) {
        setStatus("error");
        setMessage(err.message || "Unexpected error occurred.");
      }
    };

    verifyEmail();
  }, [searchParams, navigate]);

  return (
    <div className="container" style={{ maxWidth: 600, margin: "2rem auto", textAlign: "center" }}>
      {status === "loading" && (
        <>
          <h2>Verifying your email...</h2>
          <p>Please wait a moment.</p>
        </>
      )}

      {status === "success" && (
        <>
          <h2>Email Verified ✅</h2>
          <p>{message}</p>
          <p>You will be redirected to the login page shortly.</p>
          <hr />
          <Link to="/login" className="btn btn-primary">
            Go to Login
          </Link>
        </>
      )}

      {status === "error" && (
        <>
          <h2>Email Verification Failed</h2>
          <p className="text-danger">{message}</p>
          <hr />
          <Link to="/" className="btn btn-secondary">
            Return to Homepage
          </Link>
        </>
      )}
    </div>
  );
}
