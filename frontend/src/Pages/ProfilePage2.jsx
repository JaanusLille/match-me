import './PagesCSS/Pages2.css'
import './PagesCSS/headerCSS.css'
import ProfilePicture from '../components/UiComponents/ProfilePicture';
import ProfileDataBlock from '../components/UiComponents/ProfileDataBlock';
import { useEffect, useState } from 'react';
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import Header from '../components/UiComponents/CombinedComponents/Header';
import { Link } from 'react-router-dom';


    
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
            <div className='profile-grid2'>
            <div className="profile-section2 profilePic">
            <h2>{user.name}</h2>
                <ProfilePicture imageUrl={user.ProfilePicture} size={120} />
            </div>
            <div className="profile-section2 aboutMe">
                <ProfileDataBlock header="About Me" items={user.aboutMe} />
            </div>

            
            <div className="profile-section2 pou">
                <ProfileDataBlock header="Purpose of Use" items={user.purposeOfUse} />
            </div>
            <div className="profile-section2 loc">
                <ProfileDataBlock header="Location" items={user.location} />
            </div>
            <div className="profile-section2 per">
                <ProfileDataBlock header="Personalities" items={user.personalities} />
            </div>
            <div className="profile-section2 int">
                <ProfileDataBlock header="Interests" items={user.interests} />
            </div>
            </div>
            <div className='button-container'>
            <div className="profile-section2 editButton">
            <div className="button-wrapper2">
                <Link to="/bio" className="dataBlock-btn2">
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