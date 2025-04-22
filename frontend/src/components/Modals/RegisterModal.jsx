import './RegisterModal.css';

function RegisterModal({onClose}) {
    return(
        <div className='modal-overlay' onClick={onClose}>
            <div className='modal-content' onClick={(e) => e.stopPropagation()}>
                <button className='modal-close' onClick={onClose}>X</button>
                <h2>Create an Account</h2>
                <form className='register-form'>
                    <input type='text' placeholder='Username' required />
                    <input type='email' placeholder='Email' required />
                    <input type='password' placeholder='Password' required />
                    <input type='password' placeholder='Confirm password' required />
                    <button type='submit'>Register</button>
                </form>
            </div>
        </div>
    )
}

export default RegisterModal;