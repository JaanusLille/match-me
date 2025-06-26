import React, { useState, useEffect, useRef } from 'react';
import SockJS from 'sockjs-client';
import { CompatClient, Stomp } from '@stomp/stompjs';

const ChatInterface = ({ jwt, onLogout }) => {
  const [message, setMessage] = useState('');
  const [log, setLog] = useState([]);
  const stompClient = useRef(null);

useEffect(() => {
  const socket = new SockJS(`http://localhost:8080/ws?token=${jwt}`);
  const client = Stomp.over(socket); 
  client.connect(
    { Authorization: `Bearer ${jwt}` },
    () => {
      console.log(' Connected to WebSocket');
      client.subscribe('/user/queue/messages', (msg) => {
        const body = JSON.parse(msg.body);
        setLog((prevLog) => [...prevLog, body.content]);
      });
    },
    (error) => {
      console.error(' Connection error:', error);
    }
  );

  stompClient.current = client;

  return () => {
    if (client.connected) {
      client.disconnect();
    }
  };
}, [jwt]);


  const sendMessage = () => {
    const client = stompClient.current;
    if (
      client &&
      client.connected &&
      typeof client.send === 'function' &&
      message.trim() !== ''
    ) {
      client.send(
        '/app/chat.send',
        {},
        JSON.stringify({
          receiver: 101,
          content: message,
        })
      );
      setMessage('');
    } else {
      console.error(' STOMP client not ready');
      console.error('client:', client);
      console.error('connected:', client?.connected);
      console.error('send exists:', typeof client?.send === 'function');
    }
  };

  return (
    <div>
      <h2>Chat Interface</h2>
      <div style={{ marginBottom: '1rem' }}>
        <input
          type="text"
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          placeholder="Type a message"
          style={{ width: '300px', marginRight: '10px' }}
        />
        <button onClick={sendMessage}>Send</button>
        <button onClick={onLogout} style={{ marginLeft: '10px' }}>
          Log out
        </button>
      </div>
      <div>
        <h4>Messages:</h4>
        <ul>
          {log.map((msg, idx) => (
            <li key={idx}>{msg}</li>
          ))}
        </ul>
      </div>
    </div>
  );
};

export default ChatInterface;
