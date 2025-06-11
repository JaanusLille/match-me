import { useEffect, useState } from 'react';
import api from '../api/api';

export default function useOptions() {
  const [options, setOptions] = useState({
    personalities: [],
    interests: [],
    nationalities: [],
    purposes: [],
  });

  useEffect(() => {
    async function fetchOptions() {
      try {
        const [personalities, interests, nationalities, purposes] = await Promise.all([
          api.fetchPersonalities(),
          api.fetchInterests(),
          api.fetchNationalities(),
          api.fetchPurposes(),
        ]);
        setOptions({ personalities, interests, nationalities, purposes });
      } catch (err) {
        console.error('Failed to fetch options:', err);
      }
    }

    fetchOptions();
  }, []);

  return options;
}