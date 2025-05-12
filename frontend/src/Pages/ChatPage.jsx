import React, {useEffect, useState} from "react";
import ChatBox from "../components/UiComponents/ChatBox";
import './PagesCSS/ChatPage.css';
import RecommendationGrid from "../components/UiComponents/CombinedComponents/RecommendationGrid";
import Header from "../components/UiComponents/CombinedComponents/Header";
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';


const ChatPage = () => {

    const [connections, setConnections] = useState([])
    const [showNavLinks, setShowNavLinks] = useState(false);
    const user = {
        name: "Mr. X",
        ProfilePicture: null,
        purposeOfUse: ["Work"],
        interests: ["Reading", "Dancing", "Yelling", "Music", "Being Scotish"],
        personalities: ["Happy", "Selfless", "Dull", "Insane", "Eccentric"],
        location: ["Some Wonderland, but not SCOTLAND!"],
        aboutMe: ["I am the King of Scotland"],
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

    return (
        <>
         <Header user ={user}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
        <div className="page-grid">
            <div>
            <RecommendationGrid recommendations={recommendations} />
            </div>
        <div>
            <ChatBox></ChatBox>
        </div>
        </div>
   
        
        </>
      );
    }

export default ChatPage;

