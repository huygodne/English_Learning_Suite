import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { classroomService } from '../services/api';

interface JoinClassroomProps {
  onJoinSuccess?: () => void;
  compact?: boolean;
}

const JoinClassroom: React.FC<JoinClassroomProps> = ({ onJoinSuccess, compact = false }) => {
  const navigate = useNavigate();
  const [classCode, setClassCode] = useState('');
  const [joining, setJoining] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  const handleJoin = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!classCode.trim()) {
      setError('Vui lòng nhập mã lớp học');
      return;
    }

    if (classCode.trim().length !== 6) {
      setError('Mã lớp học phải có 6 ký tự');
      return;
    }

    try {
      setJoining(true);
      setError(null);
      setSuccess(false);

      const classroom = await classroomService.joinClassroom(classCode.trim().toUpperCase());
      
      setSuccess(true);
      setClassCode('');
      
      // Show success toast
      const toast = document.createElement('div');
      toast.className = 'fixed top-4 right-4 bg-green-500 text-white px-6 py-3 rounded-lg shadow-lg z-50';
      toast.textContent = `Đã tham gia lớp học: ${classroom.className}`;
      document.body.appendChild(toast);
      setTimeout(() => {
        toast.remove();
      }, 3000);

      // Callback to reload lessons
      if (onJoinSuccess) {
        onJoinSuccess();
      }

      // Auto redirect to my-classrooms page after 1.5 seconds
      setTimeout(() => {
        navigate('/my-classrooms');
      }, 1500);

      // Reset success message after 3 seconds
      setTimeout(() => {
        setSuccess(false);
      }, 3000);
    } catch (err: any) {
      let errorMessage = 'Không thể tham gia lớp học';
      
      if (err.response?.status === 404) {
        errorMessage = 'Mã lớp không chính xác. Vui lòng kiểm tra lại.';
      } else if (err.response?.status === 400 || err.response?.status === 409) {
        errorMessage = err.response?.data || 'Bạn đã ở trong lớp này rồi.';
      } else if (err.response?.data) {
        errorMessage = err.response.data;
      } else if (err.message) {
        errorMessage = err.message;
      }
      
      setError(errorMessage);
    } finally {
      setJoining(false);
    }
  };

  if (compact) {
    return (
      <form onSubmit={handleJoin} className="space-y-3">
        <div>
          <label className="block text-xs font-medium text-slate-700 mb-1.5">
            Nhập mã lớp học (6 ký tự)
          </label>
          <div className="flex gap-2">
            <input
              type="text"
              value={classCode}
              onChange={(e) => {
                setClassCode(e.target.value.toUpperCase().trim());
                setError(null);
                setSuccess(false);
              }}
              placeholder="VD: ABC123"
              maxLength={6}
              className="flex-1 px-3 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none font-mono text-sm tracking-wider text-center uppercase"
              disabled={joining}
            />
            <button
              type="submit"
              disabled={joining || !classCode.trim()}
              className="px-4 py-2 bg-primary-600 text-white rounded-lg text-sm font-semibold hover:bg-primary-700 transition-colors disabled:bg-slate-300 disabled:cursor-not-allowed whitespace-nowrap"
            >
              {joining ? '...' : 'Tham gia'}
            </button>
          </div>
        </div>

        {error && (
          <div className="p-2 bg-red-50 border border-red-200 rounded-lg text-red-700 text-xs">
            {error}
          </div>
        )}

        {success && (
          <div className="p-2 bg-green-50 border border-green-200 rounded-lg text-green-700 text-xs">
            Đã tham gia thành công!
          </div>
        )}

        <p className="text-[10px] text-slate-500 leading-tight">
          💡 Nhận mã từ giáo viên để tham gia lớp học và truy cập bài học riêng tư.
        </p>
      </form>
    );
  }

  return (
    <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-6 shadow-lg">
      <h3 className="text-lg font-semibold text-slate-800 mb-4 flex items-center gap-2">
        <span>🎓</span>
        <span>Tham gia lớp học</span>
      </h3>
      
      <form onSubmit={handleJoin} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-2">
            Nhập mã lớp học (6 ký tự)
          </label>
          <div className="flex gap-2">
            <input
              type="text"
              value={classCode}
              onChange={(e) => {
                setClassCode(e.target.value.toUpperCase().trim());
                setError(null);
                setSuccess(false);
              }}
              placeholder="VD: ABC123"
              maxLength={6}
              className="flex-1 px-4 py-3 border border-slate-300 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none font-mono text-lg tracking-wider text-center uppercase"
              disabled={joining}
            />
            <button
              type="submit"
              disabled={joining || !classCode.trim()}
              className="px-6 py-3 bg-primary-600 text-white rounded-xl font-semibold hover:bg-primary-700 transition-colors disabled:bg-slate-300 disabled:cursor-not-allowed"
            >
              {joining ? 'Đang tham gia...' : 'Tham gia'}
            </button>
          </div>
        </div>

        {error && (
          <div className="p-3 bg-red-50 border border-red-200 rounded-lg text-red-700 text-sm">
            {error}
          </div>
        )}

        {success && (
          <div className="p-3 bg-green-50 border border-green-200 rounded-lg text-green-700 text-sm">
            Đã tham gia lớp học thành công! Danh sách bài học của bạn đã được cập nhật.
          </div>
        )}

        <p className="text-xs text-slate-500">
          💡 Nhận mã lớp học từ giáo viên của bạn để tham gia vào lớp học và truy cập các bài học riêng tư.
        </p>
      </form>
    </div>
  );
};

export default JoinClassroom;

