import { useEffect, useState, useCallback } from "react";
import api from "../api/axios";
import Chart from "chart.js/auto";

let chartInstance = null;

export default function PendingPayments() {
  const [payments, setPayments] = useState([]);
  const [filteredCard, setFilteredCard] = useState("ALL");
  const [modalOpen, setModalOpen] = useState(false);
  const [newData, setNewData] = useState({
    cardName: "",
    amount: 0,
    payAt: "",
    memo: "",
  });

  const fetchData = useCallback(() => {
    api.get("/api/card-payments").then((res) => setPayments(res.data));
  }, []);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const addPayment = useCallback(async () => {
    await api.post("/api/card-payments", newData);
    setModalOpen(false);
    fetchData();
  }, [newData, fetchData]);

  const deletePayment = async (id) => {
    await api.delete(`/api/card-payments/${id}`);
    fetchData();
  };

const drawChart = useCallback(() => {
  const canvas = document.getElementById("paymentChart");
  if (!canvas) return;

  if (chartInstance) chartInstance.destroy();

  const ctx = canvas.getContext("2d");

  // Gradient 색상
  const gradient = ctx.createLinearGradient(0, 0, 0, 400);
  gradient.addColorStop(0, "rgba(99, 102, 241, 0.8)");
  gradient.addColorStop(1, "rgba(99, 102, 241, 0.1)");

  const months = ["01","02","03","04","05","06","07","08","09","10","11","12"];
  const grouped = months.map(m =>
    payments
      .filter(p => p.payAt?.substring(5, 7) === m)
      .reduce((sum, p) => sum + (p.amount || 0), 0)
  );

  chartInstance = new Chart(ctx, {
    type: "bar",
    data: {
      labels: months.map(m => `${m}월`),
      datasets: [
        {
          type: "bar",
          label: "월별 결제 예정 금액",
          data: grouped,
          backgroundColor: gradient,
          borderColor: "rgba(99, 102, 241, 1)",
          borderWidth: 2,
          borderRadius: 10,
        },
        {
          type: "line",
          label: "추세선",
          data: grouped,
          borderColor: "#4F46E5",
          borderWidth: 3,
          tension: 0.4,
          pointRadius: 4,
          pointBackgroundColor: "#fff",
          pointBorderColor: "#4F46E5",
        }
      ]
    },
    options: {
      animation: {
        duration: 1200,
        easing: "easeOutQuart"
      },
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: (context) =>
              ` ₩${context.raw.toLocaleString()}`
          }
        }
      },
      scales: {
        y: {
          beginAtZero: true,
          grid: { color: "#E5E7EB" }
        },
        x: {
          grid: { display: false }
        }
      }
    }
  });
}, [payments]);


  useEffect(() => {
    if (payments.length === 0) return;
    drawChart();
  }, [payments, drawChart]);

  const filteredPayments =
    filteredCard === "ALL"
      ? payments
      : payments.filter((p) => p.cardName === filteredCard);

  const daysToPayment = (date) => {
    if (!date) return 999;
    const today = new Date();
    const payDay = new Date(date);
    return Math.ceil((payDay - today) / 86400000);
  };

  return (
    <div className="space-y-10">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold text-gray-800">
          카드 결제 예정 리스트
        </h1>
        <button
          onClick={() => setModalOpen(true)}
          className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700"
        >
          + 결제 추가
        </button>
      </div>

      {/* 카드사 필터 */}
      <select
        className="border px-3 py-2 rounded-lg"
        value={filteredCard}
        onChange={(e) => setFilteredCard(e.target.value)}
      >
        <option value="ALL">전체 카드</option>
        {[...new Set(payments.map((p) => p.cardName))].map((card) => (
          <option key={card}>{card}</option>
        ))}
      </select>

      {/* 리스트 */}
      <div className="bg-white rounded-2xl shadow-lg p-6 border border-gray-200">
        <table className="w-full text-center text-gray-700">
          <thead className="bg-gray-100">
            <tr>
              <th className="py-3">카드명</th>
              <th className="py-3">금액</th>
              <th className="py-3">결제일</th>
              <th className="py-3">메모</th>
              <th className="py-3"></th>
            </tr>
          </thead>
          <tbody>
            {filteredPayments.length > 0 ? (
              filteredPayments.map((p) => (
                <tr key={p.id} className="border-t hover:bg-gray-50 transition">
                  <td className="py-3 font-semibold">{p.cardName}</td>
                  <td>{(p.amount || 0).toLocaleString()} 원</td>
                  <td
                    className={
                      p.payAt && daysToPayment(p.payAt) <= 3
                        ? "text-red-600 font-bold"
                        : "text-indigo-600 font-medium"
                    }
                  >
                    {p.payAt || "-"}
                  </td>
                  <td>{p.memo || "-"}</td>
                  <td>
                    <button
                      onClick={() => deletePayment(p.id)}
                      className="text-red-500 hover:underline"
                    >
                      삭제
                    </button>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan="5" className="py-6 text-gray-500">
                  결제 예정 내역이 없습니다
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {/* 차트 */}
      <div className="bg-white rounded-xl shadow-md p-6 border border-gray-200">
        <canvas id="paymentChart" height="100"></canvas>
      </div>

      {/* 추가 모달 */}
      {modalOpen && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center">
          <div className="bg-white p-6 rounded-xl shadow-xl w-96 space-y-4">
            <h2 className="text-xl font-bold">결제 내역 추가</h2>

            <input
              className="border p-2 w-full rounded-lg"
              placeholder="카드명"
              onChange={(e) =>
                setNewData({ ...newData, cardName: e.target.value })
              }
            />
            <input
              className="border p-2 w-full rounded-lg"
              type="number"
              placeholder="금액"
              onChange={(e) =>
                setNewData({ ...newData, amount: Number(e.target.value) })
              }
            />
            <input
              className="border p-2 w-full rounded-lg"
              type="date"
              onChange={(e) =>
                setNewData({ ...newData, payAt: e.target.value })
              }
            />
            <input
              className="border p-2 w-full rounded-lg"
              placeholder="메모"
              onChange={(e) =>
                setNewData({ ...newData, memo: e.target.value })
              }
            />

            <div className="flex justify-end gap-2">
              <button
                onClick={() => setModalOpen(false)}
                className="px-4 py-2 rounded"
              >
                취소
              </button>
              <button
                onClick={addPayment}
                className="px-4 py-2 rounded-lg bg-indigo-600 text-white"
              >
                추가
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
