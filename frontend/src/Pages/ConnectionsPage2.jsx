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
    const { profile, loading: profileLoading, error: profileError } = useProfile();
    console.log("profile",profile)
    const profileSecureImageUrl = useSecureImage(profile?.profileImageName);

  if (profileLoading ) {
    return <div className="loading-container">Loading your profile...</div>;
  }

  if (profileError) {
    return <div className="error-container">Failed to load profile data.</div>;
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
          />
        </div>
      </>
    );
  }

export default ConnectionsPage;