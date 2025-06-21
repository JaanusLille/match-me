import React from "react";
import './ProfileDataBlock.css';

const ProfileDataBlock = ({ header = "", items }) => {
  const parsedItems = Array.isArray(items)
    ? items.filter(item => item && item.trim() !== '').slice(0, 5)
    : typeof items === "string" && items.trim() !== ""
    ? [items]
    : [];

  if (!header && parsedItems.length === 0) {
    return null;
  }

  return (
    <div className="profile-data-block">
      {header && (
        <h4 className="profile-data-block-header">{header}</h4>
      )}

      {parsedItems.length > 0 && (
        <ul className="profile-data-block-list">
         {parsedItems.map((item, index) => {
          const isSingleString = typeof items === "string";
          const itemClass = isSingleString
            ? "profile-data-block-item profile-data-block-item--single"
            : "profile-data-block-item";

          return (
            <li key={index} className={itemClass}>
              {item}
            </li>
          );
        })}
        </ul>
      )}
    </div>
  );
};

export default ProfileDataBlock;