import React, { useRef, useState,  useEffect  } from 'react';
import './ChatBox.css';

export default function ChatBox({ messages, onSendMessage, activeChatUser }) {

const [input, setInput] = useState('');


const messagesEndRef = useRef(null);
const textareaRef = useRef(null);
const emojiList = ['😀', '😂', '😍', '👍', '🙏', '😢', '🔥', '💯', '🎉', '😎'];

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

const formatDate = (date) => {
  return date.toLocaleString('en-US', {
      month: 'numeric',
      day: 'numeric',
      year: 'numeric',
      hour: 'numeric',
      minute: '2-digit',
      hour12: true,
  });
};


  const handleSend = () => {
    const trimmed = input.trim();
    if (!trimmed) return;
    onSendMessage(trimmed);
    setInput('');
  };
// const handleSend = () => {
//   const trimmed = input.trim();
//   if (!trimmed) return;

//   const timestamp = new Date();

//   setMessages(prev => [...prev, { text: trimmed, sender: 'user', timestamp }]);
//   setInput('');

//   setTimeout(() => {
//     setMessages(prev => [...prev, { text: "Thanks for your message!", sender: 'bot', timestamp }]);
//   }, 1000);
// };
//vaja panna web socketisse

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
          <div key={i} className={`chat-message ${msg.sender === 'me' ? 'user' : 'bot'}`}>
            <div className="chat-meta">
              {msg.sender} — {formatDate(msg.timestamp)}
            </div>
            <div className="chat-text">{msg.text}</div>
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