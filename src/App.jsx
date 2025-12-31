// src/App.jsx
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { useAuth } from "./hooks/useAuth";

import Login from "./pages/Login";
import Signup from "./pages/Singup";
import Dashboard from "./pages/Dashboard";
import Assets from "./pages/Assets";
import AssetDetail from "./pages/AssetDetail";
import Expenses from "./pages/Expenses";
import PendingPayments from "./pages/PendingPayments";

// 내 자산 페이지들
import KRStocks from "./pages/KRStocks";
import USStocks from "./pages/USStocks";
import CryptoPage from "./pages/CryptoPage";

// 시장 탐색 페이지들
import MarketKr from "./pages/market/MarketKr";
import MarketUs from "./pages/market/MarketUs";
import MarketCrypto from "./pages/market/MarketCrypto";

import InsightPage from "./pages/InsightPage";
import MainLayout from "./components/layout/MainLayout";

function App() {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center">
        <div className="text-white text-4xl font-bold animate-pulse">
          finmo 로딩 중...
        </div>
      </div>
    );
  }

  return (
    <BrowserRouter>
      <Routes>
        {/* 인증 필요 없는 페이지 */}
        <Route
          path="/login"
          element={!user ? <Login /> : <Navigate to="/dashboard" replace />}
        />
        <Route
          path="/signup"
          element={!user ? <Signup /> : <Navigate to="/dashboard" replace />}
        />

        {/* 로그인 필수 영역 */}
        {user && (
          <Route element={<MainLayout />}>
            <Route path="/dashboard" element={<Dashboard />} />

            {/* 내 자산 */}
            <Route path="/assets" element={<Assets />} />
            <Route path="/assets/:id" element={<AssetDetail />} />
            <Route path="/assets/kr" element={<KRStocks />} />
            <Route path="/assets/us" element={<USStocks />} />
            <Route path="/assets/crypto" element={<CryptoPage />} />

            {/* 지출 */}
            <Route path="/expenses" element={<Expenses />} />
            <Route path="/pending-payments" element={<PendingPayments />} />

            {/* 시장 탐색 */}
            <Route path="/market/stocks/kr" element={<MarketKr />} />
            <Route path="/market/stocks/us" element={<MarketUs />} />
            <Route path="/market/crypto" element={<MarketCrypto />} />

             <Route path="/insight" element={<InsightPage />} />

      
          </Route>
        )}

        {/* Redirect */}
        <Route
          path="*"
          element={<Navigate to={user ? "/dashboard" : "/login"} replace />}
        />
      </Routes>
    </BrowserRouter>
  );
}
export default App;
