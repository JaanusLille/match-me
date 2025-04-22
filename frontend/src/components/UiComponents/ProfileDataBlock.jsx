import React from "react";  

const ProfileDataBlock = ({header = "Items:", items}) => {
    const parsedItems = Array.isArray(items)
    ? items.slice(0, 5)
    : typeof items === "string"
    ? [items]
    :[];

    if (parsedItems.length === 0) {
        return null;
    }

    return (
        <div style={{ marginBottom: "1rem" }}>
        <h4 style={{ marginBottom: "0.5rem" }}>{header}</h4>
        <ul style={{ paddingLeft: "1.2rem", margin: 0 }}>
          {parsedItems.map((item, index) => (
            <li key={index} style={{ lineHeight: "1.6" }}>
              {item}
            </li>
          ))}
        </ul>
      </div>
    );
  };

export default ProfileDataBlock