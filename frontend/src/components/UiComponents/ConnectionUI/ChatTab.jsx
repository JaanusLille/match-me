import React, { useEffect, useRef, useState } from "react";
import ChatBox from "./ChatBox";
import NavLinksWindow from "../HeaderUI/NavLinksWindow";
import api from "../../../api/api";
import './ChatTab.css';
import ChatUsersGrid from "./ChatUsersGrid";
import useFriendConnections from "../../../hooks/useFriendConnections";
import { formatMessages } from "../../../handlers/formatMessages";
import { useStomp } from "./StompProvider";
import { useActiveChat } from "../../../hooks/useActiveChat";
import './aMobile.css';


const ChatTab = () => {

  const [showNavLinks, setShowNavLinks] = useState(false);
  const [typingUsers, setTypingUsers] = useState(new Set());

  const rawToken = localStorage.getItem("Authorization");
  const payload = JSON.parse(atob(rawToken.split('.')[1]));
  const viewerId = payload.id;
  

  // -----------------------------------------------------------------------------

  // Hook to load connections and unread counts 

  const {
    connections,
    unreadCounts: connectionUnreadCounts,
    setConnections,
    setUnreadCounts,
    removeChatConnection,
    updateConnectionStatus,
  } = useFriendConnections(viewerId);
console.log("CONNECTIONS FROM useFriendConnections", connections)



  // -----------------------------------------------------------------------------

  // We use this react element to Stomp the WebSocket connections into the ChatTab component, whether it likes it or not
  // At least that's what the documentation said
  const {
    messages: globalMessages,
    onlineUsers,
    typingStatus,
    unreadCounts: stompUnreadCounts,
    sendMessage: stompSendMessage,
    sendTypingStatus: stompSendTypingStatus,
    sendOnlineStatusRequest,
  } = useStomp();

  // -----------------------------------------------------------------------------

  // Hook to manage active chat logic
  const {
    activeChatUser,
    activeConnectionId,
    messages,
    setMessages,
    page,
    setPage,
    hasMore,
    setHasMore,
    openChatWith
  } = useActiveChat({
    connections,
    viewerId,
    setConnections,
    setUnreadCounts
  });

  // -----------------------------------------------------------------------------
  
  // to disable chat--------------------------------------
  const activeConnection = connections.find(conn => conn.friendId === activeChatUser);
  // This updates unread messages 

  useEffect(() => {
    if (!globalMessages.length) return;

    const lastMessage = globalMessages[globalMessages.length - 1];

    if (lastMessage.receiver === viewerId && activeChatUser !== lastMessage.sender) {
      setUnreadCounts(prev => ({
        ...prev,
        [lastMessage.sender]: (prev[lastMessage.sender] || 0) + 1
      }));
    }
  }, [globalMessages]);

  // -----------------------------------------------------------------------------

  // This adds new messages to the loggged-in users open chat

  useEffect(() => {
    if (!globalMessages.length || !activeChatUser) return;

    const lastMessage = globalMessages[globalMessages.length - 1];


    if (
      lastMessage.sender === activeChatUser &&
      lastMessage.receiver === viewerId
    ) {
      api.setMessagesAsRead(lastMessage.connectionId).then(() => {
        setUnreadCounts(prev => {
          const newCounts = { ...prev };
          delete newCounts[activeChatUser];
          return newCounts;
        });
      });
    }


    if (
      (lastMessage.senderId === activeChatUser && lastMessage.receiverId === viewerId) ||
      (lastMessage.senderId === viewerId && lastMessage.receiverId === activeChatUser)
    ) {
      setMessages((prev) => {
        // Prevent exact duplicates by checking id
        if (prev.some(m => m.id === lastMessage.id)) {
          return prev;
        }
        return [...prev, {
          sender: lastMessage.senderId,
          receiver: lastMessage.receiverId,
          text: lastMessage.content || lastMessage.text || '',
          timestamp: lastMessage.timestamp || lastMessage.time || '',
          id: lastMessage.id
        }];
      });
    }
  }, [globalMessages, activeChatUser, viewerId]);

  // -----------------------------------------------------------------------------



  useEffect(() => {
    const newMessage = globalMessages[globalMessages.length - 1];
    if (!newMessage) return;

    // Only append if the message is for this active chat
    const isRelevant =
      (newMessage.sender === activeChatUser && newMessage.receiver === viewerId) ||
      (newMessage.sender === viewerId && newMessage.receiver === activeChatUser);

    if (isRelevant) {
      setMessages(prev => [...prev, {
        sender: newMessage.sender,
        receiver: newMessage.receiver,
        text: newMessage.content || newMessage.text || '',
        timestamp: newMessage.timestamp || newMessage.time || '',
      }]);
    }
  }, [globalMessages]);


  useEffect(() => {

    if (connections && connections.length > 0) {
      if (activeChatUser) {
        const activeConnection = connections.find(conn => conn.friendId === activeChatUser);
        if (activeConnection) {
          sendOnlineStatusRequest(viewerId, connections.map(c => c.friendId));
        }
      } else {
        sendOnlineStatusRequest(viewerId, connections.map(c => c.friendId));
      }
    }
  }, [connections, activeChatUser]);


  const loadMessages = (connectionId, pageIndex = 0) => {
    api.fetchChatHistory(connectionId, pageIndex, 20)
      .then((history) => {
        const formatted = formatMessages(history.content);
        setMessages((prev) => (pageIndex === 0 ? formatted : [...formatted, ...prev]));
        setPage(pageIndex + 1);
        setHasMore(!history.last);
      })
      .catch((err) => console.error("Failed to fetch messages:", err));
  };

  const lastSentRef = useRef(0);

  // Load older messages when scrolling to top
  const loadOlderMessages = () => {
    const now = Date.now();
    if (now - lastSentRef.current < 500) {
      console.log("Please wait before sending another message.");
      return;
    }
    if (!activeConnectionId || !hasMore) return;
    loadMessages(activeConnectionId, page);
  };


  const sendMessage = (text) => {
    if (!activeChatUser) return;


    console.log("[ChatTab] Sending message:", {
      sender: viewerId,
      receiver: activeChatUser,
      text
    });

    stompSendMessage(viewerId.toString(), activeChatUser.toString(), text);
  };


  // Typing timeout handling
  const typingTimeouts = useRef({});

  const handleTyping = (isTyping) => {
    if (!activeChatUser || !viewerId) return;

    if (isTyping) {
      setTypingUsers((prev) => new Set(prev.add(activeChatUser))); // Add to typing users
    } else {
      setTypingUsers((prev) => {
        const updated = new Set(prev);
        updated.delete(activeChatUser); // Remove from typing users
        return updated;
      });
    }

    // Clear the previous timeout and set a new one
    if (typingTimeouts.current[activeChatUser]) {
      clearTimeout(typingTimeouts.current[activeChatUser]);
    }

    // Set timeout to remove the user from typing list after 2 seconds of inactivity
    typingTimeouts.current[activeChatUser] = setTimeout(() => {
      setTypingUsers((prev) => {
        const updated = new Set(prev);
        updated.delete(activeChatUser);
        return updated;
      });
    }, 3000);

    // Send the typing status to the server
    stompSendTypingStatus(viewerId, activeChatUser, isTyping);
  };

  return (
    <>
      {showNavLinks && <NavLinksWindow />}
      <div className="page-grid">
        <aside className="sidebar">
          <ChatUsersGrid
            connections={connections}
            unreadCounts={connectionUnreadCounts}
            activeUserId={activeChatUser}
            onUserClick={openChatWith}
            onlineUsers={onlineUsers}
            onUserRemoved={(id) => {
            removeChatConnection(id);
            }}
            updateConnectionStatus={updateConnectionStatus}
          />
        </aside>
        <main className="chat-main">

          {activeChatUser && (
            <ChatBox
              messages={messages}
              onSendMessage={sendMessage}
              activeChatUser={activeChatUser}
              viewerId={viewerId}
              onLoadMore={loadOlderMessages}
              onTyping={handleTyping}
              isTyping={typingStatus[activeChatUser]}
              connections={connections}
              activeConnection={activeConnection}
            />
          )}
        </main>
      </div>
    </>
  );
};

export default ChatTab;
