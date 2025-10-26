import { useAuth } from "@/auth/AuthContext";
import { API_URL } from "@/config";
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

export default function Orders() {
    const { token } = useAuth();
    const [orders, setOrders] = useState([])
    const [error, setError] = useState("");

    useEffect(() => {
        const fetchOrders = async () => {
            try {
                const res = await fetch(`${API_URL}/orders/me`, {
                    credentials: "include",
                    headers: {
                        "Authorization": `Bearer ${token}`,
                        "Content-Type": "application/json",
                    },
                });
                if (!res.ok) throw new Error("Failed to fetch wallet");
                const data = await res.json();
                console.log(data)
                setOrders(data);
            } catch (err) {
                setError(err.message);
            }
        };

        if (token) fetchOrders();
    }, [token]);


    const formatDate = (iso) =>
        new Date(iso).toLocaleString(undefined, {
            year: "numeric",
            month: "short",
            day: "numeric",
            hour: "2-digit",
            minute: "2-digit",
        });

    if (error)
        return (
            <div className="container mt-5">
                <div className="alert alert-danger text-center">{error}</div>
            </div>
        );

    return (
        <div className="container mt-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
                <h3>My Orders</h3>
                <Link to="/orders/new" className="btn btn-primary">
                    New Order
                </Link>
            </div>

            <div className="card shadow-sm">
                <div className="card-body">
                    <div className="table-responsive">
                        <table className="table table-striped mb-0 align-middle">
                            <thead>
                                <tr>
                                    <th>Symbol</th>
                                    <th>Side</th>
                                    <th>Type</th>
                                    <th>TIF</th>
                                    <th>Initial Quantity</th>
                                    <th>Remaining Quantity</th>
                                    <th>Limit Price</th>
                                    <th>Status</th>
                                    <th>Created At</th>
                                </tr>
                            </thead>
                            <tbody>
                                {orders.length > 0 ? (
                                    orders.map((o) => (
                                        <tr key={o.id}>
                                            <td>{o.symbol}</td>
                                            <td>
                                                <span
                                                    className={`badge ${o.side === "BUY" ? "bg-success" : "bg-danger"
                                                        }`}
                                                >
                                                    {o.side}
                                                </span>
                                            </td>
                                            <td>{o.type}</td>
                                            <td>{o.tif}</td>
                                            <td>{o.initialQuantity}</td>
                                            <td>{o.remainingQuantity}</td>
                                            <td>
                                                {o.limitPrice ? `$${o.limitPrice.toFixed(2)}` : "—"}
                                            </td>
                                            <td>
                                                <span
                                                    className={`badge ${o.status === "FILLED"
                                                        ? "bg-success"
                                                        : o.status === "WORKING"
                                                            ? "bg-warning text-dark"
                                                            : "bg-danger"
                                                        }`}
                                                >
                                                    {o.status}
                                                </span>
                                            </td>
                                            <td>{formatDate(o.createdAt)}</td>
                                        </tr>
                                    ))
                                ) : (
                                    <tr>
                                        <td colSpan="8" className="text-center text-muted py-3">
                                            No orders yet.
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    );
}
