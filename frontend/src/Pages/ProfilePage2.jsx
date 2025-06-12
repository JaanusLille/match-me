import './PagesCSS/Pages.css'

import ProfilePicture from '../components/UiComponents/ProfilePicture';
import ProfileDataBlock from '../components/UiComponents/ProfileDataBlock';
import { useEffect, useState } from 'react';
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import Header from '../components/UiComponents/CombinedComponents/Header';
import { useNavigate } from 'react-router-dom';
import ProfilePictureDataBlock from '../components/UiComponents/ProfilePictureDataBlock';
import './PagesCSS/ProfilePage.css'
import Button from '../components/UiComponents/Button';


    
    const ProfilePage2 = () => {
    const user = {
        name: "Mr. Workaholic",
        age: '19',
        gender: 'male',
        ProfilePicture: null,
        purposeOfUse: ["Work"],
        interests: ["Working", "Sleeping", "Working", "Music", "Working"],
        personalities: ["Happy", "Selfless", "Dull", "Helpful", "Eccentric"],
        nationality: ["Danish"],
        aboutMe: ["I like to work!"],
    };

         const [showNavLinks, setShowNavLinks] = useState(false);
        const handleChangeClick = () => {
            console.log("Change clicked!");
            // navigate to settings or open a modal
          };

            const navigate = useNavigate();

            const handleEdit = () => {
                navigate('/bio');
            };

        

        return (
            <>

        <Header user ={user}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
            <div className="grid-container">
                <div className='grid-container-wrapper'>
                <div className='profile-grid'>
                    <div className="profile-section profilePic">
                        <ProfilePictureDataBlock imageUrl={user.ProfilePicture} size={240} user = {user.name} />
                    </div>
                    <div className="profile-section age">
                        <ProfileDataBlock header="Age" items={user.age} />
                    </div>
                    <div className="profile-section gen">
                        <ProfileDataBlock header="Gender" items={user.gender} />
                    </div>
                    <div className="profile-section pou">
                        <ProfileDataBlock header="Purpose of Use" items={user.purposeOfUse} />
                    </div>
                    <div className="profile-section nat">
                        <ProfileDataBlock header="Nationality" items={user.nationality} />
                    </div>
                    <div className="profile-section per">
                        <ProfileDataBlock header="Personalities" items={user.personalities} />
                    </div>
                    <div className="profile-section int">
                        <ProfileDataBlock header="Interests" items={user.interests} />
                    </div>
                </div>
                <Button onClick={handleEdit} text={'Edit'} className="profile-edit-btn"/>
                </div>
            </div>
            </>
        )
    }




export default ProfilePage2;