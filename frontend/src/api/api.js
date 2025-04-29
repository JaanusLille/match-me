const API_BASE_URL = 'http://localhost:8080/api/users';

export async function registerUser(userData) {
    console.log(userData)
    console.log("userData")
    const response = await fetch(`${API_BASE_URL}/register`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(userData),
    });

    if (!response.ok) {
        const error = await response.json();
        console.log(error)
        console.log("error")
        throw new Error(error.message || 'Registration failed');
    }

    return response.json();
}