// src/api/assetHistory.js
import api from "./axios";

export const getMonthlyAssetValues = async () => {
  const res = await api.get("/api/assets/month-value");
  return res.data;
};
