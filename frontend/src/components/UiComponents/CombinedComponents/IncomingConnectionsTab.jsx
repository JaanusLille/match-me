import React from 'react';
import './IncomingConnectionsTab.css';
import UserGrid from '../UsersGrid';

const IncomingConnectionsTab = ({incomingUsersList}) => {
  if (!incomingUsersList || incomingUsersList.length === 0) {
    return (
      <div className='incoming-connections-tab-container'>
        <h2>No pending connections</h2>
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