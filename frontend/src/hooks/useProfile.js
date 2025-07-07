import { useEffect, useState } from 'react';
import api from '../api/api';

export default function useProfile(authToken) {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    // if (!authToken) {
    //   setLoading(false); 
    //   setError(new Error("Missing auth token")); // Optional: to show a user-friendly error
    //   return;
    // }

    async function fetchProfile() {
      console.log("fetching profile...")
      try {
        const [userDataResponse, bioDataResponse, profileDataResponse] = await Promise.all([
          api.fetchMeById(),
          api.fetchMeBio(),
          api.fetchMeProfile(),
        ]);

        const userData = userDataResponse.bio || {}; 
        const bioData = bioDataResponse.bio || bioDataResponse;
        const profileData = profileDataResponse.profile || profileDataResponse

        // console.log('1. userData:', userData);
        // console.log('2. bioData:', bioData);
         console.log('3. profileData:', profileData);

        setProfile({
          ...bioData,
          username: userData.username,
          profileImageName: userData.profileImageName,
          aboutMeText: profileData.userDescription,
          email: profileData.email,
        });
        
      } catch (err) {
        setError(err);
      } finally {
        setLoading(false);
      }
    }

    fetchProfile();
  }, [authToken]);

  return { profile, loading, error };
}