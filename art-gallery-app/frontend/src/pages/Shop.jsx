import React, { useState, useEffect } from 'react';
import api from '../api/axiosConfig';
import ProductCard from '../components/ProductCard';
import Spinner from '../components/Spinner';
import AnimatedPage from '../components/AnimatedPage';
import { motion } from 'framer-motion';

const containerVariants = {
    hidden: { opacity: 0 },
    visible: { opacity: 1, transition: { staggerChildren: 0.1 } }
};
const itemVariants = {
    hidden: { y: 20, opacity: 0 },
    visible: { y: 0, opacity: 1 }
};

const Shop = () => {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [artists, setArtists] = useState([]);
    const [categories, setCategories] = useState([]);
    
    // Filter and sort state
    const [filterCategory, setFilterCategory] = useState('');
    const [filterArtistId, setFilterArtistId] = useState('');
    const [sortBy, setSortBy] = useState('newest');

    const fetchProducts = async () => {
        setLoading(true);
        try {
            const params = new URLSearchParams();
            if (filterCategory) params.append('category', filterCategory);
            if (filterArtistId) params.append('artistId', filterArtistId);
            if (sortBy) params.append('sortBy', sortBy);

            const response = await api.get(`/art?${params.toString()}`);
            setProducts(response.data);
        } catch (error) {
            console.error("Failed to fetch products:", error);
        } finally {
            setLoading(false);
        }
    };
    
    useEffect(() => {
        // Fetch initial data for filters
        const fetchFilterData = async () => {
            try {
                const [artistsRes, artRes] = await Promise.all([api.get('/artists'), api.get('/art')]);
                setArtists(artistsRes.data);
                // Get unique categories from all art items
                const uniqueCategories = [...new Set(artRes.data.map(item => item.category))];
                setCategories(uniqueCategories);
            } catch (error) {
                console.error("Failed to fetch filter data:", error);
            }
        };
        fetchFilterData();
    }, []);

    useEffect(() => {
        fetchProducts();
    }, [filterCategory, filterArtistId, sortBy]);


    if (loading && products.length === 0) {
        return <Spinner />;
    }

    return (
        <AnimatedPage>
            <h1 className="text-3xl font-bold mb-6 text-gray-900 dark:text-white">Explore The Collection</h1>
            
            {/* Filter and Sort Controls */}
            <div className="bg-white dark:bg-gray-800 p-4 rounded-lg shadow-md mb-8 grid grid-cols-1 md:grid-cols-3 gap-4">
                <select value={filterCategory} onChange={e => setFilterCategory(e.target.value)} className="w-full p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600">
                    <option value="">All Categories</option>
                    {categories.map(cat => <option key={cat} value={cat}>{cat}</option>)}
                </select>
                <select value={filterArtistId} onChange={e => setFilterArtistId(e.target.value)} className="w-full p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600">
                    <option value="">All Artists</option>
                    {artists.map(artist => <option key={artist.id} value={artist.id}>{artist.name}</option>)}
                </select>
                <select value={sortBy} onChange={e => setSortBy(e.target.value)} className="w-full p-2 border rounded-md dark:bg-gray-700 dark:border-gray-600">
                    <option value="newest">Sort by Newest</option>
                    <option value="price_asc">Price: Low to High</option>
                    <option value="price_desc">Price: High to Low</option>
                </select>
            </div>

            <motion.div
                className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6"
                variants={containerVariants}
                initial="hidden"
                animate="visible"
            >
                {products.map(product => (
                    <motion.div key={product.id} variants={itemVariants}>
                        <ProductCard product={product} />
                    </motion.div>
                ))}
            </motion.div>
        </AnimatedPage>
    );
};

export default Shop;