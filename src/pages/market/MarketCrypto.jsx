// src/pages/market/MarketCrypto.jsx
import { useEffect, useState } from "react";
import { getCryptoTop } from "../../api/market";
import MarketCard from "../../components/market/MarketCard";

export default function MarketCrypto() {
  const [list, setList] = useState([]);

  useEffect(() => {
    getCryptoTop().then(setList);
  }, []);

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800">암호화폐 Top 30</h1>

      <div className="grid grid-cols-3 gap-6">
        {list.map(coin => (
          <MarketCard key={coin.id} item={coin} />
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
