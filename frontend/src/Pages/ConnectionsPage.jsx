import React, { useEffect, useState } from "react";  
import ProfilePicture from "../components/UiComponents/ProfilePicture";
import ProfileDataBlock from "../components/UiComponents/ProfileDataBlock";

const ConnectionsPage = () => {
    const [connections, setConnections] = useState([])
    const [loading, setLoading] =useState(true)

    useEffect(() => {
        const fetchConnections = async () => {
            try {
                const ids = await fetch("/connections").then((res) => res.json());

                const profiles = await Promise.all(ids.map(async (id) => {
                    const [user, bio] = await Promise.all([
                        fetch(`/users/${id}`).then((res) => res.json()),
                        fetch(`/users/${id}/bio`).then((res) => res.json()),
                    ]);
                    return { id, ...user, bio }
                })
            );

                setConnections(profiles);
            } catch (err) {
                console.error("Error fetching connections:", err);
            } finally {
            setLoading(false);
            }
        };

        fetchConnections();
    }, []);


    if (loading) return <p>Loading connections...</p>;

    if (connections.length === 0) return <p>You have no connections yet.</p>;
  
    return (
      <div>
        <h2>Your Connections</h2>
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
    );
  };

export default ConnectionsPage