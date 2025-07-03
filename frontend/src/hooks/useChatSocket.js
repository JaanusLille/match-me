
import { useEffect, useRef } from "react";
import SockJS from "sockjs-client";
import { Stomp } from "@stomp/stompjs";

const useChatSocket = ({ token, onMessage }) => {
  const stompClientRef = useRef(null);

  useEffect(() => {
    if (!token) return;

    const cleanedToken = token.replace("Bearer ", "");
    const socket = new SockJS(`http://localhost:8080/ws?token=${cleanedToken}`);
    const client = Stomp.over(socket);

    client.connect(
      { Authorization: token },
      () => {
        stompClientRef.current = client;
        client.subscribe("/user/queue/messages", (msg) => {
          if (msg.body) {
            const body = JSON.parse(msg.body);
            onMessage(body);
          }
        });
      },
      (err) => {
        console.error("WebSocket error:", err);
      }
    );

    return () => {
      if (client.connected) client.disconnect();
    };
  }, [token, onMessage]);

  return stompClientRef;
};

export default useChatSocket;