import React, { useState } from "react";
import "./ChatUsersGrid.css";
import './aMobile.css';
import ProfileModal from "./ProfileModal"; // make sure to import this if needed

const ChatUsersGrid = ({
  connections,
  unreadCounts = {},
  activeUserId,
  onUserClick,
  viewerId,
  onlineUsers = {},
  userProfiles
}) => {
  const [profileUser, setProfileUser] = useState(null);
  const [removingIds, setRemovingIds] = useState([]);
  console.log(userProfiles);

  const profileMap = new Map(userProfiles.map(profile => [profile.id, profile]));

  const enrichedConnections = connections.map(conn => {
    const profile = profileMap.get(conn.friendId);
    return {
      ...conn,
      bio: profile?.bio || null,
      profilePicture: profile?.profilePicture || null,
    };
  });

  console.log("----connection from grid: ", connections)
  const handleRemove = (userId) => {
    setRemovingIds(prev => [...prev, userId]);
    setTimeout(() => {
      onUserRemoved(userId);
      setRemovingIds(prev => prev.filter(id => id !== userId));
    }, 300); // match CSS animation duration
  };


  const sortedConnections = enrichedConnections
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
      if (a.isOnline !== b.isOnline) {
        return a.isOnline ? -1 : 1;
      }
      return b.lastMessageTimestamp - a.lastMessageTimestamp;
    });

  return (
    <>
      <div className="chat-users-grid">
        {connections.length === 0 ? (
          <div>No conversations yet.</div>
        ) : (
          sortedConnections.map((conn) => {
            const isActive = conn.friendId === activeUserId;

            return (
              <div
                key={conn.connectionId}
                className={`chat-user-box ${isActive ? "active" : ""}`}
                onClick={() => onUserClick(conn.friendId)}
              >
                <div className="chat-username">
                  <span
                    className={`online-indicator ${conn.isOnline ? "online" : "offline"}`}
                    title={conn.isOnline ? "Online" : "Offline"}
                  />
                  {conn.friendUsername || `User #${conn.friendId}`}
                </div>

                <div className="chat-subline">
                  Last message: {conn.lastMessageTimestamp
                    ? new Date(conn.lastMessageTimestamp).toLocaleString()
                    : "N/A"}
                </div>

                <div>
                  {conn.unread > 0
                    ? `${conn.unread} unread message${conn.unread > 1 ? 's' : ''}`
                    : "No unread messages"}
                </div>

                {conn.unread > 0 && (
                  <div className="unread-badge">{conn.unread}</div>
                )}

                <button
                  className="user-profile-button"
                  onClick={(e) => {
                    e.stopPropagation();
                    setProfileUser(conn);
                  }}
                  title="View Profile"
                >
                  👤
                </button>
              </div>
            );
          })
        )}
      </div>

      {profileUser && (
        <ProfileModal
          user={profileUser}
          onClose={() => setProfileUser(null)}
          classPrefix={"chat-tab"}
          onUserRemoved={handleRemove}
        />
      )}
    </>
  );
};

export default ChatUsersGrid;
