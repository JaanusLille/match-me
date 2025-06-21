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
        const [userDataResponse, profileDataResponse] = await Promise.all([
          api.fetchMeById(),
          api.fetchMeProfile(),
        ]);
        console.log(userDataResponse)
        console.log(profileDataResponse)

        const userData = userDataResponse.user || userDataResponse;
        const  profileData = profileDataResponse.profile || profileDataResponse;
        // Construct full image URL

        setProfile({
          ...profileData,
          // username: userData.username,
          // profilePictureUrl,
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