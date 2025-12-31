// src/components/layout/MainLayout.jsx

import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../../hooks/useAuth";

export default function MainLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const navClass = ({ isActive }) =>
    `flex items-center gap-3 px-4 py-3 rounded-lg text-sm transition
     ${isActive ? "bg-primary text-white font-semibold" : "text-gray-300 hover:bg-gray-700"}`;

  const handleLogout = () => {
    logout();
  };

  return (
    <div className="flex min-h-screen bg-gray-100">
      {/* Sidebar */}
      <aside className="w-64 bg-gray-900 text-gray-200 p-6 flex flex-col justify-between">
        <div>
          {/* 브랜드 */}
          <div
            className="flex items-center gap-3 cursor-pointer mb-10"
            onClick={() => navigate("/dashboard")}
          >
            <div className="w-10 h-10 rounded-lg bg-primary text-white text-xl font-bold flex items-center justify-center">
              f
            </div>
            <p className="text-lg font-bold text-white">finmo</p>
          </div>

          {/* 메뉴 */}
          <nav className="space-y-2">
            <NavLink to="/dashboard" className={navClass}>대시보드</NavLink>

            <div className="text-xs text-gray-500 mt-4 mb-1">내 자산</div>
            <NavLink to="/assets" className={navClass}>자산 관리</NavLink>
            <NavLink to="/assets/kr" className={navClass}>국내 주식</NavLink>
            <NavLink to="/assets/us" className={navClass}>해외 주식</NavLink>
            <NavLink to="/assets/crypto" className={navClass}>암호화폐</NavLink>

            <NavLink to="/expenses" className={navClass}>지출 관리</NavLink>
            <NavLink to="/pending-payments" className={navClass}>카드 결제 예정</NavLink>

            <div className="text-xs text-gray-500 mt-4 mb-1">시장 탐색</div>
            <NavLink to="/market/stocks/kr" className={navClass}>국내 TOP30</NavLink>
            <NavLink to="/market/stocks/us" className={navClass}>해외 TOP30</NavLink>
            <NavLink to="/market/crypto" className={navClass}>코인 TOP30</NavLink>

            <div className="text-xs text-gray-500 mt-4 mb-1">AI 분석</div>
            <NavLink to="/insight" className={navClass}>AI 투자 인사이트</NavLink>
          </nav>
        </div>

        <p className="text-xs text-gray-500">© 2025 finmo</p>
      </aside>

      {/* 메인 컨텐츠 영역 */}
      <div className="flex-1 flex flex-col">
        <header className="bg-white border-b px-10 py-4 flex justify-between items-center shadow-sm">
          <span className="text-gray-700">
            안녕하세요,{" "}
            <strong className="text-primary">{user?.name || "사용자"}님</strong>
          </span>
          <button
            onClick={handleLogout}
            className="text-sm bg-red-500 text-white px-4 py-2 rounded-lg hover:bg-red-600 transition"
          >
            로그아웃
          </button>
        </header>

        <main className="flex-1 px-10 py-8">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
