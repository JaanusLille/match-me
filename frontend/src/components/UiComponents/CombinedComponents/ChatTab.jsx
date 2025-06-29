import React, { useEffect, useRef, useState } from "react";
import ChatBox from "../ChatBox";
import NavLinksWindow from "../NavLinksWindow";
import RecommendationGrid from "./ChatUsersGrid";
import api from "../../../api/api";
import './ChatTab.css';
import ChatUsersGrid from "./ChatUsersGrid";
import SockJS from 'sockjs-client';
import { CompatClient, Stomp } from '@stomp/stompjs';
// check whyy Stomp recieves erreors that websocket not opening before the console reeror at line 30 fix

const ChatTab = ({ user, matchedUsersList }) => {
  const [connections, setConnections] = useState([]);
  const [messages, setMessages] = useState([]);
  const [unreadCounts, setUnreadCounts] = useState({});
  const [activeChatUser, setActiveChatUser] = useState(null);
  const [showNavLinks, setShowNavLinks] = useState(false);
  const [stompClient, setStompClient] = useState(null);
  const stompClientRef = useRef(null);

  const openChatWith = (userId) => {
    const connection = connections.find(c => c.friendId === userId);
    if (!connection) return;

    setActiveChatUser(prevId => {
      const newId = prevId === userId ? null : userId;

      if (newId) {
        // Load history only if selected
        api.fetchChatHistory(connection.connectionId, 0, 20)
          .then(history => {
            // console.log("History From Backend Without Editings : ", history);
            // Convert timestamp strings to Date objects for frontnde display
            const rawToken = localStorage.getItem("Authorization");
            const payload = JSON.parse(atob(rawToken.split('.')[1]));
            const viewerId = payload.id;

            const formatted = history.content
              .map(msg => ({
                ...msg,
                sender: msg.sender === viewerId ? 'me' : 'friend',
                text: msg.content,
                timestamp: new Date(msg.timestamp),
              }))
              .reverse();

            setMessages(formatted);

            // console.log("Viewer ID from tokkken : ", viewerId);
            // console.log("Formattted messages: ", formatted);
          })
          .catch(err => {
            console.error("Failed to fetch chat history:", err);
          });

        setUnreadCounts(prev => {
          const newCounts = { ...prev };
          delete newCounts[userId];
          return newCounts;
        });
      } else {
        setMessages([]);                            // Clear messages if unselecting
      }

      return newId;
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
    if (!stompClientRef.current || !activeChatUser) return;

    stompClientRef.current.send(
      '/app/chat.send',
      {},
      JSON.stringify({
        receiver: activeChatUser,
        content: text,
      })
    );

    setMessages(prev => [
      ...prev,
      { sender: "me", text, timestamp: new Date(), read: true }
    ]);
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

  useEffect(() => {
    const rawToken = localStorage.getItem("Authorization");
    const cleanedToken = rawToken?.replace("Bearer ", "");
    const socket = new SockJS(`http://localhost:8080/ws?token=${cleanedToken}`);
    const client = Stomp.over(socket);

    client.connect(
      { Authorization: `${localStorage.getItem("Authorization")}` },
      () => {
        console.log(" Connected to WebSocket ");
        setStompClient(client);
        stompClientRef.current = client;

        client.subscribe('/user/queue/messages', (msg) => {
          const body = JSON.parse(msg.body);
          // console.log("message inckoming : ", body.content);
          setMessages(prev => [...prev, { sender: body.senderUsername, text: body.content, timestamp: new Date() }]);
        });
      },
      (error) => {
        console.error("Connection error : ", error);
        // 1. What excactly is the difference between console.error and console.log (Check when have time)
        // 2. Discount on Peaches at Grossi. Must buy Today !!! 
        //    Tomatoes: 1 kg = 1.08 €
        // 
      }
    );

    return () => {
      if (client.connected) {
        client.disconnect();
      }
    };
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
          {activeChatUser && (
            <ChatBox
              messages={messages}
              onSendMessage={sendMessage}
              activeChatUser={activeChatUser}
            />
          )}
        </main>
      </div>
    </>
  );
};

export default ChatTab;
