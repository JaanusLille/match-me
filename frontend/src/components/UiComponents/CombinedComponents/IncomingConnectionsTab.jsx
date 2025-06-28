import React, { useEffect, useState } from 'react';
import './IncomingConnectionsTab.css';
import UserGrid from '../UsersGrid';
import {useUserProfiles} from '../../../hooks/useUserProfiles';
import api from '../../../api/api';

const IncomingConnectionsTab = () => {

  const [incomingIds, setIncomingIds] = useState(null);

 
    useEffect(() => {
      async function fetchIncoming() {
        try {
          const data = await api.fetchIncomingPendingConnections();
          const ids = data.map(conn => conn.sender);
          setIncomingIds(ids);
        } catch (err) {
          console.error("Failed to fetch incoming connections", err);
        }
      }

      fetchIncoming();
    }, []);

      const {
      users: incomingUsersList,
      loading,
      error
    } = useUserProfiles({ userIds: incomingIds, fetchFromRecommendations: false });

    if (loading) return <div className='incoming-connections-tab-container'>Loading incoming connections...</div>;
    if (error) return <div className='incoming-connections-tab-container'>Failed to load incoming connections</div>;

    if (!incomingUsersList || incomingUsersList.length === 0) {
    return (
      <div className='incoming-connections-tab-container'>
        <h2>No incoming connections</h2>
      </div>
    );
  }

  return (
    <UserGrid
      users={incomingUsersList}
      classPrefix="incoming-connections-tab"
    />
  );
};

export default IncomingConnectionsTab;