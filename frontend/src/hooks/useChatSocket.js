import { useEffect } from "react";
import {
  createStompClient,
  disconnectStompClient,
  getStompClient,
} from "../socket/socket";

const useChatSocket = ({ token, onMessage }) => {
  useEffect(() => {
    if (!token) return;

    const onConnect = () => {
      const client = getStompClient();
      client.subscribe("/user/queue/messages", (msg) => {
        if (msg.body) {
          const body = JSON.parse(msg.body);
          onMessage(body);
        }
      });
    };

    const onError = (err) => {
      console.error("WebSocket error:", err);
    };

    createStompClient(token, onConnect, onError);

    return () => {
      disconnectStompClient();
    };
  }, [token, onMessage]);

  return null; // or return getStompClient() if needed
};

export default useChatSocket;