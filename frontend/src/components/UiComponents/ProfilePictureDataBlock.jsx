import React from "react";
import './ProfilePictureDataBlock.css'
import { useSecureImage } from "../../hooks/useSecureImage";

const ProfilePictureDataBlock = ({ imageUrl, altText = 'User profile picture', size = 100, user = "Error" }) => {
    const secureImageUrl = useSecureImage(imageUrl);

    return (
        <div className="profile-pic-data-block">
            <h2 className="profile-username">{user}</h2>
            {imageUrl ? (
                <img
                    src={secureImageUrl}
                    alt={altText}
                    className="profile-picture"
                />
            ) : (
                <span role="img" aria-label="placeholder">
                    👤
                </span>
            )}
        </div>
    );
};

    export default ProfilePictureDataBlock;