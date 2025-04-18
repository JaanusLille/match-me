import React, { useState } from "react";
import authService from "../services/authService";
import './RegisterModal.css';

function RegisterModal({ onClose }) {
    const [username, setUsername] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [message, setMessage] = useState("");

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (password !== confirmPassword) {
            setMessage("Passwords do not match.");
            return;
        }

        try {
            // const response = await authService.register(username, email, password);
            await authService.registerUser({username, email, password});
            setMessage("Registration successful! ");
            // Clear inputs if needed
            setUsername("");
            setEmail("");
            setPassword("");
            setConfirmPassword("");
        } catch (error) {
            setMessage("Registration failed: " + error.message);
            console.error("Registration error:", error);
        }
    };


    return (
        <div className='modal-overlay' onClick={onClose}>
            <div className='modal-content' onClick={(e) => e.stopPropagation()}>
                <button className='modal-close' onClick={onClose}>X</button>
                <h2>Create an Account</h2>
                <form className='register-form'>
                    <input type='text' placeholder='Username' required />
                    <input type='password' placeholder='Password' required />
                    <input type='password' placeholder='Confirm password' required />
                    <button type='submit'>Register</button>

                    {message && <p>{message}</p>}
                </form>
            </div>
        </div>
    )
}

export default RegisterModal;