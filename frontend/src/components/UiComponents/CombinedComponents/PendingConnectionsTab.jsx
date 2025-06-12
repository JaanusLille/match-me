import React from 'react';
import './PendingConnectionsTab.css';
import UserGrid from '../UsersGrid';

const PendingConnectionsTab = ({pendingUsersList}) => {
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