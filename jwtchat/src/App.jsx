import React, { useState, useEffect } from 'react';
import Login from './Login';
import ChatInterface from './ChatInterface';

const App = () => {
  const [jwt, setJwt] = useState(null);

  useEffect(() => {
    const storedJwt = localStorage.getItem('jwt');
    if (storedJwt) {
      setJwt(storedJwt);
    }
  }, []);

  const handleLogin = (token) => {
    setJwt(token);
  };

  const handleLogout = () => {
    localStorage.removeItem('jwt');
    setJwt(null);
  };

  return (
    <div style={{ fontFamily: 'Arial, sans-serif', margin: '2rem' }}>
      {jwt ? (
        <ChatInterface jwt={jwt} onLogout={handleLogout} />
      ) : (
        <Login onLogin={handleLogin} />
      )}
    </div>
  );
};

export default App;
