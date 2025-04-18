import './BioPage.css'
import InfoBox from '../components/InfoBox'
import { useEffect, useState } from 'react';

function BioPage() {
  
    return (
      <>
        <div className="frontpage-header">
      <div className="header-content">
        <h1 className="logo">Match Me</h1>
        <div className="header-buttons">
          <button className="header-btn" onClick={() => setShowRegister(true)}>Register</button>
          <button className="header-btn" onClick={() => setShowLogin(true)}>Login</button>
        </div>
      </div>
    </div>
  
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
          side="right"
          title="Who are you, what and who are you looking for?"
          text="Set up your parameters bla bla bla blaaa...."
        >
          </InfoBox>
        
      </div>
      </>
    );
}

export default BioPage;