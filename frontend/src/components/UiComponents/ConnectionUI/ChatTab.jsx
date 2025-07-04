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




  // Load connections once on mount
  useEffect(() => {
    console.log("activeChatUser changed to:", activeChatUser);


    api.fetchFriendConnections()
      .then(async (conns) => {
        // Fetch usernames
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

        // After adding usernames, build unreadCounts
        const newUnreadCounts = {};
        await Promise.all(withNames.map(async (conn) => {
          try {
            const history = await api.fetchChatHistory(conn.connectionId, 0, 50);
            const unreadMessages = history.content.filter(
              msg => msg.status === 'SENT' && msg.receiver === viewerId
            );
            if (unreadMessages.length > 0) {
              newUnreadCounts[conn.friendId] = unreadMessages.length;
            }
          } catch (err) {
            console.error("Failed to fetch messages for unread count", err);
          }
        }));

        // Set enriched connections
        setConnections(withNames);
        setUnreadCounts(newUnreadCounts);
      })
      .catch(console.error);



  }, []);

  const openChatWith = (userId) => {
    console.log("openChatWith started");
    console.trace("openChatWith called with userId:", userId);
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
                id: msg.id,
                sender: msg.sender,
                receiver: msg.receiver,
                text: msg.content,
                status: msg.status,
                timestamp: new Date(msg.timestamp),
              }))
              .reverse();

            setMessages(formatted);
            setActiveConnectionId(connection.connectionId);
            setPage(1); // Next page index
            setHasMore(!history.last); // Check if more messages exist

            const newestMessage = formatted[formatted.length - 1];

            if (newestMessage && newestMessage.receiver === viewerId && !prevId) {
              api.setMessagesAsRead(connection.connectionId).then(() => {
                setUnreadCounts(prev => {
                  const newCounts = { ...prev };
                  delete newCounts[connection.friendId];
                  return newCounts;
                });


                api.fetchFriendConnections()
                  .then(async (conns) => {
                    // Fetch usernames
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

                    // After adding usernames, build unreadCounts
                    const newUnreadCounts = {};
                    await Promise.all(withNames.map(async (conn) => {
                      try {
                        const history = await api.fetchChatHistory(conn.connectionId, 0, 50);
                        const unreadMessages = history.content.filter(
                          msg => msg.status === 'SENT' && msg.receiver === viewerId
                        );
                        if (unreadMessages.length > 0) {
                          newUnreadCounts[conn.friendId] = unreadMessages.length;
                        }
                      } catch (err) {
                        console.error("Failed to fetch messages for unread count", err);
                      }
                    }));

                    // Set enriched connections
                    setConnections(withNames);
                    setUnreadCounts(newUnreadCounts);
                  })
                  .catch(console.error);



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
            id: msg.id,
            sender: msg.sender,
            receiver: msg.receiver,
            text: msg.content,
            status: msg.status,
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

    // Immediately update local messages for sender
    const newMessage = {
      id: Date.now(), // temporary local ID
      sender: viewerId,
      receiver: activeChatUser,
      text,
      status: 'SENT',
      timestamp: new Date(),
    };
    setMessages(prev => [...prev, newMessage]);
  };

  const filteredMessages = messages.filter(
    m => m.sender === activeChatUser || m.sender === viewerId
  );

  useEffect(() => {
    const cleanedToken = rawToken?.replace("Bearer ", "");
    const socket = new SockJS(`http://localhost:8080/ws?token=${cleanedToken}`);
    const client = Stomp.over(socket);

    client.connect(
      { Authorization: `${localStorage.getItem("Authorization")}` },
      () => {
        console.log("Connected to WebSocket");
        stompClientRef.current = client;

        client.subscribe('/user/queue/read-receipts', (msg) => {
          const messageId = JSON.parse(msg.body);

          // Find and update message status in local state
          setMessages(prev =>
            prev.map(m =>
              m.id === messageId ? { ...m, status: 'READ' } : m
            )
          );
        });

        client.subscribe('/user/queue/messages', (msg) => {
          console.log("WebSocket message received");
          const body = JSON.parse(msg.body);

          if (activeChatUser === body.sender && body.receiver === viewerId) {
            api.setMessagesAsRead(body.connectionId).then(() => {
              setUnreadCounts(prev => {
                const newCounts = { ...prev };
                delete newCounts[body.friendId];
                return newCounts;
              });
            });


            api.fetchChatHistory(body.connectionId, 0, 20)
              .then(history => {
                const formatted = history.content
                  .map(msg => ({
                    id: msg.id,
                    sender: msg.sender,
                    receiver: msg.receiver,
                    text: msg.content,
                    status: msg.status,
                    timestamp: new Date(msg.timestamp),
                  }))
                  .reverse();
                setMessages(formatted);
                setPage(1);
                setHasMore(!history.last);
              })
              .catch(err => {
                console.error("Failed to fetch chat after new message:", err);
              });


          } else if (body.receiver === viewerId && activeChatUser === body.sender) {
            setUnreadCounts(prev => ({
              ...prev,
              [body.sender]: (prev[body.sender] || 0) + 1
            }));
          }


          api.fetchFriendConnections()
            .then(async (conns) => {
              // Fetch usernames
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

              // After adding usernames, build unreadCounts
              const newUnreadCounts = {};
              await Promise.all(withNames.map(async (conn) => {
                try {
                  const history = await api.fetchChatHistory(conn.connectionId, 0, 50);
                  const unreadMessages = history.content.filter(
                    msg => msg.status === 'SENT' && msg.receiver === viewerId
                  );
                  if (unreadMessages.length > 0) {
                    newUnreadCounts[conn.friendId] = unreadMessages.length;
                  }
                } catch (err) {
                  console.error("Failed to fetch messages for unread count", err);
                }
              }));

              // Set enriched connections
              setConnections(withNames);
              setUnreadCounts(newUnreadCounts);
            })
            .catch(console.error);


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
  }, [activeChatUser, rawToken]);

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
