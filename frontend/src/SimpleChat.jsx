import React, { useState, useEffect, useRef } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

const SimpleChat = () => {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState("");
  const [connected, setConnected] = useState(false); //  NEW

  const stompClientRef = useRef(null);

  const userId = 1;          // Simulated user ID
  const receiverId = 2;      // Chat target

  useEffect(() => {
    const socket = new SockJS("http://localhost:8080/ws");
    const client = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      onConnect: () => {
        console.log(" STOMP connected");
        setConnected(true); //  set connected
        client.subscribe("/user/queue/messages", (message) => {
          const body = JSON.parse(message.body);
          setMessages((prev) => [...prev, body]);
        });
      },
      onWebSocketError: (error) => {
        console.error(" WebSocket error", error);
      },
      onStompError: (frame) => {
        console.error(" STOMP error", frame);
      },
    });

    client.activate();
    stompClientRef.current = client;

    return () => {
      client.deactivate();
      setConnected(false); // Cleanup
    };
  }, []);

  const sendMessage = () => {
    const client = stompClientRef.current;

    if (!connected) {
      console.warn(" STOMP not connected yet");
      return;
    }

    if (!input.trim()) {
      console.warn(" Cannot send empty message");
      return;
    }

    client.publish({
      destination: "/app/chat.send",
      body: JSON.stringify({
        sender: userId,
        receiver: receiverId,
        content: input,
      }),
    });

    setInput("");
  };

  return (
    <div style={{ padding: 20 }}>
      <h2>Simple Chat</h2>
      {!connected && <p style={{ color: "red" }}>Connecting to WebSocket...</p>}
      <div>
        <input
          type="text"
          value={input}
          placeholder="Type a message"
          onChange={(e) => setInput(e.target.value)}
          style={{ width: "70%" }}
        />
        <button onClick={sendMessage} disabled={!connected}>
          Send
        </button>
      </div>

      <div style={{ marginTop: 20 }}>
        {messages.map((msg, idx) => (
          <div key={idx}>
            <strong>{msg.sender === userId ? "You" : "Them"}:</strong> {msg.content}
            <br />
            <small>{msg.timestamp}</small>
            <hr />
          </div>
        ))}
      </div>
    </div>
  );
};

export default SimpleChat;
