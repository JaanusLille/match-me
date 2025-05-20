import './PagesCSS/Pages.css'

import ProfilePicture from '../components/UiComponents/ProfilePicture';
import ProfileDataBlock from '../components/UiComponents/ProfileDataBlock';
import { useEffect, useState } from 'react';
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import Header from '../components/UiComponents/CombinedComponents/Header';
import { Link } from 'react-router-dom';
import ProfilePictureDataBlock from '../components/UiComponents/ProfilePictureDataBlock';


    
    const ProfilePage2 = () => {
        const user = {
            name: "Mr. X",
            ProfilePicture: null,
            purposeOfUse: ["Work"],
            interests: ["Reading", "Dancing", "Yelling", "Music", "Being Scotish"],
            personalities: ["Happy", "Selfless", "Dull", "Insane", "Eccentric"],
            location: ["Some Wonderland, but not SCOTLAND!"],
            aboutMe: ["I am the King of Scotland"],
        };

         const [showNavLinks, setShowNavLinks] = useState(false);
        const handleChangeClick = () => {
            console.log("Change clicked!");
            // navigate to settings or open a modal
          };

        

        return (
            <>

        <Header user ={user}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
            <div className="grid-container">
            <div className='profile-grid'>
            <div className="profile-section profilePic">
                <ProfilePictureDataBlock imageUrl={user.ProfilePicture} size={240} user = {user.name} />
            </div>
            <div className="profile-section aboutMe">
                <ProfileDataBlock header="About Me" items={user.aboutMe} />
            </div>

            
            <div className="profile-section pou">
                <ProfileDataBlock header="Purpose of Use" items={user.purposeOfUse} />
            </div>
            <div className="profile-section loc">
                <ProfileDataBlock header="Location" items={user.location} />
            </div>
            <div className="profile-section per">
                <ProfileDataBlock header="Personalities" items={user.personalities} />
            </div>
            <div className="profile-section int">
                <ProfileDataBlock header="Interests" items={user.interests} />
            </div>
            </div>
            <div className='button-container'>
            <div className="profile-section editButton">
            <div className="button-wrapper">
                <Link to="/bio" className="dataBlock-btn">
                    Edit Biography
                </Link>
                </div>
            </div>
            </div>
            </div>
            </>
        )
    }




export default ProfilePage2;