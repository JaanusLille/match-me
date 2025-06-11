import './PagesCSS/Pages.css'
import './PagesCSS/BioPage.css'

import { useEffect, useState } from 'react';
import Selector from '../components/UiComponents/Selector';
import Header from '../components/UiComponents/CombinedComponents/Header';
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import Button from '../components/UiComponents/Button';
import api from '../api/api';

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

    const [user, setUser] = useState(null);

    const [interests, setInterests] = useState([]);
    const [personalities, setPersonalities] = useState([]);
    const [nationality, setNationality] = useState();
    const [purpose, setPurpose] = useState();
    const [showNavLinks, setShowNavLinks] = useState(false);
    const [age, setAge] = useState();
    const [gender, setGender] = useState();
    const [idName, setIdName] = useState();
    const [location, setLocation] = useState({});
    const [profilePic, setProfilePic] = useState(null)

    const [originalData, setOriginalData] = useState(null);

    const [allPersonalities, setAvailablePersonalities] = useState([]);
    const [allNationalities, setAvailableNationalities] = useState([]);
    const [allPurposes, setAvailablePurposes] = useState([]);
    const [allInterests, setAvailableInterests] = useState([]);

    useEffect(() => {
      async function fetchUserData() {
        try {
          const profile = await api.fetchMeProfile();
          const userData = await api.fetchMeById();
          setOriginalData(profile);
          setUser(userData);
        } catch (err) {
          console.error("Failed to fetch user or profile:", err.message);
        }
      }

      fetchUserData();
    }, []);

    useEffect(() => {
      async function fetchOptions() {
        try {
          const [personalities, nationalities, purposes, interests] = await Promise.all([
            api.fetchPersonalities(),
            api.fetchNationalities(),
            api.fetchPurposes(),
            api.fetchInterests(),
          ]);
          
          // Update state
          setAvailablePersonalities(personalities);
          setAvailableNationalities(nationalities);
          setAvailablePurposes(purposes);
          setAvailableInterests(interests);

        } catch (err) {
          console.error("Failed to fetch options:", err.message);
        }
      }

      fetchOptions();
    }, []);

  useEffect(() => {
    async function fetchProfile() {
      const profile = await api.fetchMeProfile();
      setOriginalData(profile);

      setIdName(profile.idName || '');
      setGender(profile.gender || '');
      setAge(profile.age || '');
      setNationality(profile.nationality || '');
      setPurpose(profile.purpose || '');
      setInterests(profile.interests || []);
      setPersonalities(profile.personalities || []);
      setLocation(profile.location || {});
      setProfilePic(profile.profilePic || null);
    }

    fetchProfile();
  }, []); // [] runs once, [idName] would run every time idName would change. without it = infinite loop


    const handleSubmit = async () => {
        const isNewProfile = originalData === null;
        const changedFields = {};

    if (isNewProfile || idName !== originalData.idName) changedFields.idName = idName;
    if (isNewProfile || gender !== originalData.gender) changedFields.gender = gender;
    if (isNewProfile || age !== originalData.age) changedFields.age = age;
    if (isNewProfile || nationality !== originalData.nationality) changedFields.nationality = nationality;
    if (isNewProfile || purpose !== originalData.purpose) changedFields.purpose = purpose;
      
      if (
    isNewProfile ||
    JSON.stringify(interests) !== JSON.stringify(originalData.interests)
    ) changedFields.interests = interests;

    if (
      isNewProfile ||
      JSON.stringify(personalities) !== JSON.stringify(originalData.personalities)
    ) changedFields.personalities = personalities;

    if (
      isNewProfile ||
      JSON.stringify(location) !== JSON.stringify(originalData.location)
    ) changedFields.location = location;

    let uploadedPicUrl = profilePic;
    if (profilePic instanceof File) {
      const formData = new FormData();
      formData.append('profilePicture', profilePic);
      try {
        const result = await api.uploadProfilePicture(formData);
        uploadedPicUrl = result.imageUrl;
        changedFields.profilePic = uploadedPicUrl;
      } catch (err) {
        console.error("Profile picture upload failed:", err.message);
      }
    }

      try {
    if (isNewProfile) {
      await api.createProfile({ ...changedFields }); 
      console.log("Profile created!");

    } else if (Object.keys(changedFields).length === 0) {
      console.log("No changes to save.");

    } else if (Object.keys(changedFields).length === Object.keys(originalData).length) {
      await api.updateProfile({ ...changedFields }); 
      console.log("Profile fully updated.");

    } else {
      await api.patchProfile({ ...changedFields }); 
      console.log("Profile partially updated.");
    }
  } catch (error) {
    console.error("Profile save failed:", error.message);
  }
}


    
    return (
      <>
        <Header user={user}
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
          <div className='selector-age'>
            <Selector
              type="age"
              header="Set Age"
              selectedValues={age}
              onChange={(val) => setAge(Number(val))}
              rangeMin={18}
              rangeMax={125}
            />
          </div>

          <div className='selector-gender'>
            <Selector
              type="gender"
              header="Select Gender"
              options={['Male', 'Female', 'Non-binary', 'Other']}
              selectedValues={gender}
              onChange={setGender}
            />
          </div>
          <div className='selector-purposes' >
            <Selector 
            type="optionsSelector"
            header="Select Purpose of Use"
            options={allPurposes}
            selectedValues={purpose}
            onChange={setPurpose}
            maxSelection={1}
            />
          </div>

          <div className='selector-interests' >
            <Selector 
            type="optionsSelector"
            header="Select Interests"
            options={allInterests}
            selectedValues={interests}
            onChange={setInterests}
            maxSelection={5}
            />
          </div>
          <div className='selector-personalities' >
            <Selector 
              type="optionsSelector"
              header='Select Personalities'
              options={allPersonalities}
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
              options={allNationalities}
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
        <Button onClick={handleSubmit} text={'SUBMIT'} className="selector-submit"/>
        </div>
      </div>
      </>
    );
  }

export default BioPage;