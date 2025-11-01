import React, { useState, useEffect } from 'react';
import api from '../api/axiosConfig';
import Spinner from '../components/Spinner';
import AnimatedPage from '../components/AnimatedPage';
import ReviewFormModal from '../components/ReviewFormModal';
import toast from 'react-hot-toast';
import { FaTrashAlt } from 'react-icons/fa';

const OrderHistory = () => {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [reviewingItem, setReviewingItem] = useState(null);
    const API_BASE_URL = 'http://localhost:8081';

    const fetchOrders = async () => {
        setLoading(true);
        try {
            const response = await api.get('/orders/my-history');
            setOrders(response.data);
        } catch (error) {
            console.error("Failed to fetch order history:", error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchOrders();
    }, []);
    
    const handleReviewSuccess = () => {
        toast.success("Thank you for your review!");
        setReviewingItem(null);
    };

    // NEW HANDLER FOR DELETING A SINGLE ORDER
    const handleDeleteOrder = async (orderId) => {
        if (window.confirm("Are you sure you want to delete this order from your history?")) {
            try {
                await api.delete(`/orders/${orderId}`);
                toast.success("Order deleted.");
                // Update state to remove the order from the list instantly
                setOrders(prevOrders => prevOrders.filter(order => order.id !== orderId));
            } catch (error) {
                toast.error("Failed to delete order.");
            }
        }
    };

    if (loading) return <Spinner />;

    return (
        <>
            <AnimatedPage>
                <div className="flex justify-between items-center mb-6">
                    <h1 className="text-3xl font-bold dark:text-white">My Order History</h1>
                </div>

                <div className="space-y-6">
                    {orders.length === 0 ? (
                        <div className="text-center py-10 bg-white dark:bg-gray-800 rounded-lg shadow-md">
                            <p className="dark:text-gray-300">You have not placed any orders yet.</p>
                        </div>
                    ) : (
                        orders.map(order => (
                            <div key={order.id} className="bg-white dark:bg-gray-800 p-6 rounded-lg shadow-md">
                                <div className="flex justify-between items-center border-b dark:border-gray-700 pb-2 mb-4">
                                    <div className="flex items-center gap-4">
                                        <h2 className="text-xl font-semibold dark:text-white">Order #{order.id}</h2>
                                        <button 
                                            onClick={() => handleDeleteOrder(order.id)}
                                            className="text-gray-400 hover:text-red-500"
                                            title="Delete this order"
                                        >
                                            <FaTrashAlt />
                                        </button>
                                    </div>
                                    <div>
                                        <p className="text-sm text-gray-500 dark:text-gray-400">Date: {new Date(order.orderDate).toLocaleDateString()}</p>
                                        <p className="text-lg font-bold dark:text-white text-right">Total: ${order.totalAmount.toFixed(2)}</p>
                                    </div>
                                </div>
                                <div className="space-y-3">
                                    {order.orderItems.map((item, index) => (
                                        <div key={index} className="flex flex-col sm:flex-row justify-between items-start sm:items-center">
                                            <div className="flex items-center gap-4 mb-2 sm:mb-0">
                                                <img src={item.imageUrl ? `${API_BASE_URL}${item.imageUrl}` : 'https://via.placeholder.com/150'} alt={item.title} className="w-16 h-16 object-cover rounded" />
                                                <div>
                                                    <p className="font-semibold dark:text-white">{item.title || "[Art piece was deleted]"}</p>
                                                    <p className="text-sm text-gray-600 dark:text-gray-400">Quantity: {item.quantity} | Price: ${item.priceAtPurchase.toFixed(2)}</p>
                                                </div>
                                            </div>
                                            {item.artItemId && (
                                                <button onClick={() => setReviewingItem(item)} className="px-3 py-1 text-sm bg-indigo-100 text-indigo-700 dark:bg-gray-700 dark:text-indigo-400 rounded-md hover:bg-indigo-200">
                                                    Leave a Review
                                                </button>
                                            )}
                                        </div>
                                    ))}
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </AnimatedPage>
            {reviewingItem && (
                <ReviewFormModal
                    item={reviewingItem}
                    onClose={() => setReviewingItem(null)}
                    onSuccess={handleReviewSuccess}
                />
            )}
        </>
    );
};

export default OrderHistory;