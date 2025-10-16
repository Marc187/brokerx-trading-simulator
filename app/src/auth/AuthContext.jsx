import { createContext, useContext, useMemo, useState } from "react";
import { API_URL } from "@/config";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [user, setUser] = useState(() => {
        try {
            const raw = sessionStorage.getItem("user");
            return raw ? JSON.parse(raw) : null;
        } catch {
            return null;
        }
    });
    const [loading, setLoading] = useState(false);

    const login = async (email, password) => {
        setLoading(true);
        try {
            const res = await fetch(`${API_URL}/auth/login`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password }),
                credentials: "include"
            });

            if (!res.ok) {
                let msg = "Invalid credentials";
                try {
                    const err = await res.json();
                    if (err?.message) msg = err.message;
                } catch { }
                throw new Error(msg);
            }

            const data = await res.json();
            console.log(data)

            if (!data?.user) throw new Error("Missing user in response");

            console.log(data)
            console.log(data.user)
            console.log(data.token)

            setUser(data.user);
            sessionStorage.setItem("user", JSON.stringify(data.user));
        } finally {
            setLoading(false);
        }
    };

    const logout = async () => {
        try {
            await fetch(`${API_URL}/auth/logout`, {
                method: "POST",
                credentials: "include",
            });
        } catch {
            // ignore
        } finally {
            setUser(null);
            sessionStorage.removeItem("user");
        }
    };

    const value = useMemo(
        () => ({ user, isAuthed: !!user, loading, login, logout }),
        [user, loading]
    );

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
