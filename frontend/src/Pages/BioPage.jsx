import './PagesCSS/Pages.css'
import './PagesCSS/BioPage.css'

import { useEffect, useState } from 'react';
import Selector from '../components/UiComponents/Selector';
import Header from '../components/UiComponents/CombinedComponents/Header';
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import Button from '../components/UiComponents/Button';

const user = {
  name: "Mr. Workaholic",
  ProfilePicture: null,
};

const allInterests = [
  "Music", "Sports", "Coding", "Traveling", "Photography", "Gaming", "Art",
  "Reading", "Writing", "Cooking", "Fitness", "Movies", "Hiking", "Tech",
  "Dancing", "Gardening", "Fashion", "Design", "Podcasting", "Meditation"
];

const allPersonalities = [
  "Introverted", "Extroverted", "Optimistic", "Pessimistic", "Adventurous",
  "Creative", "Analytical", "Empathetic", "Assertive", "Calm",
  "Curious", "Loyal", "Independent", "Ambitious", "Humorous",
  "Organized", "Spontaneous", "Thoughtful", "Resilient", "Open-minded"
];

const allLocations = [
  "Estonia", "Australia", "Canada",
  "Germany", "Japan", "Brazil",
  "Kenya", "India", "Norway", "Mexico"
];

const allPurposes = [
  "Relationship", "Work", "Hobby",
  "Education", "Travel", "Volunteering",
  "Networking", "Research", "Business", "Retirement"
];

function BioPage() {
    const [interests, setInterests] = useState([]);
    const [personalities, setPersonalities] = useState([]);
    const [locations, setLocations] = useState([]);
    const [purpose, setPurpose] = useState([]);
    const [showNavLinks, setShowNavLinks] = useState(false);
    const [age, setAge] = useState();
    const [gender, setGender] = useState();
    const [location, setLocation] = useState({});

    const handleSubmit = async () => {
      const data = {
        interests,
        personalities,
        locations,
        purpose,
      };

      try {
        const response = await fetch(`backend endpoint url`, {
          method: 'POST',
          headers: {
            'Content-Type' : 'application/json',
          },
          body: JSON.stringify(data),
        });

        if(response.ok) {
          const result = await response.json();
          console.log('Success', result);
        } else {
          console.error('Error:', response.statusText);
          // Handle errors here
        }
      } catch (error) {
        console.error('Error:', error);
        // Handle errors here
      
      }  
    }


    
    return (
      <>
        <Header user={user}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
  
      <div className="biopage-scale-wrapper">
        <div className='biopage-grid'>
          <div className='selector-age'>
            <Selector
              type="age"
              header="Set Age"
              selectedValues={age}
              onChange={setAge}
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
          <div className='selector-locations' >
            <Selector 
              type="optionsSelector"
              header='Select Nationality'
              options={allLocations}
              selectedValues={locations}
              onChange={setLocations}
              maxSelection={1}
              // searchFor='location'
            />
          </div>
          <div>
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