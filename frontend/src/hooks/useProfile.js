import { useEffect, useState } from 'react';
import api from '../api/api';

export default function useProfile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function fetchProfile() {
      try {
        const [userDataResponse, profileDataResponse] = await Promise.all([
          api.fetchRecommendations(),
          api.fetchUserById(),
        ]);
        console.log(userDataResponse)
        console.log(profileDataResponse)

        const userData = userDataResponse.user || userDataResponse;
        const  profileData = profileDataResponse.profile || profileDataResponse;
        // Construct full image URL
        const profilePictureUrl = userData.profileImageURL
          ? `http://localhost:8080/media/${userData.profileImageURL}`
          : null;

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
  }, []);

  return { profile, loading, error };
}