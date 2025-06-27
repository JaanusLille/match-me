import React, { useState } from "react";
import "./ConnectionsTab.css";
import UserGrid from "../UsersGrid";
import {useUserProfiles} from '../../../hooks/useUserProfiles';



const ConnectionsTab = () => {
      const { users: recommendedUsersList, loading, error } = useUserProfiles();

    if (loading) return <div>Loading recommendations...</div>;
    if (error) return <div>Failed to load recommendations.</div>;

  return (
    <UserGrid users={recommendedUsersList} classPrefix="connections-tab" />
  );
};

export default ConnectionsTab;