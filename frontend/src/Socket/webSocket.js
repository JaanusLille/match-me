let socket = null;

export const initializeSocket = () => {
  if (socket && socket.readyState <= 1) return socket; // avoid reopening

  const token = localStorage.getItem('token');
  if (!token) {
    console.warn('No token, cannot initialize socket');
    return null;
  }

  socket = new WebSocket(`ws://${window.location.host}/socket/${token}`);

  socket.onopen = () => {
    console.log('WebSocket connected');
  };

  socket.onclose = () => {
    console.log('WebSocket closed. Reconnecting...');
    setTimeout(() => initializeSocket(), 5000);
  };

  socket.onerror = (err) => {
    console.error('WebSocket error', err);
  };

  return socket;
};

export const getSocket = () => socket;


// const matchedUsersList = [
//   { id: 1, name: "Alice Johnsonn", profilePicture: "" },
//   { id: 2, name: "Bob Smith", profilePicture: "" },
//   { id: 3, name: "Charlie Brown", profilePicture: "" },
//   { id: 4, name: "Diana Prince", profilePicture: "" },
//   { id: 5, name: "Ethan Hunt", profilePicture: "" },
//   { id: 6, name: "Fiona Gallagher", profilePicture: "" },
//   { id: 7, name: "George Martin", profilePicture: "" },
//   { id: 8, name: "Hannah Baker", profilePicture: "" },
//   { id: 9, name: "Isaac Newton", profilePicture: "" },
//   { id: 10, name: "Julia Roberts", profilePicture: "" },
//   { id: 11, name: "Kevin Hart", profilePicture: "" },
//   { id: 12, name: "Laura Palmer", profilePicture: "" },
//   { id: 13, name: "Michael Scott", profilePicture: "" },
//   { id: 14, name: "Nancy Drew", profilePicture: "" },
//   { id: 15, name: "Oscar Wilde", profilePicture: "" },
//   { id: 16, name: "Pam Beesly", profilePicture: "" },
//   { id: 17, name: "Quentin Tarantino", profilePicture: "" },
//   { id: 18, name: "Rachel Green", profilePicture: "" },
//   { id: 19, name: "Steve Rogers", profilePicture: "" },
//   { id: 20, name: "Tony Stark", profilePicture: "" },
// ];


// let matchedUsers = matchedUsersList.map(user => ({
//   ...user,
//   status: 'offline',
//   typing: false,
//   lastMessage: null
// }));


//-------------------------------------------


// let socket = null

// const initializeSocket = () => {
//     const token = localStorage.getItem('token');
//     if(!token){
//         setTimeout(initializeSocket, 5000);
//         return;
//     }


// socket = new WebSocket(`ws://${window.location.host}/socket/${token}`);

// socket.onopen = () => {
//     console.log('WebSocket connected');
// }

// socket.onmessage = (event) => {
//     const data = JSON.parse(event.data);

//     if (data.presence) {
//         updateUserPresence(data.presence.userId, data.presence.status);
//     }
//         if(data.typing) {
//         updateTypingStatus(data.typing.userId, data.typing.state);
//     }

//     if (data.message) {
//       storeMessage(data.message);
//     }
// };

// socket.onclose= () => {
//     console.log("WebSocket closed. Reconnecting...");
//     setTimeout(initializeSocket, 5000);
// }

// socket.onerror = (err) => {
//     console.error("WebSocket error", err);
// }
// }

// initializeSocket();
// //message to backend
// export const sendMessage = (toId, text) => {
//     if(!socket || socket.readyState !== WebSocket.OPEN) return;
//     socket.send(JSON.stringify({
//         message: {toId, text, time: new Date()}
//     }))
// }
// //typing status to backend
// export const sendTypingStatus = (toId, state) => {
//     if (!socket || socket.readyState !== WebSocket.OPEN) return;
//     socket.send(JSON.stringify({
//         typing: {toId, state}
//     }))
// }

// export const notifyPresence = (status) => {
//     if (!socket || socket.readyState !== WebSocket.OPEN) return;
//     socket.send(JSON.stringify({
//         presence: { status }
//     }))
// }

// const updateUserPresence = (userId, status) => {
    
//     matchedUsers = matchedUsers.map(user =>
//     user.id === userId ? {...user, status} : user    
//     )
//     renderUsers();
// }

// const updateTypingStatus = (userId, status) => {
//     matchedUsers = matchedUsers.map(user =>
//     user.id === userId ? { ...user, typing: isTyping } : user
//     )
//     renderUsers();
// }

// const storeMessage = (message) => {
//   matchedUsers = matchedUsers.map(user =>
//     user.id === message.fromId ? { ...user, lastMessage: message } : user
//   );
//   renderUsers();
// };

// const userPresence = {}; // { userId: 'online' | 'offline' }

