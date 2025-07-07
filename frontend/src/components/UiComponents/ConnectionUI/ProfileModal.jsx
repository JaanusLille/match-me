import React from "react";
import "./ProfileModal.css";
import { useSecureImage } from '../../../hooks/useSecureImage';
import api from '../../../api/api';
import ChatTab from "./ChatTab";
import { useStomp } from './StompProvider';




const ProfileModal = ({user, onClose, classPrefix, onUserRemoved}) => {
    if (!user) return null;

    const { sendConnectionStatusUpdate } = useStomp();
    const profileSecureImageUrl = useSecureImage(user.profilePicture);

        const handleMatch = async () => {
            try {
                if (isIncomingTab) {
                    await api.acceptConnection(user.id);
                    console.log("Accepted connection from", user.username);
                } else {
                    await api.createConnection(user.id);
                    console.log("Matched with", user.username);
                }
                onUserRemoved?.(user.id);
            } catch (error) {
                console.error("Error accepting(matching) connection:", error.message);
            }finally {
                onClose();
            }
        };

        const handleReject = async () => {
            try {if (isPendingTab) {
                    await api.deleteConnection(user.id);
                    console.log("Canceled pending connection to ", user.username);
                } else if(isIncomingTab ) {
                    await api.rejectConnection(user.id);
                    console.log("Rejected incoming connection from ", user.username);
                } else if(isChatTab) {
                    await api.rejectConnection(user.id);
                    console.log("Deleted connection with ", user.username);
                } else {
                    await api.rejectConnection(user.id);
                    console.log("Blocked reccommended user ", user.username);
                }
                if(!isChatTab){
                onUserRemoved?.(user.id);
                }
            } catch (error) {
                console.error("Error rejecting(blocking) connection:", error.message);
            } finally {
                onClose();
            }
        };

        const handleBlock = async () => {
            console.log("user.id:", user.id);
            console.log("user.friendId:", user.friendId);
            try {if (isChatTab && !isBlockedByMe) {
                    await api.blockConnection(user.friendId);
                    console.log("Blocked user connection with ", user.username);
                    console.log("Sending connection status update:", user.myId, user.friendId);
                    sendConnectionStatusUpdate(user.myId, user.friendId);
                
                }else{
                    await api.unblockConnection(user.friendId);
                    console.log("Unblocked user connection with ", user.username);
                    console.log("Sending connection status update:", user.myId, user.friendId);
                    sendConnectionStatusUpdate(user.myId, user.friendId);
                }
            } catch (error) {
                console.log("User id for deletion: ",user.username)
                console.error("Error deleting connection:", error.message);
            } finally {
                onClose();
            }
        };

        const isIncomingTab = classPrefix === "incoming-connections-tab";
        const isPendingTab = classPrefix === "pending-connections-tab";
        const isChatTab = classPrefix === "chat-tab"; //also includes about-me for user profile in chat

        const isBlockedByMe = user.receiverStatus === "BLOCKED";


    
        //connections tab profile modal is used on all 4 tabs now. So tabs should be changed to page for clarity
    return (
        <div className="connections-tab-profile-modal-overlay" onClick={onClose}>
            <div className="connections-tab-profile-modal-content" onClick={(e)=> e.stopPropagation()}>
                <button className="connections-tab-profile-modal-close" onClick={onClose}>×</button>
                    <div className="connections-tab-profile-modal-image-container">
                    <img
                        src={profileSecureImageUrl}
                        alt={user.name}
                        className="connections-tab-profile-modal-image"
                    />
                        {isChatTab && (
                            <div className="connections-tab-profile-about-me">
                                <h3>About Me</h3>
                                <p>{user.aboutMe || "No description provided."}</p>
                            </div>
                        )}
                    </div>
                        <h2>{user.username}</h2>
                        <p><strong>Sex:</strong> {user.bio.gender}</p>
                        <p><strong>Age:</strong> {user.bio.age}</p>
                        <p><strong>Purpose:</strong> {user.bio.purpose}</p>
                        <p><strong>Nationality:</strong> {user.bio.nationality}</p>
                        <p><strong>Interests:</strong> {user.bio.interests.join(", ")}</p>
                        <p><strong>Personalities:</strong> {user.bio.personalities.join(", ")}</p>
                        <p><strong>🎯 Matching Interests:</strong> {user.bio.sharedInterests}</p>
                        <p><strong>💡 Matching Personalities:</strong> {user.bio.sharedPersonalities}</p>
                        <p><strong>🗺️ Distance from your location in KMs:</strong> {user.bio.distance}</p>
                        <p><strong>{"⭐".repeat(user.bio.score > 9 ? 3 : user.bio.score > 4 ? 2 : 1)} Matching score:</strong> {user.bio.score}.</p>

                        <div className="connections-tab-profile-modal-actions">
                        {!isPendingTab && !isChatTab && (
                        <button className="connections-tab-match-button" onClick={handleMatch}>
                        Match ✅
                        </button>
                        )}
                        
                       <button className="connections-tab-reject-button" onClick={handleBlock}>
                        {isChatTab ? (isBlockedByMe ? "Unblock 🔓" : "Block ❌") : isPendingTab ? "Cancel ❌" : "Reject ❌"}
                        </button>
                        {isChatTab && (
                            <button
                                className="connections-tab-delete-button"
                                onClick={handleReject}
                            >
                                Delete 🗑️
                            </button>
                        )}
                        
                        </div>
            </div>
        </div>
    )
}

export default ProfileModal;