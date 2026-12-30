import axios from "axios";

const accountApi = axios.create({
  baseURL: "http://localhost:8081/api/account",
  headers: {
    "Content-Type": "application/json",
  },
});

export default accountApi;
