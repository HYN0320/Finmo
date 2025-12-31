import api from "./axios";

// 이번 달 지출 조회
export const getThisMonthExpense = () =>
  api.get("/api/expenses").then((res) => res.data);

// 지출 추가
export const addExpense = (expense) =>
  api.post("/api/expenses", expense).then((res) => res.data);

// 카테고리 분석
export const getExpenseCategorySummary = () =>
  api.get("/api/expenses/summary/category").then((res) => res.data);

// 월별 지출 추이
export const getMonthlyExpenseSummary = () =>
  api.get("/api/expenses/summary/monthly").then((res) => res.data);
