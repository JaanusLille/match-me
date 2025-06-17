import React from 'react';
import SimpleChat from './SimpleChat.jsx';

function App() {
  return (
    <div>
      <h1>Chat App</h1>
      <SimpleChat currentUserId={101} receiverId={102} connectionId={1} />
    </div>
  );
}

export default App;