import React, { useState, useEffect } from 'react';
import api from '../api/axiosConfig';
import Spinner from '../components/Spinner';
import AnimatedPage from '../components/AnimatedPage';
import { FaTrash } from 'react-icons/fa';
import toast from 'react-hot-toast';

const SellerDashboard = () => {
    const [artItems, setArtItems] = useState([]);
    const [loading, setLoading] = useState(true);
    
    const [title, setTitle] = useState('');
    const [description, setDescription] = useState('');
    const [price, setPrice] = useState('');
    const [category, setCategory] = useState('');
    const [image, setImage] = useState(null);
    
    const API_BASE_URL = 'http://localhost:8081';

    const fetchArtItems = async () => {
        try {
            const response = await api.get('/seller/art');
            setArtItems(response.data);
        } catch (error) {
            console.error("Failed to fetch art items:", error);
        }
    };
    
    useEffect(() => {
        const loadData = async () => {
            setLoading(true);
            await fetchArtItems();
            setLoading(false);
        };
        loadData();
    }, []);

    const handleFileChange = (e) => {
        setImage(e.target.files[0]);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        const formData = new FormData();
        formData.append('title', title);
        formData.append('description', description);
        formData.append('price', price);
        formData.append('category', category);
        formData.append('image', image);

        try {
            await api.post('/seller/art', formData, {
                headers: { 'Content-Type': 'multipart/form-data' },
            });
            toast.success("Art item added successfully!");
            setTitle(''); setDescription(''); setPrice(''); setCategory(''); setImage(null);
            e.target.reset();
            fetchArtItems();
        } catch (error) {
            toast.error("Failed to add art item.");
            console.error("Failed to add art item:", error);
        }
    };
    
    const handleDelete = async (id) => {
        if (window.confirm("Are you sure you want to delete this item?")) {
            try {
                await api.delete(`/seller/art/${id}`);
                toast.success("Item deleted successfully.");
                fetchArtItems();
            } catch (error) {
                toast.error("Failed to delete item.");
                console.error("Delete failed:", error);
            }
        }
    };

    if (loading) return <Spinner />;

    return (
        <AnimatedPage>
            <h1 className="text-3xl font-bold mb-6 dark:text-white">Seller Dashboard</h1>
            <div>
                <div className="bg-white dark:bg-gray-800 p-6 rounded-lg shadow-md mb-8">
                    <h2 className="text-2xl font-semibold mb-4 dark:text-white">Add New Art</h2>
                    <form onSubmit={handleSubmit} className="space-y-4">
                        <input type="text" placeholder="Title" value={title} onChange={e => setTitle(e.target.value)} className="w-full p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600 dark:text-white" required />
                        <textarea placeholder="Description" value={description} onChange={e => setDescription(e.target.value)} className="w-full p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600 dark:text-white" required />
                        <input type="number" placeholder="Price" value={price} onChange={e => setPrice(e.target.value)} className="w-full p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600 dark:text-white" required />
                        <input type="text" placeholder="Category" value={category} onChange={e => setCategory(e.target.value)} className="w-full p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600 dark:text-white" required />
                        <input type="file" onChange={handleFileChange} className="w-full text-sm dark:text-gray-300 file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-indigo-50 dark:file:bg-gray-600 file:text-indigo-700 dark:file:text-indigo-300 hover:file:bg-indigo-100 dark:hover:file:bg-gray-500" required />
                        <button type="submit" className="px-4 py-2 bg-indigo-600 text-white rounded hover:bg-indigo-700">Add Item</button>
                    </form>
                </div>

                <h2 className="text-2xl font-semibold mb-4 dark:text-white">My Listings</h2>
                 <div className="space-y-4">
                    {artItems.map(item => (
                        <div key={item.id} className="bg-white dark:bg-gray-800 p-4 rounded-lg shadow-md flex items-center justify-between">
                            <div className="flex items-center gap-4">
                                 <img src={`${API_BASE_URL}${item.imageUrl}`} alt={item.title} className="w-16 h-16 object-cover rounded" />
                                <div>
                                    <p className="font-semibold dark:text-white">{item.title}</p>
                                    <p className="text-sm text-gray-600 dark:text-gray-400">${item.price.toFixed(2)}</p>
                                </div>
                            </div>
                            <button onClick={() => handleDelete(item.id)} className="text-red-500 hover:text-red-700">
                                <FaTrash />
                            </button>
                        </div>
                    ))}
                </div>
             </div>
        </AnimatedPage>
    );
};

export default SellerDashboard;