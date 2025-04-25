import './Pages2.css'
import ProfilePicture from '../components/UiComponents/ProfilePicture';
import ProfileDataBlock from '../components/UiComponents/ProfileDataBlock';


    
    const ProfilePage2 = () => {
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
            <div className="frontpage-header2">
                <div className="header-content2">
                <h1 className="logo2">Match Me</h1>
                <div className="header-buttons-wrapper2">
                <div className="header-buttons2">
                <button className="header-btn2" onClick={() => setShowLogin(true)}>Your Profile</button>
                <button className="header-btn2" onClick={() => setShowLogin(true)}>Connections</button>
                <button className="header-btn2" onClick={() => setShowLogin(true)}>Chats</button>
                    <button className="header-btn2" onClick={() => setShowLogin(true)}>Login out</button>
                </div>
                </div>
                </div>
            </div>
            <div className='profile-header-grid2'>
            <div className="profile-header2">
            <h2>{user.name}</h2>
                <ProfilePicture imageUrl={user.ProfilePicture} size={120} />
            </div>
            <div className="profile-header2">
                <ProfileDataBlock header="About Me" items={user.aboutMe} />
            </div>
            <div className="profile-header2">
                <div className="button-wrapper2">
                <button className="dataBlock-btn2" onClick={handleChangeClick}>Edit Your Biography</button>
                </div> 
            </div>
            
            </div>
            <div className="profile-grid2">
            <div className="profile-section2">
                <ProfileDataBlock header="Purpose of Use" items={user.purposeOfUse} />
            </div>
            <div className="profile-section2">
                <ProfileDataBlock header="Location" items={user.location} />
            </div>
            <div className="profile-section2">
                <ProfileDataBlock header="Personalities" items={user.personalities} />
            </div>
            <div className="profile-section2">
                <ProfileDataBlock header="Interests" items={user.interests} />
            </div>
            </div>
            </>
        )
    }




export default ProfilePage2;