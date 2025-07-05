import React, { createContext, useContext, useEffect, useState, useRef } from 'react';
import { createStompClient } from '../../../hooks/stompClient';

const StompContext = createContext();

export const StompProvider = ({ children }) => {
  const clientRef = useRef(null);

  const [messages, setMessages] = useState([]);
  const [onlineUsers, setOnlineUsers] = useState(new Set());
  const [typingStatus, setTypingStatus] = useState({}); // userId -> boolean
  const typingTimeouts = useRef({}); // Keeps track of timeouts for each user

  useEffect(() => {

    const storedToken = localStorage.getItem('Authorization');
    const token = storedToken ? storedToken.replace(/^Bearer\s+/i, '') : null;
    if (!token) {
      console.warn('No token found in localStorage — STOMP client will not connect');
      return;  // stop here if no token
    }

    clientRef.current = createStompClient(token);
    const client = clientRef.current;

    client.onConnect = () => {
      console.log('[STOMP] Connected!');

      client.subscribe('/user/queue/messages', (msg) => {
        const body = JSON.parse(msg.body);
        console.log("[WS] Message received from server:", body);

        setMessages((prev) => [...prev, body]);
      });


      // Subscribe for read-receipts
      client.subscribe('/user/queue/read-receipts', (msg) => {
        const messageId = JSON.parse(msg.body);
        setMessages(prev =>
          prev.map(m => m.id === messageId ? { ...m, status: 'READ' } : m)
        );
      });


      client.subscribe('/user/queue/onlineStatusResponse', (msg) => {
        const onlineStatusMap = JSON.parse(msg.body);
        // console.log("Received filtered online status:", onlineStatusMap);
        setOnlineUsers(onlineStatusMap); // Update online users state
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


    };

    client.onWebSocketError = (error) => {
      console.error('[STOMP] WebSocket error:', error);
    };

    client.onStompError = (frame) => {
      console.error('[STOMP] Broker reported error:', frame.headers['message']);
    };

    // console.log('Activating STOMP client...');
    client.activate();
    // console.log('STOMP client activated');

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

  // sending functions unchanged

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
      // Clear any existing timeout for this user
      if (typingTimeouts.current[senderId]) {
        clearTimeout(typingTimeouts.current[senderId]);
      }

      // Set a new timeout to send 'false' after 2 seconds of inactivity
      typingTimeouts.current[senderId] = setTimeout(() => {
        sendTypingStatus(senderId, receiverId, false); // Set typing to false after inactivity
      }, 2000); // 2 seconds of inactivity
    } else {
      // If typing is false, clear timeout if any
      if (typingTimeouts.current[senderId]) {
        clearTimeout(typingTimeouts.current[senderId]);
      }
    }
  };


  const sendOnlineStatusRequest = (userId, connections) => {
    console.log("Connections before filtering:", connections);


    const friendIds = connections
      .map(conn => conn.friendId)  // Extract the friendId from each connection object
      .filter(friendId => friendId !== undefined && friendId !== null && friendId !== "");  // Filter out invalid values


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

  return (
    <StompContext.Provider value={{ messages, onlineUsers, typingStatus, sendMessage, sendTypingStatus, sendOnlineStatusRequest }}>
      {children}
    </StompContext.Provider>
  );
};

export const useStomp = () => useContext(StompContext);

