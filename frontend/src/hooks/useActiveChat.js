import { useState } from "react";
import api from '../api/api';
import { formatMessages } from "./../handlers/formatMessages";

export const useActiveChat = ({
  connections,
  viewerId,
  setConnections,
  setUnreadCounts
}) => {
  const [activeChatUser, setActiveChatUser] = useState(null);
  const [activeConnectionId, setActiveConnectionId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);

  const openChatWith = (userId) => {
    const connection = connections.find(c => c.friendId === userId);
    if (!connection) return;

    setActiveChatUser(prevId => {
      const newId = prevId === userId ? null : userId;

      if (newId) {
        api.fetchChatHistory(connection.connectionId, 0, 20)
          .then(history => {
            const formatted = formatMessages(history.content);

            setMessages(formatted);
            setActiveConnectionId(connection.connectionId);
            setPage(1);
            setHasMore(!history.last);

            const newestMessage = formatted[formatted.length - 1];

            if (newestMessage && newestMessage.receiver === viewerId && !prevId) {
              api.setMessagesAsRead(connection.connectionId).then(() => {
                setUnreadCounts(prev => {
                  const newCounts = { ...prev };
                  delete newCounts[connection.friendId];
                  return newCounts;
                });

                // Refresh connections after marking as read
                api.fetchFriendConnections()
                  .then(async (conns) => {
                    const withNames = await Promise.all(
                      conns.map(async conn => {
                        try {
                          const res = await api.fetchUserNameById(conn.friendId);
                          return { ...conn, friendUsername: res.username };
                        } catch (err) {
                          console.error(`Could not load username for ID ${conn.friendId}: ${err.message}`);
                          return { ...conn, friendUsername: `User #${conn.friendId}` };
                        }
                      })
                    );

                    const newUnreadCounts = {};
                    await Promise.all(withNames.map(async (conn) => {
                      try {
                        const history = await api.fetchChatHistory(conn.connectionId, 0, 50);
                        const unreadMessages = history.content.filter(
                          msg => msg.status === 'SENT' && msg.receiver === viewerId
                        );
                        if (unreadMessages.length > 0) {
                          newUnreadCounts[conn.friendId] = unreadMessages.length;
                        }
                      } catch (err) {
                        console.error("Failed to fetch messages for unread count", err);
                      }
                    }));

                    setConnections(withNames);
                    setUnreadCounts(newUnreadCounts);
                  })
                  .catch(console.error);
              });
            }
          })
          .catch(err => {
            console.error("Failed to fetch chat history:", err);
          });
      } else {
        // Clear messages when deselecting
        setMessages([]);
        setActiveConnectionId(null);
        setPage(0);
        setHasMore(true);
      }

      return newId;
    });
  };

  return {
    activeChatUser,
    activeConnectionId,
    messages,
    setMessages,
    page,
    setPage,
    hasMore,
    setHasMore,
    openChatWith
  };
};
