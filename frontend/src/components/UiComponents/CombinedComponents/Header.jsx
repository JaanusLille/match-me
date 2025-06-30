import React from "react";
import { Link } from "react-router-dom";

import HamburgerWindow from "../HamburgerWindow";
import ProfilePicture from "../ProfilePicture";
import './Header.css';

const Header = ({
  user,
  onRegisterClick,
  onLoginClick,
  onToggleNavLinks
}) => {
  return (
    <div className="frontpage-header">
      <div className="header-content">
        <div className="logo-container">
          <Link to="/" className="logo-link">
            <h1>Match ME</h1>
          </Link>
        </div>
        <div className="header-buttons">
          {user ? (
            <>
            <Link to="/profile" className="user-info-link">
              <div className="user-info"> 
                <ProfilePicture imageUrl={user.imageUrl || 'default-user.jpg'} size={40} />
                <span className="user-name">{user.name || 'User'}</span>
              </div>
            </Link>
              <HamburgerWindow onToggle={onToggleNavLinks} />
            </>
          ) : (
            <>
              {onRegisterClick && onLoginClick ? (
                <>
                  <button className="header-btn" onClick={onRegisterClick}>Register</button>
                  <button className="header-btn" onClick={onLoginClick}>Login</button>
                </>
              ) : (
                <></> // fallback if no handlers provided
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
};

export default Header;
