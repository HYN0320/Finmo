// src/pages/Expenses.jsx
import { useEffect, useState } from "react";
import { getThisMonthExpense, addExpense } from "../api/expenses";

export default function Expenses() {
  const [expenses, setExpenses] = useState([]);
  const [expense, setExpense] = useState({ category: "", amount: 0 });
  const [loading, setLoading] = useState(true);

  const loadExpenses = async () => {
    try {
      setLoading(true);
      const data = await getThisMonthExpense();
      setExpenses(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadExpenses();
  }, []);

  const submit = async () => {
    if (!expense.category.trim() || !expense.amount) {
      alert("카테고리와 금액을 입력해주세요!");
      return;
    }
    await addExpense({
      ...expense,
      spentAt: new Date(),
    });
    setExpense({ category: "", amount: 0 });
    loadExpenses();
  };

  const total = expenses.reduce((sum, e) => sum + e.amount, 0);

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50 to-indigo-100 py-12 px-6">
      <div className="max-w-5xl mx-auto">

        {/* 헤더 - Assets랑 똑같은 고급스러운 블루 톤 */}
        <div className="text-center mb-12">
          <h1 className="text-6xl font-extrabold text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-emerald-600 mb-4">
            이번 달 지출
          </h1>
          <div className="text-5xl font-bold text-emerald-600">
            {total.toLocaleString()}원
          </div>
          <p className="text-xl text-slate-600 mt-4">현명한 소비를 응원합니다</p>
        </div>

        {/* 입력창 - Assets 입력창 느낌 그대로 */}
        <div className="bg-white/95 backdrop-blur-lg rounded-3xl shadow-2xl p-10 mb-12 border border-white/50">
          <div className="flex flex-col sm:flex-row gap-6 justify-center items-end max-w-3xl mx-auto">
            <div className="flex-1">
              <input
                type="text"
                placeholder="어디에 쓰셨나요?"
                className="w-full px-8 py-5 text-lg rounded-2xl border-2 border-blue-200 focus:border-emerald-500 focus:outline-none focus:ring-4 focus:ring-emerald-100 transition-all duration-300 placeholder:text-slate-400"
                value={expense.category}
                onChange={(e) => setExpense({ ...expense, category: e.target.value })}
              />
            </div>
            <div className="w-56">
              <input
                type="number"
                placeholder="금액"
                className="w-full px-8 py-5 text-lg rounded-2xl border-2 border-blue-200 focus:border-emerald-500 focus:outline-none focus:ring-4 focus:ring-emerald-100 transition-all duration-300 text-right font-bold"
                value={expense.amount || ""}
                onChange={(e) => setExpense({ ...expense, amount: Number(e.target.value) || 0 })}
              />
            </div>
            <button
              onClick={submit}
              className="px-12 py-5 bg-gradient-to-r from-emerald-500 to-blue-600 text-white font-bold text-xl rounded-2xl shadow-xl hover:shadow-2xl transform hover:scale-105 transition-all duration-300"
            >
              지출 추가
            </button>
          </div>
        </div>

        {/* 로딩 & 빈 상태 */}
        {loading ? (
          <div className="text-center py-20">
            <div className="inline-block animate-spin rounded-full h-16 w-16 border-8 border-blue-200 border-t-emerald-600"></div>
            <p className="text-2xl text-slate-600 mt-6">지출 내역을 불러오는 중...</p>
          </div>
        ) : expenses.length === 0 ? (
          <div className="text-center py-24 bg-white/80 backdrop-blur rounded-3xl shadow-xl">
            <div className="text-9xl mb-6">💸</div>
            <p className="text-3xl font-bold text-slate-700 mb-2">아직 지출이 없습니다</p>
            <p className="text-xl text-slate-500">절약 중이시군요!</p>
          </div>
        ) : (
          <div className="space-y-5">
            {expenses.map((e, i) => (
              <div
                key={e.id}
                className="bg-white/95 backdrop-blur-lg rounded-3xl shadow-xl p-8 flex justify-between items-center hover:shadow-2xl transform hover:-translate-y-1 transition-all duration-300 border border-blue-100"
                style={{ animationDelay: `${i * 50}ms` }}
              >
                <div className="flex items-center gap-6">
                  <div className="w-16 h-16 bg-gradient-to-br from-emerald-400 to-blue-600 rounded-2xl flex items-center justify-center text-3xl text-white font-bold shadow-lg">
                    ₩
                  </div>
                  <div>
                    <h3 className="text-3xl font-bold text-slate-800">{e.category}</h3>
                    <p className="text-slate-500 text-lg">{e.spentAt?.substring(0, 10)}</p>
                  </div>
                </div>
                <div className="text-right">
                  <div className="text-4xl font-extrabold text-emerald-600">
                    {e.amount.toLocaleString()}원
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}