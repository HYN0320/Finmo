// src/pages/Dashboard.jsx

import { useEffect, useState } from "react";
import { getDashboardSummary } from "../api/dashboard";
import { getExpenseCategorySummary, getMonthlyExpenseSummary } from "../api/expenses";
import { getAssetTypeSummary } from "../api/asset";
import { getMonthlyAssetValues } from "../api/assetHistory";
import { getAssetRanking, getInvestmentComparison } from "../api/analytics";

import { generateSampleData } from "../api/sample";
import AddCardPayModal from "../components/card/AddCardPayModal";

import {
  PieChart,
  Pie,
  Cell,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  BarChart,
  Bar,
  CartesianGrid,
  Legend,
} from "recharts";


// 자산 분석 색상
const ASSET_COLORS = ["#3B82F6", "#6366F1", "#8B5CF6", "#A78BFA", "#10B981", "#34D399", "#6EE7B7"];
// 지출 분석 색상
const EXPENSE_COLORS = ["#EF4444", "#F87171", "#FB923C", "#FDBA74", "#FBBF24", "#FCD34D", "#DC2626", "#B91C1C"];

/* ========== 색상 배열 추가 ========== */
const TOP_COLORS = ["#0EA5E9", "#3B82F6", "#6366F1", "#8B5CF6", "#10B981"];
const WORST_COLORS = ["#F87171", "#EF4444", "#DC2626", "#B91C1C", "#7F1D1D"];

export default function Dashboard() {
  const [summary, setSummary] = useState(null);

  const [assetData, setAssetData] = useState([]);
  const [categoryData, setCategoryData] = useState([]);
  const [monthlyData, setMonthlyData] = useState([]);

  const [monthlyAssetHistory, setMonthlyAssetHistory] = useState([]);
  const [ranking, setRanking] = useState({ top5: [], worst5: [] });
  const [investment, setInvestment] = useState([]);

  const [loading, setLoading] = useState(true);
  const [addCardModal, setAddCardModal] = useState(false);


  useEffect(() => {
    (async () => {
      setLoading(true);

      const [s, a, c, m, assetHistory, r, inv] = await Promise.all([
        getDashboardSummary(),
        getAssetTypeSummary(),
        getExpenseCategorySummary(),
        getMonthlyExpenseSummary(),
        getMonthlyAssetValues(),
        getAssetRanking(),
        getInvestmentComparison(),
      ]);

      const totalAssets = a.reduce((sum, asset) => sum + (asset.value || 0), 0);

      setSummary({ ...s, totalAssets });

      setAssetData(a);
      setCategoryData(c);
      setMonthlyData(m);

      setMonthlyAssetHistory(assetHistory);
      setRanking(r);
      setInvestment(inv);

      setLoading(false);
    })();
  }, []);


  const handleGenerateSample = async () => {
    await generateSampleData();
    location.reload();
  };


  if (loading || !summary) {
    return (
      <div className="flex items-center justify-center min-h-screen text-2xl text-gray-500">
        로딩 중...
      </div>
    );
  }

  return (
    <div className="space-y-12 p-6 max-w-7xl mx-auto">

      {/* 상단 버튼 */}
      <div className="flex justify-end gap-4">
        <button
          onClick={() => setAddCardModal(true)}
          className="px-6 py-3 rounded-xl font-medium text-white shadow-lg hover:shadow-xl transition-all hover:-translate-y-0.5"
          style={{ backgroundColor: "#10B981" }}
        >
          카드 결제 추가
        </button>
        <button
          onClick={handleGenerateSample}
          className="px-6 py-3 rounded-xl font-medium text-white shadow-lg hover:shadow-xl transition-all hover:-translate-y-0.5"
          style={{ backgroundColor: "#475569" }}
        >
          샘플 데이터 재생성
        </button>
      </div>


      {/* 요약 카드 */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        <SummaryCard title="총 자산" value={summary.totalAssets} color="#3B82F6" />
        <SummaryCard title="누적 수익" value={summary.totalProfit} color="#10B981" />
        <SummaryCard title="이번 달 지출" value={summary.monthlyExpense * -1} color="#EF4444" />
        <SummaryCard title="카드 결제 예정" value={summary.expectedPayment ?? 0} color="#F59E0B" />
      </div>


      {/* ------------------------------
          1행: 자산 비중 / 지출 비중
      ------------------------------ */}
      <SectionTitle text="자산 및 지출 분석" />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-10">

        {/* 자산 비중 Pie */}
        <ChartCard title="자산 비중">
          <ResponsiveContainer width="100%" height={350}>
            <PieChart>
              <Pie
                data={assetData}
                dataKey="value"
                nameKey="type"
                outerRadius={120}
                label
                animationDuration={800}
              >
                {assetData.map((_, i) => (
                  <Cell key={i} fill={ASSET_COLORS[i % ASSET_COLORS.length]} />
                ))}
              </Pie>
              <Tooltip formatter={(v) => `${v.toLocaleString()} 원`} />
            </PieChart>
          </ResponsiveContainer>
        </ChartCard>

        {/* 지출 비중 Pie */}
        <ChartCard title="지출 카테고리 비중">
          <ResponsiveContainer width="100%" height={350}>
            <PieChart>
              <Pie
                data={categoryData}
                dataKey="amount"
                nameKey="category"
                outerRadius={120}
                label
                animationDuration={800}
              >
                {categoryData.map((_, i) => (
                  <Cell key={i} fill={EXPENSE_COLORS[i % EXPENSE_COLORS.length]} />
                ))}
              </Pie>
              <Tooltip formatter={(v) => `${Math.abs(v).toLocaleString()} 원`} />
            </PieChart>
          </ResponsiveContainer>
        </ChartCard>

      </div>


      {/* ------------------------------
          2행: 월별 지출 & 월별 총자산
      ------------------------------ */}
      <SectionTitle text="월별 변화 추이" />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-10">

        {/* 월별 지출 */}
        <ChartCard title="월별 지출 변화">
          <ResponsiveContainer width="100%" height={300}>
            <LineChart data={monthlyData}>
              <XAxis dataKey="month" />
              <YAxis tickFormatter={(v) => `${(Math.abs(v) / 10000).toFixed(0)}만`} />
              <Tooltip formatter={(v) => `${Math.abs(v).toLocaleString()} 원`} />
              <Line type="monotone" dataKey="amount" stroke="#EF4444" strokeWidth={3} dot />
            </LineChart>
          </ResponsiveContainer>
        </ChartCard>

        {/* 월별 총자산 */}
        <ChartCard title="월별 총자산 변화">
          <ResponsiveContainer width="100%" height={300}>
            <LineChart data={monthlyAssetHistory}>
              <XAxis dataKey="date" />
              <YAxis tickFormatter={(v) => `${(v / 10000).toFixed(0)}만`} />
              <Tooltip formatter={(v) => `${v.toLocaleString()} 원`} />
              <Line type="linear" dataKey="value" stroke="#3B82F6" strokeWidth={3} dot />
            </LineChart>
          </ResponsiveContainer>
        </ChartCard>

      </div>


      {/* ------------------------------
          3행: 수익률 TOP5/WORST5 & 투자금 vs 평가금
      ------------------------------ */}
      <SectionTitle text="고급 자산 분석" />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-10">

        {/* TOP5 / WORST5 */}
{/* 수익률 TOP5 / WORST5 */}
<ChartCard title="수익률 TOP5 / WORST5">
  <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">

    {/* TOP5 */}
    <div>
      <h3 className="font-bold text-green-600 mb-2">TOP 5</h3>
      <ResponsiveContainer width="100%" height={250}>
        <BarChart
          data={ranking.top5}
          margin={{ top: 10, right: 20, left: 20, bottom: 10 }}
          layout="vertical"
        >
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis type="number" />
          <YAxis type="category" dataKey="name" width={90} />
          <Tooltip formatter={(v) => `${v.toFixed(2)} %`} />

          <Bar dataKey="profitRate" barSize={18}>
            {ranking.top5.map((_, index) => (
              <Cell
                key={index}
                fill={TOP_COLORS[index % TOP_COLORS.length]}
              />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div>

    {/* WORST5 */}
    <div>
      <h3 className="font-bold text-red-600 mb-2">WORST 5</h3>
      <ResponsiveContainer width="100%" height={250}>
        <BarChart
          data={ranking.worst5}
          margin={{ top: 10, right: 20, left: 20, bottom: 10 }}
          layout="vertical"
        >
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis type="number" />
          <YAxis type="category" dataKey="name" width={90} />
          <Tooltip formatter={(v) => `${v.toFixed(2)} %`} />

          <Bar dataKey="profitRate" barSize={18}>
            {ranking.worst5.map((_, index) => (
              <Cell
                key={index}
                fill={WORST_COLORS[index % WORST_COLORS.length]}
              />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div>

  </div>
</ChartCard>



        {/* 투자금 대비 평가금 */}
        <ChartCard title="투자금 vs 평가금 비교">
          <ResponsiveContainer width="100%" height={320}>
            <BarChart data={investment}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" />
              <YAxis tickFormatter={(v) => `${(v / 10000).toFixed(0)}만`} />
              <Tooltip formatter={(v) => `${v.toLocaleString()} 원`} />
              <Legend />
              <Bar dataKey="investedAmount" name="투자금" fill="#6366F1" />
              <Bar dataKey="currentValue" name="평가금" fill="#10B981" />
            </BarChart>
          </ResponsiveContainer>
        </ChartCard>

      </div>


      {/* 모달 */}
      {addCardModal && (
        <AddCardPayModal
          onClose={() => setAddCardModal(false)}
          onSuccess={() => {
            setAddCardModal(false);
            window.location.reload();
          }}
        />
      )}

    </div>
  );
}




/* ======================
   재사용 컴포넌트
====================== */

function SummaryCard({ title, value, color }) {
  const amount = value ?? 0;
  return (
    <div
      className="p-6 rounded-2xl shadow-md hover:shadow-xl transition-all hover:-translate-y-1"
      style={{
        backgroundColor: "#FFFFFF",
        borderLeft: `5px solid ${color}`,
      }}
    >
      <p className="text-sm text-slate-600">{title}</p>
      <p className="text-3xl font-bold mt-3" style={{ color }}>
        {amount.toLocaleString()} 원
      </p>
    </div>
  );
}


function SectionTitle({ text }) {
  return (
    <h2
      className="text-2xl font-bold pb-3 border-b-4 inline-block"
      style={{
        color: "#1E293B",
        borderBottomColor: "#10B981",
      }}
    >
      {text}
    </h2>
  );
}


function ChartCard({ title, children }) {
  return (
    <div className="p-8 rounded-2xl shadow-lg bg-white border border-slate-200">
      {title && <h3 className="text-lg font-semibold text-slate-700 mb-4">{title}</h3>}
      {children}
    </div>
  );
}
