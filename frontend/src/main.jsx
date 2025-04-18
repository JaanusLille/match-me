import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './index.css'
import Frontpage from './Pages/Frontpage.jsx'
import BioPage from './Pages/BioPage.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Frontpage />} />
        <Route path="/bio" element={<BioPage />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)