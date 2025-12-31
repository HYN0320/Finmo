// src/components/card/AddCardPayModal.jsx

import { useState } from "react";
import { addCardPayment } from "../../api/cardPayment";

export default function AddCardPayModal({ onClose, onSuccess }) {
  const [form, setForm] = useState({
    cardName: "",
    amount: "",
    payAt: "",
  });

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async () => {
    if (!form.cardName.trim() || !form.amount || !form.payAt) {
      alert("모든 항목을 입력해주세요.");
      return;
    }

    try {
      await addCardPayment({
        cardName: form.cardName.trim(),
        amount: Number(form.amount),
        payAt: form.payAt,
      });

      alert("카드 결제 예정이 추가되었습니다!");
      onSuccess();
    } catch (err) {
      console.error(err);
      alert("저장에 실패했습니다. 다시 시도해주세요.");
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black bg-opacity-60 backdrop-blur-sm"
      onClick={onClose}
    >
      {/* 모달 본체 - 클릭 시 닫히지 않게 방지 */}
      <div
        className="w-full max-w-md transform overflow-hidden rounded-2xl bg-white shadow-2xl transition-all animate-in fade-in zoom-in-95 duration-200"
        onClick={(e) => e.stopPropagation()}
      >
        {/* 헤더 */}
        <div className="bg-gradient-to-r from-emerald-500 to-emerald-600 px-8 py-6 text-white">
          <h2 className="text-2xl font-bold">카드 결제 예정 추가</h2>
          <p className="mt-1 text-emerald-100">다가오는 카드 결제일을 등록하세요</p>
        </div>

        {/* 본문 */}
        <div className="p-8 space-y-6">
          {/* 카드명 */}
          <div>
            <label className="block text-sm font-semibold text-slate-700 mb-2">
              카드명
            </label>
            <input
              type="text"
              name="cardName"
              value={form.cardName}
              onChange={handleChange}
              placeholder="예: 신한 더베스트 프리미엄"
              className="w-full px-4 py-3 border border-slate-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent transition"
            />
          </div>

          {/* 금액 */}
          <div>
            <label className="block text-sm font-semibold text-slate-700 mb-2">
              결제 예정 금액
            </label>
            <input
              type="number"
              name="amount"
              value={form.amount}
              onChange={handleChange}
              placeholder="0"
              className="w-full px-4 py-3 border border-slate-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent transition"
            />
          </div>

          {/* 결제일 */}
          <div>
            <label className="block text-sm font-semibold text-slate-700 mb-2">
              결제일
            </label>
            <input
              type="date"
              name="payAt"
              value={form.payAt}
              onChange={handleChange}
              className="w-full px-4 py-3 border border-slate-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent transition"
            />
          </div>
        </div>

        {/* 하단 버튼 */}
        <div className="flex justify-end gap-3 px-8 pb-8">
          <button
            onClick={onClose}
            className="px-6 py-3 text-slate-700 font-medium bg-slate-100 hover:bg-slate-200 rounded-xl transition-all transform hover:scale-105"
          >
            취소
          </button>
          <button
            onClick={handleSubmit}
            className="px-8 py-3 font-semibold text-white bg-gradient-to-r from-emerald-500 to-emerald-600 hover:from-emerald-600 hover:to-emerald-700 rounded-xl shadow-lg hover:shadow-xl transition-all transform hover:scale-105"
          >
            저장하기
          </button>
        </div>
      </div>
    </div>
  );
}