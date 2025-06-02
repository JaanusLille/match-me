import React, { useCallback, useEffect, useState } from "react";  
import React, { useCallback, useEffect, useState } from "react";  
import ProfilePicture from "../components/UiComponents/ProfilePicture";
import ProfileDataBlock from "../components/UiComponents/ProfileDataBlock";
import './Pages2.css'
import RecommendationGrid from "../components/ThreejsComponents/CombinedComponents/RecommendationGrid";

const ConnectionsPage = () => {


    const [connections, setConnections] = useState([])
    const [loading, setLoading] =useState(true)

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

      <div>
        {/* <h2>Your Possible Connections</h2> */}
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

      <div className="grid-container">
        <div className="ids-container">
          <RecommendationGrid recommendations={recommendations} />
          <div class="x-buttons-grid">
            <button>X</button>
            <button>X</button>
            <button>X</button>
            <button>X</button>
            <button>X</button>
            <button>X</button>
            <button>X</button>
            <button>X</button>
            <button>X</button>
            <button>X</button>
          </div>
        </div>



            <div className='profile-grid2'>
            <div className="profile-section2 profilePic">
            <h2>{user.name}</h2>
                <ProfilePicture imageUrl={user.ProfilePicture} size={120} />
            </div>
            <div className="profile-section2 aboutMe">
                <ProfileDataBlock header="About Me" items={user.aboutMe} />
            </div>

            
            <div className="profile-section2 pou">
                <ProfileDataBlock header="Purpose of Use" items={user.purposeOfUse} />
            </div>
            <div className="profile-section2 loc">
                <ProfileDataBlock header="Location" items={user.location} />
            </div>
            <div className="profile-section2 per">
                <ProfileDataBlock header="Personalities" items={user.personalities} />
            </div>
            <div className="profile-section2 int">
                <ProfileDataBlock header="Interests" items={user.interests} />
            </div>
            </div>
            </div>
      
      </>
    );
  }
  }

export default ConnectionsPage;
export default ConnectionsPage;