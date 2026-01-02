import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { classroomService, ClassroomLeaderboardDTO } from '../services/api';
import { useAuth } from '../contexts/AuthContext';

interface ClassroomLeaderboardProps {
  classId: number;
  title?: string;
  limit?: number;
}

const ClassroomLeaderboard: React.FC<ClassroomLeaderboardProps> = ({
  classId,
  title = 'Bảng Xếp Hạng Lớp',
  limit = 10
}) => {
  const { user } = useAuth();
  const [leaderboard, setLeaderboard] = useState<ClassroomLeaderboardDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [sortBy, setSortBy] = useState<'elo' | 'xp'>('elo');

  useEffect(() => {
    const fetchLeaderboard = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await classroomService.getClassroomLeaderboard(classId, sortBy, limit);
        console.log('Leaderboard data received:', data); // Debug: kiểm tra dữ liệu từ API
        setLeaderboard(data);
      } catch (err: any) {
        console.error('Error fetching leaderboard:', err);
        setError(err.message || 'Không thể tải bảng xếp hạng');
      } finally {
        setLoading(false);
      }
    };

    if (classId) {
      fetchLeaderboard();
    }
  }, [classId, sortBy, limit]);

  const getRankIcon = (rank: number) => {
    if (rank === 1) return '🥇';
    if (rank === 2) return '🥈';
    if (rank === 3) return '🥉';
    return `#${rank}`;
  };

  const getRankColor = (rank: number) => {
    if (rank === 1) return 'bg-gradient-to-br from-yellow-400 to-yellow-600 text-yellow-900';
    if (rank === 2) return 'bg-gradient-to-br from-slate-300 to-slate-400 text-slate-800';
    if (rank === 3) return 'bg-gradient-to-br from-amber-600 to-amber-700 text-white';
    return 'bg-slate-200 text-slate-700';
  };

  if (loading) {
    return (
      <div className="rounded-2xl p-6 bg-white border border-slate-200 shadow-lg">
        <div className="flex items-center justify-center py-8">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="rounded-2xl p-6 bg-white border border-red-200 shadow-lg">
        <p className="text-red-600 text-center">{error}</p>
      </div>
    );
  }

  return (
    <motion.div
      className="rounded-2xl p-6 bg-white border border-slate-200 shadow-lg"
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.5 }}
    >
      {/* Header với filter */}
      <div className="flex items-center justify-between mb-6">
        <h3 className="text-xl font-bold text-slate-900 flex items-center gap-2">
          <span className="text-2xl">🏆</span>
          {title}
        </h3>
        
        {/* Filter buttons */}
        <div className="flex gap-2 bg-slate-100 rounded-lg p-1">
          <button
            onClick={() => setSortBy('elo')}
            className={`px-4 py-1.5 rounded-md text-sm font-semibold transition-all ${
              sortBy === 'elo'
                ? 'bg-white text-primary-700 shadow-sm'
                : 'text-slate-600 hover:text-primary-600'
            }`}
          >
            <span className="flex items-center gap-1">
              <span>⭐</span>
              <span>ELO</span>
            </span>
          </button>
          <button
            onClick={() => setSortBy('xp')}
            className={`px-4 py-1.5 rounded-md text-sm font-semibold transition-all ${
              sortBy === 'xp'
                ? 'bg-white text-primary-700 shadow-sm'
                : 'text-slate-600 hover:text-primary-600'
            }`}
          >
            <span className="flex items-center gap-1">
              <span>✨</span>
              <span>XP</span>
            </span>
          </button>
        </div>
      </div>

      {/* Tooltip giải thích */}
      <div className="mb-4 p-3 bg-blue-50 border border-blue-200 rounded-lg">
        <p className="text-xs text-blue-700">
          <strong>ELO</strong> phản ánh năng lực thực tế dựa trên kết quả làm bài. 
          <strong>XP</strong> phản ánh sự chăm chỉ và thói quen học tập.
        </p>
      </div>

      {/* Leaderboard list */}
      {leaderboard.length === 0 ? (
        <div className="text-center py-8 text-slate-500">
          Chưa có dữ liệu xếp hạng
        </div>
      ) : (
        <div className="space-y-3">
          {leaderboard.map((entry, index) => {
            const rank = index + 1;
            const isCurrentUser = entry.accountId === user?.id;
            
            return (
              <motion.div
                key={entry.accountId}
                className={`flex items-center gap-4 p-4 rounded-xl border transition-all ${
                  isCurrentUser
                    ? 'bg-gradient-to-r from-primary-50 to-secondary-50 border-primary-300 shadow-md'
                    : 'bg-slate-50 border-slate-200 hover:bg-slate-100 hover:shadow-md'
                }`}
                initial={{ opacity: 0, x: -20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: index * 0.05, duration: 0.3 }}
              >
                {/* Rank */}
                <div className={`flex-shrink-0 w-12 h-12 rounded-full flex items-center justify-center font-bold text-lg ${getRankColor(rank)}`}>
                  {getRankIcon(rank)}
                </div>

                {/* User info - Đơn giản: chỉ tên */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <p className={`text-lg font-semibold truncate ${
                      isCurrentUser ? 'text-primary-700' : 'text-slate-900'
                    }`}>
                      {entry.fullName || entry.username}
                    </p>
                    {isCurrentUser && (
                      <span className="text-xs font-semibold text-primary-600 bg-primary-100 px-2 py-0.5 rounded-full">
                        Bạn
                      </span>
                    )}
                  </div>
                  
                </div>

                {/* Main metric badge - Hiển thị ELO hoặc XP tùy theo tab */}
                <div className="flex-shrink-0 text-right">
                  {sortBy === 'elo' ? (
                    <div className="bg-primary-100 text-primary-700 px-4 py-2 rounded-lg">
                      <div className="text-xs font-medium text-primary-600 mb-1">ELO</div>
                      <div className="text-2xl font-bold">{entry.eloRating || 1500}</div>
                    </div>
                  ) : (
                    <div className="bg-amber-100 text-amber-700 px-4 py-2 rounded-lg">
                      <div className="text-xs font-medium text-amber-600 mb-1">XP</div>
                      <div className="text-2xl font-bold">{(entry.totalXp || 0).toLocaleString()}</div>
                    </div>
                  )}
                </div>
              </motion.div>
            );
          })}
        </div>
      )}
    </motion.div>
  );
};

export default ClassroomLeaderboard;

