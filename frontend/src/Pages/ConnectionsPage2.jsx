import React, { useCallback, useEffect, useState } from "react";  

import './PagesCSS/Pages2.css'
import './PagesCSS/Pages.css'

import Header from "../components/UiComponents/CombinedComponents/Header";
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import DashBoard from "../components/UiComponents/CombinedComponents/DashBoard";
import {useRecommendations} from '../hooks/useRecommendations';
import useProfile from '../hooks/useProfile';
import { useSecureImage } from '../hooks/useSecureImage';


const ConnectionsPage = () => {

   
    const [showNavLinks, setShowNavLinks] = useState(false);
    const { recommendations, loading, error } = useRecommendations();
    const { profile, loading: profileLoading, error: profileError } = useProfile();
    console.log("profile",profile)
    const profileSecureImageUrl = useSecureImage(profile?.profileImageName);

    // Show loading state
  if (loading || profileLoading) {
    return (
      <div className="loading-container">
        <p>Loading your connections...</p>
      </div>
    );
  }

  // Show error state
  if (error || profileError) {
    return (
      <div className="error-container">
        <p>Failed to load data. Please try again later.</p>
      </div>
    );
  }

  
  console.log(`Fetched algorithm users ids and data: `, recommendations)

  const pendingUsersList = [
      {
    id: 1,
    username: "Jill",
    profilePicture: "",
    bio: {
      genderId: 1,
      age: 26,
      purpose: "Networking",
      location: "New York",
      interests: ["Music", "Travel", "Tech", "Cooking", "Books"],
      personalities: ["Introvert", "Empathetic", "Thinker", "Creative", "Logical"],
      matchingInterests: 3,
      matchingPersonalities: 2,
    },
  }
  ];
  const incomingUsersList = [
      {
    id: 1,
    username: "Rosfield",
    profilePicture: "",
    bio: {
      genderId: 1,
      age: 26,
      purpose: "Networking",
      location: "New York",
      interests: ["Music", "Travel", "Tech", "Cooking", "Books"],
      personalities: ["Introvert", "Empathetic", "Thinker", "Creative", "Logical"],
      matchingInterests: 3,
      matchingPersonalities: 2,
    },
  }
  ];

const matchedUsersList = [
  { id: 1, name: "Alice Johnsonn", profilePicture: "" },
  { id: 2, name: "Bob Smith", profilePicture: "" }, // No picture
  { id: 3, name: "Charlie Brown", profilePicture: "" },
  { id: 4, name: "Diana Prince", profilePicture: "" },
  { id: 5, name: "Ethan Hunt", profilePicture: "" }, // No picture
  { id: 6, name: "Fiona Gallagher", profilePicture: "" },
  { id: 7, name: "George Martin", profilePicture: "" },
  { id: 8, name: "Hannah Baker", profilePicture: "" }, // No picture
  { id: 9, name: "Isaac Newton", profilePicture: "" },
  { id: 10, name: "Julia Roberts", profilePicture: "" },
  { id: 11, name: "Kevin Hart", profilePicture: "" }, // No picture
  { id: 12, name: "Laura Palmer", profilePicture: "" },
  { id: 13, name: "Michael Scott", profilePicture: "" },
  { id: 14, name: "Nancy Drew", profilePicture: "" },
  { id: 15, name: "Oscar Wilde", profilePicture: "" }, // No picture
  { id: 16, name: "Pam Beesly", profilePicture: "" },
  { id: 17, name: "Quentin Tarantino", profilePicture: "" },
  { id: 18, name: "Rachel Green", profilePicture: "" }, // No picture
  { id: 19, name: "Steve Rogers", profilePicture: "" },
  { id: 20, name: "Tony Stark", profilePicture: "" },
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
            pendingUsersList={pendingUsersList}
            incomingUsersList={incomingUsersList} 
          />
        </div>
      </>
    );
  }

export default ConnectionsPage;