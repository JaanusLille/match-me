import React, {useEffect, useState} from "react";
import ChatBox from "../components/UiComponents/ChatBox";
import './PagesCSS/ChatPage.css';
import RecommendationGrid from "../components/UiComponents/CombinedComponents/ChatUsersGrid";
import Header from "../components/UiComponents/CombinedComponents/Header";
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import api from "../api/api";



const ChatPage = () => {

    const [connections, setConnections] = useState([])
    const [messages, setMessages] = useState([]);
    const [unreadCounts, setUnreadCounts] = useState({});
    const [activeChatUser, setActiveChatUser] = useState(null);
    const [showNavLinks, setShowNavLinks] = useState(false);

  const openChatWith = (userId) => {
    setActiveChatUser(userId);

    setMessages(prev =>
      prev.map(msg =>
        msg.sender === userId ? { ...msg, read: true } : msg
      )
    );

    setUnreadCounts(prev => {
      const newCounts = { ...prev };
      delete newCounts[userId];
      return newCounts;
    });
  };

  const receiveMessage = (fromUser, text) => {
    const timestamp = new Date();

    setMessages(prev => [
      ...prev,
      { sender: fromUser, text, timestamp, read: activeChatUser === fromUser }
    ]);

    if (activeChatUser !== fromUser) {
      setUnreadCounts(prev => ({
        ...prev,
        [fromUser]: (prev[fromUser] || 0) + 1
      }));
    }
  };

  const sendMessage = (text) => {
    const timestamp = new Date();
    setMessages(prev => [
      ...prev,
      { sender: "me", text, timestamp, read: true }
    ]);

    // Simulate bot reply
    setTimeout(() => {
      receiveMessage(activeChatUser, "Auto-reply from bot.");
    }, 1000);
  };

  const filteredMessages = messages.filter(
    m => m.sender === activeChatUser || m.sender === "me"
  );

    //removed later after connecting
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
      <Header user={{ name: "Mr. Workaholic" }} onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
      {showNavLinks && (<NavLinksWindow />)}

      <div className="page-grid">
        <aside className="sidebar">
          <RecommendationGrid
            recommendations={recommendations}
            unreadCounts={unreadCounts}
            activeUserId={activeChatUser}
            onUserClick={openChatWith}
          />
        </aside>
        <main>
          <ChatBox
            messages={filteredMessages}
            onSendMessage={sendMessage}
            activeChatUser={activeChatUser}
          />
        </main>
      </div>
    </>
  );
    }


export default ChatPage;

// async function getCombinedRecommendations(data) {
//   const recommendationIds = await api.fetchRecommendations(data);

//   const combinedData = await Promise.all(
//     recommendationIds.map(async (userId) => {
//       const [user, bio, profile] = await Promise.all([
//         api.fetchUserById(userId),
//         api.fetchUserBioById(userId),
//         api.fetchUserProfileById(userId),
//       ]);

//       return {
//         id: userId,
//         name: user.name,
//         profilePicture: profile?.pictureUrl || null,
//         profile: profile?.aboutMe || '',
//         bio: {
//           purposeOfUse: bio?.purposeOfUse || '',
//           personality: bio?.personality || [],
//           interests: bio?.interests || [],
//           location: bio?.location || ''
//         }
//       };
//     })
//   );

//   return combinedData;
// }