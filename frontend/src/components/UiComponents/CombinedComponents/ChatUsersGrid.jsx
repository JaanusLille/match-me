import React, { useEffect, useState } from "react";
// import { useSocket, sendSocketMessage } from "../hooks/useSocket";
import api from "../../../api/api"; 
import './ChatUsersGrid.css';

const ChatUsersGrid = ({ activeUserId, onUserClick }) => {
  const [matchedUsers, setMatchedUsers] = useState([]);
  const [unreadCounts, setUnreadCounts] = useState({});

  useEffect(() => {
    api.fetchMatchedUsers()
      .then((data) => {
        const enriched = data.map(user => ({ ...user, lastMessageTime: null, status: 'offline' }));
        setMatchedUsers(enriched);
      })
      .catch(console.error);
  }, []);


  // useSocket({
  //   onMessage: (data) => {//data event listener
  //     if (data.presence) {
  //       setMatchedUsers(prev =>
  //         prev.map(user =>
  //           user.id === data.presence.userId ? { ...user, status: data.presence.status } : user
  //         )
  //       );
  //     }

  //     if (data.message) {
  //       const { fromId, text, time } = data.message;

  //       setMatchedUsers(prev => {
  //         const updated = prev.map(user =>
  //           user.id === fromId ? { ...user, lastMessageTime: time, lastMessageText: text } : user
  //         );

  //         return updated.sort((a, b) =>
  //           new Date(b.lastMessageTime || 0) - new Date(a.lastMessageTime || 0)
  //         );
  //       });

  //       setUnreadCounts(prev => ({
  //         ...prev,
  //         [fromId]: (prev[fromId] || 0) + 1
  //       }));
  //     }
  //   }
  // });

  // const handleUserClick = (id) => {
  //   onUserClick(id);
  //   setUnreadCounts(prev => ({ ...prev, [id]: 0 }));
  // };

  return (
    <div className="chat-tab-users-grid ids-container">
      {matchedUsers.map((rec) => (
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