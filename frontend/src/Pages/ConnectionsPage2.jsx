import React, { useCallback, useEffect, useState } from "react";  
import ProfilePicture from "../components/UiComponents/ProfilePicture";
import ProfileDataBlock from "../components/UiComponents/ProfileDataBlock";
import './PagesCSS/Pages2.css'
import './PagesCSS/Pages.css'
import RecommendationGrid from "../components/UiComponents/CombinedComponents/RecommendationGrid";
import Header from "../components/UiComponents/CombinedComponents/Header";
import NavLinksWindow from '../components/UiComponents/NavLinksWindow';
import ProfilePictureDataBlock from "../components/UiComponents/ProfilePictureDataBlock";
import DashBoard from "../components/UiComponents/CombinedComponents/DashBoard";


const ConnectionsPage = () => {

    const [connections, setConnections] = useState([])
    const [loading, setLoading] =useState(true)
    const [showNavLinks, setShowNavLinks] = useState(false);

  const pendingUsersList = [
      {
    id: 1,
    name: "Jill Warrick",
    profilePicture: "",
    bio: {
      sex: "Female",
      age: 26,
      purpose: "Networking",
      location: "New York",
      interests: ["Music", "Travel", "Tech", "Cooking", "Books"],
      personalities: ["Introvert", "Empathetic", "Thinker", "Creative", "Logical"],
      matchingInterests: 3,
      matchingPersonalities: 2,
    },
  }
  ];
  const incomingUsersList = [
      {
    id: 1,
    name: "Clive Rosfield",
    profilePicture: "",
    bio: {
      sex: "Male",
      age: 26,
      purpose: "Networking",
      location: "New York",
      interests: ["Music", "Travel", "Tech", "Cooking", "Books"],
      personalities: ["Introvert", "Empathetic", "Thinker", "Creative", "Logical"],
      matchingInterests: 3,
      matchingPersonalities: 2,
    },
  }
  ];

const matchedUsersList = [
  { id: 1, name: "Alice Johnson", profilePicture: "" },
  { id: 2, name: "Bob Smith", profilePicture: "" }, // No picture
  { id: 3, name: "Charlie Brown", profilePicture: "" },
  { id: 4, name: "Diana Prince", profilePicture: "" },
  { id: 5, name: "Ethan Hunt", profilePicture: "" }, // No picture
  { id: 6, name: "Fiona Gallagher", profilePicture: "" },
  { id: 7, name: "George Martin", profilePicture: "" },
  { id: 8, name: "Hannah Baker", profilePicture: "" }, // No picture
  { id: 9, name: "Isaac Newton", profilePicture: "" },
  { id: 10, name: "Julia Roberts", profilePicture: "" },
  { id: 11, name: "Kevin Hart", profilePicture: "" }, // No picture
  { id: 12, name: "Laura Palmer", profilePicture: "" },
  { id: 13, name: "Michael Scott", profilePicture: "" },
  { id: 14, name: "Nancy Drew", profilePicture: "" },
  { id: 15, name: "Oscar Wilde", profilePicture: "" }, // No picture
  { id: 16, name: "Pam Beesly", profilePicture: "" },
  { id: 17, name: "Quentin Tarantino", profilePicture: "" },
  { id: 18, name: "Rachel Green", profilePicture: "" }, // No picture
  { id: 19, name: "Steve Rogers", profilePicture: "" },
  { id: 20, name: "Tony Stark", profilePicture: "" },
];

//Algorithm users list -----------------------

const recommendedUsersList = [
  {
    id: 1,
    name: "Alice Johnson",
    profilePicture: "",
    bio: {
      sex: "Female",
      age: 26,
      purpose: "Networking",
      location: "New York",
      interests: ["Music", "Travel", "Tech", "Cooking", "Books"],
      personalities: ["Introvert", "Empathetic", "Thinker", "Creative", "Logical"],
      matchingInterests: 3,
      matchingPersonalities: 2,
    },
  },
  {
    id: 2,
    name: "Bob Smith",
    profilePicture: "",
    bio: {
      sex: "Male",
      age: 32,
      purpose: "Friendship",
      location: "Chicago",
      interests: ["Gaming", "Movies", "Art", "Fitness", "Music"],
      personalities: ["Extrovert", "Leader", "Adventurous", "Logical", "Creative"],
      matchingInterests: 4,
      matchingPersonalities: 3,
    },
  },
  {
    id: 3,
    name: "Charlie Brown",
    profilePicture: "",
    bio: {
      sex: "Male",
      age: 24,
      purpose: "Dating",
      location: "Miami",
      interests: ["Books", "Gaming", "Cooking", "Movies", "Fitness"],
      personalities: ["Introvert", "Empathetic", "Thinker", "Creative", "Logical"],
      matchingInterests: 2,
      matchingPersonalities: 4,
    },
  },
  {
    id: 4,
    name: "Diana Prince",
    profilePicture: "",
    bio: {
      sex: "Female",
      age: 29,
      purpose: "Networking",
      location: "Seattle",
      interests: ["Tech", "Fitness", "Travel", "Art", "Books"],
      personalities: ["Leader", "Empathetic", "Creative", "Extrovert", "Adventurous"],
      matchingInterests: 3,
      matchingPersonalities: 3,
    },
  },
  {
    id: 5,
    name: "Ethan Hunt",
    profilePicture: "",
    bio: {
      sex: "Male",
      age: 34,
      purpose: "Friendship",
      location: "Los Angeles",
      interests: ["Movies", "Cooking", "Travel", "Gaming", "Books"],
      personalities: ["Adventurous", "Creative", "Leader", "Logical", "Extrovert"],
      matchingInterests: 2,
      matchingPersonalities: 4,
    },
  },
  {
    id: 6,
    name: "Fiona Gallagher",
    profilePicture: "",
    bio: {
      sex: "Female",
      age: 28,
      purpose: "Dating",
      location: "New York",
      interests: ["Tech", "Fitness", "Art", "Music", "Books"],
      personalities: ["Empathetic", "Thinker", "Introvert", "Creative", "Leader"],
      matchingInterests: 3,
      matchingPersonalities: 3,
    },
  },
  {
    id: 7,
    name: "Rachel Green",
    profilePicture: "",
    bio: {
      sex: "Female",
      age: 27,
      purpose: "Friendship",
      location: "Los Angeles",
      interests: ["Fashion", "Movies", "Books", "Cooking", "Music"],
      personalities: ["Extrovert", "Leader", "Empathetic", "Adventurous", "Creative"],
      matchingInterests: 4,
      matchingPersonalities: 2,
    },
  },
  {
    id: 8,
    name: "Steve Rogers",
    profilePicture: "",
    bio: {
      sex: "Male",
      age: 30,
      purpose: "Networking",
      location: "Chicago",
      interests: ["Fitness", "Tech", "Books", "Movies", "Gaming"],
      personalities: ["Leader", "Thinker", "Empathetic", "Introvert", "Creative"],
      matchingInterests: 3,
      matchingPersonalities: 2,
    },
  },
  {
    id: 9,
    name: "Tony Stark",
    profilePicture: "",
    bio: {
      sex: "Male",
      age: 35,
      purpose: "Networking",
      location: "New York",
      interests: ["Tech", "Art", "Gaming", "Books", "Travel"],
      personalities: ["Leader", "Thinker", "Logical", "Creative", "Extrovert"],
      matchingInterests: 5,
      matchingPersonalities: 4,
    },
  },
];

//-----------------------------------------------------------------------

    const user = {
      name: "Person from ID",
      ProfilePicture: null,
      purposeOfUse: ["Relationship"],
      interests: ["Dancing", "Dancing", "Dancing", "Dancing", "Dancing"],
      personalities: ["Happy", "Happy", "Happy", "Happy", "Eccentric"],
      location: ["Unknown"],
      aboutMe: ["Unknown"],
  };

 
    //     const fetchConnections = useCallback (async (needed = 10) => {
    //       setLoading(true);
    //       try {
    //             const ids = await fetch("/recommendations").then((res) => res.json());

    //         const limitedIds = ids.slice(0, needed);

    //         const profiles = await Promise.all(
    //           limitedIds,map(async (id) => {
    //             const [user, bio] = await Promise.all([
    //               fetch(`/users/${id}`).then((res) => res.jsonn()),
    //               fetch(`/users/${id}/bio`).then((res) => res.json()),
    //             ]);
    //             return {id, ...user, bio};
    //           })
    //         );

    //         setConnections((prev) => [...prev, ...profiles]);
    //       } catch (err) {
    //         console.error("Error fetching connections", err);
    //       } finally {
    //         setLoading(false);
    //       }
    //       }, []);

    //       useEffect(() => {
    //         fetchConnections();
    //       }, [fetchConnections]);

    //       const handleAcceptOrReject = (id) => {
    //         setConnections((prev) => {
    //           const updated = prev.filter((conn) => conn.id !== id);
    //           if(updated.length < 10) {
    //             fetchConnections(10 - updated.length);
    //           }
    //           return updated;
    //         });
    //       };


    // if (loading) return <p>Loading connections...</p>;
    // if (connections.length === 0) return <p>You have no connections yet.</p>;
  
    return (
      <>
      <Header user ={user}
        onToggleNavLinks={() => setShowNavLinks(prev => !prev)} />
        {showNavLinks && (<NavLinksWindow/>)}
        <div className="page-wrapper">
          <DashBoard 
            matchedUsersList={recommendedUsersList}
            recommendedUsersList={recommendedUsersList}
            pendingUsersList={pendingUsersList}
            incomingUsersList={incomingUsersList} 
          />
        </div>
      </>
    );
  }

export default ConnectionsPage;