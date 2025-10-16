import { useState } from "react";

export default function Register() {
    const [amount, setAmount] = useState("");
    const [success, setSuccess] = useState(false);
    const [newBalance, setNewBalance] = useState(null);
    const [loading, setLoading] = useState(false);
    const [err, setErr] = useState("");

    const handleDeposit = async () => {
        setErr("");
        setLoading(true);
        try {
            const res = await fetch("localhost:8080/deposit", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ amount: Number(amount) }),
            });

            if (!res.ok) throw new Error("Deposit failed");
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
            <div className="container">
                <h1>Deposit Confirmed</h1>
                <p>New Balance: <b>{newBalance}</b></p>
                <p><a href="/home">Return to homepage</a></p>
                <p><Link to={'/home'}>Return to homepage</Link></p>
                <button onClick={() => setSuccess(false)}>Make another deposit</button>
            </div>
        );
    }

    return (
        <div className="container">
            <h1>Deposit Funds</h1>
            <label>Amount</label>
            <input
                type="number"
                step="0.01"
                min="10"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                required
            />
            <button onClick={handleDeposit} disabled={loading}>
                {loading ? "Processing..." : "Deposit"}
            </button>
            {err && <p style={{ color: "red" }}>{err}</p>}
        </div>
    );
}