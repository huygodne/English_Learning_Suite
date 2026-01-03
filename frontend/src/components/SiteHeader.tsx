import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useQuickPanel } from '../contexts/QuickPanelContext';
import UniversalSearchBar from './UniversalSearchBar';

export type NavKey = 'home' | 'lessons' | 'tests' | 'profile' | 'library' | 'recommendations' | 'teacher' | 'my-classrooms';

interface SiteHeaderProps {
  active?: NavKey;
  className?: string;
}

// Helper function to get navigation items based on user role
export const getNavItems = (isAdmin: boolean, isTeacher: boolean): Array<{ key: NavKey; label: string; to: string }> => {
  // For ADMIN and TEACHER: only show Trang chủ and Hồ sơ
  if (isAdmin || isTeacher) {
    return [
      { key: 'home', label: 'Trang chủ', to: '/' },
      { key: 'profile', label: 'Hồ sơ', to: '/profile' }
    ];
  }

  // For regular users: show all items including Lớp học
  return [
    { key: 'home', label: 'Trang chủ', to: '/' },
    { key: 'lessons', label: 'Bài học', to: '/lessons' },
    { key: 'tests', label: 'Kiểm tra', to: '/tests' },
    { key: 'library', label: 'Thư viện', to: '/library' },
    { key: 'recommendations', label: 'AI Gợi ý', to: '/recommendations' },
    { key: 'profile', label: 'Hồ sơ', to: '/profile' },
    { key: 'my-classrooms', label: 'Lớp học', to: '/my-classrooms' }
  ];
};

// Default nav items for backward compatibility
export const navItems: Array<{ key: NavKey; label: string; to: string }> = [
  { key: 'home', label: 'Trang chủ', to: '/' },
  { key: 'lessons', label: 'Bài học', to: '/lessons' },
  { key: 'tests', label: 'Kiểm tra', to: '/tests' },
  { key: 'library', label: 'Thư viện', to: '/library' },
  { key: 'recommendations', label: 'AI Gợi ý', to: '/recommendations' },
  { key: 'profile', label: 'Hồ sơ', to: '/profile' }
];

const SiteHeader: React.FC<SiteHeaderProps> = ({ active, className = '' }) => {
  const { isAuthenticated, user, logout, isAdmin, isTeacher } = useAuth();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const { toggle: toggleQuickPanel } = useQuickPanel();
  
  // Get navigation items based on user role
  const navItemsToShow = isAuthenticated ? getNavItems(isAdmin || false, isTeacher || false) : [];

  return (
    <header className={`relative z-[30] bg-white/75 backdrop-blur-xl border-b border-white/60 shadow-[0_20px_60px_-35px_rgba(15,23,42,0.45)] ${className}`}>
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between gap-2 py-4">
          <div className="flex items-center gap-2 flex-shrink-0">
            {isAuthenticated && (
              <button
                onClick={toggleQuickPanel}
                className="p-2 rounded-xl border border-transparent hover:border-primary-100 hover:bg-primary-50/60 text-primary-600 transition-all duration-300 flex-shrink-0"
                aria-label="Mở bảng nhanh"
              >
                <svg className="w-6 h-6 text-gray-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h10M4 18h6" />
                </svg>
              </button>
            )}
            <Link to="/" className="flex items-center gap-2 flex-shrink-0">
              <span className="inline-flex items-center justify-center w-10 h-10 rounded-xl bg-gradient-to-br from-primary-500 to-secondary-500 text-white font-semibold text-lg flex-shrink-0">
                EL
              </span>
              <span className="hidden xl:inline text-base font-bold text-slate-800 whitespace-nowrap">English Learning Suite</span>
              <span className="xl:hidden text-base font-bold text-slate-800 whitespace-nowrap">ELS</span>
            </Link>
          </div>

          {/* Menu + search bar are available only after login */}
          {isAuthenticated && (
            <div className="hidden lg:flex flex-1 items-center justify-center gap-4 min-w-0 mx-4">
              <nav className="flex items-center gap-2 flex-shrink-0">
                {navItemsToShow.map((item) => {
                  const isActive = active === item.key;
                  return (
                    <Link
                      key={item.key}
                      to={item.to}
                      className={`px-2.5 py-2 text-xs font-semibold rounded-xl whitespace-nowrap transition-all duration-300 ${
                        isActive
                          ? 'text-primary-600 bg-primary-50'
                          : 'text-slate-600 hover:text-primary-600 hover:bg-primary-50'
                      }`}
                    >
                      {item.label}
                    </Link>
                  );
                })}
              </nav>

              <div className={`flex-shrink-0 ${navItemsToShow.length > 6 ? 'w-32' : 'w-40'}`}>
                <UniversalSearchBar />
              </div>
            </div>
          )}

          <div className="hidden md:flex items-center gap-3 flex-shrink-0">
            {isAuthenticated ? (
              <button
                onClick={logout}
                className="px-3 py-2 text-xs font-semibold text-slate-600 rounded-xl border border-slate-200 hover:border-primary-200 hover:text-primary-600 transition-colors duration-300 whitespace-nowrap"
              >
                Đăng xuất
              </button>
            ) : (
              <>
                <Link to="/login" className="nav-link">
                  Đăng nhập
                </Link>
                <Link to="/register" className="btn-primary">
                  Đăng ký
                </Link>
              </>
            )}
          </div>

          {isAuthenticated && (
            <button
              className="md:hidden p-2 rounded-xl border border-transparent text-slate-700 hover:text-primary-600 hover:border-primary-200 transition-all duration-300"
              onClick={() => setMobileMenuOpen((prev) => !prev)}
              aria-label="Toggle navigation menu"
            >
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                {mobileMenuOpen ? (
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                ) : (
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
                )}
              </svg>
            </button>
          )}
        </div>
      </div>

      {isAuthenticated && mobileMenuOpen && (
        <div className="md:hidden border-t border-slate-200 bg-white shadow-lg">
          <div className="px-4 py-6 space-y-4">
            {navItemsToShow.map((item) => {
              const isActive = active === item.key;
              return (
                <Link
                  key={item.key}
                  to={item.to}
                  onClick={() => setMobileMenuOpen(false)}
                  className={`block text-base font-semibold rounded-xl px-3 py-2 transition-colors duration-300 ${
                    isActive
                      ? 'text-primary-600 bg-primary-50'
                      : 'text-slate-600 hover:text-primary-600 hover:bg-primary-50'
                  }`}
                >
                  {item.label}
                </Link>
              );
            })}

            <div className="border-t border-slate-200 pt-4">
              {isAuthenticated ? (
                <button
                  onClick={() => {
                    setMobileMenuOpen(false);
                    logout();
                  }}
                  className="block w-full text-left px-3 py-2 text-base font-semibold text-slate-600 rounded-xl hover:text-primary-600 hover:bg-primary-50 transition-colors duration-300"
                >
                  Đăng xuất
                </button>
              ) : (
                <div className="space-y-3">
                  <Link
                    to="/login"
                    onClick={() => setMobileMenuOpen(false)}
                    className="block text-base font-semibold text-slate-600 rounded-xl px-3 py-2 hover:text-primary-600 hover:bg-primary-50 transition-colors duration-300"
                  >
                    Đăng nhập
                  </Link>
                  <Link
                    to="/register"
                    onClick={() => setMobileMenuOpen(false)}
                    className="block text-center btn-primary"
                  >
                    Đăng ký
                  </Link>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </header>
  );
};

export default SiteHeader;

