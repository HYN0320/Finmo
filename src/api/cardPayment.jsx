import api from "./axios";

export const getCardPayments = async () => {
  const res = await api.get("/api/card-payments");
  return res.data;
};

export const addCardPayment = async (data) => {
  const res = await api.post("/api/card-payments", data);
  return res.data;
};
