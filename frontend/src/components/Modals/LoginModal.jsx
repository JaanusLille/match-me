import { useState } from 'react';
import './RegisterModal.css';
import api from '../../api/api';
import { useNavigate } from 'react-router-dom';

function LoginModal({onClose}) {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const navigate = useNavigate();
    

        const handleLogin = async (e) => {
            e.preventDefault();
            console.log("Inside login " + email + " : " + password)
            try {
                const data = await api.loginUser({ username, password });

                localStorage.setItem('Authorization', "Bearer " + data.token);

                //localStorage.setItem('user', JSON.stringify(data.user));
                
                console.log('Login success:', data);
                onClose();
                navigate('/profile');
            } catch (err) {
                alert(err.message);
            }
    };

    return(
        <div className='modal-overlay' onClick={onClose}>
            <div className='modal-content' onClick={(e) => e.stopPropagation()}>
                <button className='modal-close' onClick={onClose}>X</button>
                <h2>Log in to Your Account</h2>
                <form className='register-form' onSubmit={handleLogin}>
                    <input type='text' placeholder='Email' value={email} onChange={(e) => setEmail(e.target.value)} required />
                    <input type='password' placeholder='Password' value={password} onChange={(e) => setPassword(e.target.value)} required  />
                    <button type='submit'>Login</button>
                </form>
            </div>
        </div>
    )
}

export default LoginModal;