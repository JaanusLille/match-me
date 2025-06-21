import React, { Children } from "react";
import './SetupBox.css';

const SetupBox = ({side = 'left', title, text, children}) => {

    const options = ['Option 1', 'Option 2', 'Option 3'];

    return (
        <div className={`setup-box ${side}`}>
        <div className="setup-content">
            <h2>{title}</h2>
            <p>{text}</p>
            {children && <div style={{ marginTop: '1.5rem' }}>{children}</div>}
            <div className="options-list" style = {{ marginTop: '1,5rem'}}>
            {options.map((option, index) => (
                        <label key={index} style={{ display: 'block', marginBottom: '0.5rem' }}>
                            <input
                                type="radio"
                                name="selection"
                                value={option}
                                checked={selectedOption === option}
                                onChange={() => setSelectedOption(option)}
                            />
                            {' '}{option}
                        </label>
                    ))}
            </div>
        </div>
    </div>   
    );
};

export default SetupBox