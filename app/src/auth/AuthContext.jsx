import { createContext, useState, useContext } from "react";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [token, setToken] = useState(() => localStorage.getItem("jwt"));

    const login = async (email, password) => {
        const res = await fetch("http://localhost:8080/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password }),
        });

        if (!res.ok) throw new Error("Invalid credentials");

        const data = await res.json();
        if (!data?.token) throw new Error("Missing token from server");

        localStorage.setItem("jwt", data.token);
        setToken(data.token);
    };

    const logout = () => {
        localStorage.removeItem("jwt");
        setToken(null);
    };

    const value = {
        token,
        isAuthed: Boolean(token),
        login,
        logout,
    };

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}


export const useAuth = () => useContext(AuthContext);
