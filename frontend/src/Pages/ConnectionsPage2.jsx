import React, { useCallback, useEffect, useState } from "react";  

import './PagesCSS/Pages2.css'
import './PagesCSS/Pages.css'

import Header from "../components/UiComponents/CombinedComponents/Header";
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import DashBoard from "../components/UiComponents/CombinedComponents/DashBoard";
import {useUserProfiles} from '../hooks/useUserProfiles';
import useProfile from '../hooks/useProfile';
import { useSecureImage } from '../hooks/useSecureImage';
import api from '../api/api';


const ConnectionsPage = () => {

   
    const [showNavLinks, setShowNavLinks] = useState(false);
    const { users: recommendations, loading, error } = useUserProfiles();
    const { profile, loading: profileLoading, error: profileError } = useProfile();
    console.log("profile",profile)
    const profileSecureImageUrl = useSecureImage(profile?.profileImageName);


    const [incomingIds, setIncomingIds] = useState(null);
    
    const [outgoingIds, setOutgoingIds] = useState(null);
      // 🔄 Load receiver IDs from incoming connections
  useEffect(() => {
    async function fetchIncoming() {
      try {
        const data = await api.fetchIncomingPendingConnections();
        const ids = data.map(conn => conn.receiver);
        setIncomingIds(ids);
      } catch (err) {
        console.error("Failed to fetch incoming connections", err);
      }
    }

    fetchIncoming();
  }, []);

    useEffect(() => {
    async function fetchOutgoing() {
      try {
        const data = await api.fetchOutgoingPendingConnections();
        console.log("Outgoing: ", data)
        const ids = data.map(conn => conn.receiver);
        setOutgoingIds(ids);
      } catch (err) {
        console.error("Failed to fetch incoming connections", err);
      }
    }

    fetchOutgoing();
  }, []);

  
  const {
    users: incomingUsersList,
    loading: incomingLoading,
    error: incomingError
  } = useUserProfiles({ userIds: incomingIds, fetchFromRecommendations: false });


    const {
    users: outgoingUsersList,
    loading: outgoingLoading,
    error: outgoingError
  } = useUserProfiles({ userIds: outgoingIds, fetchFromRecommendations: false });



  if (loading || profileLoading || incomingLoading || outgoingLoading) {
    return <div className="loading-container">Loading your connections...</div>;
  }

  console.log("🟢 Recommendations:", recommendations);
  console.log("📥 Incoming:", incomingUsersList);
  console.log("📤 Outgoing:", outgoingUsersList);


  if (error || profileError || incomingError || outgoingError) {
    return <div className="error-container">Failed to load data.</div>;
  }

const matchedUsersList = [
];

//Algorithm users list -----------------------



//-----------------------------------------------------------------------

    return (
      <>
        <Header user={{
          name: profile.username,
          imageUrl: profileSecureImageUrl,
        }}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
        <div className="page-wrapper">
          <DashBoard 
            matchedUsersList={matchedUsersList}
            recommendedUsersList={recommendations}
            pendingUsersList={outgoingUsersList}
            incomingUsersList={incomingUsersList} 
          />
        </div>
      </>
    );
  }

export default ConnectionsPage;