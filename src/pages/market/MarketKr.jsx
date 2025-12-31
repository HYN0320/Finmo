// src/pages/market/MarketKr.jsx
import { useEffect, useState } from "react";
import { getKrTop } from "../../api/market";
import MarketCard from "../../components/market/MarketCard";

export default function MarketKr() {
  const [list, setList] = useState([]);

  useEffect(() => {
    getKrTop().then(setList);
  }, []);

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">국내 주식 Top 30</h1>

      <div className="grid grid-cols-3 gap-6">
        {list.map(stock => (
          <MarketCard key={stock.id} item={stock} />
        ))}
      </div>

      {list.length === 0 && (
        <p className="text-gray-500 text-center py-10">
          데이터 수집 중... 잠시 후 자동 갱신됩니다.
        </p>
      )}
    </div>
  );
}
