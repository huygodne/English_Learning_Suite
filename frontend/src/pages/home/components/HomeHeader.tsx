import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../../contexts/AuthContext';
import UniversalSearchBar from '../../../components/UniversalSearchBar';
import { navItems, getNavItems, type NavKey } from '../../../components/SiteHeader';

type HomeHeaderProps = {
  isAuthenticated: boolean;
  userName?: string;
  onLogout: () => void;
  mobileMenuOpen: boolean;
  onToggleMobileMenu: () => void;
  onToggleHamburgerMenu: () => void;
};

const ACTIVE_NAV: NavKey = 'home';

const HomeHeader: React.FC<HomeHeaderProps> = ({
  isAuthenticated,
  userName,
  onLogout,
  mobileMenuOpen,
  onToggleMobileMenu,
  onToggleHamburgerMenu
}) => {
  const { isAdmin, isTeacher } = useAuth();
  const navItemsToShow = isAuthenticated ? getNavItems(isAdmin || false, isTeacher || false) : [];
  
  return (
  <header className="relative z-[30] w-full bg-white/75 backdrop-blur-xl border-b border-white/60 shadow-[0_20px_60px_-35px_rgba(15,23,42,0.45)]">
    <div className="max-w-[1600px] mx-auto px-10">
      <div className="flex items-center justify-between py-4">
        <div className="flex items-center gap-3 flex-shrink-0">
          {isAuthenticated && (
            <button
              onClick={onToggleHamburgerMenu}
              className="p-2 rounded-xl border border-transparent hover:border-primary-100 hover:bg-primary-50/60 text-primary-600 transition-all duration-300 flex-shrink-0 cursor-pointer flex items-center justify-center"
              aria-label="Mở bảng nhanh"
            >
              <svg className="w-6 h-6 text-gray-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h10M4 18h6" />
              </svg>
            </button>
          )}

          <Link to="/" className="flex items-center gap-2.5 flex-shrink-0 cursor-pointer hover:opacity-80 transition-opacity">
            <span className="inline-flex items-center justify-center w-10 h-10 rounded-xl bg-gradient-to-br from-primary-500 to-secondary-500 text-white font-semibold text-lg flex-shrink-0">
              EL
            </span>
            <span className="hidden xl:inline text-base font-medium text-slate-800 whitespace-nowrap">English Learning Suite</span>
            <span className="xl:hidden text-base font-medium text-slate-800 whitespace-nowrap">ELS</span>
          </Link>
        </div>

        {/* Center area: menu + search bar */}
        {isAuthenticated && (
          <div className="hidden lg:flex flex-1 items-center justify-between min-w-0 mx-6">
            <nav className="flex items-center gap-8 flex-shrink-0">
              {navItemsToShow.map((item) => {
                const isActive = item.key === ACTIVE_NAV;
                return (
                  <Link
                    key={item.key}
                    to={item.to}
                    className={`px-2.5 py-2 text-base font-medium rounded-xl whitespace-nowrap transition-all duration-300 cursor-pointer flex items-center ${
                      isActive
                        ? 'text-primary-600 bg-primary-50'
                        : 'text-slate-600 hover:text-primary-600 hover:bg-gray-100'
                    }`}
                  >
                    {item.label}
                  </Link>
                );
              })}
            </nav>

            {!(isAdmin || isTeacher) && (
              <div className="flex-shrink-0 flex items-center w-56 ml-6">
                <UniversalSearchBar />
              </div>
            )}
          </div>
        )}

        <div className="hidden md:flex items-center gap-6 flex-shrink-0 ml-6">
          {isAuthenticated ? (
            <button
              onClick={onLogout}
              className="px-3 py-2 text-xs font-semibold text-slate-600 rounded-xl border border-slate-200 hover:border-primary-200 hover:text-primary-600 hover:bg-gray-50 transition-all duration-300 whitespace-nowrap cursor-pointer flex items-center"
            >
              Đăng xuất
            </button>
          ) : (
            <>
              <Link to="/login" className="nav-link cursor-pointer flex items-center hover:text-primary-600 transition-colors">
                Đăng nhập
              </Link>
              <Link to="/register" className="btn-primary cursor-pointer flex items-center hover:opacity-90 transition-opacity">
                Đăng ký
              </Link>
            </>
          )}
        </div>

        {isAuthenticated && (
          <button
            className="md:hidden p-2 rounded-xl border border-transparent text-slate-700 hover:text-primary-600 hover:border-primary-200 transition-all duration-300 cursor-pointer"
            onClick={onToggleMobileMenu}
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
      <div className="md:hidden bg-white border-t border-gray-200 shadow-lg">
        <div className="px-4 py-6 space-y-4">
          {navItemsToShow.map((item) => {
            const isActive = item.key === ACTIVE_NAV;
            return (
              <Link
                key={item.key}
                to={item.to}
                className={`block py-2 text-base font-medium transition-all duration-300 cursor-pointer ${
                  isActive ? 'text-primary-600 bg-primary-50 rounded-xl px-3' : 'text-gray-700 hover:text-primary-600 hover:bg-gray-100 rounded-xl px-3'
                }`}
              >
                {item.label}
              </Link>
            );
          })}
          <div className="border-t border-gray-200 pt-4">
            {isAuthenticated ? (
              <button
                onClick={onLogout}
                className="block text-gray-700 hover:text-primary-600 hover:bg-gray-100 py-2 text-base font-medium w-full text-left rounded-xl px-3 transition-all duration-300 cursor-pointer"
              >
                Đăng xuất
              </button>
            ) : (
              <>
                <Link to="/login" className="block text-gray-700 hover:text-primary-600 hover:bg-gray-100 py-2 text-base font-medium rounded-xl px-3 transition-all duration-300 cursor-pointer">
                  Đăng nhập
                </Link>
                <Link to="/register" className="btn-primary w-full text-center mt-4 cursor-pointer">
                  Đăng ký
                </Link>
              </>
            )}
          </div>
        </div>
      </div>
    )}
  </header>
  );
};

export default HomeHeader;

