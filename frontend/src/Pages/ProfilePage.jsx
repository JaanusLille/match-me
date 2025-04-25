import './Pages.css'
import ProfilePicture from '../components/UiComponents/ProfilePicture';
import ProfileDataBlock from '../components/UiComponents/ProfileDataBlock';


    
    const ProfilePage = () => {
        const user = {
            name: "Mr. Uneven Odds",
            ProfilePicture: null,
            purposeOfUse: ["Relationship"],
            interests: ["Reading", "Dancing", "Yelling", "Music", "Being Scotish"],
            personalities: ["Happy", "Selfless", "Dull", "Insane", "Eccentric"],
            location: ["Some Wonderland, but not SCOTLAND!"],
            aboutMe: ["I am the King of Scotland"],
        };

        const handleChangeClick = () => {
            console.log("Change clicked!");
            // navigate to settings or open a modal
          };

        

        return (
            <>
            <div className="frontpage-header">
                <div className="header-content">
                <h1 className="logo">Match Me</h1>
                <div className="header-buttons-wrapper">
                <div className="header-buttons">
                <button className="header-btn" onClick={() => setShowLogin(true)}>Your Profile</button>
                <button className="header-btn" onClick={() => setShowLogin(true)}>Connections</button>
                <button className="header-btn" onClick={() => setShowLogin(true)}>Chats</button>
                    <button className="header-btn" onClick={() => setShowLogin(true)}>Login out</button>
                </div>
                </div>
                </div>
            </div>
            <div className='profile-header-grid'>
            <div className="profile-header">
            <h2>{user.name}</h2>
                <ProfilePicture imageUrl={user.ProfilePicture} size={120} />
            </div>
            <div className="profile-header">
                <ProfileDataBlock header="About Me" items={user.aboutMe} />
            </div>
            <div className="profile-header">
                <div className="button-wrapper">
                <button className="dataBlock-btn" onClick={handleChangeClick}>Edit Your Biography</button>
                </div> 
            </div>
            
            </div>
            <div className="profile-grid">
            <div className="profile-section">
                <ProfileDataBlock header="Purpose of Use" items={user.purposeOfUse} />
            </div>
            <div className="profile-section">
                <ProfileDataBlock header="Location" items={user.location} />
            </div>
            <div className="profile-section">
                <ProfileDataBlock header="Personalities" items={user.personalities} />
            </div>
            <div className="profile-section">
                <ProfileDataBlock header="Interests" items={user.interests} />
            </div>
            </div>
            </>
        )
    }




export default ProfilePage;