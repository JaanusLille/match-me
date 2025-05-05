import React, {useEffect, useState} from "react";
import ChatBox from "../components/UiComponents/ChatBox";
import './ChatPage.css'
import RecommendationGrid from "../components/ThreejsComponents/CombinedComponents/RecommendationGrid";


const ChatPage = () => {

    const [connections, setConnections] = useState([])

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
        <div className="frontpage-header2">
        <div className="header-content2">
        <h1 className="logo2">Match Me</h1>
        <div className="header-buttons-wrapper2">
        <div className="header-buttons2">
        <button className="header-btn2" onClick={() => setShowLogin(true)}>Your Profile</button>
        <button className="header-btn2" onClick={() => setShowLogin(true)}>Connections</button>
        <button className="header-btn2" onClick={() => setShowLogin(true)}>Chats</button>
            <button className="header-btn2" onClick={() => setShowLogin(true)}>Login out</button>
        </div>
        </div>
        </div>
        </div>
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

