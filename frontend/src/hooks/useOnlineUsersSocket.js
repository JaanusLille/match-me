import { useEffect, useRef, useState, useCallback } from "react";
import SockJS from "sockjs-client";
import { Stomp } from "@stomp/stompjs";

const useOnlineUsersSocket = ({ token }) => {
    console.log(token)
  const stompClientRef = useRef(null);
  const [onlineUsers, setOnlineUsers] = useState(new Set());

  // Stable handler for messages
  const handleMessage = useCallback((msg) => {
    if (!msg.body) return;
    try {
      const onlineIds = JSON.parse(msg.body);
      setOnlineUsers(new Set(onlineIds));
    } catch (e) {
      console.error("Failed to parse online users message:", e);
    }
  }, []);

  useEffect(() => {
    if (!token) return;

    const cleanedToken = token.replace("Bearer ", "");
    const socket = new SockJS(`http://localhost:8080/ws?token=${cleanedToken}`);
    const client = Stomp.over(socket);

    client.connect(
      { Authorization: token },
      () => {
        stompClientRef.current = client;
        client.subscribe("/topic/onlineUsers", handleMessage);
      },
      (err) => {
        console.error("WebSocket error:", err);
      }
    );

    return () => {
      if (client.connected) client.disconnect();
    };
  }, [token, handleMessage]);

  return { onlineUsers, stompClientRef };
};

export default useOnlineUsersSocket;
