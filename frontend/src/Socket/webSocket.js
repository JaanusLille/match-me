let webSocket = null

const initializeSocket = () => {
    const token = localStorage.getItem('token');
    if(!token){
        setTimeout(initializeSocket, 5000);
        return;
    }


socket = new WebSocket(`ws://${window.location.host}/socket/${token}`);

socket.onopen = () => {
    console.log('WebSocket connected');
}

socket.onmessage = (event) => {
    const data = JSON.parse(event.data);
    if (data.message) {
        console.log('Message:', data.message);
    }
    if(data.typing) {
        console.log('Typing', data.typing);
    }
};

socket.onclose= () => {
    console.log("WebSocket closed. Reconnecting...");
    setTimeout(initializeSocket, 5000);
}

socket.onerror = (err) => {
    console.error("WebSocket error", err);
}
}

initializeSocket();

export const sendMessage = (toId, text) => {
    if(!socket || socket.readyState !== WebSocket.OPEN) return;
    socket.send(JSON.stringify({
        message: {toId, text, time: new Date()}
    }))
}

export const sendTypingStatus = (toId, state) => {
    if (!socket || socket.readyState !== WebSocket.OPEN) return;
    socket.send(JSON.stringify({
        typing: {toId, state}
    }))
}

const userPresence = {}; // { userId: 'online' | 'offline' }

