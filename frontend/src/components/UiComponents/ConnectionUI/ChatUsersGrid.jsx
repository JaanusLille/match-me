import React from "react";
import "./ChatUsersGrid.css";

const ChatUsersGrid = ({ connections, unreadCounts, activeUserId, onUserClick, viewerId, onlineUsers }) => {
  return (
    <div className="chat-users-grid">
      {connections.length === 0 ? (
        <div>No conversations yet.</div>
      ) : (
        connections.map((conn) => {
          const isActive = conn.friendId === activeUserId;
          const unread = unreadCounts[conn.friendId] && conn.friendId !== viewerId
            ? unreadCounts[conn.friendId]
            : 0;

          // Check if friend is online
          // const isOnline = onlineUsers.has(conn.friendId);
                    const isOnline = true

          return (
            <div
              key={conn.connectionId}
              className={`chat-user-box ${isActive ? "active" : ""}`}
              onClick={() => onUserClick(conn.friendId)}
            >
              <div className="chat-username">
                {/* Online/offline dot */}
                <span
                  className={`online-indicator ${isOnline ? "online" : "offline"}`}
                  title={isOnline ? "Online" : "Offline"}
                />
                {conn.friendUsername || `User #${conn.friendId}`}
              </div>

              <div className="chat-subline">
                Last message: {conn.lastMessageTimestamp
                  ? new Date(conn.lastMessageTimestamp).toLocaleString()
                  : "N/A"}
              </div>

              <div>
                {unread > 0 ? `${unread} unread message${unread > 1 ? 's' : ''}` : "No unread messages"}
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
