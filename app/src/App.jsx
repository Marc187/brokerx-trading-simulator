import PrivateRoute from '@/auth/PrivateRoute';
import Landing from '@/pages/Landing';
import Login from '@/pages/Login';
import Register from '@/pages/Register';
import { Route, Routes } from 'react-router-dom';

export default function App() {
    return (
        <Routes>
            {/* Public routes */}
            <Route path="/" element={<Landing />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />

            {/* Protected routes */}
            <Route element={<PrivateRoute />}>
                {/* <Route path="/account" element={<Account />} />
                <Route path="/deposit" element={<Deposit />} /> */}
            </Route>


            {/* Fallback (if path not found) */}
            <Route path="*" element={<h2>404 - Page not found</h2>} />
        </Routes>
    );
}