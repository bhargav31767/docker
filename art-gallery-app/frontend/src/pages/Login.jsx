import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import api from '../api/axiosConfig';
import AnimatedPage from '../components/AnimatedPage';
import toast from 'react-hot-toast';

const Login = () => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const navigate = useNavigate();
    const { login } = useAuth();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        try {
            const response = await api.post('/auth/login', { email, password });
            login(response.data);
            toast.success('Logged in successfully!');

            const userRole = response.data.role;
            if (userRole === 'ROLE_ADMIN') {
                navigate('/admin-dashboard');
            } else if (userRole === 'ROLE_SELLER') {
                navigate('/seller-dashboard');
            } else {
                // THIS IS THE FIX: Buyers should be sent to the main gallery
                navigate('/');
            }

        } catch (err) {
            setError('Invalid email or password.');
            toast.error('Invalid email or password.');
            console.error(err);
        }
    };

    return (
        <AnimatedPage>
            <div className="flex justify-center">
                <div className="w-full max-w-md p-8 space-y-6 bg-white dark:bg-gray-800 rounded-lg shadow-md">
                    <h1 className="text-2xl font-bold text-center dark:text-white">Login</h1>
                    <form onSubmit={handleSubmit} className="space-y-6">
                        <div>
                            <label className="block text-sm font-medium dark:text-gray-300">Email</label>
                            <input
                                type="email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                className="w-full px-3 py-2 mt-1 border rounded-md dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                                required
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium dark:text-gray-300">Password</label>
                            <input
                                type="password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                className="w-full px-3 py-2 mt-1 border rounded-md dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                                required
                            />
                        </div>
                        {error && <p className="text-red-500 text-sm">{error}</p>}
                        <button type="submit" className="w-full py-2 text-white bg-indigo-600 rounded-md hover:bg-indigo-700">
                            Login
                        </button>
                    </form>
                    <p className="text-sm text-center dark:text-gray-300">
                        Don't have an account? <Link to="/register" className="text-indigo-600 dark:text-indigo-400 hover:underline">Register here</Link>
                    </p>
                </div>
            </div>
        </AnimatedPage>
    );
};

export default Login;