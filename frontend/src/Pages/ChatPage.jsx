import React from "react";

const ChatPage = () => {


    return (
        <>
        <div className="frontpage-header2">
        <div className="header-content2">
        <h1 className="logo2">Match Me</h1>
        <div className="header-buttons-wrapper2">
        <div className="header-buttons2">
        <button className="header-btn2" onClick={() => setShowLogin(true)}>Your Profile</button>
        <button className="header-btn2" onClick={() => setShowLogin(true)}>Connections</button>
        <button className="header-btn2" onClick={() => setShowLogin(true)}>Chats</button>
            <button className="header-btn2" onClick={() => setShowLogin(true)}>Login out</button>
        </div>
        </div>
        </div>
        </div>
        
        </>
      );
    }

export default ChatPage;