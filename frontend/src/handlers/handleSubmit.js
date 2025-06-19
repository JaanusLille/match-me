import api from '../api/api';

export async function handleProfileSubmit({
  originalData,
  idName,
  gender,
  dob,
  nationality,
  purpose,
  interests,
  personalities,
  location,
  profilePic
}) {
  const isNewProfile = originalData === null;
  const changedFields = {};

  const payload = {
    username: idName || null,
    birthDate: dob || null,
    genderId: gender?.id ?? null,
    nationalityId: nationality?.id ?? null,
    purposeId: purpose?.id ?? null,
    locationId: location?.id ?? null,
    profileImageName: null,  // to be set after upload if needed
    personalityIds: personalities.map(p => p.id),
    interestIds: interests.map(i => i.id),
  };
console.log(payload)

  // Only set fields if new or changed (you can adapt this logic)
  if (isNewProfile || idName !== originalData.username) changedFields.username = payload.username;
  if (isNewProfile || dob !== originalData.birthDate) changedFields.birthDate = payload.birthDate;
  if (isNewProfile || (gender?.id ?? null) !== (originalData.genderId ?? null)) changedFields.genderId = payload.genderId;
  if (isNewProfile || (nationality?.id ?? null) !== (originalData.nationalityId ?? null)) changedFields.nationalityId = payload.nationalityId;
  if (isNewProfile || (purpose?.id ?? null) !== (originalData.purposeId ?? null)) changedFields.purposeId = payload.purposeId;
  if (isNewProfile || (location?.id ?? null) !== (originalData.locationId ?? null)) changedFields.locationId = payload.locationId;

  // Compare arrays of IDs as strings
  const originalPersonalityIds = originalData?.personalityIds || [];
  const originalInterestIds = originalData?.interestIds || [];

  if (
    isNewProfile ||
    JSON.stringify(payload.personalityIds) !== JSON.stringify(originalPersonalityIds)
  ) {
    changedFields.personalityIds = payload.personalityIds;
  }

  if (
    isNewProfile ||
    JSON.stringify(payload.interestIds) !== JSON.stringify(originalInterestIds)
  ) {
    changedFields.interestIds = payload.interestIds;
  }

  // Handle profile picture upload
  let uploadedPicUrl = profilePic;
  console.log(uploadedPicUrl)
  if (profilePic instanceof File) {
    const formData = new FormData();
    formData.append('profilePicture', profilePic);
      console.log(formData)
    try {
      const result = await api.uploadProfilePicture(formData);
        console.log(result)
      uploadedPicUrl = result.imageUrl;
      changedFields.profileImageURL = uploadedPicUrl;
    } catch (err) {
      console.error("Profile picture upload failed:", err.message);
    }
  } else if (profilePic && typeof profilePic === 'string') {
    // if profilePic is already a URL string
    changedFields.profileImageURL = profilePic;
  } else if (profilePic === null) {
    changedFields.profileImageURL = null;
  }



  // Submit based on changes
if (isNewProfile) {
  await api.createProfile(changedFields);
  console.log("Profile created!");
} else if (Object.keys(changedFields).length === 0) {
  console.log("No changes to save.");
} else {
  await api.patchProfile(changedFields);
  console.log("Profile updated.");
}
}