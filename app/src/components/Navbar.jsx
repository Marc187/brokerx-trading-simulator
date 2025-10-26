import { Link } from "react-router-dom";
import { useAuth } from "@/auth/AuthContext";

export default function Navbar({ name = "User" }) {
    const { logout } = useAuth();

    return (
        <nav className="navbar bg-light border-bottom px-3">
            <Link className="navbar-brand fw-semibold" to="/">BrokerX</Link>

            <div className="d-flex gap-3">
                <Link className="nav-link" to="/wallet">Wallet</Link>
                <Link className="nav-link" to="/market">Market</Link>
                <Link className="nav-link" to="/orders">Orders</Link>
                <Link className="nav-link" to="/portfolio">Portfolio</Link>
            </div>

            <div className="d-flex align-items-center gap-3 ms-auto">
                <span className="text-muted small">{name}</span>
                <button className="btn btn-outline-dark btn-sm" onClick={logout}>Logout</button>
            </div>
        </nav>
    );
}
