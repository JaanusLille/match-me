import { useState } from 'react';
import './RegisterModal.css';
import { loginUser } from '../../api/api';
import { useNavigate } from 'react-router-dom';

function LoginModal({onClose}) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const navigate = useNavigate();
    

        const handleLogin = async (e) => {
            e.preventDefault();
            try {
                const data = await loginUser({ username, password });

                localStorage.setItem('token', data.token);

                localStorage.setItem('user', JSON.stringify(data.user));
                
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
                    <input type='text' placeholder='Username' value={username} onChange={(e) => setUsername(e.target.value)} required />
                    <input type='password' placeholder='Password' value={password} onChange={(e) => setPassword(e.target.value)} required  />
                    <button type='submit'>Login</button>
                </form>
            </div>
        </div>
    )
}

export default LoginModal;