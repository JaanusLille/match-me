import React from "react";
import "./ChatUsersGrid.css";
import './aMobile.css';

const ChatUsersGrid = ({
  connections,
  unreadCounts = {},
  activeUserId,
  onUserClick,
  viewerId,
  onlineUsers = {}
}) => {
const sortedConnections = connections
    .map((conn) => {
      const lastMessageTimestamp = conn.lastMessageTimestamp || 0;
      const isOnline = onlineUsers[conn.friendId] === true;
      const unread = unreadCounts[conn.friendId] && conn.friendId !== viewerId
        ? unreadCounts[conn.friendId]
        : 0;

      return {
        ...conn,
        lastMessageTimestamp,
        isOnline,
        unread
      };
    })

    .sort((a, b) => {
      // Sort by online status (online users first)
      if (a.isOnline !== b.isOnline) {
        return a.isOnline ? -1 : 1;
      }

      // Then sort by last message timestamp (most recent first)
      return b.lastMessageTimestamp - a.lastMessageTimestamp;
    });
    
  return (
    <div className="chat-users-grid">
      {connections.length === 0 ? (
        <div>No conversations yet.</div>
      ) : (
        
        
        sortedConnections.map((conn) => {
          const isActive = conn.friendId === activeUserId;
          const unread = conn.unread;

          // Check if friend is online
          const isOnline = onlineUsers[conn.friendId] === true;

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
