import React from 'react';
import { Link } from 'react-router-dom';
import AnimatedPage from '../components/AnimatedPage';

const Home = () => {
    return (
        <AnimatedPage>
            <div className="text-center py-16 px-4 sm:px-6 lg:px-8 bg-white rounded-lg shadow-lg">
                <h1 className="text-4xl sm:text-5xl md:text-6xl font-extrabold text-gray-900 tracking-tight">
                    Discover Your Next <span className="text-indigo-600">Masterpiece</span>
                </h1>
                <p className="mt-4 max-w-2xl mx-auto text-lg sm:text-xl text-gray-500">
                    Explore a curated collection of fine art from talented artists around the world. Find the perfect piece to inspire your space.
                </p>
                <div className="mt-8 flex justify-center gap-4">
                    <Link
                        to="/shop"
                        className="inline-block px-8 py-3 text-base font-semibold text-white bg-indigo-600 rounded-lg shadow-md hover:bg-indigo-700 transition-transform transform hover:scale-105"
                    >
                        Explore The Gallery
                    </Link>
                    <Link
                        to="/register"
                        className="inline-block px-8 py-3 text-base font-semibold text-indigo-700 bg-indigo-100 rounded-lg hover:bg-indigo-200 transition-transform transform hover:scale-105"
                    >
                        Become a Seller
                    </Link>
                </div>
            </div>
        </AnimatedPage>
    );
};

export default Home;