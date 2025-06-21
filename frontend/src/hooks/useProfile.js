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
        const [userDataResponse, bioDataResponse] = await Promise.all([
          api.fetchMeById(),
          api.fetchMeBio(),
        ]);

        const userData = userDataResponse.bio || {}; // extract bio from userDataResponse
        const bioData = bioDataResponse.bio || bioDataResponse;

        console.log('userData:', userData);
        console.log('bioData:', bioData);

        setProfile({
          ...bioData,
          username: userData.username,
          profileImageName: userData.profileImageName,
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