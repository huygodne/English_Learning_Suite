import React from 'react';
import { BrowserRouter as Router, Routes, Route, useLocation, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import { ChatbotProvider } from './contexts/ChatbotContext';
import { QuickPanelProvider, useQuickPanel } from './contexts/QuickPanelContext';
import { ToastProvider } from './contexts/ToastContext';
import ProtectedRoute from './components/ProtectedRoute';
import FloatingChatbot from './components/FloatingChatbot';
import HomePage from './pages/HomePage';
import TeacherHomePage from './pages/TeacherHomePage';
import Login from './pages/Login';
import Register from './pages/Register';
import LessonsPage from './pages/LessonsPage';
import TestsPage from './pages/TestsPage';
import ProfilePage from './pages/ProfilePage';
import AdminPage from './pages/AdminPage';
import LessonDetailPage from './pages/LessonDetailPage';
import TestDetailPage from './pages/TestDetailPage';
import LibraryPage from './pages/LibraryPage';
import RecommendedLessons from './pages/RecommendedLessons';
import HamburgerDrawer from './pages/home/components/HamburgerDrawer';
import ForgotPasswordPage from './pages/ForgotPasswordPage';
import ResetPasswordPage from './pages/ResetPasswordPage';
import TeacherDashboard from './pages/teacher/TeacherDashboard';
import TeacherLayout from './layouts/TeacherLayout';
import MyClassroomsPage from './pages/MyClassroomsPage';

const AppContent = () => {
  const location = useLocation();
  const hideFloatingChatbot = ['/login', '/register'].includes(location.pathname);
  const { isAuthenticated, isAdmin, isTeacher } = useAuth();
  const { isOpen: quickPanelOpen, close: closeQuickPanel } = useQuickPanel();

  const hideQuickPanelRoutes = ['/login', '/register'];
  const showQuickPanel = isAuthenticated && !hideQuickPanelRoutes.includes(location.pathname);

  // Component để xử lý trang chủ
  const HomeRoute = () => {
    if (isAuthenticated && isAdmin) {
      // Admin sẽ được chuyển đến trang admin
      return <Navigate to="/admin" replace />;
    }
    // Chỉ hiển thị TeacherHomePage cho teacher (không phải admin)
    // Vì isTeacher bao gồm cả admin, nên cần kiểm tra thêm !isAdmin
    if (isAuthenticated && isTeacher && !isAdmin) {
      // Teacher sẽ hiển thị TeacherHomePage với HomeHeader và TeacherDashboard
      return (
        <ProtectedRoute requireTeacher={true}>
          <TeacherHomePage />
        </ProtectedRoute>
      );
    }
    return <HomePage />;
  };

  return (
    <div className="App">
      <Routes>
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
                  <Route path="/reset-password" element={<ResetPasswordPage />} />
        <Route
          path="/"
          element={<HomeRoute />}
        />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/lessons" element={<LessonsPage />} />
        <Route path="/library" element={<LibraryPage />} />

        <Route
          path="/lessons/:id" 
          element={
            <ProtectedRoute>
              <LessonDetailPage />
            </ProtectedRoute>
          } 
        />
        <Route path="/tests" element={<TestsPage />} />
        <Route 
          path="/tests/:id" 
          element={
            <ProtectedRoute>
              <TestDetailPage />
            </ProtectedRoute>
          } 
        />
        <Route 
          path="/profile" 
          element={
            <ProtectedRoute>
              <ProfilePage />
            </ProtectedRoute>
          } 
        />
        <Route path="/recommendations" element={<RecommendedLessons />} />
        <Route
          path="/my-classrooms"
          element={
            <ProtectedRoute>
              <MyClassroomsPage />
            </ProtectedRoute>
          }
        />
        {/* Teacher Routes */}
        <Route
          path="/teacher"
          element={
            <ProtectedRoute requireTeacher={true}>
              <TeacherLayout />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<Navigate to="/" replace />} />
        </Route>
        {/* Admin Routes - Block Teachers */}
        <Route
          path="/admin/*"
          element={
            <ProtectedRoute requireAdmin={true}>
              <AdminPage />
            </ProtectedRoute>
          }
        />
      </Routes>
      {/* Floating Chatbot - hiển thị khi không ở trang ngoài */}
      {!hideFloatingChatbot && <FloatingChatbot />}
      {showQuickPanel && (
        <HamburgerDrawer isOpen={quickPanelOpen} onClose={closeQuickPanel} />
      )}
    </div>
  );
};

function App() {
  return (
    <AuthProvider>
      <ChatbotProvider>
        <QuickPanelProvider>
          <ToastProvider>
            <Router>
              <AppContent />
            </Router>
          </ToastProvider>
        </QuickPanelProvider>
      </ChatbotProvider>
    </AuthProvider>
  );
}

export default App;
