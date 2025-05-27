import React from "react";
import "./NavLinksWindow.css"

//Part of HamburgerWindow.jsx
const NavLinksWindow = () => {
    return (
    <nav className="nav-links-window">
        <ul>
            <li><a href="profile">Profile</a></li>
            <li><a href="chat">Chat</a></li>
            <li><a href="connections">Connections</a></li>
            <li><a href="loginout">Login out</a></li>
        </ul>
    </nav>
    )
}

export default NavLinksWindow;