import React, { useState } from 'react';
import './Selector.css';

const Selector = ({
    type = 'personality',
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
        selectedValues.length ? selectedValues : [18]
        );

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
        !selectedValues.includes(option)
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

            {type === 'age' && (
                <div className="selector-range">
                    <label className="range-label">Age: {rangeValue[0]}</label>
                    <input
                        type="range"
                        min={rangeMin}
                        max={rangeMax}
                        value={rangeValue[0]}
                        onChange={(e) => handleRangeChange(e, 0)}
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
                        {selectedValues.map((trait, index) => (
                            <span key={index} className="selector-tag">
                                {trait}
                                <button onClick={() => handleRemove(trait)} className="selector-remove">
                                    &times;
                                </button>
                            </span>
                        ))}
                    </div>
                </>
            )}
        </div>
    );
};

export default Selector;
