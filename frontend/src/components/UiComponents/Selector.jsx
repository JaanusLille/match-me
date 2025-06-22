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
z
}) => {
    const [searchTerm, setSearchTerm] = useState('');
    const [rangeValue, setRangeValue] = useState(
    Array.isArray(selectedValues) && selectedValues.length ? selectedValues : [18]
    );



    const handleSelect = (option) => {
        const optionName = option?.name || option;

        if (maxSelection === 1) {
            onChange(option);
            setSearchTerm('');
        } else {
            const alreadySelected = selectedValues.some(
                (val) => (val?.name || val) === optionName
            );

            if (!alreadySelected && selectedValues.length < maxSelection) {
                onChange([...selectedValues, option]);
                setSearchTerm('');
            }
        }
    };

    const handleRemove = (interest) => {
    const idToRemove = interest?.id || interest;
    if (maxSelection === 1) {
        onChange('');
    } else {
        onChange(
        selectedValues.filter(item => (item?.id || item) !== idToRemove)
        );
    }
    };

    const handleSingleSelect = (value) => {
        onChange(value);
    }

    const filteredOptions = options.filter(option => {
        const name = option?.name || option; 
        return name.toLowerCase().includes(searchTerm.toLowerCase()) &&
            (Array.isArray(selectedValues)
            ? !selectedValues.some(selected => (selected?.id || selected) === (option?.id || option))
            : (selectedValues?.id || selectedValues) !== (option?.id || option));
    });

    const handleGetLocation = () => {
        if (!navigator.geolocation) {
            alert("Geolocation is not supported by your browser.");
            return;
        }

        navigator.geolocation.getCurrentPosition(
            (position) => {
                const payload = {
                    point: {
                        latitude: position.coords.latitude,
                        longitude: position.coords.longitude,
                    },
                    accuracy: position.coords.accuracy,
                    timestamp: new Date(position.timestamp).getTime(),
                };
                onChange(payload); 
                console.log("Location payload:", payload);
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
                <div className="name-label">
                    <label htmlFor="name-input" className="name-heading">Your Name:</label>
                    <input
                    id="name-input"
                    className="name-selector-input"
                    type="text"
                    value={selectedValues || ''}
                    placeholder="Enter your name"
                    onChange={(e) => handleSingleSelect(e.target.value)} 
                    maxLength={100}
                    />
                </div>
            )}


           {type === 'profilePicture' && (
                <div className="profile-picture-label">
                    {selectedValues ? (
                    <img
                        src={
                        selectedValues instanceof File
                            ? URL.createObjectURL(selectedValues) // ⬅️ Local file preview
                            : selectedValues // ⬅️ Already-secured URL
                        }
                        alt="Profile Preview"
                        className="profile-picture-preview"
                    />
                    ) : (
                    <div className="profile-picture-placeholder">No image selected</div>
                    )}

                    <input
                    className='selector-button'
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

                {type === 'aboutMe' && (
                    <div className="aboutme-label">
                        <label htmlFor="aboutme-input"></label>
                            <textarea
                            id="aboutme-input"
                            className="aboutme-textarea"
                            rows={6}
                            maxLength={500} // ⬅️ Limit to 500 characters
                            value={selectedValues || ''}
                            placeholder="Tell us something about yourself..."
                            onChange={(e) => handleSingleSelect(e.target.value)}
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
                            className={`selector-button ${(selectedValues?.id || selectedValues) === option.id ? 'selected' : ''}`}
                            onClick={() => handleSingleSelect(option)}
                        >
                            {option.name}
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
                                {option.name || option}
                            </li>
                            ))}
                        </ul>
                    )}

                    <div className="selector-selected">
                        {(Array.isArray(selectedValues) ? selectedValues : [selectedValues])
                        .filter(Boolean)
                        .map((item, index) => (
                            <span key={index} className="selector-tag">
                            {item.name || item}
                            <button onClick={() => handleRemove(item)} className="selector-remove">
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
