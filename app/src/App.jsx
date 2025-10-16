import PrivateRoute from '@/auth/PrivateRoute';
import Landing from '@/pages/Landing';
import Login from '@/pages/Login';
import Register from '@/pages/Register';
import VerifyEmail from '@/pages/VerifyEmail';
import Home from '@/pages/Home';
import Deposit from '@/pages/Deposit';
import { Route, Routes } from 'react-router-dom';

export default function App() {
    return (
        <Routes>
            {/* Public routes */}
            <Route path="/" element={<Landing />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/verify-email" element={<VerifyEmail />} />

            {/* Protected routes */}
            <Route element={<PrivateRoute />}>
                <Route path="/home" element={<Home />} />
                <Route path="/wallet/deposit" element={<Deposit />} />
            </Route>


            {/* Fallback (if path not found) */}
            <Route path="*" element={<h2>404 - Page not found</h2>} />
        </Routes>
    );
}