import React from "react";
import { useSecureImage } from "../../hooks/useSecureImage";

const ProfilePicture = ({imageUrl, altText = 'User profile picture', size = 100}) => {
    const style = {
        width: size,
        height: size,
        borderRadius: "50%",
        objectFit: "cover",
        backgroundColor: "grey",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        fontSize: size / 2,
        textAlign: "center",
        overflow: "hidden",

    };

    return (
        <div style={style}>
          {imageUrl ? (
            <img
              src={imageUrl}
              alt={altText}
              style={{ width: "100%", height: "100%", borderRadius: "50%" }}
            />
          ) : (
            <span role="img" aria-label="placeholder">
              👤
            </span>
          )}
        </div>
      );
    };

    export default ProfilePicture;