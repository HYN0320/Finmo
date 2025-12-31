import { useEffect, useState } from "react";
import { Line } from "react-chartjs-2";
import {
  Chart as ChartJS,
  LineElement,
  PointElement,
  LinearScale,
  CategoryScale,
  Tooltip,
  Legend
} from "chart.js";
import api from "../../api/axios";

ChartJS.register(LineElement, PointElement, LinearScale, CategoryScale, Tooltip, Legend);

export default function ExpenseTrendChart() {
  const [data, setData] = useState(null);

  useEffect(() => {
    api.get("/api/expenses/monthly")
      .then((res) => setData(res.data))
      .catch(console.error);
  }, []);

  if (!data || data.length === 0) return <p>데이터 없음</p>;

  const labels = data.map((d) => d.month);
  const values = data.map((d) => d.amount);

  const chartData = {
    labels,
    datasets: [
      {
        label: "지출 금액",
        data: values,
        fill: false,
        borderColor: "#EF4444",
        tension: 0.3,
      },
    ],
  };

  return <Line data={chartData} />;
}
