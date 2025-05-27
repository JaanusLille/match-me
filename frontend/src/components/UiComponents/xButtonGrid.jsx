import React from "react";

const XButtonsGrid = ({ count }) => {
  return (
    <div className="x-buttons-grid">
      {Array.from({ length: count }).map((_, index) => (
        <div className="x-button-wrapper" key={index}>
          <button>X</button>
        </div>
      ))}
    </div>
  );
};

export default XButtonsGrid;

//NOT USED ANYMORE