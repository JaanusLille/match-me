import React, {useEffect, useState} from "react";
import ChatBox from "../components/UiComponents/ChatBox";
import './PagesCSS/ChatPage.css';
import RecommendationGrid from "../components/UiComponents/CombinedComponents/RecommendationGrid";
import Header from "../components/UiComponents/CombinedComponents/Header";
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import { fetchRecommendations, fetchUserById, fetchUserBioById, fetchUserProfileById} from "../api/api";



const ChatPage = () => {

    const [connections, setConnections] = useState([])
    const [showNavLinks, setShowNavLinks] = useState(false);
    const user = {
        name: "Mr. Workaholic",
        ProfilePicture: null,
        purposeOfUse: ["Work"],
        interests: ["Working", "Dancing", "Working", "Music", "Working"],
        personalities: ["Happy", "Selfless", "Dull", "Insane", "Eccentric"],
        location: ["Persons current location"],
        aboutMe: ["Something about the person"],
    };

    const recommendations = [
        { id: 1, name: "Alice Johnson", profilePicture: "" },
        { id: 2, name: "Bob Smith", profilePicture: "" }, // No picture
        { id: 3, name: "Charlie Brown", profilePicture: "" },
        { id: 4, name: "Diana Prince", profilePicture: "" },
        { id: 5, name: "Ethan Hunt", profilePicture: "" }, // No picture
        { id: 6, name: "Fiona Gallagher", profilePicture: "" },
        { id: 7, name: "George Martin", profilePicture: "" },
        { id: 8, name: "Hannah Baker", profilePicture: "" }, // No picture
        { id: 9, name: "Isaac Newton", profilePicture: "" },
        { id: 10, name: "Julia Roberts", profilePicture: "" },
      ];

    let userId = null;

    let userIdBio = null;

    return (
        <>
         <Header user ={user}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
        <div className="page-grid">
            <div>
                    <aside className="sidebar">
          <RecommendationGrid recommendations={recommendations} />
        </aside>
            </div>
        <div>
            <ChatBox></ChatBox>
        </div>
        </div>
   
        
        </>
      );
    }


export default ChatPage;

async function getCombinedRecommendations(data) {
  const recommendationIds = await fetchRecommendations(data);

  const combinedData = await Promise.all(
    recommendationIds.map(async (userId) => {
      const [user, bio, profile] = await Promise.all([
        fetchUserById(userId),
        fetchUserBioById(userId),
        fetchUserProfileById(userId),
      ]);

      return {
        id: userId,
        name: user.name,
        profilePicture: profile?.pictureUrl || null,
        profile: profile?.aboutMe || '',
        bio: {
          purposeOfUse: bio?.purposeOfUse || '',
          personality: bio?.personality || [],
          interests: bio?.interests || [],
          location: bio?.location || ''
        }
      };
    })
  );

  return combinedData;
}