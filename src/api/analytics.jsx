import api from "./axios";

export const getAssetHistory = (days = 30) =>
  api.get(`/api/analytics/assets/history?days=${days}`).then(r => r.data);

export const getAssetRanking = () =>
  api.get(`/api/analytics/assets/ranking`).then(r => r.data);

export const getInvestmentComparison = () =>
  api.get(`/api/analytics/assets/investment`).then(r => r.data);
