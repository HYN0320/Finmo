// src/api/market.js
import api from "./axios";

export const getKrTop = () => api.get("/api/market/kr/top").then(r => r.data);
export const getUsTop = () => api.get("/api/market/us/top").then(r => r.data);
export const getCryptoTop = () => api.get("/api/market/crypto/top").then(r => r.data);
