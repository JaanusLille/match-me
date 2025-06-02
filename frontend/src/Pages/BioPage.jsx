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
  "Estonia", "Australia", "Canada"
];
const allPurposes = [
  "Relationship", "Work", "Hobby"
];

function BioPage() {
    const [interests, setInterests] = useState([]);
    const [personalities, setPersonalities] = useState([]);
    const [locations, setLocations] = useState([]);
    const [purpose, setPurpose] = useState([]);
    const [showNavLinks, setShowNavLinks] = useState(false);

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
  

        <div className='biopage-grid'>
          <div className='selector-purposes' >
            <Selector 
              header='Select Your Purpose of Use'
              options={allPurposes}
              selectedValues={purpose}
              onChange={setPurpose}
              maxSelection={1}
              searchFor='purpose'
            />
          </div>

          <div className='selector-interests' >
            <Selector 
              header='Select Your Interests'
              options={allInterests}
              selectedValues={interests}
              onChange={setInterests}
              searchFor='interests'
            />
          </div>
          <div className='selector-personalities' >
            <Selector 
            header='Select Your Personalities'
              options={allPersonalities}
              selectedValues={personalities}
              onChange={setPersonalities}
              searchFor='personalities'
            />
          </div>
          <div className='selector-locations' >
            <Selector 
              header='Select Your Location'
              options={allLocations}
              selectedValues={locations}
              onChange={setLocations}
              maxSelection={1}
              searchFor='location'
            />
          </div>

        {/* button here */}
        <Button onClick={handleSubmit} text={'SUBMIT'} className="selector-submit"/>
        </div>
      </>
    );
  }

export default BioPage;