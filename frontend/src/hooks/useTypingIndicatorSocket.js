// useTypingIndicatorSocket.js
import { useEffect, useCallback } from "react";
import {
  createStompClient,
  getStompClient,
  disconnectStompClient,
} from "../socket/socket";

const useTypingIndicatorSocket = ({ token, viewerId, onTypingUpdate }) => {
  const handleTypingMessage = useCallback(
    (msg) => {
      if (!msg.body) return;
      try {
        const { senderId, typing } = JSON.parse(msg.body);
        if (onTypingUpdate) {
          onTypingUpdate({ userId: senderId, typing });
        }
        console.log("Typing update received:", { senderId, typing });
      } catch (e) {
        console.error("Failed to parse typing message:", e);
      }
    },
    [onTypingUpdate]
  );

  useEffect(() => {
    if (!token || !viewerId) return;

    const onConnect = () => {
      const client = getStompClient();
      client.subscribe(`/user/${viewerId}/queue/typing`, handleTypingMessage);
    };

    const onError = (err) => {
      console.error("Typing socket error:", err);
    };

    createStompClient(token, onConnect, onError);

    return () => {
      disconnectStompClient();
    };
  }, [token, viewerId, handleTypingMessage]);

  const sendTypingStatus = (receiverId, isTyping, senderId) => {
    console.log("sendTypingStatus called with:", {
      senderId,
      receiverId,
      isTyping,
    });

    const client = getStompClient();
    if (client && client.connected) {
      client.send(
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

  return { sendTypingStatus };
};

export default useTypingIndicatorSocket;
