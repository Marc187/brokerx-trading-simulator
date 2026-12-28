import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "@/auth/AuthContext";
import Navbar from "@/components/Navbar";

export default function PrivateRoute() {
    const { isAuthed, loading, user } = useAuth();

    if (loading) return null;

    if (!isAuthed) {
        return <Navigate to="/login" replace />;
    }

    return (
        <>
            <Navbar name={`${user.firstName} ${user.lastName}`}/>
            <Outlet />
        </>
    );
}