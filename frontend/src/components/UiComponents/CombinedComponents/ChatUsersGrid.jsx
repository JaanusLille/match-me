import React from "react";
import "./ChatUsersGrid.css";

const ChatUsersGrid = ({ connections, unreadCounts, activeUserId, onUserClick }) => {
  return (
    <div className="chat-users-grid">
      {connections.length === 0 ? (
        <div>No conversations yet.</div>
      ) : (
        connections.map((conn) => {
          const isActive = conn.friendId === activeUserId;
          const unread = unreadCounts[conn.friendId] || 0;

          return (
            <div
              key={conn.connectionId}
              className={`chat-user-box ${isActive ? "active" : ""}`}
              onClick={() => onUserClick(conn.friendId)}
            >
              <div className="chat-username">
                {conn.friendUsername || `User #${conn.friendId}`}
              </div>
{/* 
              <div className="chat-username">
                {conn.id || `User #${conn.friendId}`}
              </div> */}

              <div className="chat-subline">
                Last message: {conn.lastMessageTimestamp
                  ? new Date(conn.lastMessageTimestamp).toLocaleString()
                  : "N/A"}
              </div>

              {unread > 0 && (
                <div className="unread-badge">{unread}</div>
              )}
            </div>
          );
        })
      )}
    </div>
  );
};

export default ChatUsersGrid;
