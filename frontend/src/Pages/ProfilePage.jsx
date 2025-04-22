import './Pages.css'
import ProfilePicture from '../components/UiComponents/ProfilePicture';
import ProfileDataBlock from '../components/UiComponents/ProfileDataBlock';


    
    const ProfilePage = () => {
        const user = {
            name: "Mr.X",
            ProfilePicture: null,
            purposeOfUse: ["Relationship"],
            interests: ["Reading", "Hiking", "Gaming", "Music", "Photography"],
            personalities: ["Happy :)", "Less Happier", "OK", "Sad", "Very F Sad :("],
            location: ["Some Wonderland"],
        };

        

        return (
            <>
            <div className="frontpage-header">
                <div className="header-content">
                <h1 className="logo">Match Me</h1>
                <div className="header-buttons">
                <button className="header-btn" onClick={() => setShowLogin(true)}>Your Profile</button>
                <button className="header-btn" onClick={() => setShowLogin(true)}>Connections</button>
                <button className="header-btn" onClick={() => setShowLogin(true)}>Chats</button>
                    <button className="header-btn" onClick={() => setShowLogin(true)}>Login out</button>
                </div>
                </div>
            </div>
            <div>
          <h2>{user.name}'s Profile</h2>
          <ProfilePicture imageUrl={user.profilePicture} size={120} />
        </div>
        <div>
            <ProfileDataBlock header="Your Purpose of Use:" items={user.purposeOfUse} />
        </div>
        <div>
            <ProfileDataBlock header="Your Interests:" items={user.interests} />
        </div>
        <div>
            <ProfileDataBlock header="Your Personalities(mood actually):" items={user.personalities} />
        </div>
        <div>
            <ProfileDataBlock header="Your Location:" items={user.location} />
        </div>
            </>
        )
    }




export default ProfilePage;