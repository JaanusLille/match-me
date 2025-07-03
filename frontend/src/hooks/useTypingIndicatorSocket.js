import { useEffect, useRef, useState, useCallback } from "react";
import { Stomp } from "@stomp/stompjs";

const useTypingIndicatorSocket = ({ token, viewerId, onTypingUpdate }) => {
  const stompClientRef = useRef(null);

const handleTypingMessage = useCallback((msg) => {
  if (!msg.body) return;
  try {
    const { senderId, typing } = JSON.parse(msg.body);
    if (onTypingUpdate) onTypingUpdate({ userId: senderId, typing });
    console.log("Typing update received:", { senderId, typing });
  } catch (e) {
    console.error("Failed to parse typing message:", e);
  }
}, [onTypingUpdate]);

  useEffect(() => {
    if (!token || !viewerId) return;

    const cleanedToken = token.replace("Bearer ", "");
    const socket = new WebSocket(`ws://localhost:8080/ws?token=${cleanedToken}`);
    const client = Stomp.over(() => socket);

    client.connect(
      { Authorization: token },
      () => {
        stompClientRef.current = client;
        // Subscribe to user-specific queue for typing notifications
        client.subscribe(`/user/${viewerId}/queue/typing`, handleTypingMessage);
      },
      (err) => {
        console.error("WebSocket error:", err);
      }
    );

    return () => {
      if (client.connected) client.disconnect();
    };
  }, [token, viewerId, handleTypingMessage]);

  const sendTypingStatus = (receiverId, isTyping, senderId,) => {
    console.log("sendTypingStatus called with:", { senderId, receiverId, isTyping });
    if (stompClientRef.current && stompClientRef.current.connected) {
      stompClientRef.current.send(
        "/app/chat.typing",
        {},
        JSON.stringify({
            senderId,
          receiverId,
          typing: isTyping,
        })
      );
    }
  };

  return { sendTypingStatus, stompClientRef };
};

export default useTypingIndicatorSocket;
