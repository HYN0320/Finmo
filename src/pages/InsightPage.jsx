import { useEffect, useState } from "react";
import api from "../api/axios";

export default function InsightPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  // 헬퍼 함수들 여기로 옮김 → 빨간 줄 사라짐!
  const formatLargeNumber = (num) => {
    return Math.round(Number(num)).toLocaleString();
  };

  const formatPercent = (num) => {
    const fixed = Number(num).toFixed(2);
    return fixed.endsWith('.00') ? fixed.slice(0, -3) : fixed;
  };

  const loadInsight = async () => {
    setLoading(true);
    try {
      const res = await api.get("/api/insight/full");
      setData(res.data);
    } catch (err) {
      console.error(err);
      setData({ error: "AI 인사이트 생성 중 문제가 발생했습니다." });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadInsight();
  }, []);

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600 mx-auto mb-4"></div>
          <p className="text-gray-600">인사이트를 생성하는 중입니다...</p>
        </div>
      </div>
    );
  }

  if (!data || data.error) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <p className="text-red-600 text-lg">{data?.error || "데이터를 불러오지 못했습니다."}</p>
      </div>
    );
  }

  const { insights, riskScore, riskDescription, tradeSummary, meta } = data;

  return (
    <div className="min-h-screen bg-gray-50 py-12 px-6">
      <div className="max-w-6xl mx-auto space-y-16">

        {/* 헤더 */}
        <div className="text-center">
          <h1 className="text-5xl font-bold text-gray-900">AI 투자 인사이트</h1>
          <p className="mt-3 text-lg text-gray-600">포트폴리오 분석 리포트</p>
        </div>

        {/* 요약 카드 4개 */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
          {/* 총자산 */}
          <div className="bg-white rounded-2xl shadow-md border border-gray-200 p-6 hover:shadow-lg transition-shadow duration-200">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">총자산</p>
                <p className="text-2xl font-bold text-indigo-600 mt-2">
                  {formatLargeNumber(meta.totalAsset)} 원
                </p>
              </div>
              <div className="w-12 h-12 bg-indigo-100 rounded-xl flex items-center justify-center">
                <svg className="w-7 h-7 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
            </div>
          </div>

          {/* 수익률 */}
          <div className="bg-white rounded-2xl shadow-md border border-gray-200 p-6 hover:shadow-lg transition-shadow duration-200">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">수익률</p>
                <p className={`text-2xl font-bold mt-2 ${meta.profitRate >= 0 ? 'text-green-600' : 'text-red-600'}`}>
                  {meta.profitRate >= 0 ? '+' : ''}{formatPercent(meta.profitRate)}%
                </p>
              </div>
              <div className={`w-12 h-12 rounded-xl flex items-center justify-center ${meta.profitRate >= 0 ? 'bg-green-100' : 'bg-red-100'}`}>
                <svg className={`w-7 h-7 ${meta.profitRate >= 0 ? 'text-green-600' : 'text-red-600'}`} fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" />
                </svg>
              </div>
            </div>
          </div>

          {/* 자산 비중 */}
          <div className="bg-blue-50 rounded-2xl shadow-md border border-blue-200 p-6 hover:shadow-lg transition-shadow duration-200">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-700">자산 비중</p>
                <div className="mt-3 space-y-1 text-lg font-semibold text-blue-700">
                  <div>국내 <span className="font-bold text-xl">{formatPercent(meta.krRatio)}%</span></div>
                  <div>해외 <span className="font-bold text-xl">{formatPercent(meta.usRatio)}%</span></div>
                  <div>암호화폐 <span className="font-bold text-xl">{formatPercent(meta.cryptoRatio)}%</span></div>
                </div>
              </div>
              <div className="w-12 h-12 bg-blue-200 rounded-xl flex items-center justify-center">
                <svg className="w-7 h-7 text-blue-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
                </svg>
              </div>
            </div>
          </div>

          {/* 위험 점수 */}
          <div className="bg-white rounded-2xl shadow-md border border-gray-200 p-6 hover:shadow-lg transition-shadow duration-200">
            <div className="flex items-start justify-between">
              <div className="flex-1">
                <p className="text-sm font-medium text-gray-600">위험 점수</p>
                <p className="text-3xl font-bold text-purple-600 mt-2">{riskScore}점</p>
                <p className="text-xs text-gray-500 mt-2 leading-relaxed">{riskDescription}</p>
              </div>
              <div className="w-12 h-12 bg-purple-100 rounded-xl flex items-center justify-center ml-4">
                <svg className="w-7 h-7 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
              </div>
            </div>
          </div>
        </div>

        {/* 인사이트 리스트 */}
        <section className="space-y-10">
          <h2 className="text-3xl font-bold text-center text-gray-900">포트폴리오 분석 인사이트</h2>
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
            {insights.map((text, i) => (
              <div key={i} className="bg-white rounded-2xl shadow-sm border border-gray-200 p-8 hover:shadow-md transition-shadow duration-200">
                <div className="flex items-center gap-4 mb-5">
                  <div className="w-10 h-10 rounded-full bg-indigo-600 flex items-center justify-center text-white text-lg font-bold">
                    {i + 1}
                  </div>
                  <h3 className="text-xl font-bold text-gray-900">인사이트 {i + 1}</h3>
                </div>
                <p className="text-gray-700 leading-relaxed">{text}</p>
              </div>
            ))}
          </div>
        </section>

        {/* 거래 요약 */}
        <section className="bg-white rounded-2xl shadow-sm border border-gray-200 p-8 max-w-4xl mx-auto">
          <h2 className="text-2xl font-bold text-gray-900 mb-6">최근 거래 요약</h2>
          <p className="text-gray-700 leading-relaxed mb-6">{tradeSummary.summary}</p>
          <ul className="space-y-3">
            {tradeSummary.patterns.map((p, idx) => (
              <li key={idx} className="flex items-start gap-3">
                <span className="mt-1.5 w-1.5 h-1.5 rounded-full bg-indigo-600 flex-shrink-0"></span>
                <span className="text-gray-700">{p}</span>
              </li>
            ))}
          </ul>
        </section>

        {/* 새로고침 버튼 */}
        <div className="text-center">
          <button
            onClick={loadInsight}
            className="inline-flex items-center gap-2 px-6 py-3 bg-indigo-600 text-white font-medium rounded-xl hover:bg-indigo-700 transition-all duration-200 shadow-sm hover:shadow-md"
          >
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 4v5h.582M20 20v-5h-.582M19.418 4.582a8 8 0 010 11.314M4.582 19.418a8 8 0 010-11.314" />
            </svg>
            인사이트 다시 생성하기
          </button>
        </div>
      </div>
    </div>
  );
}