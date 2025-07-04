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
        setMessages((msgs) => [...msgs, body]);
      });

      client.subscribe('/topic/onlineUsers', (msg) => {
        const onlineIdsObj = JSON.parse(msg.body);
        const onlineIds = Object.keys(onlineIdsObj);
        setOnlineUsers(new Set(onlineIds));
      });

      client.subscribe('/user/queue/typing', (msg) => {
        const payload = JSON.parse(msg.body);
        console.log("Typing event payload:", payload);

        if (payload.senderId !== undefined && payload.typing !== undefined) {
          // Set typing status using senderId and typing
          setTypingStatus((prev) => ({
            ...prev,
            [payload.senderId]: payload.typing,
          }));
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

    console.log('Activating STOMP client...');
    client.activate();
    console.log('STOMP client activated');

    return () => {
      client.deactivate();
      console.log('[STOMP] Disconnected');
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
  console.log('sendMessage client:', client);
  console.log('messages typeof:', client?.send ? typeof client.send : 'undefined');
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

  console.log('sendTypingStatus payload:', {
  senderId: senderId.toString(),
  receiverId: receiverId.toString(),
  typing: isTyping
});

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

  return (
    <StompContext.Provider value={{ messages, onlineUsers, typingStatus, sendMessage, sendTypingStatus }}>
      {children}
    </StompContext.Provider>
  );
};

export const useStomp = () => useContext(StompContext);
