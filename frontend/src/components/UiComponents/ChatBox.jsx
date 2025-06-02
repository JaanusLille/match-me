import React, { useRef, useState,  useEffect  } from 'react';
import './ChatBox.css';

export default function ChatBox() {
const [messages, setMessages] = useState([]);
const [input, setInput] = useState('');
const messagesEndRef = useRef(null);
const textareaRef = useRef(null);

const scrollToBottom = () => {
  messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
};

useEffect(scrollToBottom, [messages]);

useEffect(() => {
  if (textareaRef.current) {
    textareaRef.current.style.height = 'auto';
    textareaRef.current.style.height = `${textareaRef.current.scrollHeight}px`
  }
}, [input]);

const handleSend = () => {
  const trimmed = input.trim();
  if (!trimmed) return;

  setMessages(prev => [...prev, { text: trimmed, sender: 'user' }]);
  setInput('');

  setTimeout(() => {
    setMessages(prev => [...prev, { text: "Thanks for your message!", sender: 'bot' }]);
  }, 1000);
};

const handleKeyDown = (e) => {
  if(e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault();
    handleSend();
  }
};

return (
  <div className="chatbox">
    <div className="chatbox-messages">
      {messages.map((msg, i) => (
        <div key={i} className={`chat-message ${msg.sender}`}>
          {msg.text}
          </div>
        ))}
        <div ref={messagesEndRef} />
      </div>
      <div className="chatbox-input">
        <textarea
          ref={textareaRef}
          value={input}
          onChange={e => setInput(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="Type your message..."
          rows={1}
        />
      <button onClick={handleSend}>Send</button>
    </div>
  </div>
);
}