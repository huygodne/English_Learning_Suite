import React, { useState, useEffect, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { 
  classroomService, 
  userProgressService,
  ClassroomDTO,
  LessonSummary,
  TestSummary,
  UserLessonProgress,
  UserTestProgress,
  ClassMemberDTO
} from '../services/api';
import SiteHeader from '../components/SiteHeader';
import LessonList from '../components/LessonList';
import JoinClassroom from '../components/JoinClassroom';

const MyClassroomsPage: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [classrooms, setClassrooms] = useState<ClassroomDTO[]>([]);
  const [selectedClassroom, setSelectedClassroom] = useState<ClassroomDTO | null>(null);
  const [classroomLessons, setClassroomLessons] = useState<LessonSummary[]>([]);
  const [classroomTests, setClassroomTests] = useState<TestSummary[]>([]);
  const [leaderboard, setLeaderboard] = useState<ClassMemberDTO[]>([]);
  const [lessonProgress, setLessonProgress] = useState<UserLessonProgress[]>([]);
  const [testProgress, setTestProgress] = useState<UserTestProgress[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    fetchClassrooms();
  }, [user?.id]);

  useEffect(() => {
    if (selectedClassroom) {
      fetchClassroomData();
    }
  }, [selectedClassroom?.id, user?.id]);

  const fetchClassrooms = async () => {
    if (!user?.id) {
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      const classroomsData = await classroomService.getMyJoinedClassrooms();
      setClassrooms(classroomsData);

      if (classroomsData.length > 0 && !selectedClassroom) {
        setSelectedClassroom(classroomsData[0]);
      }
    } catch (err: any) {
      console.error('Error fetching classrooms:', err);
      setError('Không thể tải danh sách lớp học: ' + (err.message || 'Unknown error'));
    } finally {
      setLoading(false);
    }
  };

  const fetchClassroomData = async () => {
    if (!selectedClassroom || !user?.id) return;

    try {
      // Fetch classroom content, leaderboard, and progress in parallel
      const [contentData, leaderboardData, lessonProgressData, testProgressData] = await Promise.all([
        classroomService.getClassroomContent(selectedClassroom.id),
        classroomService.getClassroomLeaderboard(selectedClassroom.id),
        userProgressService.getLessonProgress(user.id),
        userProgressService.getTestProgress(user.id)
      ]);

      setClassroomLessons(contentData.lessons);
      setClassroomTests(contentData.tests);
      setLeaderboard(leaderboardData);
      setLessonProgress(lessonProgressData);
      setTestProgress(testProgressData);
    } catch (err: any) {
      console.error('Error fetching classroom data:', err);
      setError('Không thể tải dữ liệu lớp học: ' + (err.message || 'Unknown error'));
    }
  };

  const progressByLesson = useMemo(() => {
    const map: Record<number, UserLessonProgress> = {};
    lessonProgress.forEach((item) => {
      map[item.lessonId] = item;
    });
    return map;
  }, [lessonProgress]);

  const progressByTest = useMemo(() => {
    const map: Record<number, UserTestProgress> = {};
    testProgress.forEach((item) => {
      map[item.testId] = item;
    });
    return map;
  }, [testProgress]);

  // Calculate assignment progress
  const assignmentProgress = useMemo(() => {
    const totalAssignments = classroomLessons.length + classroomTests.length;
    if (totalAssignments === 0) return { completed: 0, total: 0, percentage: 0 };

    const completedLessons = classroomLessons.filter(lesson => 
      progressByLesson[lesson.id]?.isCompleted
    ).length;
    const completedTests = classroomTests.filter(test => 
      progressByTest[test.id] && progressByTest[test.id].score > 0
    ).length;

    const completed = completedLessons + completedTests;
    const percentage = Math.round((completed / totalAssignments) * 100);

    return { completed, total: totalAssignments, percentage };
  }, [classroomLessons, classroomTests, progressByLesson, progressByTest]);

  const handleLeaveClassroom = async (classroom: ClassroomDTO) => {
    if (!window.confirm(`Bạn có chắc chắn muốn rời khỏi lớp học "${classroom.className}"?`)) {
      return;
    }

    try {
      await classroomService.leaveClassroom(classroom.id);
      await fetchClassrooms();
      if (selectedClassroom?.id === classroom.id) {
        setSelectedClassroom(null);
        setClassroomLessons([]);
        setClassroomTests([]);
        setLeaderboard([]);
      }
      alert('Đã rời khỏi lớp học thành công');
    } catch (err: any) {
      alert('Không thể rời khỏi lớp học: ' + (err.message || 'Unknown error'));
      console.error('Error leaving classroom:', err);
    }
  };

  const handleJoinSuccess = () => {
    fetchClassrooms();
  };

  // Get user's rank in leaderboard
  const getUserRank = (): number => {
    if (!user?.id) return 0;
    const index = leaderboard.findIndex(m => m.accountId === user.id);
    return index >= 0 ? index + 1 : 0;
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50">
        <SiteHeader active="my-classrooms" />
        <div className="flex items-center justify-center min-h-[60vh]">
          <div className="text-center">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 mx-auto mb-4"></div>
            <div className="text-xl text-slate-600">Đang tải...</div>
          </div>
        </div>
      </div>
    );
  }

  // Empty state - no classrooms joined
  if (classrooms.length === 0) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50">
        <SiteHeader active="my-classrooms" />
        <div className="container mx-auto px-4 py-12">
          <div className="max-w-2xl mx-auto text-center">
            <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-12 shadow-xl">
              <div className="text-6xl mb-6">🎓</div>
              <h2 className="text-3xl font-bold text-slate-800 mb-4">
                Bạn chưa tham gia lớp học nào
              </h2>
              <p className="text-lg text-slate-600 mb-8">
                Tham gia lớp học để nhận bài tập và lộ trình học tập từ giáo viên của bạn!
              </p>
              <JoinClassroom onJoinSuccess={handleJoinSuccess} />
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50">
      <SiteHeader active="my-classrooms" />
      <div className="container mx-auto px-4 py-8 pt-6">
        {/* Classroom Selector */}
        {classrooms.length > 1 && (
          <div className="mb-6">
            <label className="block text-sm font-semibold text-slate-700 mb-2">
              Chọn lớp học:
            </label>
            <select
              value={selectedClassroom?.id || ''}
              onChange={(e) => {
                const classroom = classrooms.find(c => c.id === Number(e.target.value));
                setSelectedClassroom(classroom || null);
              }}
              className="w-full md:w-auto px-4 py-2 border border-slate-300 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none bg-white"
            >
              {classrooms.map(classroom => (
                <option key={classroom.id} value={classroom.id}>
                  {classroom.className}
                </option>
              ))}
            </select>
          </div>
        )}

        {selectedClassroom && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
            {/* Main Content - Left Side */}
            <div className="lg:col-span-2 space-y-6">
              {/* Header Banner */}
              <div className="bg-gradient-to-r from-primary-600 to-indigo-600 rounded-2xl p-6 shadow-xl text-white">
                <h1 className="text-2xl font-bold mb-2 break-words">
                  {selectedClassroom.className}
                </h1>
                <p className="text-primary-100 break-words">
                  Giáo viên: {selectedClassroom.teacherFullName || 'N/A'}
                </p>
              </div>

              {/* Assignment Progress Bar */}
              <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-6 shadow-lg">
                <div className="flex items-center justify-between mb-3">
                  <h3 className="text-lg font-semibold text-slate-800">
                    Tiến độ bài tập lớp
                  </h3>
                  <span className="text-sm font-semibold text-primary-600">
                    {assignmentProgress.completed}/{assignmentProgress.total}
                  </span>
                </div>
                <div className="w-full bg-slate-200 rounded-full h-4 overflow-hidden">
                  <div
                    className="bg-gradient-to-r from-primary-500 to-indigo-500 h-full rounded-full transition-all duration-500 flex items-center justify-center"
                    style={{ width: `${assignmentProgress.percentage}%` }}
                  >
                    {assignmentProgress.percentage > 15 && (
                      <span className="text-xs font-semibold text-white">
                        {assignmentProgress.percentage}%
                      </span>
                    )}
                  </div>
                </div>
                <p className="text-sm text-slate-600 mt-2">
                  Bạn đã hoàn thành {assignmentProgress.completed}/{assignmentProgress.total} bài tập mà giáo viên giao
                </p>
              </div>

              {/* Teacher's Assignments - Private Lessons */}
              <div>
                <div className="flex items-center gap-3 mb-4">
                  <h2 className="text-2xl font-bold text-slate-800 flex items-center gap-2">
                    <span>🔒</span>
                    <span>Bài tập lớp</span>
                  </h2>
                  <span className="px-3 py-1 bg-primary-100 text-primary-700 rounded-full text-sm font-semibold">
                    {classroomLessons.length} bài học
                  </span>
                </div>

                {classroomLessons.length > 0 ? (
                  <div className="bg-white/90 backdrop-blur-xl border-2 border-primary-200 rounded-2xl p-6 shadow-lg">
                    <LessonList 
                      lessons={classroomLessons} 
                      progressByLesson={progressByLesson}
                      loadingProgress={false}
                    />
                  </div>
                ) : (
                  <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-12 text-center">
                    <div className="text-4xl mb-4">📖</div>
                    <p className="text-slate-600">Chưa có bài học nào được giao từ giáo viên</p>
                  </div>
                )}
              </div>

              {/* Class Tests */}
              <div>
                <div className="flex items-center gap-3 mb-4">
                  <h2 className="text-2xl font-bold text-slate-800 flex items-center gap-2">
                    <span>📝</span>
                    <span>Bài kiểm tra</span>
                  </h2>
                  <span className="px-3 py-1 bg-amber-100 text-amber-700 rounded-full text-sm font-semibold">
                    {classroomTests.length} bài kiểm tra
                  </span>
                </div>

                {classroomTests.length > 0 ? (
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    {classroomTests.map(test => {
                      const progress = progressByTest[test.id];
                      const bestScore = progress?.score || 0;
                      const isCompleted = !!progress;

                      return (
                        <div
                          key={test.id}
                          className="bg-white/90 backdrop-blur-xl border-2 border-amber-200 rounded-2xl p-6 shadow-lg hover:shadow-xl transition-shadow cursor-pointer"
                          onClick={() => navigate(`/tests/${test.id}`)}
                        >
                          <div className="flex items-start justify-between mb-4 gap-2">
                            <h3 className="text-lg font-semibold text-slate-800 flex-1 break-words min-w-0">
                              {test.name}
                            </h3>
                            {isCompleted && (
                              <span className="px-2 py-1 bg-green-100 text-green-700 rounded-lg text-xs font-semibold flex-shrink-0">
                                ✓ Đã làm
                              </span>
                            )}
                          </div>
                          <div className="space-y-2">
                            <div className="flex items-center gap-2 text-sm text-slate-600">
                              <span>📊</span>
                              <span>Cấp độ: {test.level}</span>
                            </div>
                            {isCompleted && (
                              <div className="flex items-center gap-2 text-sm">
                                <span className="font-semibold text-primary-600">
                                  Điểm: {bestScore}/100
                                </span>
                              </div>
                            )}
                          </div>
                          <button
                            className="mt-4 w-full px-4 py-2 bg-primary-600 text-white rounded-xl font-semibold hover:bg-primary-700 transition-colors"
                            onClick={(e) => {
                              e.stopPropagation();
                              navigate(`/tests/${test.id}`);
                            }}
                          >
                            {isCompleted ? 'Làm lại' : 'Bắt đầu làm'}
                          </button>
                        </div>
                      );
                    })}
                  </div>
                ) : (
                  <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-12 text-center">
                    <div className="text-4xl mb-4">📋</div>
                    <p className="text-slate-600">Chưa có bài kiểm tra nào được giao từ giáo viên</p>
                  </div>
                )}
              </div>
            </div>

            {/* Sidebar - Right Side */}
            <div className="space-y-6">
              {/* Classroom Info Card */}
              <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-6 shadow-lg">
                <h3 className="text-lg font-bold text-slate-800 mb-4">Thông tin lớp học</h3>
                <div className="space-y-3">
                  <div>
                    <span className="text-sm text-slate-600">Mã lớp:</span>
                    <div className="flex items-center gap-2 mt-1">
                      <code className="px-3 py-1 bg-slate-100 rounded-lg text-sm font-mono font-semibold text-primary-700">
                        {selectedClassroom.classCode}
                      </code>
                      <button
                        onClick={() => {
                          navigator.clipboard.writeText(selectedClassroom.classCode);
                          alert('Đã sao chép mã lớp!');
                        }}
                        className="px-2 py-1 bg-primary-50 text-primary-700 rounded-lg text-xs font-semibold hover:bg-primary-100 transition-colors"
                        title="Sao chép mã lớp"
                      >
                        📋
                      </button>
                    </div>
                  </div>
                  <div>
                    <span className="text-sm text-slate-600">Sĩ số:</span>
                    <p className="text-sm font-semibold text-slate-800 mt-1">
                      {selectedClassroom.memberCount || 0} thành viên
                    </p>
                  </div>
                  <div>
                    <span className="text-sm text-slate-600">Ngày tham gia:</span>
                    <p className="text-sm font-semibold text-slate-800 mt-1">
                      {new Date(selectedClassroom.createdAt).toLocaleDateString('vi-VN')}
                    </p>
                  </div>
                </div>
              </div>

              {/* Teacher's Note */}
              {selectedClassroom.announcement && (
                <div className="bg-gradient-to-br from-amber-50 to-orange-50 border-2 border-amber-200 rounded-2xl p-6 shadow-lg">
                  <h3 className="text-lg font-bold text-slate-800 mb-3 flex items-center gap-2">
                    <span>📢</span>
                    <span>Lời nhắn từ giáo viên</span>
                  </h3>
                  <p className="text-slate-700 whitespace-pre-wrap break-words">
                    {selectedClassroom.announcement}
                  </p>
                </div>
              )}

              {/* Teacher Info */}
              <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-6 shadow-lg">
                <h3 className="text-lg font-bold text-slate-800 mb-4">Giáo viên</h3>
                <div className="space-y-2">
                  <p className="font-semibold text-slate-800">
                    {selectedClassroom.teacherFullName || 'N/A'}
                  </p>
                  <p className="text-sm text-slate-600">
                    Giáo viên chủ nhiệm
                  </p>
                </div>
              </div>

              {/* Class Leaderboard */}
              <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-6 shadow-lg">
                <h3 className="text-lg font-bold text-slate-800 mb-4 flex items-center gap-2">
                  <span>🏆</span>
                  <span>Bảng xếp hạng lớp</span>
                </h3>
                {leaderboard.length > 0 ? (
                  <div className="space-y-3">
                    {leaderboard.map((member, index) => {
                      const isCurrentUser = member.accountId === user?.id;
                      return (
                        <div
                          key={member.accountId}
                          className={`flex items-center gap-3 p-3 rounded-xl ${
                            isCurrentUser
                              ? 'bg-primary-50 border-2 border-primary-300'
                              : 'bg-slate-50 border border-slate-200'
                          }`}
                        >
                          <div className={`w-8 h-8 rounded-full flex items-center justify-center font-bold text-sm ${
                            index === 0 ? 'bg-yellow-400 text-yellow-900' :
                            index === 1 ? 'bg-slate-300 text-slate-700' :
                            index === 2 ? 'bg-amber-600 text-white' :
                            'bg-slate-200 text-slate-600'
                          }`}>
                            {index + 1}
                          </div>
                          <div className="flex-1 min-w-0 overflow-hidden">
                            <p className={`font-semibold truncate ${
                              isCurrentUser ? 'text-primary-700' : 'text-slate-800'
                            }`}>
                              {member.fullName || member.username}
                              {isCurrentUser && ' (Bạn)'}
                            </p>
                            <p className="text-xs text-slate-600 truncate">
                              Elo: {member.eloRating || 1500}
                            </p>
                          </div>
                        </div>
                      );
                    })}
                    {getUserRank() === 0 && (
                      <p className="text-sm text-slate-500 text-center pt-2">
                        Bạn chưa có trong top 10
                      </p>
                    )}
                  </div>
                ) : (
                  <p className="text-sm text-slate-500 text-center py-4">
                    Chưa có dữ liệu xếp hạng
                  </p>
                )}
              </div>

              {/* Leave Classroom Button */}
              <button
                onClick={() => handleLeaveClassroom(selectedClassroom)}
                className="w-full px-4 py-3 bg-red-50 hover:bg-red-100 text-red-700 rounded-xl font-semibold transition-colors border border-red-200"
              >
                Rời khỏi lớp học
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default MyClassroomsPage;
