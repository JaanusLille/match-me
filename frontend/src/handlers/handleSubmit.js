import api from '../api/api';

export async function handleProfileSubmit({
  originalData,
  idName,
  gender,
  age,
  nationality,
  purpose,
  interests,
  personalities,
  location,
  profilePic
}) {
  const isNewProfile = originalData === null;
  const changedFields = {};

  if (isNewProfile || idName !== originalData.idName) changedFields.idName = idName;
  if (isNewProfile || gender !== originalData.gender) changedFields.gender = gender;
  if (isNewProfile || age !== originalData.age) changedFields.age = age;
  if (isNewProfile || nationality !== originalData.nationality) changedFields.nationality = nationality;
  if (isNewProfile || purpose !== originalData.purpose) changedFields.purpose = purpose;

  if (isNewProfile || JSON.stringify(interests) !== JSON.stringify(originalData.interests))
    changedFields.interests = interests;

  if (isNewProfile || JSON.stringify(personalities) !== JSON.stringify(originalData.personalities))
    changedFields.personalities = personalities;

  if (isNewProfile || JSON.stringify(location) !== JSON.stringify(originalData.location))
    changedFields.location = location;

  let uploadedPicUrl = profilePic;
  if (profilePic instanceof File) {
    const formData = new FormData();
    formData.append('profilePicture', profilePic);
    try {
      const result = await api.uploadProfilePicture(formData);
      uploadedPicUrl = result.imageUrl;
      changedFields.profilePic = uploadedPicUrl;
    } catch (err) {
      console.error("Profile picture upload failed:", err.message);
    }
  }

  if (isNewProfile) {
    await api.createProfile(changedFields);
    console.log("Profile created!");
  } else if (Object.keys(changedFields).length === 0) {
    console.log("No changes to save.");
  } else if (Object.keys(changedFields).length === Object.keys(originalData).length) {
    await api.updateProfile(changedFields);
    console.log("Profile fully updated.");
  } else {
    await api.patchProfile(changedFields);
    console.log("Profile partially updated.");
  }
}