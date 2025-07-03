import React, { useEffect, useRef, useState } from "react";
import ChatBox from "./ChatBox";
import NavLinksWindow from "../HeaderUI/NavLinksWindow";
import api from "../../../api/api";
import './ChatTab.css';
import ChatUsersGrid from "./ChatUsersGrid";
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

const ChatTab = ({ user, matchedUsersList }) => {
  // State to hold all connections (friends)
  const [connections, setConnections] = useState([]);
  // State to hold messages for the active chat
  const [messages, setMessages] = useState([]);
  // State to hold unread message counts per friend
  const [unreadCounts, setUnreadCounts] = useState({});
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

  // Extract user ID from token
  const rawToken = localStorage.getItem("Authorization");
  const payload = JSON.parse(atob(rawToken.split('.')[1]));
  const viewerId = payload.id;

  // Handle selecting or deselecting a friend to chat with
  const openChatWith = (userId) => {
    const connection = connections.find(c => c.friendId === userId);
    if (!connection) return;

    setActiveChatUser(prevId => {
      const newId = prevId === userId ? null : userId;

      if (newId) {
        // Load first 20 messages when opening chat
        api.fetchChatHistory(connection.connectionId, 0, 20)
          .then(history => {
            const formatted = history.content
              .map(msg => ({
                ...msg,
                sender: msg.sender,
                text: msg.content,
                timestamp: new Date(msg.timestamp),
              }))
              .reverse();

            setMessages(formatted);
            setActiveConnectionId(connection.connectionId);
            setPage(1); // Next page index
            setHasMore(!history.last); // Check if more messages exist

            const newestMessage = formatted[formatted.length - 1];
            console.log("newestMessage: ", newestMessage);
            console.log("newestMessage.receiver: ", newestMessage.receiver);
            if (newestMessage && newestMessage.receiver === viewerId) {
              api.setMessagesAsRead(connection.connectionId).then(() => {
                api.fetchChatHistory(connection.connectionId, 0, 20)
                  .then(updatedHistory => {
                    const updatedFormatted = updatedHistory.content
                      .map(msg => ({
                        ...msg,
                        sender: msg.sender,
                        text: msg.content,
                        status: msg.status,
                        timestamp: new Date(msg.timestamp),
                      }))
                      .reverse();

                    setMessages(updatedFormatted);

                    setUnreadCounts(prev => {
                      const newCounts = { ...prev };
                      delete newCounts[connection.friendId];
                      return newCounts;
                    });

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

                  })
                  .catch(err => {
                    console.error("Failed to refresh messages after marking as read:", err);
                  });
              });
            }

          })
          .catch(err => {
            console.error("Failed to fetch chat history:", err);
          });
      } else {
        // Clear chat when deselecting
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

    api.fetchChatHistory(activeConnectionId, page, 20)
      .then(history => {
        const formatted = history.content
          .map(msg => ({
            ...msg,
            sender: msg.sender,
            text: msg.content,
            timestamp: new Date(msg.timestamp),
          }))
          .reverse();

        // Prepend older messages to current list
        setMessages(prev => [...formatted, ...prev]);
        setPage(prev => prev + 1);
        setHasMore(!history.last);
      })
      .catch(err => {
        console.error("Failed to load older messages:", err);
      });
  };

  // Send new message to active friend
  const sendMessage = (text) => {
    if (!stompClientRef.current || !activeChatUser) return;

    stompClientRef.current.send(
      '/app/chat.send',
      {},
      JSON.stringify({
        receiver: activeChatUser,
        content: text,
      })
    );
  };

  // Filter messages relevant to this chat
  const filteredMessages = messages.filter(
    m => m.sender === activeChatUser || m.sender === viewerId
  );

  // Load friend connections once on mount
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

        // Build unread counts
        const unreadCountsTemp = {};

        await Promise.all(withNames.map(async (conn) => {
          try {
            const history = await api.fetchChatHistory(conn.connectionId, 0, 50); // Fetch first 50 for example
            const unreadMessages = history.content.filter(
              msg => msg.receiver === viewerId && msg.status === 'SENT'
            );

            if (unreadMessages.length > 0) {
              console.log("unreadMessages", unreadMessages);
              console.log("unreadCountsTemp", unreadCountsTemp);
              unreadCountsTemp[conn.friendId] = unreadMessages.length;
            }
          } catch (err) {
            console.error("Failed to fetch chat messages for unread count:", err);
          }
        }));

        setConnections(withNames);
        setUnreadCounts(unreadCountsTemp);
      })
      .catch(console.error);
  }, []);

  // Setup WebSocket connection and subscribe to messages
  useEffect(() => {
    const cleanedToken = rawToken?.replace("Bearer ", "");
    const socket = new SockJS(`http://localhost:8080/ws?token=${cleanedToken}`);
    const client = Stomp.over(socket);

    client.connect(
      { Authorization: `${localStorage.getItem("Authorization")}` },
      () => {
        console.log("Connected to WebSocket");
        setStompClient(client);
        stompClientRef.current = client;

        // Subscribe to personal message queue
        client.subscribe('/user/queue/messages', (msg) => {
          console.log("msg: ", msg);
          const body = JSON.parse(msg.body);
          console.log("body: ", body);

          if (activeConnectionId) {
            // Reload latest messages after receiving new one
            api.fetchChatHistory(activeConnectionId, 0, 20)
              .then(history => {
                const formatted = history.content
                  .map(msg => ({
                    ...msg,
                    sender: msg.sender,
                    text: msg.content,
                    timestamp: new Date(msg.timestamp),
                  }))
                  .reverse();
                setMessages(formatted);
                setPage(1);
                setHasMore(!history.last);
              })
              .catch(err => {
                console.error("Failed to fetch chat history after new message:", err);
              });
          }
        });
      },
      (error) => {
        console.error("WebSocket connection error:", error);
      }
    );

    return () => {
      if (client.connected) {
        client.disconnect();
      }
    };
  }, [activeConnectionId, rawToken]);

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
          {activeChatUser && (
            <ChatBox
              messages={filteredMessages}
              onSendMessage={sendMessage}
              activeChatUser={activeChatUser}
              viewerId={viewerId}
              onLoadMore={loadOlderMessages}
            />
          )}
        </main>
      </div>
    </>
  );
};

export default ChatTab;
