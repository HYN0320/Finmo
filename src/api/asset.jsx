// src/api/assets.js
import api from "./axios";

export const getAssets = async () =>
  api.get("/api/assets").then((res) => res.data);

export const getAssetTypeSummary = () =>
  api.get("/api/assets/summary/type").then((res) => res.data);
