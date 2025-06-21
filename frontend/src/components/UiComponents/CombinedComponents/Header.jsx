import React from "react";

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
          <h1>Match ME</h1>
        </div>
        <div className="header-buttons">
          {user ? (
            <>
              <div className="user-info">
                <ProfilePicture imageUrl={user.profilePicture || 'default-user.jpg'} size={40} />
                <span className="user-name">{user.username || 'User'}</span>
              </div>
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
