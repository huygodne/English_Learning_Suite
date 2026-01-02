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
      className="rounded-3xl p-6 bg-gradient-to-br from-white to-slate-50 border-2 border-slate-200 shadow-xl"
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
        
        {/* Filter buttons - Thiết kế mới đẹp hơn */}
        <div className="flex gap-2 bg-gradient-to-r from-slate-50 to-slate-100 rounded-xl p-1.5 shadow-inner">
          <button
            onClick={() => setSortBy('elo')}
            className={`px-5 py-2 rounded-lg text-sm font-bold transition-all duration-200 ${
              sortBy === 'elo'
                ? 'bg-gradient-to-r from-primary-500 to-primary-600 text-white shadow-lg transform scale-105'
                : 'text-slate-600 hover:text-primary-600 hover:bg-white/50'
            }`}
          >
            <span className="flex items-center gap-2">
              <span className="text-base">⭐</span>
              <span>ELO</span>
            </span>
          </button>
          <button
            onClick={() => setSortBy('xp')}
            className={`px-5 py-2 rounded-lg text-sm font-bold transition-all duration-200 ${
              sortBy === 'xp'
                ? 'bg-gradient-to-r from-amber-500 to-amber-600 text-white shadow-lg transform scale-105'
                : 'text-slate-600 hover:text-amber-600 hover:bg-white/50'
            }`}
          >
            <span className="flex items-center gap-2">
              <span className="text-base">✨</span>
              <span>XP</span>
            </span>
          </button>
        </div>
      </div>

      {/* Leaderboard list */}
      {leaderboard.length === 0 ? (
        <div className="text-center py-12">
          <div className="text-4xl mb-3">📊</div>
          <p className="text-slate-500 font-medium">Chưa có dữ liệu xếp hạng</p>
        </div>
      ) : (
        <div className="space-y-4">
          {leaderboard.map((entry, index) => {
            const rank = index + 1;
            const isCurrentUser = entry.accountId === user?.id;
            
            return (
              <motion.div
                key={entry.accountId}
                className={`flex items-center gap-5 p-5 rounded-2xl border-2 transition-all duration-200 ${
                  isCurrentUser
                    ? 'bg-gradient-to-r from-primary-50 via-primary-50/80 to-white border-primary-400 shadow-lg'
                    : 'bg-white border-slate-200 hover:border-slate-300 hover:shadow-lg'
                }`}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: index * 0.03, duration: 0.3 }}
                whileHover={{ scale: 1.02 }}
              >
                {/* Rank - Thiết kế mới */}
                <div className={`flex-shrink-0 w-14 h-14 rounded-2xl flex items-center justify-center font-bold text-xl shadow-md ${getRankColor(rank)}`}>
                  {getRankIcon(rank)}
                </div>

                {/* User info - Đơn giản: chỉ tên */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-3">
                    <p className={`text-xl font-bold truncate ${
                      isCurrentUser ? 'text-primary-700' : 'text-slate-900'
                    }`}>
                      {entry.fullName || entry.username}
                    </p>
                    {isCurrentUser && (
                      <span className="text-xs font-bold text-white bg-gradient-to-r from-primary-500 to-primary-600 px-3 py-1 rounded-full shadow-sm">
                        Bạn
                      </span>
                    )}
                  </div>
                </div>

                {/* Main metric badge - Thiết kế mới đẹp hơn */}
                <div className="flex-shrink-0">
                  {sortBy === 'elo' ? (
                    <div className="bg-gradient-to-br from-primary-500 to-primary-600 text-white px-6 py-3 rounded-xl shadow-lg">
                      <div className="text-xs font-semibold opacity-90 mb-1 tracking-wide">ELO</div>
                      <div className="text-3xl font-black">{entry.eloRating || 1500}</div>
                    </div>
                  ) : (
                    <div className="bg-gradient-to-br from-amber-500 to-amber-600 text-white px-6 py-3 rounded-xl shadow-lg">
                      <div className="text-xs font-semibold opacity-90 mb-1 tracking-wide">XP</div>
                      <div className="text-3xl font-black">{(entry.totalXp || 0).toLocaleString()}</div>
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

