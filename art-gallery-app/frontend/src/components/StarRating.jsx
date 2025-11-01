import React from 'react';
import { FaStar } from 'react-icons/fa';

const StarRating = ({ rating, setRating, readOnly = false }) => {
    return (
        <div className="flex items-center">
            {[...Array(5)].map((_, index) => {
                const ratingValue = index + 1;
                return (
                    <label key={index}>
                        <input
                            type="radio"
                            name="rating"
                            value={ratingValue}
                            onClick={() => !readOnly && setRating(ratingValue)}
                            className="hidden"
                            disabled={readOnly}
                        />
                        <FaStar
                            size={20}
                            color={ratingValue <= rating ? "#ffc107" : "#e4e5e9"}
                            className={!readOnly ? "cursor-pointer" : ""}
                        />
                    </label>
                );
            })}
        </div>
    );
};

export default StarRating;