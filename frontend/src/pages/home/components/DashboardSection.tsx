import React from 'react';
import { motion } from 'framer-motion';
import { Link } from 'react-router-dom';
import { useAuth } from '../../../contexts/AuthContext';
import DashboardLessonsList from '../../../components/DashboardLessonsList';
import DashboardTestsList from '../../../components/DashboardTestsList';
import EnhancedLeaderboard from '../../../components/EnhancedLeaderboard';
import JoinClassroom from '../../../components/JoinClassroom';
import Pagination from '../../../components/Pagination';
import { LessonSummary, TestSummary, UserLessonProgress, UserTestProgress, UserProgressSummary } from '../../../types';

type DashboardSectionProps = {
  userName?: string;
  lessons: LessonSummary[];
  tests: TestSummary[];
  lessonsLoading: boolean;
  testsLoading: boolean;
  summary?: UserProgressSummary;
  summaryLoading?: boolean;
  lessonProgress?: UserLessonProgress[];
  testProgress?: UserTestProgress[];
  onNavigateToLessons: () => void;
  onReloadLessons?: () => void;
};

const DashboardSection: React.FC<DashboardSectionProps> = ({
  userName,
  lessons,
  tests,
  lessonsLoading,
  testsLoading,
  summary,
  summaryLoading,
  lessonProgress = [],
  testProgress = [],
  onNavigateToLessons,
  onReloadLessons
}) => {
  const { isTeacher, isAdmin } = useAuth();
  const shouldHideFeatures = isAdmin || isTeacher;
  // Tìm bài học tiếp theo chưa hoàn thành
  const completedLessonIds = React.useMemo(() => {
    return new Set(lessonProgress.filter(p => p.isCompleted).map(p => p.lessonId));
  }, [lessonProgress]);

  const nextLesson = React.useMemo(() => {
    // Tìm bài học đầu tiên chưa hoàn thành
    return lessons.find(lesson => !completedLessonIds.has(lesson.id)) || null;
  }, [lessons, completedLessonIds]);

  // Tính toán duration ước tính dựa trên level
  const estimateLessonDuration = React.useCallback((lesson: LessonSummary | null): string => {
    if (!lesson) return '20 phút';
    // Ước tính: level 1 = 15-20 phút, level 2 = 20-25 phút, level 3+ = 25-30 phút
    const baseMinutes = 15 + (lesson.level * 3);
    const maxMinutes = baseMinutes + 5;
    return `${baseMinutes}-${maxMinutes} phút`;
  }, []);

  // Type cho hoạt động gần đây
  type RecentLesson = {
    id: number;
    name: string;
    level: number;
    completedAt: string;
  };

  type RecentTest = {
    id: number;
    name: string;
    level: number;
    completedAt: string;
    score: number;
  };

  // Lấy các bài học đã hoàn thành gần đây, sắp xếp theo thời gian
  const recentLessons = React.useMemo(() => {
    return lessonProgress
      .filter(p => p.isCompleted && p.completedAt)
      .map(p => {
        const lesson = lessons.find(l => l.id === p.lessonId);
        return lesson && p.completedAt ? {
          id: lesson.id,
          name: lesson.name,
          level: lesson.level,
          completedAt: p.completedAt,
        } : null;
      })
      .filter((l): l is RecentLesson => l !== null)
      .sort((a, b) => {
        const dateA = new Date(a.completedAt).getTime();
        const dateB = new Date(b.completedAt).getTime();
        return dateB - dateA; // Mới nhất trước
      });
  }, [lessonProgress, lessons]);

  // Lấy các bài kiểm tra đã hoàn thành gần đây, sắp xếp theo thời gian
  const recentTests = React.useMemo(() => {
    return testProgress
      .filter(p => p.completedAt)
      .map(p => {
        const test = tests.find(t => t.id === p.testId);
        return test && p.completedAt ? {
          id: test.id,
          name: test.name,
          level: test.level,
          completedAt: p.completedAt,
          score: p.score,
        } : null;
      })
      .filter((t): t is RecentTest => t !== null)
      .sort((a, b) => {
        const dateA = new Date(a.completedAt).getTime();
        const dateB = new Date(b.completedAt).getTime();
        return dateB - dateA; // Mới nhất trước
      });
  }, [testProgress, tests]);

  // Tab và phân trang cho hoạt động gần đây
  const [activityTab, setActivityTab] = React.useState<'lessons' | 'tests'>('lessons');
  const [lessonActivityPage, setLessonActivityPage] = React.useState(1);
  const [testActivityPage, setTestActivityPage] = React.useState(1);
  const itemsPerPage = 5;

  // Phân trang cho bài học
  const totalLessonPages = Math.ceil(recentLessons.length / itemsPerPage);
  const paginatedLessons = React.useMemo(() => {
    const start = (lessonActivityPage - 1) * itemsPerPage;
    const end = start + itemsPerPage;
    return recentLessons.slice(start, end);
  }, [recentLessons, lessonActivityPage]);

  // Phân trang cho bài kiểm tra
  const totalTestPages = Math.ceil(recentTests.length / itemsPerPage);
  const paginatedTests = React.useMemo(() => {
    const start = (testActivityPage - 1) * itemsPerPage;
    const end = start + itemsPerPage;
    return recentTests.slice(start, end);
  }, [recentTests, testActivityPage]);

  const [activeTab, setActiveTab] = React.useState<'lessons' | 'tests'>('lessons');

  // Tính toán dữ liệu từ summary (thay cho mock cứng)
  const completedLessons = summary?.completedLessons ?? 0;
  const completedTests = summary?.completedTests ?? 0;
  // Sử dụng XP từ backend (công thức thống nhất: completedLessons * 120 + averageTestScore * 4)
  const averageTestScore = summary?.averageTestScore ?? 0;
  const totalXp = summary?.totalXp ?? (completedLessons * 120 + Math.round(averageTestScore * 4));
  const currentStreak = summary?.currentStreak ?? 0;

  // Tập hợp các ngày có hoạt động (học bài hoặc làm bài kiểm tra)
  const activityDates = React.useMemo(() => {
    const dates = new Set<string>();
    const addDate = (iso?: string) => {
      if (!iso) return;
      const d = new Date(iso);
      if (Number.isNaN(d.getTime())) return;
      const key = d.toISOString().slice(0, 10); // yyyy-mm-dd
      dates.add(key);
    };

    lessonProgress.forEach((p) => addDate(p.completedAt));
    testProgress.forEach((p) => addDate(p.completedAt));

    return dates;
  }, [lessonProgress, testProgress]);

  // Tính các ngày trong tuần hiện tại (T2-CN)
  const weekDays = React.useMemo(() => {
    const labels = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'];
    const today = new Date();
    const jsDay = today.getDay(); // 0=CN,1=T2,...6=T7
    const diffToMonday = jsDay === 0 ? -6 : 1 - jsDay;
    const monday = new Date(today);
    monday.setDate(today.getDate() + diffToMonday);

    return labels.map((label, index) => {
      const d = new Date(monday);
      d.setDate(monday.getDate() + index);
      const key = d.toISOString().slice(0, 10);
      return { label, key };
    });
  }, []);

  return (
    <motion.section
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -20 }}
      transition={{ duration: 0.5 }}
      className="relative max-w-[1600px] mx-auto px-10 py-12"
    >
      {/* Header + stats */}
      <div className="mb-8">
        <div className="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-4">
          <div>
            <h2 className="text-3xl font-bold text-slate-900 mb-1">
              Chào mừng trở lại, {userName}!
            </h2>
            <p className="text-slate-600">
              Giữ nhịp học mỗi ngày để XP và streak của bạn không ngừng tăng lên.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <div className="flex items-center gap-2 rounded-2xl bg-white/80 border border-amber-200 px-3 py-2 shadow-sm">
              <span className="text-lg">⭐</span>
              <div>
                <p className="text-[11px] font-medium uppercase tracking-[0.18em] text-amber-600">
                  Tổng XP
                </p>
                <p className="text-sm font-semibold text-slate-900">
                  {summaryLoading ? 'Đang tải...' : `${totalXp.toLocaleString()} XP`}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-2 rounded-2xl bg-white/80 border border-emerald-200 px-3 py-2 shadow-sm">
              <span className="text-lg">🔥</span>
              <div>
                <p className="text-[11px] font-medium uppercase tracking-[0.18em] text-emerald-600">
                  Chuỗi ngày học
                </p>
                <p className="text-sm font-semibold text-slate-900">
                  {summaryLoading ? 'Đang tải...' : `${currentStreak} ngày liên tiếp`}
                </p>
              </div>
            </div>

          </div>
        </div>
      </div>

      {/* Main layout: 12-column grid */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 mb-10">
        {/* Left column (main content) */}
        <motion.div
          className="grid gap-5 lg:col-span-8"
          initial={{ opacity: 0, x: -20 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.5, delay: 0.1 }}
        >
          {/* Hero: tiếp tục học + hoạt động gần đây - Hidden for ADMIN and TEACHER */}
          {!shouldHideFeatures && nextLesson ? (
            <div className="rounded-3xl p-6 bg-gradient-to-br from-primary-500/10 via-primary-50 to-secondary-50 border border-primary-100 shadow-lg">
              <div className="flex flex-col md:flex-row md:items-start gap-6 mb-6">
                <div className="flex-1 space-y-3">
                  <p className="text-xs font-semibold text-primary-600 uppercase tracking-[0.3em]">
                    Tiếp tục học
                  </p>
                  <h3 className="text-2xl font-bold text-slate-900">
                    {nextLesson.lessonNumber ? `Bài ${nextLesson.lessonNumber}: ` : ''}{nextLesson.name}
                  </h3>
                  <p className="text-sm text-slate-600 leading-relaxed">
                    Hoàn thành bài học hôm nay để duy trì chuỗi ngày học và mở khóa thêm nhiều nội dung thú vị.
                  </p>

                  <Link
                    to={`/lessons/${nextLesson.id}`}
                    className="mt-4 inline-flex items-center justify-center px-5 py-2.5 rounded-xl bg-primary-600 text-white text-sm font-semibold shadow hover:bg-primary-700 transition-colors w-full sm:w-auto"
                  >
                    Học ngay
                    <span className="ml-2 text-lg">→</span>
                  </Link>
                </div>
                <div className="min-w-[200px] rounded-2xl bg-white/80 border border-primary-100 px-5 py-5 flex flex-col justify-center text-sm text-primary-700 shadow-sm">
                  <span className="text-xs uppercase tracking-widest text-primary-400 mb-2">
                    Bài tiếp theo
                  </span>
                  {nextLesson.lessonNumber && nextLesson.lessonNumber > 0 ? (
                    <span className="text-lg font-bold text-primary-600 mb-2">
                      Bài {nextLesson.lessonNumber}
                    </span>
                  ) : (
                    <span className="text-sm font-medium text-slate-600 mb-2">
                      Bài học mới
                    </span>
                  )}
                  <span className="text-base font-semibold text-slate-900 mb-2">
                    Cấp độ {nextLesson.level || 1}
                  </span>
                  <span className="text-xs text-slate-500 mb-3">
                    Thời lượng ~ {estimateLessonDuration(nextLesson)}
                  </span>
                  <div className="rounded-xl bg-primary-50/70 px-3 py-2">
                    <p className="text-[11px] text-primary-700">
                      Gợi ý: Học 2–3 bài/ngày để hoàn thành mục tiêu tuần của bạn.
                    </p>
                  </div>
                </div>
              </div>

              {/* Hoạt động gần đây - chia riêng bài học và bài kiểm tra */}
              {(recentLessons.length > 0 || recentTests.length > 0) && (
                <div className="border-t border-primary-100 pt-5 mt-5">
                  <div className="flex items-center justify-between mb-4">
                    <div className="flex items-center gap-2">
                      <span className="text-lg">📊</span>
                      <h4 className="text-sm font-semibold text-slate-700">Hoạt động gần đây</h4>
                    </div>
                    {/* Tabs để chuyển đổi giữa bài học và bài kiểm tra */}
                    <div className="inline-flex rounded-full bg-slate-100 p-1 text-xs">
                      <button
                        type="button"
                        onClick={() => {
                          setActivityTab('lessons');
                          setLessonActivityPage(1);
                        }}
                        className={`px-3 py-1 rounded-full font-semibold transition-colors ${
                          activityTab === 'lessons'
                            ? 'bg-white text-primary-700 shadow-sm'
                            : 'text-slate-600 hover:text-primary-600'
                        }`}
                      >
                        Bài học {recentLessons.length > 0 && `(${recentLessons.length})`}
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          setActivityTab('tests');
                          setTestActivityPage(1);
                        }}
                        className={`px-3 py-1 rounded-full font-semibold transition-colors ${
                          activityTab === 'tests'
                            ? 'bg-white text-amber-700 shadow-sm'
                            : 'text-slate-600 hover:text-amber-600'
                        }`}
                      >
                        Bài kiểm tra {recentTests.length > 0 && `(${recentTests.length})`}
                      </button>
                    </div>
                  </div>

                  {/* Hiển thị bài học */}
                  {activityTab === 'lessons' && (
                    <>
                      {recentLessons.length > 0 ? (
                        <>
                          <div className="space-y-2">
                            {paginatedLessons.map((lesson) => (
                              <Link
                                key={lesson.id}
                                to={`/lessons/${lesson.id}`}
                                className="flex items-center gap-3 p-3 rounded-xl bg-white/60 border border-slate-200 hover:border-primary-300 hover:bg-white/80 transition-all group"
                              >
                                <div className="flex-shrink-0 w-10 h-10 rounded-lg bg-gradient-to-br from-emerald-400 to-green-500 flex items-center justify-center text-white font-bold text-sm shadow-sm">
                                  📖
                                </div>
                                <div className="flex-1 min-w-0">
                                  <h5 className="text-sm font-semibold text-slate-900 truncate group-hover:text-primary-600 transition-colors">
                                    {lesson.name}
                                  </h5>
                                  <p className="text-xs text-slate-500">
                                    Bài học • Level {lesson.level} • {new Date(lesson.completedAt).toLocaleDateString('vi-VN', { 
                                      day: 'numeric', 
                                      month: 'short',
                                      hour: '2-digit',
                                      minute: '2-digit'
                                    })}
                                  </p>
                                </div>
                                <svg className="w-5 h-5 text-slate-400 group-hover:text-primary-600 transition-colors flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                                </svg>
                              </Link>
                            ))}
                          </div>
                          {totalLessonPages > 1 && (
                            <div className="mt-4">
                              <Pagination
                                currentPage={lessonActivityPage}
                                totalPages={totalLessonPages}
                                onPageChange={setLessonActivityPage}
                                itemsPerPage={itemsPerPage}
                                totalItems={recentLessons.length}
                              />
                            </div>
                          )}
                        </>
                      ) : (
                        <div className="text-center py-6 text-sm text-slate-500">
                          Chưa có bài học nào đã hoàn thành
                        </div>
                      )}
                    </>
                  )}

                  {/* Hiển thị bài kiểm tra */}
                  {activityTab === 'tests' && (
                    <>
                      {recentTests.length > 0 ? (
                        <>
                          <div className="space-y-2">
                            {paginatedTests.map((test) => (
                              <Link
                                key={test.id}
                                to={`/tests/${test.id}`}
                                className="flex items-center gap-3 p-3 rounded-xl bg-white/60 border border-slate-200 hover:border-amber-300 hover:bg-white/80 transition-all group"
                              >
                                <div className="flex-shrink-0 w-10 h-10 rounded-lg bg-gradient-to-br from-amber-400 to-orange-500 flex items-center justify-center text-white font-bold text-sm shadow-sm">
                                  📝
                                </div>
                                <div className="flex-1 min-w-0">
                                  <h5 className="text-sm font-semibold text-slate-900 truncate group-hover:text-amber-600 transition-colors">
                                    {test.name}
                                  </h5>
                                  <p className="text-xs text-slate-500">
                                    Bài kiểm tra • Level {test.level} • Điểm: {test.score}/100 • {new Date(test.completedAt).toLocaleDateString('vi-VN', { 
                                      day: 'numeric', 
                                      month: 'short',
                                      hour: '2-digit',
                                      minute: '2-digit'
                                    })}
                                  </p>
                                </div>
                                <svg className="w-5 h-5 text-slate-400 group-hover:text-amber-600 transition-colors flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                                </svg>
                              </Link>
                            ))}
                          </div>
                          {totalTestPages > 1 && (
                            <div className="mt-4">
                              <Pagination
                                currentPage={testActivityPage}
                                totalPages={totalTestPages}
                                onPageChange={setTestActivityPage}
                                itemsPerPage={itemsPerPage}
                                totalItems={recentTests.length}
                              />
                            </div>
                          )}
                        </>
                      ) : (
                        <div className="text-center py-6 text-sm text-slate-500">
                          Chưa có bài kiểm tra nào đã hoàn thành
                        </div>
                      )}
                    </>
                  )}
                </div>
              )}
            </div>
          ) : lessons.length > 0 ? (
            <div className="rounded-3xl p-6 bg-gradient-to-br from-emerald-500/10 via-emerald-50 to-green-50 border border-emerald-100 shadow-lg">
              <div className="flex items-center gap-4">
                <div className="flex-shrink-0 w-16 h-16 rounded-full bg-emerald-100 flex items-center justify-center">
                  <span className="text-3xl">🎉</span>
                </div>
                <div className="flex-1">
                  <p className="text-xs font-semibold text-emerald-600 uppercase tracking-[0.3em] mb-1">
                    Chúc mừng!
                  </p>
                  <h3 className="text-2xl font-bold text-slate-900 mb-2">
                    Bạn đã hoàn thành tất cả bài học
                  </h3>
                  <p className="text-sm text-slate-600 leading-relaxed mb-4">
                    Hãy tiếp tục ôn tập hoặc khám phá các bài kiểm tra để củng cố kiến thức của bạn.
                  </p>
                  {!shouldHideFeatures && (
                    <div className="flex gap-3">
                      <Link
                        to="/lessons"
                        className="inline-flex items-center justify-center px-5 py-2.5 rounded-xl bg-emerald-600 text-white text-sm font-semibold shadow hover:bg-emerald-700 transition-colors"
                      >
                        Xem lại bài học
                        <span className="ml-2 text-lg">→</span>
                      </Link>
                      <Link
                        to="/tests"
                        className="inline-flex items-center justify-center px-5 py-2.5 rounded-xl bg-white text-emerald-600 text-sm font-semibold border border-emerald-200 hover:bg-emerald-50 transition-colors"
                      >
                        Làm bài kiểm tra
                      </Link>
                    </div>
                  )}
                </div>
              </div>
            </div>
          ) : !shouldHideFeatures ? (
            <div className="rounded-3xl p-6 bg-gradient-to-br from-primary-500/10 via-primary-50 to-secondary-50 border border-primary-100 shadow-lg">
              <div className="flex-1 space-y-2">
                <p className="text-xs font-semibold text-primary-600 uppercase tracking-[0.3em]">
                  Bắt đầu học
                </p>
                <h3 className="text-2xl font-bold text-slate-900">
                  Bắt đầu bài học đầu tiên của bạn
                </h3>
                <p className="text-sm text-slate-600 leading-relaxed">
                  Khám phá các bài học mới và bắt đầu hành trình học tiếng Anh của bạn ngay hôm nay.
                </p>
                <Link
                  to="/lessons"
                  className="mt-4 inline-flex items-center justify-center px-5 py-2.5 rounded-xl bg-primary-600 text-white text-sm font-semibold shadow hover:bg-primary-700 transition-colors w-full sm:w-auto"
                >
                  Xem danh sách bài học
                  <span className="ml-2 text-lg">→</span>
                </Link>
              </div>
            </div>
          ) : null}

        </motion.div>

        {/* Right column: Join Classroom + leaderboard + lịch streak */}
        <motion.div
          className="lg:col-span-4 space-y-5"
          initial={{ opacity: 0, x: 20 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.5, delay: 0.2 }}
        >
          {/* Join Classroom Section - Compact version - Only for USER role */}
          {!isTeacher && (
            <div className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-4 shadow-lg">
              <h3 className="text-base font-semibold text-slate-800 mb-3 flex items-center gap-2">
                <span>🎓</span>
                <span>Tham gia lớp học</span>
              </h3>
              <JoinClassroom onJoinSuccess={onReloadLessons} compact />
            </div>
          )}

          <EnhancedLeaderboard />

          {/* Lịch streak tuần này */}
          <div className="rounded-2xl p-5 bg-white border border-slate-200 shadow-sm flex flex-col justify-between min-h-[160px]">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-sm font-semibold text-slate-900 flex items-center gap-2">
                <span className="text-lg">📆</span>
                Lịch streak tuần này
              </h3>
              <span className="text-[11px] text-slate-500">T2 - CN</span>
            </div>
            <div className="grid grid-cols-7 gap-1.5 text-center text-[11px]">
              {weekDays.map(({ label, key }) => {
                const isActive = activityDates.has(key);
                return (
                  <div
                    key={key}
                    className={`rounded-full px-1.5 py-1 ${
                      isActive
                        ? 'bg-emerald-500 text-white font-semibold'
                        : 'bg-slate-100 text-slate-500'
                    }`}
                  >
                    {label}
                  </div>
                );
              })}
            </div>
          </div>
        </motion.div>
      </div>

      {/* Recent Activity Section with tabs - Only show if no next lesson or if we want to show tests separately - Hidden for ADMIN and TEACHER */}
      {!shouldHideFeatures && !nextLesson && (
        <motion.div
          className="mt-2 rounded-2xl p-5 bg-white border border-slate-200 shadow-md"
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.3 }}
        >
          <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4 mb-4">
            <div className="flex items-center gap-2">
              <span className="text-2xl">📊</span>
              <div>
                <h3 className="text-xl font-bold text-slate-900">Hoạt động gần đây</h3>
                <p className="text-xs text-slate-500">
                  Xem nhanh những bài học và bài kiểm tra bạn vừa hoàn thành.
                </p>
              </div>
            </div>

            <div className="inline-flex rounded-full bg-slate-100 p-1 text-sm">
              <button
                type="button"
                onClick={() => setActiveTab('lessons')}
                className={`px-4 py-1.5 rounded-full font-semibold transition-colors ${
                  activeTab === 'lessons'
                    ? 'bg-white text-primary-700 shadow-sm'
                    : 'text-slate-600 hover:text-primary-600'
                }`}
              >
                Bài học
              </button>
              <button
                type="button"
                onClick={() => setActiveTab('tests')}
                className={`px-4 py-1.5 rounded-full font-semibold transition-colors ${
                  activeTab === 'tests'
                    ? 'bg-white text-rose-700 shadow-sm'
                    : 'text-slate-600 hover:text-rose-600'
                }`}
              >
                Bài kiểm tra
              </button>
            </div>
          </div>

          <div className="border-t border-slate-100 mt-2 pt-4">
            {activeTab === 'lessons' ? (
              <DashboardLessonsList lessons={lessons} loading={lessonsLoading} maxItems={5} />
            ) : (
              <DashboardTestsList tests={tests} loading={testsLoading} maxItems={5} />
            )}
          </div>
        </motion.div>
      )}
    </motion.section>
  );
};

export default DashboardSection;

