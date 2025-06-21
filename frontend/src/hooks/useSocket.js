import { useEffect, useRef } from 'react';

let socket = null;

export const useSocket = ({ onMessage }) => {
  const reconnectTimeout = useRef(null);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) return;

    if (!socket || socket.readyState > 1) {
      socket = new WebSocket(`ws://${window.location.host}/socket/${token}`);

      socket.onopen = () => {
        console.log('WebSocket connected');
      };

      socket.onclose = () => {
        console.log('WebSocket closed. Reconnecting...');
        reconnectTimeout.current = setTimeout(() => {
          socket = null;
          useSocket({ onMessage });
        }, 5000);
      };

      socket.onerror = (err) => {
        console.error('WebSocket error', err);
      };
    }

    const handleMessage = (event) => {
      const data = JSON.parse(event.data);
      onMessage?.(data);
    };

    socket.addEventListener('message', handleMessage);

    return () => {
      socket.removeEventListener('message', handleMessage);
      if (reconnectTimeout.current) clearTimeout(reconnectTimeout.current);
    };
  }, [onMessage]);
};

// Optional: helper for sending messages
export const sendSocketMessage = (data) => {
  if (socket && socket.readyState === WebSocket.OPEN) {
    socket.send(JSON.stringify(data));
  }
};