import { useEffect, useState } from 'react';
import api from '../api/api';

export default function useProfile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function fetchProfile() {
      try {
        const [userData, bioData] = await Promise.all([
          api.fetchMeById(),
          api.fetchMeProfile(),
        ]);

        // Construct full image URL
        const profilePictureUrl = userData.profileImageURL
          ? `http://localhost:8080/media/${userData.profileImageURL}`
          : null;

        setProfile({
          ...bioData,
          username: userData.username,
          profilePictureUrl,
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