import React from "react";  
import UserCard from "../UserCard";
import './RecommendationGrid.css'


const RecommendationGrid = ({ recommendations }) => {
  return (
    <div className="recommendation-grid ids-container">
      {recommendations.map((rec) => (
        <div className="ids-row" key={rec.id}>
          <div className="user-card">{rec.name}</div>
          <div className="x-button-wrapper">
            <button className="x-buttons">X</button>
          </div>
        </div>
      ))}
    </div>
  );
};

export default RecommendationGrid;