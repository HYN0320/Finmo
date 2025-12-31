import axios from "./axios";

export const getInsight = async () => {
  const res = await axios.get("/insight/full");
  return res.data;
};
