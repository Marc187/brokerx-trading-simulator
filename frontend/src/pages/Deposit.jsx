import { useState } from "react";
import { API_URL } from "@/config";
import { Link } from "react-router-dom";
import { useAuth } from "@/auth/AuthContext";

export default function Deposit() {
    const { token } = useAuth();
    const [amount, setAmount] = useState("");
    const [success, setSuccess] = useState(false);
    const [newBalance, setNewBalance] = useState(null);
    const [loading, setLoading] = useState(false);
    const [err, setErr] = useState("");

    const handleDeposit = async () => {
        setErr("");
        setLoading(true);
        try {
            const res = await fetch(`${API_URL}/wallets/deposit`, {
                method: "POST",
                headers: {
                    "Authorization": `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({ amount: Number(amount) }),
                credentials: "include",
            });

            if (!res.ok) {
                const errData = await res.json().catch(() => null);
                const msg = errData?.amount || errData?.error || "Deposit failed";
                throw new Error(msg);
            }

            const data = await res.json();
            setNewBalance(data.newBalance);
            setSuccess(true);
            setAmount("");
        } catch (e) {
            setErr(e.message || "Something went wrong");
        } finally {
            setLoading(false);
        }
    };

    if (success) {
        return (
            <div className="container py-5">
                <div className="card shadow-sm text-center mx-auto" style={{ maxWidth: "500px" }}>
                    <div className="card-body">
                        <h3 className="card-title text-success mb-3">Deposit Successful!</h3>
                        <p className="lead">Your new balance is <strong>${newBalance}</strong></p>
                        <div className="mt-4 d-flex justify-content-center gap-3">
                            <Link to="/wallet" className="btn btn-outline-primary">
                                Return to wallet
                            </Link>
                            <button className="btn btn-primary" onClick={() => setSuccess(false)}>
                                Make Another Deposit
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="container py-5">
            <div className="card shadow-sm mx-auto" style={{ maxWidth: "500px" }}>
                <div className="card-body">
                    <h3 className="card-title text-center mb-4">Deposit Funds</h3>
                    <div className="mb-3">
                        <label htmlFor="amount" className="form-label">
                            Amount (min $10)
                        </label>
                        <input
                            id="amount"
                            type="number"
                            step="0.01"
                            min="10"
                            className="form-control"
                            placeholder="Enter deposit amount"
                            value={amount}
                            onChange={(e) => setAmount(e.target.value)}
                            required
                        />
                    </div>

                    {err && <div className="alert alert-danger">{err}</div>}

                    <button
                        className="btn btn-primary w-100"
                        onClick={handleDeposit}
                        disabled={loading || !amount}
                    >
                        {loading ? (
                            <>
                                <span
                                    className="spinner-border spinner-border-sm me-2"
                                    role="status"
                                    aria-hidden="true"
                                ></span>
                                Processing...
                            </>
                        ) : (
                            "Deposit"
                        )}
                    </button>
                </div>
            </div>
        </div>
    );
}
