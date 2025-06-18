import React from "react";  
import UserCard from "../UserCard";
import './ChatUsersGrid.css'


const ChatUsersGrid = ({ matchedUsersList, unreadCounts, activeUserId, onUserClick }) => {
  return (
    <div className="chat-tab-users-grid ids-container">
      {matchedUsersList.map((rec) => (
        <div 
        className={`chat-tab-ids-row ${activeUserId === rec.id ? 'active' : ''}`}
        key={rec.id}
        onClick={()=> onUserClick(rec.id)}
        >
          <div className="chat-tab-user-card">
            <div className="user-info">
              <span className={`presence-dot ${rec.status === 'online' ? 'online' : 'offline'}`} />
              <span className="user-name">{rec.name}</span>
            </div>
            {unreadCounts[rec.id] > 0 && (
              <span className="notification-badge">{unreadCounts[rec.id]}</span>
            )}
            </div>
        </div>
      ))}
    </div>
  );
};

export default ChatUsersGrid;