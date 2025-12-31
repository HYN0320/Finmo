// src/pages/Assets.jsx
import { useEffect, useState } from "react";
import { getAssets } from "../api/asset";
import { useNavigate } from "react-router-dom";

export default function Assets() {
  const [assets, setAssets] = useState([]);
  const navigate = useNavigate();

  useEffect(() => {
    getAssets().then(setAssets);
  }, []);

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 to-slate-100 py-12 px-6">
      <div className="max-w-7xl mx-auto">
        <div className="text-center mb-12">
          <h1 className="text-5xl font-bold text-slate-900 mb-4">내 자산 포트폴리오</h1>
          <p className="text-xl text-slate-600">현재 보유 중인 모든 자산을 한눈에</p>
        </div>

        <div className="grid gap-6">
          {assets.map((a) => {
            const profit = (a.currentPrice - a.avgPrice) * a.quantity;
            const profitRate = ((a.currentPrice - a.avgPrice) / a.avgPrice) * 100;

            return (
              <div
                key={a.id}
                onClick={() => navigate(`/assets/${a.id}`)}
                className="bg-white rounded-2xl shadow-lg hover:shadow-2xl transition-all transform hover:-translate-y-1 cursor-pointer overflow-hidden border border-slate-200"
              >
                <div className="p-8">
                  <div className="flex justify-between items-start mb-6">
                    <div>
                      <h3 className="text-2xl font-bold text-slate-900">{a.name}</h3>
                      <p className="text-slate-500 mt-1">총 {a.quantity.toLocaleString()}주 보유</p>
                    </div>
                    <div className={`text-right ${profit >= 0 ? "text-emerald-600" : "text-red-600"}`}>
                      <p className="text-3xl font-bold">
                        {profit >= 0 ? "+" : ""}{profit.toLocaleString()}원
                      </p>
                      <p className="text-lg font-semibold">
                        {profitRate >= 0 ? "+" : ""}{profitRate.toFixed(2)}%
                      </p>
                    </div>
                  </div>

                  <div className="grid grid-cols-3 gap-6 text-center">
                    <div>
                      <p className="text-slate-500 text-sm">평균 단가</p>
                      <p className="text-xl font-bold text-slate-800">{a.avgPrice.toLocaleString()}원</p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-sm">현재가</p>
                      <p className="text-xl font-bold text-slate-800">{a.currentPrice.toLocaleString()}원</p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-sm">평가 금액</p>
                      <p className="text-xl font-bold text-emerald-600">
                        {(a.currentPrice * a.quantity).toLocaleString()}원
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}