import { Client } from '@stomp/stompjs';
export function createStompClient(token) {

  const storedToken = localStorage.getItem('Authorization');
  token = storedToken ? storedToken.replace(/^Bearer\s+/i, '') : null;

  if (!token) {
    throw new Error('Token required for STOMP client');
  }
  return new Client({
    brokerURL: `ws://localhost:8080/ws?token=${encodeURIComponent(token)}`,
    connectHeaders: {
      Authorization: `Bearer ${token}`,  // Add Bearer prefix here
    },
    reconnectDelay: 5000,
    debug: (str) => console.log('[STOMP]', str),
  });
}