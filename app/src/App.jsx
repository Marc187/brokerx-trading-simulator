import PrivateRoute from '@/auth/PrivateRoute';
import Landing from '@/pages/Landing';
import Login from '@/pages/Login';
import Register from '@/pages/Register';
import VerifyEmail from '@/pages/VerifyEmail';
import Home from '@/pages/Home';
import Deposit from '@/pages/Deposit';
import Orders from '@/pages/Orders';
import NewOrder from '@/pages/NewOrder';
import { Route, Routes } from 'react-router-dom';

export default function App() {
    return (
        <Routes>
            {/* Public routes */}
            <Route path="/" element={<Landing />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/verify-email" element={<VerifyEmail />} />
            {/* <Route path="/orders" element={<Orders />} />
            <Route path="/orders/new" element={<NewOrder />} /> */}

            {/* Protected routes */}
            <Route element={<PrivateRoute />}>
                <Route path="/home" element={<Home />} />
                <Route path="/wallet/deposit" element={<Deposit />} />
                <Route path="/market" element={<>Market Page</>} />
                <Route path="/orders" element={<Orders />} />
                <Route path="/orders/new" element={<NewOrder />} />
                <Route path="/portfolio" element={<>Portfolio Page</>} />
            </Route>


            {/* Fallback */}
            <Route path="*" element={<h2>404 - Page not found</h2>} />
        </Routes>
    );
}