import { useAuth } from "@/auth/useAuth";
import { API_URL } from "@/config";
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

export default function Wallet() {
    const { user, token } = useAuth();
    const [wallet, setWallet] = useState();
    const [error, setError] = useState("");

    useEffect(() => {
        const fetchWallet = async () => {
            try {
                const res = await fetch(`${API_URL}/wallets/me`, {
                    credentials: "include",
                    headers: {
                        "Authorization": `Bearer ${token}`,
                        "Content-Type": "application/json",
                    },
                });
                if (!res.ok) throw new Error("Failed to fetch wallet");
                const data = await res.json();
                setWallet(data);
            } catch (err) {
                setError(err.message);
            }
        };

        if (user) fetchWallet();
    }, [user, token]);

    if (error)
        return (
            <div className="container mt-5">
                <div className="alert alert-danger text-center">{error}</div>
            </div>
        );

    if (!user || !wallet)
        return (
            <div className="d-flex justify-content-center align-items-center vh-100">
                <div className="spinner-border text-primary">
                    <span className="visually-hidden">Loading...</span>
                </div>
            </div>
        );

    return (
        <div className="container mt-5">
            <div className="text-center mb-4">
                <h1 className="fw-bold">Welcome back, {user.firstName}!</h1>
                <p className="text-muted">Here's your account overview</p>
            </div>

            <div className="card mx-auto shadow-sm border-0" style={{ maxWidth: "400px" }}>
                <div className="card-body text-center">
                    <h5 className="card-title mb-3 text-uppercase text-secondary">
                        Wallet Balance
                    </h5>
                    <h1 className="fw-bold text-success mb-3">
                        ${wallet.balance.toFixed(2)}
                    </h1>
                </div>
            </div>

            <div className="text-center mt-4">
                <Link to="/wallet/deposit" className="btn btn-primary">
                    Deposit Funds
                </Link>
            </div>
        </div>
    );
}
