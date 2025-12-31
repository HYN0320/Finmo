// src/components/market/MarketCard.jsx
export default function MarketCard({ item }) {
  const price = item.price?.toLocaleString() || "-";
  return (
    <div className="bg-white p-6 rounded-xl shadow-md hover:-translate-y-1 hover:shadow-xl transition cursor-pointer border border-gray-200">
      <div className="flex justify-between items-center">
        <p className="text-lg font-bold text-gray-900">{item.name}</p>
        <span className="text-sm text-gray-500">{item.symbol}</span>
      </div>

      <div className="mt-3 text-right">
        <p className="text-2xl font-bold text-indigo-600">{price} 원</p>
      </div>
    </div>
  );
}
