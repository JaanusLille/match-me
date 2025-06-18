import React from "react";

import HamburgerWindow from "../HamburgerWindow";
import ProfilePicture from "../ProfilePicture";
import './Header.css'

const Header = ({user, onToggleNavLinks}) => {
            return (
                <div className="frontpage-header">
                  <div className="header-content">
                    <div className="logo-container">
                      <h1>Match ME</h1>
                    </div>
                    <div className="header-buttons">
                                            {user ? (
                        <div className="user-info">
                          <ProfilePicture imageUrl={user.profilePicture || '/default-avatar.png'} size={40} />
                          <span className="user-name">{user.username || 'User'}</span>
                        </div>
                      ) : (
                        <></> // or fallback UI
                      )}
                      <HamburgerWindow onToggle={onToggleNavLinks} />

                    </div>
                  </div>
                </div>
              );         
}

export default Header