import React, { useEffect, useRef, useState } from "react";
import ChatBox from "./ChatBox";
import NavLinksWindow from "../HeaderUI/NavLinksWindow";
import api from "../../../api/api";
import './ChatTab.css';
import ChatUsersGrid from "./ChatUsersGrid";
import useFriendConnections from "../../../hooks/useFriendsConnections";
import useChatSocket from "../../../hooks/useChatSocket";
import { formatMessages } from "../../../handlers/formatMessages";
// import useOnlineUsersSocket from "../../../hooks/useOnlineUsersSocket";
import useTypingIndicatorSocket from "../../../hooks/useTypingIndicatorSocket";
import { getStompClient } from "../../../socket/socket";

const ChatTab = ({ user, matchedUsersList }) => {
  


  // State to hold messages for the active chat
  const [messages, setMessages] = useState([]);
  
  // Currently active friend userId
  const [activeChatUser, setActiveChatUser] = useState(null);
  // Active connection ID (used for loading messages)
  const [activeConnectionId, setActiveConnectionId] = useState(null);
  // Pagination: current page for loading older messages
  const [page, setPage] = useState(0);
  // Boolean flag: are there more messages to load
  const [hasMore, setHasMore] = useState(true);
  // Toggle navigation links window
  const [showNavLinks, setShowNavLinks] = useState(false);
  // WebSocket client instanze
  const [stompClient, setStompClient] = useState(null);
  const stompClientRef = useRef(null);
  const [typingUsers, setTypingUsers] = useState(new Set());

  // Extract user ID from token
  const rawToken = localStorage.getItem("Authorization");
  const payload = JSON.parse(atob(rawToken.split('.')[1]));
  const viewerId = payload.id;

  // const { onlineUsers } = useOnlineUsersSocket({ token: rawToken });
  const {
          connections, unreadCounts,
          setConnections, setUnreadCounts,
        } = useFriendConnections(viewerId);

  const loadMessages = (connectionId, pageIndex = 0) => {
    api.fetchChatHistory(connectionId, pageIndex, 20)
      .then((history) => {
        const formatted = formatMessages(history.content);
        setMessages((prev) => (pageIndex === 0 ? formatted : [...formatted, ...prev]));
        setPage(pageIndex + 1);
        setHasMore(!history.last);
      })
      .catch((err) => console.error("Failed to fetch messages:", err));
  };

  // Handle selecting or deselecting a friend to chat with
  const openChatWith = (userId) => {
    const connection = connections.find((c) => c.friendId === userId);
    if (!connection) return;

    setActiveChatUser((prevId) => {
      const newId = prevId === userId ? null : userId;
      if (newId) {
        setActiveConnectionId(connection.connectionId);
        loadMessages(connection.connectionId, 0);

        // Mark messages as read
        api.setMessagesAsRead(connection.connectionId)
          .then(() => {
            setUnreadCounts((prev) => {
              const updated = { ...prev };
              delete updated[connection.friendId];
              return updated;
            });

            api.fetchFriendConnections()
              .then(async (conns) => {
                const withNames = await Promise.all(
                  conns.map(async (conn) => {
                    try {
                      const res = await api.fetchUserNameById(conn.friendId);
                      return { ...conn, friendUsername: res.username };
                    } catch {
                      return { ...conn, friendUsername: `User #${conn.friendId}` };
                    }
                  })
                );
                setConnections(withNames);
              })
              .catch(console.error);
          })
          .catch((err) => {
            console.error("Failed to mark messages as read:", err);
          });
      } else {
        setMessages([]);
        setActiveConnectionId(null);
        setPage(0);
        setHasMore(true);
      }
      return newId;
    });
  };

  // Load older messages when scrolling to top
  const loadOlderMessages = () => {
    if (!activeConnectionId || !hasMore) return;
    loadMessages(activeConnectionId, page);
  };


  const sendMessage = (text) => {
    const client = getStompClient();
    if (!client || !client.connected || !activeChatUser) return;

    const messageObj = {
      sender: viewerId,
      receiver: activeChatUser,
      content: text,
      timestamp: new Date().toISOString(), // Set local timestamp
    };

    // Optimistically update UI
    setMessages(prev => [...prev, { ...messageObj, text: text }]);

    // Send to server
    client.send(
      "/app/chat.send",
      {},
      JSON.stringify({
        receiver: activeChatUser,
        content: text,
      })
    );
  };

  const chatSocketClientRef = useChatSocket({
    token: rawToken,
    onMessage: () => {
      if (activeConnectionId) loadMessages(activeConnectionId, 0);
    },
  });

const { sendTypingStatus } = useTypingIndicatorSocket({
  token: rawToken,
  viewerId,          // <-- add this prop
  onTypingUpdate: ({ userId, typing }) => {
    setTypingUsers(prev => {
      const updated = new Set(prev);
      typing ? updated.add(userId) : updated.delete(userId);
      return updated;
    });
  }
});

  // Filter messages relevant to this chat
  const filteredMessages = messages.filter(
    m => m.sender === activeChatUser || m.sender === viewerId
  );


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
            // onlineUsers={onlineUsers}
          />
        </aside>
        <main className="chat-main">
          {activeChatUser && (
            <ChatBox
              messages={filteredMessages}
              onSendMessage={sendMessage}
              activeChatUser={activeChatUser}
              viewerId={viewerId}
              onLoadMore={loadOlderMessages}
              onTyping={(isTyping) => sendTypingStatus(activeChatUser, isTyping, viewerId)}
              isTyping={typingUsers.has(activeChatUser)}
            />
          )}
        </main>
      </div>
    </>
  );
};

export default ChatTab;
