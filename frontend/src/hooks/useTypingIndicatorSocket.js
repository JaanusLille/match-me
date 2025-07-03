import { useEffect, useRef, useState, useCallback } from "react";
import SockJS from "sockjs-client";
import { Stomp } from "@stomp/stompjs";

const useTypingIndicatorSocket = ({ token }) => {
  const stompClientRef = useRef(null);
  const [typingUsers, setTypingUsers] = useState(new Set());

  const handleTypingMessage = useCallback((msg) => {
    if (!msg.body) return;
    try {
      const { userId, typing } = JSON.parse(msg.body);

      setTypingUsers(prev => {
        const updated = new Set(prev);
        if (typing) {
          updated.add(userId);
        } else {
          updated.delete(userId);
        }
        return updated;
      });
    } catch (e) {
      console.error("Failed to parse typing message:", e);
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
        client.subscribe("/topic/typing", handleTypingMessage);
      },
      (err) => {
        console.error("WebSocket error:", err);
      }
    );

    return () => {
      if (client.connected) client.disconnect();
    };
  }, [token, handleTypingMessage]);

  return { typingUsers, stompClientRef };
};

export default useTypingIndicatorSocket;
