import React from "react";  

const ProfileDataBlock = ({header = "", items}) => {
  const parsedItems = Array.isArray(items)
    ? items.filter(item => item && item.trim() !== '').slice(0, 5)
    : typeof items === "string" && items.trim() !== ""
    ? [items]
    : [];

  if (!header && parsedItems.length === 0) {
    return null;
  }

    return (
      <div style={{ marginBottom: "1rem", textAlign: "center" }}>
      {header && (
        <h4 style={{ marginBottom: "0.75rem", textAlign: "center" }}>{header}</h4>
      )}

        {parsedItems.length > 0 && (
          <ul style={{ paddingLeft: "1.2rem", margin: 0 }}>
            {parsedItems.map((item, index) => (
              <li key={index} style={{ lineHeight: "1.6" }}>
                {item}
              </li>
            ))}
          </ul>
        )}
      </div>
    );
  };

export default ProfileDataBlock