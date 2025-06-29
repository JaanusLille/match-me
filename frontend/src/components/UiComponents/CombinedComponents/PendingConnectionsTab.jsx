import React, { useEffect, useState } from 'react';
import './PendingConnectionsTab.css';
import UserGrid from '../UsersGrid';
import {useUserProfiles} from '../../../hooks/useUserProfiles';

import api from '../../../api/api';

const PendingConnectionsTab = () => {


    const [outgoingIds, setOutgoingIds] = useState(null);

 
  useEffect(() => {
    async function fetchOutgoing() {
      try {
        const data = await api.fetchOutgoingPendingConnections();
        const currentUserId = JSON.parse(localStorage.getItem('user'))?.id;
        console.log("Current user ID (from auth):", currentUserId);
        console.log("Fetched outgoing connections:", data);

        const ids = data.map(conn => conn.receiver);
        setOutgoingIds(ids);
      } catch (err) {
        console.error("Failed to fetch outgoing connections", err);
      }
    }

    fetchOutgoing();
  }, []);

    const {
    users: pendingUsersList,
    loading,
    error
  } = useUserProfiles({ userIds: outgoingIds, fetchFromRecommendations: false });

    if (loading) return <div className='pending-connections-tab-container'>Loading pending connections...</div>;
    if (error) return <div className='pending-connections-tab-container'>Failed to load pending connections</div>;
    if (!pendingUsersList || pendingUsersList.length === 0) {
    return (
      <div className='pending-connections-tab-container'>
        <h2>No pending connections</h2>
      </div>
    );
  }

  return (
    <UserGrid
      users={pendingUsersList}
      classPrefix="pending-connections-tab"
    />
  );
};

export default PendingConnectionsTab;