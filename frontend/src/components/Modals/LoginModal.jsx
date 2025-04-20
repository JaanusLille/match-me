import './RegisterModal.css';

function LoginModal({onClose}) {
    return(
        <div className='modal-overlay' onClick={onClose}>
            <div className='modal-content' onClick={(e) => e.stopPropagation()}>
                <button className='modal-close' onClick={onClose}>X</button>
                <h2>Log in to Your Account</h2>
                <form className='register-form'>
                    <input type='text' placeholder='Username' required />
                    <input type='password' placeholder='Password' required />
                    <button type='submit'>Login</button>
                </form>
            </div>
        </div>
    )
}

export default LoginModal;