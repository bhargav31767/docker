import React, { useState, useEffect } from 'react';
import AnimatedPage from '../components/AnimatedPage';
import { useAuth } from '../hooks/useAuth';
import api from '../api/axiosConfig';
import toast from 'react-hot-toast';

const ProfileDetails = () => {
    const { user, login } = useAuth();
    const [isEditing, setIsEditing] = useState(false);
    
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');

    const [currentPassword, setCurrentPassword] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [loading, setLoading] = useState(false);
    
    const [profilePicFile, setProfilePicFile] = useState(null);
    const [bannerFile, setBannerFile] = useState(null);

    useEffect(() => {
        if (user) {
            setName(user.name);
            setEmail(user.email);
        }
    }, [user]);

    const handleDetailsSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        try {
            const response = await api.put('/user/details', { name, email });
            if (response.data.token) {
                login(response.data);
                toast.success("Details updated! Your session has been refreshed.");
            } else {
                const updatedUser = { ...user, name: name };
                login(updatedUser);
                toast.success(response.data.message);
            }
            setIsEditing(false);
        } catch (error) {
            const errorMessage = error.response?.data?.message || "An error occurred.";
            toast.error(errorMessage);
        } finally {
            setLoading(false);
        }
    };

    const handlePasswordSubmit = async (e) => {
        e.preventDefault();
        if (newPassword.length < 6) {
            toast.error("New password must be at least 6 characters long.");
            return;
        }
        setLoading(true);
        try {
            const response = await api.post('/user/change-password', { currentPassword, newPassword });
            toast.success(response.data.message);
            setCurrentPassword('');
            setNewPassword('');
        } catch (error) {
            const errorMessage = error.response?.data?.message || "An error occurred. Please try again.";
            toast.error(errorMessage);
        } finally {
            setLoading(false);
        }
    };

    const handleImageUpload = async (type, file) => {
        if (!file) {
            toast.error("Please select a file first.");
            return;
        }
        const formData = new FormData();
        formData.append('image', file);
        
        try {
            const response = await api.post(`/user/${type}`, formData, {
                headers: { 'Content-Type': 'multipart/form-data' },
            });
            toast.success(response.data.message);
            window.location.reload(); 
        } catch (error) {
            toast.error(`Failed to update ${type.replace('-', ' ')}.`);
        }
    };

    if (!user) {
        return <p>Loading...</p>;
    }

    return (
        <AnimatedPage>
            <h1 className="text-3xl font-bold mb-6 dark:text-white">My Details</h1>
            <div className="bg-white dark:bg-gray-800 p-6 rounded-lg shadow-lg max-w-lg mx-auto space-y-6">
                <form onSubmit={handleDetailsSubmit} className="space-y-4">
                    <div className="flex justify-between items-center">
                        <h2 className="text-xl font-semibold mb-2 dark:text-white">Account Information</h2>
                        {!isEditing ? (
                             <button type="button" onClick={() => setIsEditing(true)} className="px-4 py-1 text-sm bg-gray-200 dark:bg-gray-600 rounded-md">Edit</button>
                        ) : (
                            <div className="flex gap-2">
                                <button type="button" onClick={() => { setIsEditing(false); setName(user.name); setEmail(user.email); }} className="px-4 py-1 text-sm bg-gray-200 dark:bg-gray-600 rounded-md">Cancel</button>
                                <button type="submit" disabled={loading} className="px-4 py-1 text-sm bg-indigo-600 text-white rounded-md disabled:bg-indigo-300">
                                    {loading ? 'Saving...' : 'Save'}
                                </button>
                            </div>
                        )}
                    </div>
                    <div>
                        <label className="text-sm font-medium text-gray-500 dark:text-gray-400">Name</label>
                        {!isEditing ? (
                            <p className="text-lg dark:text-white">{user.name}</p>
                        ) : (
                            <input type="text" value={name} onChange={(e) => setName(e.target.value)} className="w-full mt-1 p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600"/>
                        )}
                    </div>
                    <div>
                        <label className="text-sm font-medium text-gray-500 dark:text-gray-400">Email</label>
                        {!isEditing ? (
                           <p className="text-lg dark:text-white">{user.email}</p>
                        ) : (
                            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} className="w-full mt-1 p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600"/>
                        )}
                    </div>
                     <div>
                        <label className="text-sm font-medium text-gray-500 dark:text-gray-400">Role</label>
                        <p className="text-lg dark:text-white capitalize">{user.role.replace('ROLE_', '').toLowerCase()}</p>
                    </div>
                </form>

                {user.role === 'ROLE_SELLER' && (
                    <div className="pt-6 border-t dark:border-gray-700">
                        <h2 className="text-xl font-semibold mb-4 dark:text-white">Customize Profile</h2>
                        <div className="space-y-4">
                             <div>
                                <label className="block text-sm font-medium dark:text-gray-300">Profile Picture</label>
                                <input type="file" onChange={(e) => setProfilePicFile(e.target.files[0])} className="w-full mt-1 text-sm dark:text-gray-300 file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-indigo-50 dark:file:bg-gray-600 file:text-indigo-700 dark:file:text-indigo-300 hover:file:bg-indigo-100 dark:hover:file:bg-gray-500" />
                                <button onClick={() => handleImageUpload('profile-picture', profilePicFile)} className="mt-2 px-3 py-1 text-sm bg-gray-200 dark:bg-gray-600 rounded">Upload Profile Picture</button>
                            </div>
                             <div>
                                <label className="block text-sm font-medium dark:text-gray-300">Banner Image</label>
                                <input type="file" onChange={(e) => setBannerFile(e.target.files[0])} className="w-full mt-1 text-sm dark:text-gray-300 file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-indigo-50 dark:file:bg-gray-600 file:text-indigo-700 dark:file:text-indigo-300 hover:file:bg-indigo-100 dark:hover:file:bg-gray-500" />
                                 <button onClick={() => handleImageUpload('banner-image', bannerFile)} className="mt-2 px-3 py-1 text-sm bg-gray-200 dark:bg-gray-600 rounded">Upload Banner</button>
                            </div>
                        </div>
                    </div>
                )}

                <div className="pt-6 border-t dark:border-gray-700">
                    <h2 className="text-xl font-semibold mb-4 dark:text-white">Change Password</h2>
                    <form onSubmit={handlePasswordSubmit} className="space-y-3">
                         <div>
                            <label className="block text-sm font-medium dark:text-gray-300">Current Password</label>
                            <input 
                                type="password"
                                value={currentPassword}
                                onChange={(e) => setCurrentPassword(e.target.value)}
                                className="w-full mt-1 p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600"
                                required
                            />
                        </div>
                         <div>
                            <label className="block text-sm font-medium dark:text-gray-300">New Password</label>
                            <input 
                                type="password" 
                                value={newPassword}
                                onChange={(e) => setNewPassword(e.target.value)}
                                className="w-full mt-1 p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600"
                                required
                            />
                        </div>
                        <button 
                            type="submit" 
                            disabled={loading}
                            className="px-4 py-2 rounded-md bg-indigo-600 text-white hover:bg-indigo-700 disabled:bg-indigo-300 disabled:cursor-not-allowed"
                        >
                            {loading ? 'Updating...' : 'Update Password'}
                        </button>
                    </form>
                </div>
            </div>
        </AnimatedPage>
    );
};

export default ProfileDetails;