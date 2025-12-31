import { useEffect, useState } from "react";
import { getAssets } from "../api/asset";
import {
  PieChart,
  Pie,
  Cell,
  ResponsiveContainer,
  Tooltip,
} from "recharts";

const COLORS = ["#3B82F6", "#6366F1", "#8B5CF6", "#EC4899", "#10B981"];

export default function ETFPage() {
  const [assets, setAssets] = useState([]);

  useEffect(() => {
    getAssets().then((data) =>
      setAssets(
        data
          .filter((a) => a.type === "ETF")
          .map((a) => ({
            name: a.name,
            value: a.currentPrice * a.quantity,
          }))
      )
    );
  }, []);

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">ETF 분석</h1>

      <div className="bg-white p-8 rounded-2xl shadow-md">
        <ResponsiveContainer width="100%" height={360}>
          <PieChart>
            <Pie
              data={assets}
              dataKey="value"
              nameKey="name"
              cx="50%"
              cy="50%"
              outerRadius={130}
              label={({ name, value }) =>
                `${name}: ${value.toLocaleString()} 원`
              }
            >
              {assets.map((_, i) => (
                <Cell key={i} fill={COLORS[i % COLORS.length]} />
              ))}
            </Pie>
            <Tooltip formatter={(value) => `${value.toLocaleString()} 원`} />
          </PieChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
