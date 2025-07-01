import React, { useEffect, useRef, useState } from "react";
import ChatBox from "./ChatBox";
import NavLinksWindow from "../HeaderUI/NavLinksWindow";
import api from "../../../api/api";
import './ChatTab.css';
import ChatUsersGrid from "./ChatUsersGrid";
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

const ChatTab = ({ user, matchedUsersList }) => {
  const [connections, setConnections] = useState([]);
  const [messages, setMessages] = useState([]);
  const [unreadCounts, setUnreadCounts] = useState({});
  const [activeChatUser, setActiveChatUser] = useState(null);
  const [activeConnectionId, setActiveConnectionId] = useState(null);
  const [showNavLinks, setShowNavLinks] = useState(false);
  const [stompClient, setStompClient] = useState(null);
  const stompClientRef = useRef(null);

  const rawToken = localStorage.getItem("Authorization");
  const payload = JSON.parse(atob(rawToken.split('.')[1]));
  const viewerId = payload.id;

  const openChatWith = (userId) => {
    const connection = connections.find(c => c.friendId === userId);
    if (!connection) return;

    setActiveChatUser(prevId => {
      const newId = prevId === userId ? null : userId;

      if (newId) {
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

            setUnreadCounts(prev => {
              const newCounts = { ...prev };
              delete newCounts[userId];
              return newCounts;
            });
          })
          .catch(err => {
            console.error("Failed to fetch chat history:", err);
          });
      } else {
        setMessages([]);
        setActiveConnectionId(null);
      }

      return newId;
    });
  };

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

  const filteredMessages = messages.filter(
    m => m.sender === activeChatUser || m.sender === viewerId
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

        client.subscribe('/user/queue/messages', (msg) => {
          const body = JSON.parse(msg.body);

          if (activeConnectionId) {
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
              })
              .catch(err => {
                console.error("Failed to fetch chat history after new message:", err);
              });
          } else {
            setUnreadCounts(prev => ({
              ...prev,
              [body.senderId]: (prev[body.senderId] || 0) + 1
            }));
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
            />
          )}
        </main>
      </div>
    </>
  );
};

export default ChatTab;
