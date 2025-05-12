import React from "react";

//For NavLinksWindow
const HamburgerWindow = ({ onToggle }) => {
    return (
      <div className="hamburger" onClick={onToggle}>
        <span></span>
        <span></span>
        <span></span>
      </div>
    );
  };
  
  export default HamburgerWindow;