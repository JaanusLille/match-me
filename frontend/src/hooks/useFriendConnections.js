import { useEffect, useState } from 'react';
import api from '../api/api';


const useFriendConnections = (viewerId) => {
    const [connections, setConnections] = useState([]);
    const [unreadCounts, setUnreadCounts] = useState({});
    const [loading, setLoading] = useState(true);
useEffect(() => {
        const fetchConnections = async () => {
              try {
                    const conns = await api.fetchFriendConnections();
                    const withNames = await Promise.all(
                    conns.map(async (conn) => {
                        try {
                            const res = await api.fetchUserNameById(conn.friendId);
                            return { ...conn, friendUsername: res.username};
                        } catch (err) {
                            console.error(`Failed to fetch username for ID ${conn.friendId}`, err);
                            return { ...conn, friendUsername: `User #${conn.friendId}` };
                        }
                    })
            );

            const unreadCountsTemp = {};
            await Promise.all(withNames.map(async(conn) => {
                try {
                    const history = await api.fetchChatHistory(conn.connectionId, 0, 50);
                    const unreadMessages = history.content.filter(
                        msg => msg.receiver === viewerId && msg.status === 'SENT'
                    );

                    if (unreadMessages.length > 0 ){
                        unreadCountsTemp[conn.friendId] = unreadMessages.length;
                    }
                } catch (err) {
                    console.error("Failed to get unread messages: ", err);
                }
            }));
            setConnections(withNames);
            setUnreadCounts(unreadCountsTemp);
        } catch (err) {
            console.error('Error loading connections: ', err);
        } finally {
            setLoading(false); // Stop loading
        }
    };

        if (viewerId) {
            setLoading(true); // Set loading to true before starting the fetch
            fetchConnections();
        }

    }, [viewerId]);

    return {connections, unreadCounts, setConnections, setUnreadCounts};
};




export default useFriendConnections;