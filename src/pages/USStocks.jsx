import { useEffect, useState } from "react";
import { getAssets } from "../api/asset";

export default function USStocks() {
  const [assets, setAssets] = useState([]);

  useEffect(() => {
    getAssets().then((data) =>
      setAssets(data.filter((a) => !a.symbol.endsWith(".KS") && a.type === "STOCK"))
    );
  }, []);

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold mb-6 text-gray-800">해외주식</h1>

      <div className="grid gap-4">
        {assets.map((a) => {
          const profit = (a.currentPrice - a.avgPrice) * a.quantity;
          const profitRate = (profit / (a.avgPrice * a.quantity)) * 100 || 0;

          return (
            <div
              key={a.id}
              className="bg-white p-6 rounded-xl shadow-md hover:shadow-lg transition"
            >
              <div className="flex justify-between">
                <div className="text-lg font-bold">{a.name}</div>
                <div className="text-sm text-gray-500">{a.symbol}</div>
              </div>

              <div className="grid grid-cols-3 text-center mt-4">
                <div>
                  <p className="text-gray-500 text-sm">평균단가</p>
                  <p>{a.avgPrice.toLocaleString()}원</p>
                </div>
                <div>
                  <p className="text-gray-500 text-sm">현재가</p>
                  <p>{a.currentPrice.toLocaleString()}원</p>
                </div>
                <div className={profit >= 0 ? "text-green-600" : "text-red-600"}>
                  <p className="text-gray-500 text-sm">수익률</p>
                  <p>{profitRate.toFixed(2)}%</p>
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
