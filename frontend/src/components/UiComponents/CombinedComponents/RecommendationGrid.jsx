import React from "react";  
import UserCard from "../UserCard";
import './RecommendationGrid.css'
const RecommendationGrid = ({ recommendations}) => {
    return (
        <div className="recommendation-grid">
            {recommendations.map((user) => (
            <UserCard
            key={user.id}
            name={user.name}
            profilePicture={user.profilePicture}
            />
            ))}
        </div>
    );
};

export default RecommendationGrid;