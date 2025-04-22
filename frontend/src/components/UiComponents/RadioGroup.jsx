import React from 'react';

const RadioGroup = ({ options, name, selectedValue, onChange}) => {
    return (
        <div className='radio-group'>
            {options.map((option, index) => (
            <label key={index} style={{ display: 'block', marginBottom: '0.5rem' }}>
                    <input
                        type="radio"
                        name={name}
                        value={option}
                        checked={selectedValue === option}
                        onChange={() => onChange(option)}
                    />
                {' '}{option}
            </label>
            ))}
        </div>
    )
}

export default RadioGroup;