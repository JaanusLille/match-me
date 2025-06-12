import React, { useState } from "react";
import ProfileModal from "./ProfileModal";

const UserGrid = ({ users = [], classPrefix }) => {
  const [selectedUser, setSelectedUser] = useState(null);

  return (
    <div className={`${classPrefix}-container`}>
      <div className={`${classPrefix}-grid-container`}>
        {users.map((user) => (
          <div
            key={user.id}
            className={`${classPrefix}-profile-card`}
            onClick={() => setSelectedUser(user)}
          >
            <h2 className={`${classPrefix}-profile-name`}>{user.name}</h2>
            <p>{user.bio.sex}, {user.bio.age}</p>
            <p>Purpose: {user.bio.purpose}</p>
            <p>Location: {user.bio.location}</p>
            <p className={`${classPrefix}-match-info`}>
              🎯 {user.bio.matchingInterests} matching interests
            </p>
            <p className={`${classPrefix}-match-info`}>
              💡 {user.bio.matchingPersonalities} matching personalities
            </p>
          </div>
        ))}
      </div>

      <ProfileModal user={selectedUser} onClose={() => setSelectedUser(null)} />
    </div>
  );
};

export default UserGrid;