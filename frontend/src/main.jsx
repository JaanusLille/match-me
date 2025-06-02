import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './index.css'
import Frontpage from './Pages/Frontpage.jsx'
import BioPage from './Pages/BioPage.jsx'
import ConnectionsPage from './Pages/ConnectionsPage.jsx'
import ProfilePage2 from './Pages/ProfilePage2.jsx'
import ChatPage from './Pages/ChatPage.jsx'
import ProtectedRoute from './components/SecurityComponents/ProtectedRoute.jsx'
import ProfilePage2 from './Pages/ProfilePage2.jsx'
import ChatPage from './Pages/ChatPage.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Frontpage />} />
        {/* <Route element={<ProtectedRoute />}> */}
        <Route path="/bio" element={<BioPage />} />
        <Route path="/profile" element={<ProfilePage2 />} />
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/profile2" element={<ProfilePage2 />} />
        <Route path="/connections" element={<ConnectionsPage />} />
        <Route path='/chat' element={<ChatPage />} />
        {/* </Route> */}
        <Route path='/chat' element={<ChatPage />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)