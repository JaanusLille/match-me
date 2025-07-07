import React, { createContext, useContext, useEffect, useState, useRef } from 'react';
import { createStompClient } from '../../../hooks/stompClient';
import  useFriendConnections from '../../../hooks/useFriendConnections';

const StompContext = createContext();

export const StompProvider = ({ children }) => {
  const clientRef = useRef(null);

  const [userId, setUserId] = useState(null);
  const [token, setToken] = useState(null);
  const [messages, setMessages] = useState([]);
  const [onlineUsers, setOnlineUsers] = useState({});
  const [typingStatus, setTypingStatus] = useState({}); // userId -> boolean
  const typingTimeouts = useRef({}); // Keeps track of timeouts for each user
  const { connections, loading } = useFriendConnections(userId);
  const [pendingOnlineUsers, setPendingOnlineUsers] = useState(null);

    useEffect(() => {

    const storedToken = localStorage.getItem('Authorization');
  if (!storedToken) {
    console.warn('No token found in localStorage — STOMP client will not connect');
    return;
  }
  
  const token = storedToken.trim().replace(/^Bearer\s+/i, '');
  setToken(token); // Store token in state
      try {
          const payload = JSON.parse(atob(token.split('.')[1]));
          // Decodes the payload (the middle part) using atob(), which is a built-in JavaScript function that decodes a base64-encoded string
          if (payload && payload.id) {
            setUserId(payload.id);
          } else {
            console.error('No user id found in the token payload');
          }
        } catch (error) {
          console.error('Failed to decode or parse token:', error);
        }
  }, []);

  useEffect(() => {

    clientRef.current = createStompClient(token);
    const client = clientRef.current;

    client.onConnect = () => {
      console.log('[STOMP] Connected!');

      client.subscribe('/user/queue/messages', (msg) => {
        const body = JSON.parse(msg.body);
        console.log("[WS] Message received from server:", body);

        setMessages((prev) => [...prev, body]);
      });

      client.subscribe('/user/queue/read-receipts', (msg) => {
        const messageId = JSON.parse(msg.body);
        setMessages(prev =>
          prev.map(m => m.id === messageId ? { ...m, status: 'READ' } : m)
        );
      });

      client.subscribe('/topic/onlineUsers', (msg) => {
        const onlineUsersList = JSON.parse(msg.body);
        console.log("Online users broadcast received:", onlineUsersList);

        setOnlineUsers(onlineUsersList);
        console.log("Updated Online users", onlineUsersList);
      });


      client.subscribe('/user/queue/onlineStatusResponse', (msg) => {
        const onlineStatusMap = JSON.parse(msg.body);
        console.log("[WS] Online status received:", onlineStatusMap);

        // Update state immediately after receiving new online status
        setOnlineUsers((prevOnlineUsers) => {
          const updatedOnlineUsers = { ...prevOnlineUsers, ...onlineStatusMap };
          console.log("[Updated Online Status]", updatedOnlineUsers);
          return updatedOnlineUsers;
          });
      });

      client.subscribe('/user/queue/typing', (msg) => {
        const payload = JSON.parse(msg.body);
        // console.log("Typing event payload:", payload);

        if (payload.senderId !== undefined && payload.typing !== undefined) {
          setTypingStatus((prev) => {
            const newTypingStatus = { ...prev };  // Create a shallow copy of the previous state
            newTypingStatus[payload.senderId] = payload.typing;
            return newTypingStatus;
          });
        }
        // If the typing status is true, clear the previous timeout and set a new one
        if (payload.typing) {
          if (typingTimeouts.current[payload.senderId]) {
            clearTimeout(typingTimeouts.current[payload.senderId]);
          }
        } else {
          // If typing is false, remove the timeout for this user
          if (typingTimeouts.current[payload.senderId]) {
            clearTimeout(typingTimeouts.current[payload.senderId]);
          }
        }
      });

      client.subscribe(`/user/queue/connection-status-update`, (message) => {
        const payload = JSON.parse(message.body);
        const otherUserId = payload.userId;

        console.log("Received update signal from userID: " + otherUserId);
        // if (otherUserId === activeChatUser.id) {
        //   // Trigger whatever logic you need, e.g., re-fetch connection status or update UI
        //   fetchConnectionStatus(currentUser.id, otherUserId)
        //     .then(status => {
        //       setIsBlocked(status.isBlocked);
        //     })
        //     .catch(err => {
        //       console.error("Failed to fetch connection status", err);
        //     });
        // }
    });
    }

    client.onWebSocketError = (error) => {
      console.error('[STOMP] WebSocket error:', error);
    };

    client.onStompError = (frame) => {
      console.error('[STOMP] Broker reported error:', frame.headers['message']);
    };

    client.activate();
    return () => {
      client.deactivate();
      console.log('[STOMP] Disconnected');
      if (client && client.connected) {
        client.unsubscribe('/user/queue/typing');
      } else {
        console.warn('[STOMP] Cannot unsubscribe: No active connection');
      }
      Object.values(typingTimeouts.current).forEach((timeout) => {
        clearTimeout(timeout);
      });
    };
  }, []);

// useEffect(() => {
//   if (connections.length > 0 && pendingOnlineUsers !== null) {
//     console.log('Connections are available, calling sendOnlineStatusRequest...');
//     sendOnlineStatusRequest(userId, connections);
//     setPendingOnlineUsers(null);  // Clear pending users once the request is sent
//   } else {
//     console.log('Waiting for connections or online users data...');
//   }
// }, [connections, pendingOnlineUsers]);


  const sendMessage = (senderId, receiverId, content) => {
    const payload = JSON.stringify({
      senderId: senderId.toString(),
      receiverId: receiverId.toString(),
      content: content
    });
    const client = clientRef.current;
    if (client && client.connected) {
      client.publish({
        destination: '/app/messages',
        headers: {},
        body: payload
      });
    } else {
      console.warn('STOMP client not connected or send missing - cannot send message');
    }
  };

  const sendTypingStatus = (senderId, receiverId, isTyping) => {
  const payload = JSON.stringify({
    senderId: senderId.toString(),
    receiverId: receiverId.toString(),
    typing: isTyping
  });

  const client = clientRef.current;

  if (client && client.connected) {
    client.publish({
      destination: '/app/typing',
      headers: {},
      body: payload
    });
  } else {
    console.warn('STOMP client not connected or send missing - cannot send typing status');
  }

  if (isTyping) {
    // Clear any existing timeout for this user, ensuring we don't send multiple "true" messages
    if (typingTimeouts.current[senderId]) {
      clearTimeout(typingTimeouts.current[senderId]);
    }

    // Set a new timeout to send 'false' after 2 seconds of inactivity
    typingTimeouts.current[senderId] = setTimeout(() => {
      sendTypingStatus(senderId, receiverId, false); // Set typing to false after inactivity
    }, 2000); // 2 seconds of inactivity
  } else {
    // If typing is false, clear timeout if any (we do this to reset the timer)
    if (typingTimeouts.current[senderId]) {
      clearTimeout(typingTimeouts.current[senderId]);
    }
  }
};



  const sendOnlineStatusRequest = (userId, connections) => {
    console.log("Connections before filtering:", connections);


    const friendIds = connections

    // console.log("Filtered friendIds array:", friendIds);

    if (friendIds.length === 0) {
      console.warn("No valid friendIds to send.");
      return;  // Return early if there are no valid friendIds
    }
    const client = clientRef.current;

    const payload = {
      userId,
      friendIds
    };

    if (client && client.connected) {
      client.publish({
        destination: '/app/onlineStatus',
        body: JSON.stringify(payload),
      });
      // console.log("Online status request sent for friendIds:", friendIds);
    } else {
      console.warn('STOMP client not connected - cannot request online status');
    }
  };

  const sendConnectionStatusUpdate = (meId, userId) => {
      const client = clientRef.current;
      if (client && client.connected) {
      client.publish({
      destination: "/app/connection-status-update-request",
      headers: {},
      body: JSON.stringify({ meId, userId }),
  });
  } else {
    console.warn('STOMP client not connected - cannot send connection status update');
  }
  };

  return (
    <StompContext.Provider value={{ messages, onlineUsers, typingStatus, sendMessage, sendTypingStatus, sendOnlineStatusRequest, sendConnectionStatusUpdate }}>
      {children}
    </StompContext.Provider>
  );
};

export const useStomp = () => useContext(StompContext);

