import { Link } from "react-router-dom";

export default function Landing() {
    return (
        <div className="d-flex align-items-center justify-content-center vh-100 bg-light">
            <div className="card shadow-sm p-4 text-center" style={{ maxWidth: "400px", width: "100%" }}>
                <h1 className="mb-3">BrokerX</h1>
                <p className="text-muted mb-4">Your trusted online trading platform.</p>

                <div className="d-grid gap-2">
                    <Link to="/login" className="btn btn-primary">
                        Login
                    </Link>
                    <Link to="/register" className="btn btn-outline-primary">
                        Create an account
                    </Link>
                </div>
            </div>
        </div>
    );
}
