import React, { useEffect, useState } from "react";
import ChatBox from "../ChatBox";
import NavLinksWindow from "../NavLinksWindow";
import RecommendationGrid from "./ChatUsersGrid";
import api from "../../../api/api";
import './ChatTab.css';
import ChatUsersGrid from "./ChatUsersGrid";

const ChatTab = ({ user, matchedUsersList }) => {
  const [connections, setConnections] = useState([]);
  const [messages, setMessages] = useState([]);
  const [unreadCounts, setUnreadCounts] = useState({});
  const [activeChatUser, setActiveChatUser] = useState(null);
  const [showNavLinks, setShowNavLinks] = useState(false);

  const openChatWith = (userId) => {
    setActiveChatUser(userId);
    setMessages(prev =>
      prev.map(msg =>
        msg.sender === userId ? { ...msg, read: true } : msg
      )
    );
    setUnreadCounts(prev => {
      const newCounts = { ...prev };
      delete newCounts[userId];
      return newCounts;
    });
  };

  const receiveMessage = (fromUser, text) => {
    const timestamp = new Date();
    setMessages(prev => [
      ...prev,
      { sender: fromUser, text, timestamp, read: activeChatUser === fromUser }
    ]);
    if (activeChatUser !== fromUser) {
      setUnreadCounts(prev => ({
        ...prev,
        [fromUser]: (prev[fromUser] || 0) + 1
      }));
    }
  };

  const sendMessage = (text) => {
    const timestamp = new Date();
    setMessages(prev => [
      ...prev,
      { sender: "me", text, timestamp, read: true }
    ]);
    setTimeout(() => {
      receiveMessage(activeChatUser, "Auto-reply from bot.");
    }, 1000);
  };

  const filteredMessages = messages.filter(
    m => m.sender === activeChatUser || m.sender === "me"
  );

  useEffect(() => {
    api.fetchFriendConnections()
      .then(async (conns) => {
        const withNames = await Promise.all(
          conns.map(async conn => {
            try {
              const res = await api.fetchUserNameById(conn.friendId); 
              return { ...conn, friendUsername: res.username };
            } catch (err) {
              console.error(`Could not load username for ID ${conn.friendId}: ${err.message}`);
              return { ...conn, friendUsername: `User #${conn.friendId}` };
            }
          })
        );
        setConnections(withNames);
      })
      .catch(console.error);
  }, []);


  return (
    <>
      {showNavLinks && <NavLinksWindow />}
      <div className="page-grid">
        <aside className="sidebar">
          <ChatUsersGrid
            connections={connections}
            unreadCounts={unreadCounts}
            activeUserId={activeChatUser}
            onUserClick={openChatWith}
          />
        </aside>
        <main className="chat-main">
          <ChatBox
            messages={filteredMessages}
            onSendMessage={sendMessage}
            activeChatUser={activeChatUser}
          />
        </main>
      </div>
    </>
  );
};

export default ChatTab;
