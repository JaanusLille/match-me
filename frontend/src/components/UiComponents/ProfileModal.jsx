import React from "react";
import "./ProfileModal.css";
import { useSecureImage } from '../../hooks/useSecureImage';

const ProfileModal = ({user, onClose}) => {
    if (!user) return null;

    const profileSecureImageUrl = useSecureImage(user.profilePicture);
    console.log("modal image", user.profilePicture)
    console.log("user prop in modal:", user);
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
                    src={profileSecureImageUrl}
                    alt={user.name}
                    className="connections-tab-profile-modal-image"
                />  
                        <h2>{user.username}</h2>
                        <p><strong>Sex:</strong> {user.bio.gender}</p>
                        <p><strong>Age:</strong> {user.bio.age}</p>
                        <p><strong>Purpose:</strong> {user.bio.purpose}</p>
                        <p><strong>Nationality:</strong> {user.bio.nationality}</p>
                        <p><strong>Interests:</strong> {user.bio.interests.join(", ")}</p>
                        <p><strong>Personalities:</strong> {user.bio.personalities.join(", ")}</p>
                        <p><strong>🎯 Matching Interests:</strong> {user.bio.sharedInterests}</p>
                        <p><strong>💡 Matching Personalities:</strong> {user.bio.sharedPersonalities}</p>
                        <p><strong>🗺️ User Distance from your location in KMs:</strong> {user.bio.distance}</p>

                        <div className="connections-tab-profile-modal-actions">
                            <button className="connections-tab-match-button" onClick={handleMatch}>Match ✅</button>
                            <button className="connections-tab-reject-button" onClick={handleReject}>Reject ❌</button>
                        </div>
            </div>
        </div>
    )
}

export default ProfileModal;