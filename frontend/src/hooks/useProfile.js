import { useEffect, useState } from 'react';
import api from '../api/api';

// id, username, profilePicture, age, gender, purpose, nationality, interests, personalities, location, 
export default function useProfile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function fetchProfile() {
      try {
        const profileData = await api.fetchMeProfile();
        setProfile(profileData);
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