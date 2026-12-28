import { useAuth } from "@/auth/useAuth";
import { API_URL } from "@/config";
import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { v4 as uuidv4 } from "uuid";

export default function NewOrder() {
    const { token } = useAuth();
    const [params] = useSearchParams();
    const preferred = params.get("symbol");

    const [loading, setLoading] = useState(true);
    const [instruments, setInstruments] = useState([]);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(false);
    const [form, setForm] = useState({
        symbol: "",
        side: "BUY",            // BUY | SELL
        type: "LIMIT",         // MARKET | LIMIT
        tif: "DAY",             // DAY | IOC | FOK
        quantity: 1,
        limitPrice: "",
    });

    // Load instruments (name, symbol, price)
    useEffect(() => {
        const fetchInstruments = async () => {
            try {
                setLoading(true);
                const res = await fetch(`${API_URL}/instruments`, {
                    headers: {
                        "Authorization": `Bearer ${token}`,
                        "Content-Type": "application/json",
                    },
                });

                if (!res.ok) throw new Error(`Failed to load instruments`);

                const data = await res.json();
                const list = Array.isArray(data) ? data : [];
                const activeOnly = list.filter(i => i.active !== false);

                setInstruments(activeOnly);

                if (activeOnly.length > 0) {
                    setForm(f => ({ ...f, symbol: activeOnly.find(i => i.symbol === preferred)?.symbol ?? activeOnly[0].symbol }));
                }

            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };

        fetchInstruments();
    }, [token, preferred]);


    const onChange = (e) => {
        const { name, value } = e.target;
        setForm((f) => ({ ...f, [name]: value, tif: name === "type" && value === "MARKET" && f.tif === "DAY" ? "IOC" : name === "tif" ? value : f.tif }));
    };

    const isLimit = form.type === "LIMIT";
    const selectedInstrument = instruments.find(i => i.symbol === form.symbol);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        if (!form.symbol) return setError("Please select a symbol.");
        if (!form.quantity || Number(form.quantity) <= 0)
            return setError("Quantity must be a positive number.");
        if (isLimit && (!form.limitPrice || Number(form.limitPrice) <= 0))
            return setError("Limit price must be a positive number.");

        const clientOrderId = uuidv4();
        if (!clientOrderId) {
            return setError("Could not generate a UUID.");
        }

        const payload = {
            clientOrderId,
            symbol: form.symbol,
            side: form.side,                 // BUY | SELL
            type: form.type,                 // MARKET | LIMIT
            tif: form.tif,                   // DAY | IOC | FOK
            quantity: Number(form.quantity),
            limitPrice: isLimit ? Number(form.limitPrice) : null,
        };

        try {
            const res = await fetch(`${API_URL}/orders`, {
                method: "POST",
                headers: {
                    "Authorization": `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(payload),
            });

            const json = await res.json().catch(() => null);

            if (!res.ok) {
                throw new Error(
                    json?.reason
                        ? `Order creation failed (${res.status}): ${json.reason}`
                        : json?.error || `Order creation failed (${res.status})`
                );
            }


            if (json?.status && !["WORKING", "NEW", "FILLED", "PARTIALLY_FILLED"].includes(json.status)) {
                const reason = json.reason || "Order was rejected by the server.";
                throw new Error(reason);
            }

            setSuccess(true);
        } catch (e) {
            setError(e.message || "Could not create order.");
        }
    };

    if (success) {
        return (
            <div className="container py-5">
                <div className="card shadow-sm text-center mx-auto" style={{ maxWidth: "500px" }}>
                    <div className="card-body">
                        <h3 className="card-title text-success mb-3">Order Successful!</h3>
                        <p className="lead">Your order has been placed.</p>
                        <div className="mt-4 d-flex justify-content-center gap-3">
                            <Link to="/orders" className="btn btn-outline-primary">
                                Return to Orders
                            </Link>
                            <button className="btn btn-primary" onClick={() => setSuccess(false)}>
                                Make Another Order
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="container mt-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
                <h3>New Order</h3>
                <Link to="/orders" className="btn btn-outline-secondary">Back to Orders</Link>
            </div>

            <div className="card shadow-sm">
                <div className="card-body">
                    {error && (
                        <div className="alert alert-danger" role="alert">
                            {error}
                        </div>
                    )}

                    <form onSubmit={handleSubmit}>
                        {/* Instrument select (show symbol, name, price) */}
                        <div className="mb-3">
                            <label className="form-label">Instrument</label>
                            {loading ? (
                                <div className="form-text">Loading instruments…</div>
                            ) : (
                                <select
                                    className="form-select"
                                    name="symbol"
                                    value={form.symbol}
                                    onChange={onChange}
                                    required
                                >
                                    {instruments.length === 0 && <option value="">No instruments</option>}
                                    {instruments.map((ins) => (
                                        <option key={ins.symbol} value={ins.symbol}>
                                            {ins.symbol} — {ins.name}
                                            {typeof ins.price === "number" || typeof ins.price === "string"
                                                ? ` ($${Number(ins.price).toFixed(2)})`
                                                : ""}
                                        </option>
                                    ))}
                                </select>
                            )}
                            {selectedInstrument && (
                                <div className="small text-muted mt-1">
                                    Current price:{" "}
                                    <strong>
                                        {selectedInstrument.price != null
                                            ? `$${Number(selectedInstrument.price).toFixed(2)}`
                                            : "N/A"}
                                    </strong>
                                    {selectedInstrument.tickSize && (
                                        <> • Tick size: <strong>{selectedInstrument.tickSize}</strong></>
                                    )}
                                    {selectedInstrument.bandPercent && (
                                        <> • Band: <strong>±{selectedInstrument.bandPercent}%</strong></>
                                    )}
                                </div>
                            )}
                        </div>

                        {/* Side & Type */}
                        <div className="row">
                            <div className="col-md-6 mb-3">
                                <label className="form-label">Side</label>
                                <select
                                    className="form-select"
                                    name="side"
                                    value={form.side}
                                    onChange={onChange}
                                >
                                    <option value="BUY">BUY</option>
                                    <option value="SELL">SELL</option>
                                </select>
                            </div>

                            <div className="col-md-6 mb-3">
                                <label className="form-label">Type</label>
                                <select
                                    className="form-select"
                                    name="type"
                                    value={form.type}
                                    onChange={onChange}
                                >
                                    <option value="MARKET">MARKET</option>
                                    <option value="LIMIT">LIMIT</option>
                                </select>
                            </div>
                        </div>

                        {/* TIF & Quantity */}
                        <div className="row">
                            <div className="col-md-6 mb-3">
                                <label className="form-label">TIF</label>
                                <select
                                    className="form-select"
                                    name="tif"
                                    value={form.tif}
                                    onChange={onChange}
                                >
                                    <option value="DAY" disabled={!isLimit}>DAY</option>
                                    <option value="IOC">IOC</option>
                                    <option value="FOK">FOK</option>
                                </select>
                            </div>

                            <div className="col-md-6 mb-3">
                                <label className="form-label">Quantity</label>
                                <input
                                    type="number"
                                    min="1"
                                    className="form-control"
                                    name="quantity"
                                    value={form.quantity}
                                    onChange={onChange}
                                    required
                                />
                            </div>
                        </div>

                        {/* Limit Price (only for LIMIT) */}
                        <div className="mb-3">
                            <label className="form-label">Limit Price</label>
                            <input
                                type="number"
                                step="0.01"
                                min="0"
                                className="form-control"
                                name="limitPrice"
                                value={form.limitPrice}
                                onChange={onChange}
                                disabled={!isLimit}
                                required={isLimit}
                                placeholder={isLimit ? "e.g. 195.25" : "Not required for MARKET orders"}
                            />
                            {!isLimit && (
                                <div className="form-text">Limit price is only used for LIMIT orders.</div>
                            )}
                        </div>

                        <div className="d-flex gap-2">
                            <button type="submit" className="btn btn-primary">Submit Order</button>
                            <Link to="/orders" className="btn btn-outline-secondary">Cancel</Link>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
}
