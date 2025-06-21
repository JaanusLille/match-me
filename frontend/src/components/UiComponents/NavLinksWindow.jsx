import React from "react";
import { useNavigate } from "react-router-dom";
import "./NavLinksWindow.css"

//Part of HamburgerWindow.jsx
const NavLinksWindow = () => {

    const navigate = useNavigate();
    
    const handleLogout = () => {
        localStorage.removeItem('Authorization');
        // localStorage.removeItem('user'); 
        navigate('/'); 
        window.location.reload(); // force re-render if necessary
    };
    return (
    <nav className="nav-links-window">
        <ul>
            <li><a href="profile">Profile</a></li>
            <li><a href="connections">Connections</a></li>
            <li><button className="logout-btn" onClick={handleLogout}>Logout</button></li>
        </ul>
    </nav>
    )
}

export default NavLinksWindow;