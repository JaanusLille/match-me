import './PagesCSS/Pages.css'
import './PagesCSS/BioPage.css'

import { useEffect, useState, useMemo } from 'react';
import Selector from '../components/UiComponents/Selector';
import Header from '../components/UiComponents/CombinedComponents/Header';
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import Button from '../components/UiComponents/Button';

import useProfile from '../hooks/useProfile';
import useOptions from '../hooks/useOptions';
import { handleProfileSubmit } from '../handlers/handleSubmit';

// const user = {
//   name: "Mr. Workaholic",
//   ProfilePicture: null,
// };

// const allInterests = [
//   "Music", "Sports", "Coding", "Traveling", "Photography", "Gaming", "Art",
//   "Reading", "Writing", "Cooking", "Fitness", "Movies", "Hiking", "Tech",
//   "Dancing", "Gardening", "Fashion", "Design", "Podcasting", "Meditation"
// ];

// const allPersonalities = [
//   "Introverted", "Extroverted", "Optimistic", "Pessimistic", "Adventurous",
//   "Creative", "Analytical", "Empathetic", "Assertive", "Calm",
//   "Curious", "Loyal", "Independent", "Ambitious", "Humorous",
//   "Organized", "Spontaneous", "Thoughtful", "Resilient", "Open-minded"
// ];

// const allLocations = [
//   "Estonia", "Australia", "Canada",
//   "Germany", "Japan", "Brazil",
//   "Kenya", "India", "Norway", "Mexico"
// ];

// const allPurposes = [
//   "Relationship", "Work", "Hobby",
//   "Education", "Travel", "Volunteering",
//   "Networking", "Research", "Business", "Retirement"
// ];

function BioPage() {




    const [nationality, setNationality] = useState();
    const [purpose, setPurpose] = useState();
    const [showNavLinks, setShowNavLinks] = useState(false);
    const [dob, setDob] = useState();
    const [gender, setGender] = useState();
    const [idName, setIdName] = useState();
    const [location, setLocation] = useState({});
    const [profilePic, setProfilePic] = useState(null)

    //hooks
   
    const { profile: originalData, loading: profileLoading } = useProfile(); //loading screen?
    const { personalities: allPersonalities, interests: allInterests, nationalities: allNationalities, purposes: allPurposes, genders: allGenders } = useOptions();
    const { profile, loading, error } = useProfile();
    console.log(profile)
    const sortedInterests = useMemo(() => {
      return [...allInterests].sort((a, b) => a.name.localeCompare(b.name));
    }, [allInterests]);

    const sortedPersonalities = useMemo(() => {
      return [...allPersonalities].sort((a, b) => a.name.localeCompare(b.name));
    }, [allPersonalities]);

    const sortedNationalities = useMemo(() => {
      return [...allNationalities].sort((a, b) => a.name.localeCompare(b.name));
    }, [allNationalities]);

    const sortedPurposes = useMemo(() => {
      return [...allPurposes].sort((a, b) => a.name.localeCompare(b.name));
    }, [allPurposes]);

    const [interests, setInterests] = useState([]);
    const [personalities, setPersonalities] = useState([]);

useEffect(() => {
  if (profile) {
    setIdName(profile.username || '');

    setDob(profile.birthDate || '');


    setGender(allGenders.find(g => g.id === profile.genderId) || null);

    setNationality(allNationalities.find(n => n.id === profile.nationalityId) || null);

    setPurpose(allPurposes.find(p => p.id === profile.purposeId) || null);

    setLocation({}); 

  
    setInterests(
      (profile.interestIds || [])
        .map(id => allInterests.find(i => i.id === id))
        .filter(Boolean)
    );

    setPersonalities(
      (profile.personalityIds || [])
        .map(id => allPersonalities.find(p => p.id === id))
        .filter(Boolean)
    );

    setProfilePic(null); 
  }
}, [profile, allGenders, allNationalities, allPurposes, allInterests, allPersonalities]);

  if (
    loading ||
    !profile ||
    !allInterests ||
    !allPersonalities ||
    !allNationalities ||
    !allPurposes ||
    !allGenders
  ) {
    return <div className="loading-screen">Loading profile...</div>;
  }
    
    return (
      <>
        <Header user={{
          username: profile?.username,
          profilePictureUrl: profile?.profilePictureUrl,
        }}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
  
      <div className="biopage-scale-wrapper">
        <div className='biopage-grid'>
          <div className='selector-name'>
            <Selector
            type='name'
            header='Set Name'
            selectedValues={idName}
            onChange={setIdName}
            />
          </div>
          <div className='selector-profile-picture'>
            <Selector
            type='profilePicture'
            header='Set Profile Picture'
            selectedValues={profilePic}
            onChange={(file) => setProfilePic(file)}
            />
          </div>
          <div className='selector-dob'>
            <Selector
              type="dob"
              header="Select Your Date of Birth"
              selectedValues={dob}               // `dob` should be a string like "YYYY-MM-DD"
              onChange={(val) => setDob(val)}    // update your dob state with the date string
            />
          </div>

          <div className='selector-gender'>
            <Selector
              type="gender"
              header="Select Gender"
              options={allGenders}
              selectedValues={gender}
              onChange={setGender}
            />
          </div>
          <div className='selector-purposes' >
            <Selector 
            type="optionsSelector"
            header="Select Purpose of Use"
            options={sortedPurposes}
            selectedValues={purpose}
            onChange={setPurpose}
            maxSelection={1}
            />
          </div>

          <div className='selector-interests' >
            <Selector 
            type="optionsSelector"
            header="Select Interests"
            options={sortedInterests}
            selectedValues={interests}
            onChange={setInterests}
            maxSelection={5}
            />
          </div>
          <div className='selector-personalities' >
            <Selector 
              type="optionsSelector"
              header='Select Personalities'
              options={sortedPersonalities}
              selectedValues={personalities}
              onChange={setPersonalities}
              // searchFor='personalities'
              maxSelection={5}
            />
          </div>
          <div className='selector-nationality' >
            <Selector 
              type="optionsSelector"
              header='Select Nationality'
              options={sortedNationalities}
              selectedValues={nationality}
              onChange={setNationality}
              maxSelection={1}
              // searchFor='location'
            />
          </div>
          <div className='selector-location'>
            <Selector
              header='Use My Location'
              type="location"
              selectedValues={location}
              onChange={setLocation}
            />
          </div>

        {/* button here */}
        <Button   onClick={() =>
                handleProfileSubmit({
                  originalData,
                  idName,
                  gender,
                  dob,
                  nationality,
                  purpose,
                  interests,
                  personalities,
                  location,
                  profilePic
                })
              }
              text={'SUBMIT'} 
              className="selector-submit"/>
        </div>
      </div>
      </>
    );
  }

export default BioPage;