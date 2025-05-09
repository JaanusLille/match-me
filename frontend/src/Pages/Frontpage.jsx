
import './PagesCSS/Pages.css'
import './PagesCSS/headerCSS.css'

import InfoBox from '../components/UiComponents/InfoBox'
import Scene from '../components/Scene';
import { useEffect, useState } from 'react';
import RegisterModal from '../components/Modals/RegisterModal';
import LoginModal from '../components/Modals/LoginModal';
import ProfilePicture from "../components/UiComponents/ProfilePicture";

const TOTAL_SECTIONS = 5;

function Frontpage() {
  
  const [currentPage, setCurrentPage] = useState(0);
  const [isAnimating, setIsAnimating] = useState(false);
  const [showRegister, setShowRegister] = useState(false);
  const [showLogin, setShowLogin] = useState(false);
  const [showNavLinks, setShowNavLinks] = useState(false);
  //const user = null;
  const user = {
    name: "John Doe",
    profilePic: ""
  };

  useEffect(() => {
    const handleWheel = (e) => {
      e.preventDefault(); // stop default scroll

      if (isAnimating) return;

      const direction = e.deltaY > 0 ? 1 : -1;
      let nextPage = currentPage + direction;

      nextPage = Math.max(0, Math.min(TOTAL_SECTIONS - 1, nextPage));

      if (nextPage === currentPage) return;

      setCurrentPage(nextPage);
      setIsAnimating(true);

      window.scrollTo({
        top: nextPage * window.innerHeight,
        behavior: 'smooth',
      });

      setTimeout(() => {
        setIsAnimating(false);
      }, 500); // match smooth scroll time
    };

    window.addEventListener('wheel', handleWheel, { passive: false });

    return () => {
      window.removeEventListener('wheel', handleWheel);
    };
  }, [currentPage, isAnimating]);

  useEffect(() => {
    document.body.classList.add('front-mode');
    return () => {
      document.body.classList.remove('front-mode');
    };
  }, []);
  return (
    <>

<div className="frontpage-header">
    <div className="header-content">
      <div className="logo-container">
      <h1>Match ME</h1>
      </div>
      <div className="header-buttons">
  {/* Hamburger menu icon */}
  <div className="hamburger" onClick={() => setShowNavLinks(!showNavLinks)}>
    <span></span>
    <span></span>
    <span></span>
  </div>


  {user ? (
    <div className="user-info">
      <ProfilePicture imageUrl={user.profilePicture} size={40} />
      <span className="user-name">{user.name}</span>
    </div>
  ) : (
    <>
      <button className="header-btn" onClick={() => setShowRegister(true)}>Register</button>
      <button className="header-btn" onClick={() => setShowLogin(true)}>Login</button>
    </>
  )}
</div>
    </div>
  </div>
  {showNavLinks && (
  <div className="nav-links-window">
    <ul>
      <li><a href="profile">Profile</a></li>
      <li><a href="chat">Chat</a></li>
      <li><a href="connections">Connections</a></li>
      <li><a href="loginout">Login out</a></li>
    </ul>
  </div>
)}
      
<Scene    earthVisible={currentPage === 3}
          heartVisible={currentPage === 0}
          ballVisible={currentPage === 1}
          pencilsVisible={currentPage === 1}
          textVisible={currentPage === 2}
          /> {/* 3D Earth Background */}

            <div
        style={{
          maxWidth: '90vw',
          margin: '0 auto',
          padding: '2rem',
          position: 'relative',
          zIndex: 1, // ← this ensures it goes over the canvas
        }}
      >
      <InfoBox
        side="left"
        title="Purpose of Use"
        text="Choose why you're here — whether it's to make new friends, find collaborators, connect over shared hobbies, or explore something more. Your intent helps us find the right kind of people for you."
      />
      <InfoBox
        side="right"
        title="Interests"
        text="Let us know what you're into! From gaming and fitness to art and tech, your interests help us match you with people who genuinely vibe with your world."
      />
      <InfoBox
        side="left"
        title="Personality"
        text="Pick a few personality tags that reflect who you are — like outgoing, chill, ambitious, or deep thinker. This adds a personal touch to your profile and helps others connect beyond surface level."
      />
      <InfoBox
        side="right"
        title="Location Range"
        text="Set how far you're willing to connect — whether you're looking for people nearby or open to long-distance chats. The location range keeps your connections practical and meaningful."
      />
      <InfoBox
        side="left"
        title="Ready to connect?"
        text="Join the community and start matching with people who share your interests and personality."
      >
          <button className="register-button" onClick={() => setShowRegister(true)}>
            Register Now
          </button>
        </InfoBox>
      
    </div>
    {showRegister && <RegisterModal onClose={() => setShowRegister(false)} />} {/* 👈 Modal render */}
    {showLogin && <LoginModal onClose={() => setShowLogin(false)} />} {/* 👈 Modal render */}
    </>
  );
}

export default Frontpage
