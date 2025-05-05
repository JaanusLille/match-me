import React, { useRef, useState,  useEffect  } from 'react';
import './ChatBox.css';

export default function ChatBox() {
const [messages, setMessages] = useState([]);
const [input, setInput] = useState('');
const messagesEndRef = useRef(null);

const scrollToBottom = () => {
  messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
};

useEffect(scrollToBottom, [messages]);

const handleSend = () => {
  const trimmed = input.trim();
  if (!trimmed) return;

  setMessages(prev => [...prev, { text: trimmed, sender: 'user' }]);
  setInput('');

  setTimeout(() => {
    setMessages(prev => [...prev, { text: "Thanks for your message!", sender: 'bot' }]);
  }, 1000);
};

return (
  <div className="chatbox">
    <div className="chatbox-messages">
      {messages.map((msg, i) => (
        <div key={i} className={`chat-message ${msg.sender}`}>
          {msg.text}
        </div>
      ))}
    </div>
    <div className="chatbox-input">
      <input
        type="text"
        value={input}
        onChange={e => setInput(e.target.value)}
        onKeyDown={e => e.key === 'Enter' && handleSend()}
        placeholder="Type your message..."
      />
      <button onClick={handleSend}>Send</button>
    </div>
  </div>
);
}