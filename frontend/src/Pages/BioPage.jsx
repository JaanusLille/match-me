import './PagesCSS/Pages.css'

import { useEffect, useState } from 'react';
import Selector from '../components/UiComponents/Selector';
import Header from '../components/UiComponents/CombinedComponents/Header';
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';

const user = {
  name: "Mr. X",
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
  
        <div
          style={{
            maxWidth: '90vw',
            margin: '0 auto',
            padding: '2rem',
            position: 'relative',
            zIndex: 1,
          }}
        >
          <h1 style={{ textAlign: 'center', marginBottom: '2rem' }}>Welcome to Match Me</h1>
          <p style={{ textAlign: 'center', fontSize: '1.2rem' }}>
            We are here to help you find your perfect match!
          </p>
  
          <div style={{ maxWidth: '600px', margin: '2rem auto' }}>
            <h2 style={{ textAlign: 'center' }}>Select Your Purpose of Use</h2>
            <Selector 
              options={allPurposes}
              selectedValues={purpose}
              onChange={setPurpose}
              maxSelection={1}
            />
          </div>

          <div style={{ maxWidth: '600px', margin: '2rem auto' }}>
            <h2 style={{ textAlign: 'center' }}>Select Your Interests</h2>
            <Selector 
              options={allInterests}
              selectedValues={interests}
              onChange={setInterests}
            />
          </div>
          <div style={{ maxWidth: '600px', margin: '2rem auto' }}>
            <h2 style={{ textAlign: 'center' }}>Select Your Personalities</h2>
            <Selector 
              options={allPersonalities}
              selectedValues={personalities}
              onChange={setPersonalities}
            />
          </div>
          <div style={{ maxWidth: '600px', margin: '2rem auto' }}>
            <h2 style={{ textAlign: 'center' }}>Select Your Location</h2>
            <Selector 
              options={allLocations}
              selectedValues={locations}
              onChange={setLocations}
              maxSelection={1}
            />
          </div>

        {/* button here */}
        </div>
      </>
    );
  }

export default BioPage;