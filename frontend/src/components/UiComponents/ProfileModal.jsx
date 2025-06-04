import React from "react";
import "./ProfileModal.css";

const ProfileModal = ({user, onClose}) => {
    if (!user) return null;

        const handleMatch = () => {
        console.log("Matched with:", user.name);
        onClose();
    };

    const handleReject = () => {
        console.log("Rejected:", user.name);
        onClose();
    };

    return (
        <div className="connections-tab-profile-modal-overlay" onClick={onClose}>
            <div className="connections-tab-profile-modal-content" onClick={(e)=> e.stopPropagation()}>
                <button className="connections-tab-profile-modal-close" onClick={onClose}>×</button>
                <img
                    src={user.profilePicture || "https://via.placeholder.com/300"}
                    alt={user.name}
                    className="connections-tab-profile-modal-image"
                />  
                        <h2>{user.name}</h2>
                        <p><strong>Sex:</strong> {user.bio.sex}</p>
                        <p><strong>Age:</strong> {user.bio.age}</p>
                        <p><strong>Purpose:</strong> {user.bio.purpose}</p>
                        <p><strong>Location:</strong> {user.bio.location}</p>
                        <p><strong>Interests:</strong> {user.bio.interests.join(", ")}</p>
                        <p><strong>Personalities:</strong> {user.bio.personalities.join(", ")}</p>
                        <p><strong>🎯 Matching Interests:</strong> {user.bio.matchingInterests}</p>
                        <p><strong>💡 Matching Personalities:</strong> {user.bio.matchingPersonalities}</p>

                        <div className="connections-tab-profile-modal-actions">
                            <button className="connections-tab-match-button" onClick={handleMatch}>Match ✅</button>
                            <button className="connections-tab-reject-button" onClick={handleReject}>Reject ❌</button>
                        </div>
            </div>
        </div>
    )
}

export default ProfileModal;