import { useEffect, useState } from "react";
import api from "../api/axios";
import { useParams, useNavigate } from "react-router-dom";

export default function AssetDetail() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [asset, setAsset] = useState(null);
  const [trades, setTrades] = useState([]);
  const [trade, setTrade] = useState({ type: "BUY", price: 0, quantity: 0 });

  useEffect(() => {
    api.get(`/api/assets/${id}`).then(r => setAsset(r.data));
    api.get(`/api/trades/${id}`).then(r => setTrades(r.data));
  }, [id]);

  const addTrade = async () => {
    await api.post(`/api/trades/${id}`, trade);
    window.location.reload();
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 to-slate-100 py-12 px-6">
      <div className="max-w-5xl mx-auto space-y-10">

        {/* 뒤로가기 */}
        <button
          onClick={() => navigate("/assets")}
          className="text-sm text-slate-500 hover:text-slate-900"
        >
          ← 자산 목록으로
        </button>

        <h1 className="text-4xl font-bold text-slate-900 text-center mb-6">
          {asset?.name}
        </h1>

        {/* 매수/매도 입력 */}
        <div className="bg-white p-8 rounded-2xl shadow-lg border border-slate-200">
          <h2 className="font-bold text-slate-900 text-lg mb-6 text-center">거래 입력</h2>

          <div className="flex flex-wrap gap-4 justify-center">
            <select
              className="border border-slate-300 px-4 py-2 rounded-xl"
              value={trade.type}
              onChange={(e) => setTrade({ ...trade, type: e.target.value })}
            >
              <option value="BUY">매수</option>
              <option value="SELL">매도</option>
            </select>

            <input
              type="number"
              placeholder="단가"
              className="border border-slate-300 px-4 py-2 rounded-xl focus:ring-indigo-500 outline-none"
              onChange={(e) => setTrade({ ...trade, price: Number(e.target.value) })}
            />

            <input
              type="number"
              placeholder="수량"
              className="border border-slate-300 px-4 py-2 rounded-xl focus:ring-indigo-500 outline-none"
              onChange={(e) => setTrade({ ...trade, quantity: Number(e.target.value) })}
            />

            <button
              className="bg-indigo-600 hover:bg-indigo-700 text-white px-6 py-2 rounded-xl font-semibold shadow-md transition"
              onClick={addTrade}
            >
              추가
            </button>
          </div>
        </div>

        {/* 거래 내역 테이블 */}
        <div className="bg-white rounded-2xl shadow-xl overflow-hidden border border-slate-200">
          <table className="w-full text-center text-slate-800">
            <thead className="bg-slate-100">
              <tr className="text-slate-600 text-sm font-medium">
                <th className="py-4">구분</th>
                <th className="py-4">단가</th>
                <th className="py-4">수량</th>
                <th className="py-4">거래일</th>
              </tr>
            </thead>
            <tbody>
              {trades.map(t => (
                <tr key={t.id} className="border-t hover:bg-slate-50 transition">
                  <td className="py-4 font-semibold">
                    {t.type === "BUY" ? "매수" : "매도"}
                  </td>
                  <td>{t.price.toLocaleString()} 원</td>
                  <td>{t.quantity.toLocaleString()}</td>
                  <td>{t.tradedAt?.substring(0, 10)}</td>
                </tr>
              ))}
            </tbody>
          </table>

          {trades.length === 0 && (
            <p className="py-6 text-slate-500 text-center">
              거래 내역이 없습니다.
            </p>
          )}
        </div>

      </div>
    </div>
  );
}
