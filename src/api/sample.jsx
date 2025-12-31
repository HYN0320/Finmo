// src/api/sample.js
import api from "./axios";

export const generateSampleData = async () => {
  const res = await api.post("/api/sample");
  return res.data;
};
