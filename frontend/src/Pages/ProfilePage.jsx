import './Pages.css'
import ProfilePicture from '../components/UiComponents/ProfilePicture';


    
    const ProfilePage = () => {
        const user = {
            name: "Mr.X",
            ProfilePicture: null,
        };

        return (
            <>
            <div className="frontpage-header">
                <div className="header-content">
                <h1 className="logo">Match Me</h1>
                <div className="header-buttons">
                    <button className="header-btn" onClick={() => setShowLogin(true)}>Login out</button>
                </div>
                </div>
            </div>
            <div>
          <h2>{user.name}'s Profile</h2>
          <ProfilePicture imageUrl={user.profilePicture} size={120} />
        </div>
            </>
        )
    }




export default ProfilePage;