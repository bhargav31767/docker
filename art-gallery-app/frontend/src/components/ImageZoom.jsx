import React, { useState } from 'react';

const ImageZoom = ({ src, alt }) => {
    const [backgroundPosition, setBackgroundPosition] = useState('0% 0%');

    const handleMouseMove = e => {
        const { left, top, width, height } = e.currentTarget.getBoundingClientRect();
        const x = (e.pageX - left) / width * 100;
        const y = (e.pageY - top - window.scrollY) / height * 100;
        setBackgroundPosition(`${x}% ${y}%`);
    };

    return (
        <figure
            onMouseMove={handleMouseMove}
            style={{
                backgroundImage: `url(${src})`,
                backgroundPosition: backgroundPosition,
                backgroundSize: '200%'
            }}
            className="w-full h-full bg-no-repeat cursor-zoom-in rounded-lg overflow-hidden"
        >
            <img src={src} alt={alt} className="w-full h-full object-cover transition-opacity duration-300 opacity-100 hover:opacity-0" />
        </figure>
    );
};

export default ImageZoom; // <-- This line was likely missing