import React, { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { User, AuthContextType, Account } from '../types';
import { authService } from '../services/api';

// Mở rộng type nội bộ ở đây để tránh phải sửa file types.ts
// Nếu bạn muốn dùng isInitialized ở file khác, hãy thêm dòng này vào file types.ts của bạn
interface ExtendedAuthContextType extends AuthContextType {
  isInitialized: boolean;
}

const AuthContext = createContext<ExtendedAuthContextType | undefined>(undefined);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);

  // --- THAY ĐỔI 1: Thêm cờ trạng thái khởi tạo ---
  const [isInitialized, setIsInitialized] = useState<boolean>(false);

  useEffect(() => {
    // Hàm này chạy 1 lần khi F5 trang
    const initAuth = async () => {
      const storedToken = localStorage.getItem('token');
      const storedUser = localStorage.getItem('user');

      if (storedToken && storedUser) {
        setToken(storedToken);
        try {
          setUser(JSON.parse(storedUser));
        } catch (error) {
          console.error('Error parsing user data:', error);
          localStorage.removeItem('user');
          localStorage.removeItem('token');
        }
      }
      // --- THAY ĐỔI 2: Báo hiệu đã load xong ---
      setIsInitialized(true);
    };

    initAuth();
  }, []);

  // --- CÁC HÀM DƯỚI ĐÂY GIỮ NGUYÊN 100% ---
  const login = async (username: string, password: string): Promise<User> => {
    try {
      const response = await authService.login({ username, password });

      localStorage.setItem('token', response.jwt);
      setToken(response.jwt);

      try {
        const userInfo = await authService.getCurrentUser();

        if (userInfo && userInfo.id) {
          const userData: User = {
            id: userInfo.id,
            username: userInfo.username,
            fullName: userInfo.fullName,
            role: userInfo.role
          };

          localStorage.setItem('user', JSON.stringify(userData));
          setUser(userData);
          return userData;
        } else {
          throw new Error('Failed to get user information');
        }
      } catch (error) {
        console.error('Error getting current user:', error);
        throw error;
      }
    } catch (error) {
      localStorage.removeItem('token');
      setToken(null);
      throw error;
    }
  };

  const register = async (account: Account) => {
    try {
      await authService.register(account);
      await login(account.username, account.password!);
    } catch (error) {
      throw error;
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    sessionStorage.clear();
    setToken(null);
    setUser(null);
  };
  // -------------------------------------------

  const value: ExtendedAuthContextType = {
    user,
    token,
    login,
    register,
    logout,
    isAuthenticated: !!token && !!user,
    isAdmin: user?.role === 'ADMIN',
    isTeacher: user?.role === 'TEACHER' || user?.role === 'ADMIN',
    isInitialized, // Xuất biến này ra để dùng nếu cần
  };

  // --- THAY ĐỔI 3: Chặn render cho đến khi load xong ---
  if (!isInitialized) {
    // Bạn có thể thay bằng component Loading đẹp hơn nếu muốn
    return null; // Hoặc return <div>Loading...</div>
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};