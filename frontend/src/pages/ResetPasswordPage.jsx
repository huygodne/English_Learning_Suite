import React, { useState, useEffect } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { authService } from '../services/api'; // Đảm bảo đường dẫn đúng tới api.js

const ResetPasswordPage = () => {
    console.log(">>> ResetPasswordPage đang khởi tạo!");
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  // Lấy token từ URL (ví dụ: ?token=abc...)
  const token = searchParams.get('token');

  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  // Nếu không có token trên URL thì đẩy về trang login
  useEffect(() => {
    if (!token) {
        navigate('/login');
    }
  }, [token, navigate]);

  const handleSubmit = async (e) => {
    e.preventDefault(); // Chặn reload trang

    if (newPassword !== confirmPassword) {
        setError("Mật khẩu xác nhận không khớp.");
        return;
    }

    setLoading(true);
    setError('');
    setMessage('');

    try {
      if (token) {
        await authService.resetPassword(token, newPassword);
        setMessage("Đổi mật khẩu thành công! Đang chuyển hướng về trang đăng nhập...");
        // Sau 2 giây chuyển về trang login
        setTimeout(() => navigate('/login'), 2000);
      }
    } catch (err) {
      console.error(err);
      setError(err.response?.data || "Link đã hết hạn hoặc không hợp lệ.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 py-12 px-4">
      <div className="max-w-md w-full space-y-8 bg-white p-8 rounded-xl shadow-lg">
        <div>
          <h2 className="text-center text-3xl font-extrabold text-gray-900">
            Đặt lại mật khẩu
          </h2>
          <p className="mt-2 text-center text-sm text-gray-600">
            Nhập mật khẩu mới cho tài khoản của bạn.
          </p>
        </div>

        {message && <div className="text-green-700 bg-green-50 p-3 rounded border border-green-200">{message}</div>}
        {error && <div className="text-red-700 bg-red-50 p-3 rounded border border-red-200">{error}</div>}

        <form className="mt-8 space-y-6" onSubmit={handleSubmit}>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Mật khẩu mới</label>
              <input
                type="password"
                required
                className="appearance-none rounded-lg w-full px-3 py-2 border border-gray-300 focus:ring-blue-500 focus:border-blue-500 outline-none"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                placeholder="••••••••"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Xác nhận mật khẩu</label>
              <input
                type="password"
                required
                className="appearance-none rounded-lg w-full px-3 py-2 border border-gray-300 focus:ring-blue-500 focus:border-blue-500 outline-none"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="••••••••"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className={`w-full flex justify-center py-3 px-4 border border-transparent rounded-lg text-white font-medium
              ${loading ? 'bg-gray-400 cursor-not-allowed' : 'bg-blue-600 hover:bg-blue-700'}`}
          >
            {loading ? 'Đang xử lý...' : 'Xác nhận thay đổi'}
          </button>
        </form>
      </div>
    </div>
  );
};

export default ResetPasswordPage;