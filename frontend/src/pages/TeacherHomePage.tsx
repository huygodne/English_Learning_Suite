import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import ScenicBackground from '../components/ScenicBackground';
import { useAuth } from '../contexts/AuthContext';
import { useQuickPanel } from '../contexts/QuickPanelContext';
import HomeHeader from './home/components/HomeHeader';
import TeacherDashboard from './teacher/TeacherDashboard';
import SiteFooter from './home/components/SiteFooter';

const TeacherHomePage: React.FC = () => {
  const { isAuthenticated, user, logout } = useAuth();
  const navigate = useNavigate();
  const { toggle: toggleQuickPanel } = useQuickPanel();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  return (
    <div className="relative min-h-screen">
      <ScenicBackground variant="mountain" />

      <HomeHeader
        isAuthenticated={isAuthenticated}
        userName={user?.fullName}
        onLogout={logout}
        mobileMenuOpen={mobileMenuOpen}
        onToggleMobileMenu={() => setMobileMenuOpen((prev) => !prev)}
        onToggleHamburgerMenu={toggleQuickPanel}
      />

      {/* Teacher Dashboard Content */}
      <div className="relative z-10">
        <TeacherDashboard />
      </div>

      <SiteFooter />
    </div>
  );
};

export default TeacherHomePage;


