import React, {useState} from "react";
import './FilterTab.css';
import Button from "../Button";
import api from '../../../api/api';


export default function FilterTab({onChange}) {
    const[filterData, setFilterData] = useState({
        genderPreference: 'notImportant',
        nationalityScore: 1,
        interestScore: 1,
        personalityScore: 1,
        purposeScore: 10,
        highestAge: 99,
        lowestAge: 29,
        radius: 5000000
    })

    const handleChange = (field, value) => {
        const updated = {...filterData, [field]: value};
        setFilterData(updated);
        if (onChange) {onChange(updated)}

    }

    const scoreOptions = [
        { value: 0, label: "Not important"},
        { value: 1, label: "Normal"},
        { value: 2, label: "Very Important"}
    ];

    return (

        <div className="user-filter-grid">
            <div className="user-filter-grid-item">
            <label>
                Gender preference:
                <select 
                value={filterData.genderPreference}
                onChange={(e) => handleChange('genderPreference', e.target.value)}
                >
                <option value="lookingformale">Male</option>
                <option value="lookingforfemale">Female</option>
                <option value="lookingforother">Other</option>
                <option value="lookingformale">Not important</option>
                </select>
            </label>

            <label>
                Nationality score:
                <select
                value={filterData.nationalityScore}
                onChange={(e) => handleChange('nationalityScore', parseInt(e.target.value))}
                >
                    {scoreOptions.map(opt => (
                        <option key={opt.value} value={opt.value}>{opt.label}</option>
                    ))}
                </select>
            </label>

            <label>
                Interests Score:
                <select 
                value={filterData.interestScore}
                onChange={(e) => handleChange('interestScore', parseInt(e.target.value))}
                >
                    {scoreOptions.map(opt => (
                        <option key={opt.value} value={opt.value}>{opt.label}</option>
                    ))}
                </select>
            </label>

                        <label>
                Personality Score:
                <select 
                value={filterData.personalityScore}
                onChange={(e) => handleChange('personalityScore', parseInt(e.target.value))}
                >
                    {scoreOptions.map(opt => (
                        <option key={opt.value} value={opt.value}>{opt.label}</option>
                    ))}
                </select>
            </label>

                        <label>
                Purpose Score:
                <select 
                value={filterData.purposeScore}
                onChange={(e) => handleChange('purposeScore', parseInt(e.target.value))}
                >
                    {scoreOptions.map(opt => (
                        <option key={opt.value} value={opt.value}>{opt.label}</option>
                    ))}
                </select>
            </label>

            <label>
                age Range: {filterData.lowestAge} - {filterData.highestAge}
                <div className="range-container">
                    <input type="range"
                            min="18"
                            max="100"
                            value={filterData.lowestAge}
                            onChange={(e) => handleChange('lowestAge', parseInt(e.target.value))}
                    />

                    <input type="range"
                            min="18"
                            max="100"
                            value={filterData.highestAge}
                            onChange={(e) => handleChange('highestAge', parseInt(e.target.value))}
                    />
                </div>
            </label>

            <label>
                Radius (meters): {filterData.radius.toLocaleString()}
                <input
                type="range"
                min="1000"
                max="20000000"
                step="1000"
                value={filterData.radius}
                onChange={(e) => handleChange('radius', parseInt(e.target.value))}
                />
            </label>
                 <Button 
                    onClick={() => api.patchMatchingFilter(filterData, console.log("Filter submitted"))
                
                    }
                    text="SUBMIT"
                    className="filter-submit"
                />
            </div>
        </div>
    )
}