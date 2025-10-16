import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "./AuthContext";

export default function PrivateRoute() {
    const { isAuthed, loading } = useAuth();

    if (loading) return null;

    return isAuthed ? <Outlet /> : <Navigate to="/login" replace />;
}