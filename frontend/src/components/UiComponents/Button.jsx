import React, { Children } from 'react';

const Button = ({ onClick, children, style }) => {
    return (
        <button onClick={onClick} style={{padding: '0.5rem 1rem', ...style }}>
            {children}
        </button>
    );
};

export default Button;