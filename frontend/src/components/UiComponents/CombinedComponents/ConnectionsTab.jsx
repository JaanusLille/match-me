import React, { useState } from "react";
import "./ConnectionsTab.css";
import UserGrid from "../UsersGrid";



const ConnectionsTab = ({recommendedUsersList}) => {
    const [selectedUser, setSelectedUser] = useState(null);

  return (
    <UserGrid users={recommendedUsersList} classPrefix="connections-tab" />
  );
};

export default ConnectionsTab;