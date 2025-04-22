import React, { useState } from 'react';

//import './InterSelector.css';

const Selector = ({ options, selectedValues = [], onChange, maxSelection = 5 }) => {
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
        <div>
            <div style = {{marginBottom: '1rem'}}>
                <input
                    type="text"
                    placeholder="Search interests..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    style={{ padding: '0.5rem', width: '100%', boxSizing: 'border-box' }}
                />
                </div>

                <div style={{ marginBottom: '1rem', display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                    {selectedValues.map((interest, index) => (
                        <span key={index} style={{
                            background: '#007bff',
                            padding: '0.3rem 0.6rem',
                            borderRadius: '1rem',
                            display: 'inline-flex',
                            alignItems: 'center',
                        }}>
                        {interest}
                        <button 
                            onClick={() => handleRemove(interest)} 
                            style={{ 
                                marginLeft: '0.5rem',
                                background: 'transparent',
                                border: 'none',
                                cursor: 'pointer'
                            }}
                        >
                            &times;
                        </button>
                    </span>
                ))}
            </div>
            {filteredOptions.length > 0 && (
                <ul style={{ listStyle: 'none', padding: 0, maxHeight: '150px', overflowY: 'auto' }}>
                    {filteredOptions.map((option, index) => (
                        <li 
                            key={index} 
                            onClick={() => handleSelect(option)} 
                            style={{ 
                                padding: '0.5rem',
                                borderBottom: '1px solid #ddd',
                                cursor: 'pointer' 
                            }}
                        >
                            {option}
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
};
export default Selector;