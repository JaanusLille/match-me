import axios from "axios";


const registerUser = async (userData) => {
  console.log("userData: ", userData);
  const response = await axios.post("http://localhost:8080/api/users/register", userData);
  return response.data;
};

export default {
  registerUser,
};
