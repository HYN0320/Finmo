import { useEffect, useState } from "react";
import { Pie } from "react-chartjs-2";
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from "chart.js";
import api from "../../api/axios";
ChartJS.register(ArcElement, Tooltip, Legend);

export default function PieChart() {
  const [data, setData] = useState(null);

  useEffect(() => {
    api.get("/api/assets/allocation")
      .then((res) => setData(res.data))
      .catch(console.error);
  }, []);

  if (!data || data.length === 0) return <p>데이터 없음</p>;

  const labels = data.map((d) => d.name);
  const values = data.map((d) => d.value);

  const chartData = {
    labels,
    datasets: [
      {
        label: "비중(%)",
        data: values,
        backgroundColor: [
          "#6366F1", "#8B5CF6", "#EC4899",
          "#F59E0B", "#10B981", "#3B82F6",
        ],
        borderWidth: 1,
      },
    ],
  };

  return <Pie data={chartData} />;
}
