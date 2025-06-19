import React, { useState } from 'react';

const Login = ({ onLogin }) => {
  const [tokenInput, setTokenInput] = useState('');

  const handleLogin = () => {
    if (tokenInput.trim()) {
      localStorage.setItem('jwt', tokenInput.trim());
      onLogin(tokenInput.trim());
    }
  };

  return (
    <div style={{ padding: '1rem' }}>
      <h2>Login</h2>
      <input
        type="text"
        placeholder="Enter JWT token"
        value={tokenInput}
        onChange={(e) => setTokenInput(e.target.value)}
        style={{ width: '300px', marginRight: '10px' }}
      />
      <button onClick={handleLogin}>Login</button>
    </div>
  );
};

export default Login;