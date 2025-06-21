import React, { useCallback, useEffect, useState } from "react";  
import ProfilePicture from "../components/UiComponents/ProfilePicture";
import ProfileDataBlock from "../components/UiComponents/ProfileDataBlock";
import './PagesCSS/Pages2.css'
import './PagesCSS/Pages.css'
import RecommendationGrid from "../components/UiComponents/CombinedComponents/RecommendationGrid";
import Header from "../components/UiComponents/CombinedComponents/Header";
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import ProfilePictureDataBlock from "../components/UiComponents/ProfilePictureDataBlock";


const ConnectionsPage = () => {

    const [connections, setConnections] = useState([])
    const [loading, setLoading] =useState(true)
    const [showNavLinks, setShowNavLinks] = useState(false);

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

    const user = {
      name: "Person from ID",
      ProfilePicture: null,
      purposeOfUse: ["Relationship"],
      interests: ["Dancing", "Dancing", "Dancing", "Dancing", "Dancing"],
      personalities: ["Happy", "Happy", "Happy", "Happy", "Eccentric"],
      location: ["Unknown"],
      aboutMe: ["Unknown"],
  };
 
    //     const fetchConnections = useCallback (async (needed = 10) => {
    //       setLoading(true);
    //       try {
    //             const ids = await fetch("/recommendations").then((res) => res.json());

    //         const limitedIds = ids.slice(0, needed);

    //         const profiles = await Promise.all(
    //           limitedIds,map(async (id) => {
    //             const [user, bio] = await Promise.all([
    //               fetch(`/users/${id}`).then((res) => res.jsonn()),
    //               fetch(`/users/${id}/bio`).then((res) => res.json()),
    //             ]);
    //             return {id, ...user, bio};
    //           })
    //         );

    //         setConnections((prev) => [...prev, ...profiles]);
    //       } catch (err) {
    //         console.error("Error fetching connections", err);
    //       } finally {
    //         setLoading(false);
    //       }
    //       }, []);

    //       useEffect(() => {
    //         fetchConnections();
    //       }, [fetchConnections]);

    //       const handleAcceptOrReject = (id) => {
    //         setConnections((prev) => {
    //           const updated = prev.filter((conn) => conn.id !== id);
    //           if(updated.length < 10) {
    //             fetchConnections(10 - updated.length);
    //           }
    //           return updated;
    //         });
    //       };


    // if (loading) return <p>Loading connections...</p>;
    // if (connections.length === 0) return <p>You have no connections yet.</p>;
  
    return (
      <>
      <Header user ={user}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
      <div>
        {/* <h2>Your Possible Connections</h2> */}
        <div style={{ display: "grid", gap: "1rem" }}>
          {connections.map((user) => (
            <div
              key={user.id}
              style={{
                border: "1px solid #ccc",
                borderRadius: "8px",
                padding: "1rem",
                display: "flex",
                alignItems: "center",
                gap: "1rem",
              }}
            >
              <ProfilePicture imageUrl={user.profilePicture} size={64} />
              <div>
                <strong>{user.name}</strong>
                <ProfileDataBlock header="Interests:" items={user.bio.interests} />
              </div>
            </div>
          ))}
        </div>
      </div>

      <div className="main-container">
        <aside className="sidebar">
          <RecommendationGrid recommendations={recommendations} />
        </aside>

        <div className="profile-content">
          <div className="profile-grid">
            <div className="profile-section profilePic">
              <ProfilePictureDataBlock imageUrl={user.ProfilePicture} size={240} user={user.name} />
            </div>
            <div className="profile-section aboutMe">
              <ProfileDataBlock header="About Me" items={user.aboutMe} />
            </div>
            <div className="profile-section pou">
              <ProfileDataBlock header="Purpose of Use" items={user.purposeOfUse} />
            </div>
            <div className="profile-section loc">
              <ProfileDataBlock header="Location" items={user.location} />
            </div>
            <div className="profile-section per">
              <ProfileDataBlock header="Personalities" items={user.personalities} />
            </div>
            <div className="profile-section int">
              <ProfileDataBlock header="Interests" items={user.interests} />
            </div>
          </div>
        </div>
      </div>
      
      </>
    );
  }

export default ConnectionsPage;