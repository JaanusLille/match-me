import './PagesCSS/Pages2.css'
import './PagesCSS/headerCSS.css'
import ProfilePicture from '../components/UiComponents/ProfilePicture';
import ProfileDataBlock from '../components/UiComponents/ProfileDataBlock';
import { useEffect, useState } from 'react';


    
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

        <div className="frontpage-header">
            <div className="header-content">
            <div className="logo-container">
            <h1>Match ME</h1>
            </div>
            <div className="header-buttons">
        {/* Hamburger menu icon */}
        <div className="hamburger" onClick={() => setShowNavLinks(!showNavLinks)}>
            <span></span>
            <span></span>
            <span></span>
        </div>


        {user ? (
            <div className="user-info">
            <ProfilePicture imageUrl={user.profilePicture} size={40} />
            <span className="user-name">{user.name}</span>
            </div>
        ) : (
            <>
            <button className="header-btn" onClick={() => setShowRegister(true)}>Register</button>
            <button className="header-btn" onClick={() => setShowLogin(true)}>Login</button>
            </>
        )}
        </div>
            </div>
        </div>
        {showNavLinks && (
        <div className="nav-links-window">
            <ul>
            <li><a href="profile">Profile</a></li>
            <li><a href="chat">Chat</a></li>
            <li><a href="connections">Connections</a></li>
            <li><a href="loginout">Login out</a></li>
            </ul>
        </div>
        )}
            <div class="grid-container">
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
                <button className="dataBlock-btn2" onClick={handleChangeClick}>Edit Biography</button>
                </div> 
            </div>
            </div>
            </div>
            </>
        )
    }




export default ProfilePage2;