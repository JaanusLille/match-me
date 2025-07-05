import { Client } from '@stomp/stompjs';

export function createStompClient() {
  // Retrieve token from local storage
  const storedToken = localStorage.getItem('Authorization');
  let token = storedToken ? storedToken.trim().replace(/^Bearer\s+/i, '') : null;

  if (!token) {
    throw new Error('Token required for STOMP client');
  }

  // Log the token that will be sent with the request
  console.log("Token being sent in WebSocket connection:", token);

  // Modify brokerURL to include the token as a query parameter
  const brokerURL = `ws://localhost:8080/ws?token=${token}`;

  return new Client({
    brokerURL: brokerURL, // Token is passed here in the URL query
    reconnectDelay: 5000,
    debug: (str) => console.log('[STOMP]', str),
  });
}
