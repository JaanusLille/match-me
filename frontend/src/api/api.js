const API_BASE_URL ='http://localhost:3000/api/users';
// process.env.API_BASE_URL || 
export async function registerUser(userData) {
    return postJSON(`${API_BASE_URL}/register`, userData);
}

export async function loginUser(credentials) {
    return postJSON(`${API_BASE_URL}/login`, credentials);
}

export async function fetchRecommendations(data) {
    return postJSON(`${API_BASE_URL}/recommendations`, data);
}

export async function fetchUserById(userId) {
    return fetchJSON(`${API_BASE_URL}/users/${userId}`);
}

export async function fetchUserBioById(userId) {
    return fetchJSON(`${API_BASE_URL}/users/${userId}/bio`);
}

export async function fetchUserProfileById(userId) {
    return fetchJSON(`${API_BASE_URL}/users/${userId}/profile`);
}

export async function fetchMeById(meId) {
    return fetchJSON(`${API_BASE_URL}/me/${meId}`);
}

export async function fetchMeBio(meId) {
    return fetchJSON(`${API_BASE_URL}/me/${meId}/bio`);
}

export async function fetchMeProfile(meId) {
    return fetchJSON(`${API_BASE_URL}/me/${meId}/profile`);
}

async function fetchJSON(url) {
    const response = await fetch(url);
    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Request failed');
    }
    return response.json();
}

async function postJSON(url, data) {
    const response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
    });
    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Request failed');
    }
    return response.json();
}