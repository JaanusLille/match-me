import React, { useState } from 'react';
import './Selector.css';

const Selector = ({ options, selectedValues = [], onChange, maxSelection = 5, searchFor = "item", header = "'header' is empty" }) => {
    const [searchTerm, setSearchTerm] = useState('');

    const handleSelect = (interest) => {
        if (selectedValues.includes(interest)) return;
        if (selectedValues.length < maxSelection) {
            onChange([...selectedValues, interest]);
            setSearchTerm('');
        }
    };

    const handleRemove = (interest) => {
        onChange(selectedValues.filter((item) => item !== interest));
    };

    const filteredOptions = options.filter(option =>
        option.toLowerCase().includes(searchTerm.toLowerCase()) &&
        !selectedValues.includes(option)
    );

    return (
        <div className="selector-container">
            <h2 style={{ textAlign: 'center' }}>{header}</h2>
            <div className="selector-search">
                <input
                    type="text"
                    placeholder={`Search ${searchFor}...`}
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />
            </div>



            {filteredOptions.length > 0 && (
                <ul className="selector-options">
                    {filteredOptions.map((option, index) => (
                        <li key={index} onClick={() => handleSelect(option)}>
                            {option}
                        </li>
                    ))}
                </ul>
            )}
                        <div className="selector-selected">
                {selectedValues.map((interest, index) => (
                    <span key={index} className="selector-tag">
                        {interest}
                        <button onClick={() => handleRemove(interest)} className="selector-remove">
                            &times;
                        </button>
                    </span>
                ))}
            </div>
        </div>
    );
};

export default Selector;
