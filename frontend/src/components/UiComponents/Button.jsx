import React, { Children } from 'react';

const Button = ({ onClick, children,text, className }) => {
    return (
        <button
        onClick={onClick}
        className={className}
        >
        {text}
        {children}
        </button>
    );
};

export default Button;