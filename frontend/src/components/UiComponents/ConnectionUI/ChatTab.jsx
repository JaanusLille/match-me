import React, { useEffect, useRef, useState } from "react";
import ChatBox from "./ChatBox";
import NavLinksWindow from "../HeaderUI/NavLinksWindow";
import api from "../../../api/api";
import './ChatTab.css';
import ChatUsersGrid from "./ChatUsersGrid";
import useFriendConnections from "../../../hooks/useFriendsConnections";
import { formatMessages } from "../../../handlers/formatMessages";
import { useStomp } from "./StompProvider";
import { useDebounce } from '../../../hooks/useDebounce';

const ChatTab = ({ user, matchedUsersList }) => {
  const [messages, setMessages] = useState([]);
  
  const [activeChatUser, setActiveChatUser] = useState(null);
  const [activeConnectionId, setActiveConnectionId] = useState(null);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [showNavLinks, setShowNavLinks] = useState(false);
  const [typingUsers, setTypingUsers] = useState(new Set());

  const rawToken = localStorage.getItem("Authorization");
  const payload = JSON.parse(atob(rawToken.split('.')[1]));
  const viewerId = payload.id;

  const {
    connections, unreadCounts,
    setConnections, setUnreadCounts,
  } = useFriendConnections(viewerId);

  const {
    messages: globalMessages,
    typingStatus,
    sendMessage: stompSendMessage,
    sendTypingStatus: stompSendTypingStatus,
    onlineUsers,
    sendOnlineStatusRequest,
  } = useStomp();

  // Whenever global messages update, filter and set local messages for active chat
  useEffect(() => {
    if (!activeChatUser) {
      setMessages([]);
      return;
    }
    // Filter messages relevant to this chat
    const filtered = globalMessages
    .filter(m => m.sender === activeChatUser || m.sender === viewerId)
    .map(m => ({
      sender: m.sender,
      receiver: m.receiver,
      text: m.content || m.text || '',  // map content or text
      timestamp: m.timestamp || m.time || '',
    }));
    setMessages(filtered);
    }, [globalMessages, activeChatUser, viewerId]);

 useEffect(() => {

  if (connections && connections.length > 0) {
        console.log("Connections:", connections);
    if (activeChatUser) {
      const activeConnection = connections.find(conn => conn.friendId === activeChatUser);
      if (activeConnection) {
        sendOnlineStatusRequest(viewerId, [activeConnection.friendId]);
      }
    } else {
      sendOnlineStatusRequest(viewerId, connections);
    }
  }
}, [connections, activeChatUser]);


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

  // Handle chat user selection
  const openChatWith = (userId) => {
    const connection = connections.find((c) => c.friendId === userId);
    if (!connection) return;

    setActiveChatUser((prevId) => {
      const newId = prevId === userId ? null : userId;
      if (newId) {
        setActiveConnectionId(connection.connectionId);
        loadMessages(connection.connectionId, 0);

        // Mark messages as read and update connections/unread counts
        api.setMessagesAsRead(connection.connectionId)
          .then(() => {
            setUnreadCounts((prev) => {
              const updated = { ...prev };
              delete updated[connection.friendId];
              return updated;
            });
            let friendList = [];
            friendList = api.fetchFriendConnections()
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

  const lastSentRef = useRef(0);

  // Load older messages when scrolling to top
  const loadOlderMessages = () => {
    const now = Date.now();
    if (now - lastSentRef.current < 500) {
      console.log("Please wait before sending another message.");
      return;
    }
    if (!activeConnectionId || !hasMore) return;
    loadMessages(activeConnectionId, page);
  };
  

const sendMessage = (text) => {
  if (!activeChatUser) return;

  stompSendMessage(viewerId.toString(), activeChatUser.toString(), text);
};


    // Typing timeout handling
  const typingTimeouts = useRef({});

  const handleTyping = (isTyping) => {
    if (!activeChatUser || !viewerId) return;

    if (isTyping) {
      setTypingUsers((prev) => new Set(prev.add(activeChatUser))); // Add to typing users
    } else {
      setTypingUsers((prev) => {
        const updated = new Set(prev);
        updated.delete(activeChatUser); // Remove from typing users
        return updated;
      });
    }

    // Clear the previous timeout and set a new one
    if (typingTimeouts.current[activeChatUser]) {
      clearTimeout(typingTimeouts.current[activeChatUser]);
    }

    // Set timeout to remove the user from typing list after 2 seconds of inactivity
    typingTimeouts.current[activeChatUser] = setTimeout(() => {
      setTypingUsers((prev) => {
        const updated = new Set(prev);
        updated.delete(activeChatUser);
        return updated;
      });
    }, 2000);

    // Send the typing status to the server
    stompSendTypingStatus(viewerId, activeChatUser, isTyping);
  };


  console.log("Typing status for user", activeChatUser, ":", typingStatus[activeChatUser]);
  const debouncedTypingStatus = useDebounce(typingStatus[activeChatUser], 1000);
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
            onlineUsers={onlineUsers}
          />
        </aside>
        <main className="chat-main">
          
          {activeChatUser && (
            <ChatBox
              messages={messages}
              onSendMessage={sendMessage}
              activeChatUser={activeChatUser}
              viewerId={viewerId}
              onLoadMore={loadOlderMessages}
              onTyping={handleTyping}
              isTyping={debouncedTypingStatus}
            />
          )}
        </main>
      </div>
    </>
  );
};

export default ChatTab;
