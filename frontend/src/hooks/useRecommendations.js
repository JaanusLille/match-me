import { useState, useEffect } from 'react';
import api from '../api/api';

export function useRecommendations() {
    const [recommendations, setRecommendations] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)

    useEffect(() => {
        let isMounted = true;

        async function fetchData() {
            setLoading(true);
            setError(null);

            try{

                const { recommendations: recommendedIds } = await api.fetchRecommendations();

                const usersData = await Promise.all(
                    recommendedIds.map(async (id) => {
                        const[user, bio, matchingInfo] = await Promise.all([
                            api.fetchUserById(id),
                            api.fetchUserBioById(id),
                            api.fetchUsersMatchingInfoById(id),
                        ])
                        console.log('bio: ', user)
                        console.log('bio: ', bio)
                        console.log('bio: ', matchingInfo)
                        return {
                            id: user.id,
                            username: user.username,
                            profilePicture: user.profilePicture || '', // fallback if no pic
                            bio: {
                                genderId: bio.genderId,
                                age: bio.age,
                                purposeId: bio.purposeId,
                                nationalityId: bio.nationalityId,
                                interestsIds: bio.interestsIds,
                                personalityIds: bio.personalityIds,
                                matchingInterests: matchingInfo.matchingInterests,
                                matchingPersonalities: matchingInfo.matchingPersonalities,
                                distanceFromUser: matchingInfo.distanceFromUser,
              },
            };
          })
        );

        if (isMounted) {
          setRecommendations(usersData);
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
  }, []);

  return { recommendations, loading, error };
}