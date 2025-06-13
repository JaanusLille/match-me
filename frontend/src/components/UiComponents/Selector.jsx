import React, { useState } from 'react';
import './Selector.css';

const Selector = ({
    type = 'personality',
    name = "No Data",
    options = [],
    selectedValues = [], 
    onChange, 
    maxSelection = 5, 
    header = "'header' is empty",
    rangeMin = 18,
    rangeMax = 125, 
}) => {
    const [searchTerm, setSearchTerm] = useState('');
    const [rangeValue, setRangeValue] = useState(
    Array.isArray(selectedValues) && selectedValues.length ? selectedValues : [18]
    );

    const handleSelect = (interest) => {
        if (maxSelection === 1) {
            onChange(interest);
            setSearchTerm('');
        } else {
            if (selectedValues.includes(interest)) return;
            if (selectedValues.length < maxSelection) {
                onChange([...selectedValues, interest]);
                setSearchTerm('');
            }
        }
    };

    const handleRemove = (interest) => {
        if (maxSelection === 1) {
            onChange('');
        } else {
            onChange(selectedValues.filter((item) => item !== interest));
        }
    };

    const handleRangeChange = (e, index) => {
        const newRange = [...rangeValue];
        newRange[index] =parseInt(e.target.value);
        setRangeValue(newRange);
        onChange(newRange);
    }

    const handleSingleSelect = (value) => {
        onChange(value);
    }

    const filteredOptions = options.filter(option =>
        option.toLowerCase().includes(searchTerm.toLowerCase()) &&
        (Array.isArray(selectedValues) ? !selectedValues.includes(option) : selectedValues !== option)
    );

    const handleGetLocation = () => {
        if (!navigator.geolocation) {
            alert("Geolocation is not supported by your browser.");
            return;
        }

        navigator.geolocation.getCurrentPosition(
            (position) => {
                const coords = {
                    latitude: position.coords.latitude,
                    longitude: position.coords.longitude,
                };
                onChange(coords);
            },
            (error) => {
                alert("Unable to retrieve your location.");
                console.error(error);
            }
        );
    };

    return (
        <div className="selector-container">
            <h2 style={{ textAlign: 'center' }}>{header}</h2>

            {type === 'name' && (
                <div className='name-label'>
                    <label htmlFor="name-input">Name:</label>
                    <input className='name-selector-input-box'
                        id='name-input'
                        type="text"
                        value={selectedValues || ''}
                        placeholder='Enter your name'
                        onChange={(e) => handleSingleSelect(e.target.value)} 
                    />
                </div>
            )}

            {type === 'profilePicture' && (
                <div className="profile-picture-label">
                    {selectedValues ? (
                    <img
                        src={typeof selectedValues === 'string' ? selectedValues : URL.createObjectURL(selectedValues)}
                        alt="Profile Preview"
                        className="profile-picture-preview"
                    />
                    ) : (
                    <div className="profile-picture-placeholder">No image selected</div>
                    )}
                    <input className='selector-button'
                    type="file"
                    accept="image/*"
                    onChange={(e) => {
                        const file = e.target.files[0];
                        if (file) {
                        onChange(file);
                        }
                    }}
                    />
                </div>
                )}

                {type === 'dob' && (
                    <div className="selector-date">
                        <label htmlFor="dob-input" className="dob-label">Date of Birth:</label>
                        <input
                            id="dob-input"
                            type="date"
                            className="dob-input"
                            value={selectedValues || ''}
                            onChange={(e) => handleSingleSelect(e.target.value)}
                            max={new Date().toISOString().split("T")[0]} // Prevent selecting a future date
                        />
                    </div>
                )}

            {type === 'gender' && (
                <div className="selector-options gender-grid">
                    {options.map((option, index) => (
                        <button
                            key={index}
                            className={`selector-button ${selectedValues === option ? 'selected' : ''}`}
                            onClick={() => handleSingleSelect(option)}
                        >
                            {option}
                        </button>
                    ))}
                </div>
            )}

            {type === 'location' && (
                <div className="selector-location">
                    
                    <button className="location-button" onClick={handleGetLocation}>
                        📍 Use My Location
                    </button>
                    {selectedValues && selectedValues.latitude && (
                        <p className="location-coords">
                            Lat: {selectedValues.latitude.toFixed(4)}, Lng: {selectedValues.longitude.toFixed(4)}
                        </p>
                    )}
                </div>
            )}
            
            {type === 'optionsSelector' && (
                <>
                    <div className="selector-search">
                        <input
                            type="text"
                            placeholder="Search..."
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
                        {(Array.isArray(selectedValues) ? selectedValues : [selectedValues])
                            .filter(Boolean)
                            .map((trait, index) => (
                                <span key={index} className="selector-tag">
                                    {trait}
                                    <button onClick={() => handleRemove(trait)} className="selector-remove">
                                        &times;
                                    </button>
                                </span>
                            ))
                        }
                    </div>
                </>
            )}
        </div>
    );
};

export default Selector;
