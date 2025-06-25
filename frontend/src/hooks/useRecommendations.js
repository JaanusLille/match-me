import { useState, useEffect } from 'react';
import api from '../api/api';
import useOptions from '../hooks/useOptions';

const findNameById = (list, id) => list?.find(item => item.id === id)?.name || 'Fetch error';

export function useRecommendations() {

const { purposes, genders, nationalities, interests, personalities, loading: optionsLoading } = useOptions();

const getPurposeName = (id) => findNameById(purposes, id);
const getGenderName = (id) => findNameById(genders, id);
const getNationalityName = (id) => findNameById(nationalities, id);

const getInterestNames = (ids = []) =>
  Array.isArray(ids)
    ? ids.map(id => findNameById(interests, id))
    : [];

const getPersonalityNames = (ids = []) =>
  Array.isArray(ids)
    ? ids.map(id => findNameById(personalities, id))
    : [];

// const getLocationNames = (ids = []) =>
//   Array.isArray(ids)
//     ? ids.map(id => findNameById(locations, id))
//     : [];




    const [recommendations, setRecommendations] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)

    useEffect(() => {
        if (optionsLoading) return;

        let isMounted = true;

        async function fetchData() {
            setLoading(true);
            setError(null);

            try{
                const { recommendations: recommendedIds } = await api.fetchRecommendations();

           const usersData = await Promise.all(
          recommendedIds.map(async (id) => {
            try {
              console.log(`🔄 Fetching data for user ID: ${id}`);

              const [userRes, bioRes, matchRes] = await Promise.all([
                api.fetchUserById(id),
                api.fetchUserBioById(id),
                api.fetchUsersMatchingInfoById(id),
              ]);

              const user = userRes.user;
              const bio = bioRes.profile;
              const matchingInfo = matchRes.matchInfo;

              console.log("✅ Data fetched:", { user, bio, matchingInfo });

              return {
                id: user.id,
                username: user.username,
                profilePicture: user.profileImageName  || 'no picture',
                bio: {
                  gender: getGenderName(bio.genderId),
                  age: bio.birthDate,
                  purpose: getPurposeName(bio.purposeId),
                  nationality: getNationalityName(bio.nationalityId),
                  interests: getInterestNames(bio.interestIds),
                  personalities: getPersonalityNames(bio.personalityIds),
                  sharedInterests: matchingInfo.sharedInterests,
                  sharedPersonalities: matchingInfo.sharedPersonalities,
                  distance: matchingInfo.distance,
                }
              };
            } catch (err) {
              console.error(`Error fetching data for user ID ${id}:`, err);
              return null; // skip this user
            }
          })
        );

  

        const filteredUsers = usersData.filter(Boolean); // Remove null entries

        if (isMounted) {
          setRecommendations(filteredUsers );
          setLoading(false);
        }
      } catch (err) {
        if (isMounted) {
          setError(err);
          setLoading(false);
        }
      }
    }

    fetchData();

    return () => {
      isMounted = false;
    };
  }, [optionsLoading]);

  return { recommendations, loading, error };
}