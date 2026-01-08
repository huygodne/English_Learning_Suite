import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { useToast } from '../../contexts/ToastContext';
import { useConfirm } from '../../hooks/useConfirm';
import { classroomService, ClassMemberDTO, lessonService, testService } from '../../services/api';
import { LessonSummary, TestSummary, LessonProgressDetail, TestProgressDetail, ClassroomAnalytics } from '../../types';
import LessonEditor from '../../components/LessonEditor';
import TestEditor from '../../components/TestEditor';
import Pagination from '../../components/Pagination';

interface Classroom {
  id: number;
  className: string;
  classCode: string;
  teacherId: number;
  teacherFullName: string;
  createdAt: string;
  memberCount: number;
  announcement?: string;
}

interface ClassStatistics {
  classId: number;
  className: string;
  classCode: string;
  totalStudents: number;
  totalLessonsCompleted: number;
  totalTestsCompleted: number;
  averageScore: number;
  students: StudentStatistics[];
}

interface StudentStatistics {
  accountId: number;
  username: string;
  fullName: string;
  lessonsCompleted: number;
  testsCompleted: number;
  averageScore: number;
  eloRating: number;
}

const TeacherDashboard: React.FC = () => {
  const navigate = useNavigate();
  const [classrooms, setClassrooms] = useState<Classroom[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string>('');

  // State quản lý Modal tạo lớp
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newClassName, setNewClassName] = useState('');
  const [creating, setCreating] = useState(false);

  // State quản lý Modal thông báo thành công (MỚI)
  const [showSuccessModal, setShowSuccessModal] = useState(false);
  const [createdClassCode, setCreatedClassCode] = useState('');

  const [selectedClassroom, setSelectedClassroom] = useState<Classroom | null>(null);
  const [classStatistics, setClassStatistics] = useState<ClassStatistics | null>(null);
  const [classMembers, setClassMembers] = useState<ClassMemberDTO[]>([]);
  const [loadingStats, setLoadingStats] = useState(false);
  const [loadingMembers, setLoadingMembers] = useState(false);
  const [showCreateLessonModal, setShowCreateLessonModal] = useState(false);
  const [showCreateTestModal, setShowCreateTestModal] = useState(false);
  const [classroomLessons, setClassroomLessons] = useState<LessonSummary[]>([]);
  const [classroomTests, setClassroomTests] = useState<TestSummary[]>([]);
  const [loadingContent, setLoadingContent] = useState(false);
  const [editingLessonId, setEditingLessonId] = useState<number | null>(null);
  const [editingTestId, setEditingTestId] = useState<number | null>(null);
  const [selectedLessonId, setSelectedLessonId] = useState<number | null>(null);
  const [selectedTestId, setSelectedTestId] = useState<number | null>(null);
  const [lessonProgress, setLessonProgress] = useState<LessonProgressDetail[]>([]);
  const [testProgress, setTestProgress] = useState<TestProgressDetail[]>([]);
  const [loadingProgress, setLoadingProgress] = useState(false);
  const [classroomAnalytics, setClassroomAnalytics] = useState<ClassroomAnalytics | null>(null);
  const [loadingAnalytics, setLoadingAnalytics] = useState(false);
  const [showAnalytics, setShowAnalytics] = useState(false);
  const [announcements, setAnnouncements] = useState<string[]>([]);
  const [editingAnnouncementIndex, setEditingAnnouncementIndex] = useState<number | null>(null);
  const [newAnnouncementText, setNewAnnouncementText] = useState('');
  const [savingAnnouncement, setSavingAnnouncement] = useState(false);
  const { isTeacher } = useAuth();
  const { showSuccess, showError, showInfo } = useToast();
  const { confirm, ConfirmComponent } = useConfirm();

  // Pagination state for classrooms
  const [classroomPage, setClassroomPage] = useState(1);
  const [classroomSize] = useState(6);

  // Pagination state for lessons and tests in detail view
  const [lessonPage, setLessonPage] = useState(1);
  const [lessonSize] = useState(5);
  const [lessonTotal, setLessonTotal] = useState(0);
  const [testPage, setTestPage] = useState(1);
  const [testSize] = useState(5);
  const [testTotal, setTestTotal] = useState(0);

  useEffect(() => {
    fetchClassrooms();
  }, []);

  // Load announcements when classroom is selected
  useEffect(() => {
    if (selectedClassroom) {
      const classroom = classrooms.find(c => c.id === selectedClassroom.id);
      if (classroom?.announcement !== undefined) {
        try {
          // Try to parse as JSON array, fallback to single string
          const parsed = JSON.parse(classroom.announcement || '[]');
          if (Array.isArray(parsed)) {
            setAnnouncements(parsed);
          } else if (typeof parsed === 'string') {
            // Legacy single announcement
            setAnnouncements(parsed ? [parsed] : []);
          } else {
            setAnnouncements([]);
          }
        } catch {
          // If not JSON, treat as single string (backward compatibility)
          setAnnouncements(classroom.announcement ? [classroom.announcement] : []);
        }
      } else {
        setAnnouncements([]);
      }
      setEditingAnnouncementIndex(null);
      setNewAnnouncementText('');
    }
  }, [selectedClassroom, classrooms]);

  // Reload classroom content when pagination changes
  useEffect(() => {
    if (selectedClassroom) {
      const loadContent = async () => {
        setLoadingContent(true);
        try {
          const content = await classroomService.getTeacherClassroomContent(
            selectedClassroom.id, 
            lessonPage - 1, 
            lessonSize, 
            testPage - 1, 
            testSize
          );
          setClassroomLessons(content?.lessons || []);
          setClassroomTests(content?.tests || []);
          setLessonTotal(content?.lessonTotal || 0);
          setTestTotal(content?.testTotal || 0);
        } catch (err: any) {
          console.error('Error fetching classroom content:', err);
          setClassroomLessons([]);
          setClassroomTests([]);
          setLessonTotal(0);
          setTestTotal(0);
        } finally {
          setLoadingContent(false);
        }
      };
      loadContent();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [lessonPage, testPage, selectedClassroom?.id]);

  const fetchClassrooms = async () => {
    try {
      setLoading(true);
      const data = await classroomService.getMyClassrooms();
      setClassrooms(data);
      setError('');
    } catch (err: any) {
      const errorMessage = err.response?.status === 403
        ? 'Bạn không có quyền truy cập. Vui lòng đảm bảo tài khoản của bạn có quyền TEACHER.'
        : 'Không thể tải danh sách lớp học: ' + (err.message || 'Unknown error');
      setError(errorMessage);
      console.error('Error fetching classrooms:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateClassroom = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newClassName.trim()) return;

    try {
      setCreating(true);
      const newClassroom = await classroomService.createClassroom(newClassName.trim());
      setClassrooms([...classrooms, newClassroom]);

      // Đóng modal nhập tên
      setShowCreateModal(false);
      setNewClassName('');

      // Mở modal thông báo thành công đẹp hơn thay vì alert
      setCreatedClassCode(newClassroom.classCode);
      setShowSuccessModal(true);

      // Auto copy class code (tiện ích phụ)
      copyClassCode(newClassroom.classCode, false); // false để không hiện toast đè lên
    } catch (err: any) {
      const errorMessage = err.response?.status === 403
        ? 'Bạn không có quyền tạo lớp học. Vui lòng đảm bảo tài khoản của bạn có quyền TEACHER.'
        : 'Lỗi khi tạo lớp học: ' + (err.message || 'Unknown error');
      showError(errorMessage);
      console.error('Error creating classroom:', err);
    } finally {
      setCreating(false);
    }
  };

  const handleViewDetails = async (classroom: Classroom) => {
    setLoadingStats(true);
    setLoadingMembers(true);
    setLoadingContent(true);
    setSelectedClassroom(classroom);
    // Reset pagination when switching classrooms
    setLessonPage(1);
    setTestPage(1);
    // Load announcements if exists
    try {
      const parsed = JSON.parse(classroom.announcement || '[]');
      if (Array.isArray(parsed)) {
        setAnnouncements(parsed);
      } else if (typeof parsed === 'string') {
        setAnnouncements(parsed ? [parsed] : []);
      } else {
        setAnnouncements([]);
      }
    } catch {
      setAnnouncements(classroom.announcement ? [classroom.announcement] : []);
    }
    setEditingAnnouncementIndex(null);
    setNewAnnouncementText('');

    // Load statistics and members separately to handle partial failures
    let statsError: any = null;
    let membersError: any = null;
    let contentError: any = null;

    // Load statistics
    try {
      const stats = await classroomService.getClassroomStatistics(classroom.id);
      if (stats && typeof stats === 'object' && stats.classId) {
        setClassStatistics(stats);
      } else {
        throw new Error('Invalid response format');
      }
    } catch (err: any) {
      statsError = err;
      if (err.response?.status === 403) {
        setClassStatistics(null);
      } else {
        setClassStatistics(null);
      }
    } finally {
      setLoadingStats(false);
    }

    // Load members
    try {
      const members = await classroomService.getClassroomMembers(classroom.id);
      setClassMembers(members);
    } catch (err: any) {
      membersError = err;
      console.error('Error fetching classroom members:', err);
    } finally {
      setLoadingMembers(false);
    }

    // Load classroom content (lessons and tests) with pagination
    try {
      const content = await classroomService.getTeacherClassroomContent(classroom.id, lessonPage - 1, lessonSize, testPage - 1, testSize);
      setClassroomLessons(content?.lessons || []);
      setClassroomTests(content?.tests || []);
      setLessonTotal(content?.lessonTotal || 0);
      setTestTotal(content?.testTotal || 0);
    } catch (err: any) {
      contentError = err;
      console.error('Error fetching classroom content:', err);
      setClassroomLessons([]);
      setClassroomTests([]);
      setLessonTotal(0);
      setTestTotal(0);
    } finally {
      setLoadingContent(false);
    }

    // Load analytics
    try {
      const analytics = await classroomService.getClassroomAnalytics(classroom.id);
      setClassroomAnalytics(analytics);
    } catch (err: any) {
      console.error('Error fetching classroom analytics:', err);
      setClassroomAnalytics(null);
    }

    if (statsError && membersError) {
      const statsErrorMessage = statsError.response?.data || statsError.message || 'Unknown error';
      const membersErrorMessage = membersError.response?.data || membersError.message || 'Unknown error';
      showError(`Không thể tải thông tin lớp học. Thống kê: ${statsErrorMessage}. Danh sách thành viên: ${membersErrorMessage}`);
    } else if (statsError) {
      const errorMessage = statsError.response?.data || statsError.message || 'Unknown error';
      showError(`Không thể tải thống kê lớp học: ${errorMessage}. Danh sách thành viên đã được tải thành công.`);
    } else if (membersError) {
      const errorMessage = membersError.response?.data || membersError.message || 'Unknown error';
      showError(`Không thể tải danh sách thành viên: ${errorMessage}. Thống kê đã được tải thành công.`);
    }
  };

  const handleRemoveMember = async (classroomId: number, accountId: number) => {
    if (!isTeacher) {
      showError('Bạn không có quyền thực hiện thao tác này');
      return;
    }

    const confirmed = await confirm({
      title: 'Xác nhận loại bỏ học sinh',
      message: 'Bạn có chắc chắn muốn loại bỏ học sinh này khỏi lớp học?',
      confirmText: 'Loại bỏ',
      cancelText: 'Hủy',
      type: 'warning',
    });

    if (!confirmed) {
      return;
    }

    try {
      await classroomService.removeMember(classroomId, accountId);
      const members = await classroomService.getClassroomMembers(classroomId);
      setClassMembers(members);
      await fetchClassrooms();
      showSuccess('Đã loại bỏ học sinh khỏi lớp học thành công');
    } catch (err: any) {
      showError('Không thể loại bỏ học sinh: ' + (err.message || 'Unknown error'));
      console.error('Error removing member:', err);
    }
  };

  const copyClassCode = async (classCode: string, showToast = true) => {
    try {
      await navigator.clipboard.writeText(classCode);
      if (showToast) {
        showSuccess(`Đã sao chép mã lớp: ${classCode}`);
      }
    } catch (err) {
      if (showToast) {
        showError('Không thể sao chép mã lớp. Vui lòng sao chép thủ công: ' + classCode);
      }
    }
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('vi-VN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    });
  };

  if (loading) {
    return (
      <div className="p-8">
        <div className="max-w-[1600px] mx-auto px-10">
          <div className="flex items-center justify-center min-h-[60vh]">
            <div className="text-center">
              <div className="text-xl text-slate-600 mb-2">Đang tải...</div>
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 mx-auto"></div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <>
      <ConfirmComponent />
      <div className="p-8">
      <div className="max-w-7xl mx-auto">
        <div className="flex justify-between items-center mb-8">
          <h1 className="text-3xl font-bold text-slate-800">Quản lý lớp học</h1>
          <button
            onClick={() => setShowCreateModal(true)}
            className="px-6 py-3 bg-primary-600 text-white rounded-xl font-semibold hover:bg-primary-700 transition-colors shadow-lg flex items-center gap-2"
          >
            <span className="text-xl">+</span>
            <span>Tạo lớp mới</span>
          </button>
        </div>

        {error && (
          <div className="mb-6 p-4 bg-red-50 border border-red-200 rounded-xl text-red-700">
            {error}
          </div>
        )}

        {classrooms.length === 0 ? (
          <div className="text-center py-12">
            <div className="bg-white/90 backdrop-blur-xl rounded-2xl shadow-xl p-12 border border-slate-200">
              <div className="text-6xl mb-4">📚</div>
              <p className="text-lg text-slate-600 mb-6">Bạn chưa có lớp học nào.</p>
              <button
                onClick={() => setShowCreateModal(true)}
                className="px-6 py-3 bg-primary-600 text-white rounded-xl font-semibold hover:bg-primary-700 transition-colors"
              >
                Tạo lớp học đầu tiên
              </button>
            </div>
          </div>
        ) : (
          <>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {classrooms.slice((classroomPage - 1) * classroomSize, classroomPage * classroomSize).map((classroom) => (
              <div
                key={classroom.id}
                className="bg-white/90 backdrop-blur-xl border border-slate-200 rounded-2xl p-6 shadow-lg hover:shadow-xl transition-shadow"
              >
                <h3 className="text-xl font-semibold text-slate-800 mb-3">{classroom.className}</h3>

                <div className="space-y-2 mb-4">
                  <div className="flex items-center gap-2">
                    <span className="text-sm text-slate-600">Ngày tạo:</span>
                    <span className="text-sm font-medium text-slate-800">
                      {formatDate(classroom.createdAt)}
                    </span>
                  </div>

                  <div className="flex items-center gap-2">
                    <span className="text-sm text-slate-600">Mã lớp:</span>
                    <code className="px-3 py-1 bg-slate-100 rounded-lg text-sm font-mono font-semibold text-primary-700">
                      {classroom.classCode}
                    </code>
                    <button
                      onClick={() => copyClassCode(classroom.classCode)}
                      className="px-2 py-1 bg-primary-50 text-primary-700 rounded-lg text-xs font-semibold hover:bg-primary-100 transition-colors"
                      title="Sao chép mã lớp"
                    >
                      📋
                    </button>
                  </div>

                  <div className="flex items-center gap-2">
                    <span className="text-sm text-slate-600">Số thành viên:</span>
                    <span className="text-sm font-semibold text-slate-800">
                      {classroom.memberCount} học viên
                    </span>
                  </div>
                </div>

                <button
                  onClick={() => handleViewDetails(classroom)}
                  className="w-full px-4 py-2 bg-primary-50 text-primary-700 rounded-xl font-semibold hover:bg-primary-100 transition-colors"
                >
                  Xem chi tiết
                </button>
              </div>
            ))}
            </div>
            {classrooms.length > classroomSize && (
              <div className="mt-6">
                <Pagination
                  currentPage={classroomPage}
                  totalPages={Math.ceil(classrooms.length / classroomSize)}
                  onPageChange={setClassroomPage}
                  itemsPerPage={classroomSize}
                  totalItems={classrooms.length}
                />
              </div>
            )}
          </>
        )}
      </div>

      {/* Create Modal */}
      {showCreateModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-[60]">
          <div className="bg-white rounded-2xl p-8 max-w-md w-full mx-4 shadow-2xl animate-fade-in-up">
            <h2 className="text-2xl font-bold text-slate-800 mb-6">Tạo lớp học mới</h2>
            <form onSubmit={handleCreateClassroom}>
              <div className="mb-6">
                <label className="block text-sm font-semibold text-slate-700 mb-2">
                  Tên lớp học
                </label>
                <input
                  type="text"
                  value={newClassName}
                  onChange={(e) => setNewClassName(e.target.value)}
                  className="w-full px-4 py-3 border border-slate-300 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none transition-all"
                  placeholder="Nhập tên lớp học"
                  required
                  autoFocus
                />
              </div>
              <div className="flex gap-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowCreateModal(false);
                    setNewClassName('');
                  }}
                  className="flex-1 px-4 py-3 border border-slate-300 text-slate-700 rounded-xl font-semibold hover:bg-slate-50 transition-colors"
                  disabled={creating}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="flex-1 px-4 py-3 bg-primary-600 text-white rounded-xl font-semibold hover:bg-primary-700 transition-colors flex justify-center items-center gap-2"
                  disabled={creating}
                >
                  {creating ? (
                    <>
                      <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
                      <span>Đang tạo...</span>
                    </>
                  ) : 'Tạo lớp'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* SUCCESS MODAL - Giao diện thông báo tạo lớp thành công */}
      {showSuccessModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-[70] backdrop-blur-sm">
          <div className="bg-white rounded-3xl p-8 max-w-sm w-full mx-4 shadow-2xl text-center transform transition-all scale-100 animate-bounce-in">
            {/* Icon thành công */}
            <div className="w-20 h-20 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-6">
              <svg className="w-10 h-10 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={3} d="M5 13l4 4L19 7" />
              </svg>
            </div>

            <h2 className="text-2xl font-bold text-slate-800 mb-2">Tạo lớp thành công!</h2>
            <p className="text-slate-600 mb-6">
              Lớp học đã sẵn sàng. Hãy chia sẻ mã này cho học sinh để tham gia:
            </p>

            {/* Khu vực hiển thị mã code */}
            <div className="bg-slate-50 border-2 border-slate-200 border-dashed rounded-xl p-4 mb-6 relative group">
              <p className="text-xs text-slate-500 font-semibold uppercase tracking-wider mb-2">Mã lớp học</p>
              <div className="flex items-center justify-center gap-3">
                <span className="text-4xl font-mono font-bold text-primary-600 tracking-widest">
                  {createdClassCode}
                </span>
              </div>

              <div className="mt-4">
                <button
                  onClick={() => copyClassCode(createdClassCode)}
                  className="inline-flex items-center gap-2 px-4 py-2 bg-white border border-slate-300 shadow-sm rounded-lg text-slate-700 font-medium hover:bg-slate-50 transition-colors active:scale-95"
                >
                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 5H6a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2v-1M8 5a2 2 0 002 2h2a2 2 0 002-2M8 5a2 2 0 012-2h2a2 2 0 012 2m0 0h2a2 2 0 012 2v3m2 4H10m0 0l3-3m-3 3l3 3" />
                  </svg>
                  Sao chép mã
                </button>
              </div>
            </div>

            <button
              onClick={() => {
                setShowSuccessModal(false);
                setCreatedClassCode('');
              }}
              className="w-full px-6 py-3.5 bg-primary-600 text-white rounded-xl font-bold hover:bg-primary-700 transition-all shadow-lg shadow-primary-200"
            >
              Hoàn tất
            </button>
          </div>
        </div>
      )}

      {/* Details Modal */}
      {selectedClassroom && (
        <div className="fixed inset-0 bg-black/50 flex items-start justify-center z-[60] overflow-y-auto pt-20 pb-8">
          <div className="bg-white rounded-3xl max-w-6xl w-full mx-4 mt-2 max-h-[90vh] shadow-2xl overflow-hidden flex flex-col">
            <div className="overflow-y-auto flex-1 p-5">
            <div className="flex justify-between items-center mb-5">
              <h2 className="text-xl font-bold text-slate-800">{selectedClassroom.className}</h2>
              <button
                onClick={() => {
                  setSelectedClassroom(null);
                  setClassStatistics(null);
                  setClassroomLessons([]);
                  setClassroomTests([]);
                  setSelectedLessonId(null);
                  setSelectedTestId(null);
                  setLessonProgress([]);
                  setTestProgress([]);
                  setShowAnalytics(false);
                  setAnnouncements([]);
                  setEditingAnnouncementIndex(null);
                  setNewAnnouncementText('');
                }}
                className="text-slate-500 hover:text-slate-700 text-2xl"
              >
                ✕
              </button>
            </div>

            {loadingStats ? (
              <div className="text-center py-12">
                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 mx-auto mb-4"></div>
                <p className="text-slate-600">Đang tải thống kê...</p>
              </div>
            ) : !classStatistics ? (
              <div className="text-center py-12">
                <p className="text-red-600 mb-4">Không thể tải thống kê lớp học</p>
                <button
                  onClick={() => {
                    setSelectedClassroom(null);
                    setClassStatistics(null);
                    setClassroomLessons([]);
                    setClassroomTests([]);
                    setSelectedLessonId(null);
                    setSelectedTestId(null);
                    setLessonProgress([]);
                    setTestProgress([]);
                    setShowAnalytics(false);
                    setAnnouncements([]);
                    setEditingAnnouncementIndex(null);
                    setNewAnnouncementText('');
                  }}
                  className="px-4 py-2 bg-slate-200 text-slate-700 rounded-lg hover:bg-slate-300 transition-colors"
                >
                  Đóng
                </button>
              </div>
            ) : (
              <>
                {/* Announcement Section */}
                <div className="mb-5">
                  <div className="bg-gradient-to-br from-amber-50 to-orange-50 border-2 border-amber-200 rounded-2xl p-6 shadow-lg relative">
                    <div className="flex items-center justify-between mb-4">
                      <h3 className="text-lg font-bold text-slate-800 flex items-center gap-2">
                        <span>📢</span>
                        <span>Lời nhắn từ giáo viên</span>
                      </h3>
                      {editingAnnouncementIndex === null && announcements.length < 3 && (
                        <button
                          onClick={() => {
                            setEditingAnnouncementIndex(-1); // -1 means adding new
                            setNewAnnouncementText('');
                          }}
                          className="w-8 h-8 flex items-center justify-center text-lg font-bold text-amber-700 bg-amber-100 rounded-full hover:bg-amber-200 transition-colors shadow-sm"
                          title="Thêm lời nhắn mới"
                        >
                          +
                        </button>
                      )}
                    </div>
                    
                    {editingAnnouncementIndex !== null ? (
                      <div className="space-y-3">
                        <textarea
                          value={newAnnouncementText}
                          onChange={(e) => setNewAnnouncementText(e.target.value)}
                          placeholder="Nhập thông báo cho học sinh..."
                          className="w-full px-4 py-3 border border-amber-300 rounded-xl focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none resize-none"
                          rows={4}
                        />
                        <div className="flex gap-2">
                          <button
                            onClick={async () => {
                              if (!selectedClassroom) return;
                              if (!newAnnouncementText.trim()) {
                                showError('Vui lòng nhập nội dung thông báo');
                                return;
                              }
                              try {
                                setSavingAnnouncement(true);
                                const updatedAnnouncements = [...announcements];
                                if (editingAnnouncementIndex === -1) {
                                  // Adding new
                                  updatedAnnouncements.push(newAnnouncementText.trim());
                                } else {
                                  // Editing existing
                                  updatedAnnouncements[editingAnnouncementIndex] = newAnnouncementText.trim();
                                }
                                const announcementJson = JSON.stringify(updatedAnnouncements);
                                const updated = await classroomService.updateAnnouncement(selectedClassroom.id, announcementJson);
                                setAnnouncements(updatedAnnouncements);
                                setClassrooms(classrooms.map(c => c.id === updated.id ? { ...c, announcement: updated.announcement } : c));
                                setEditingAnnouncementIndex(null);
                                setNewAnnouncementText('');
                                showSuccess(editingAnnouncementIndex === -1 ? 'Đã thêm thông báo thành công' : 'Đã cập nhật thông báo thành công');
                              } catch (err: any) {
                                showError('Không thể cập nhật thông báo: ' + (err.response?.data || err.message));
                              } finally {
                                setSavingAnnouncement(false);
                              }
                            }}
                            disabled={savingAnnouncement}
                            className="px-4 py-2 bg-amber-600 text-white rounded-lg font-semibold hover:bg-amber-700 transition-colors disabled:bg-amber-300 disabled:cursor-not-allowed"
                          >
                            {savingAnnouncement ? 'Đang lưu...' : 'Lưu'}
                          </button>
                          <button
                            onClick={() => {
                              setEditingAnnouncementIndex(null);
                              setNewAnnouncementText('');
                            }}
                            disabled={savingAnnouncement}
                            className="px-4 py-2 bg-slate-200 text-slate-700 rounded-lg font-semibold hover:bg-slate-300 transition-colors disabled:opacity-50"
                          >
                            Hủy
                          </button>
                        </div>
                      </div>
                    ) : (
                      <div className="space-y-3">
                        {announcements.length === 0 ? (
                          <p className="text-slate-600 italic">
                            Chưa có thông báo nào. Nhấn nút "+" ở góc phải để thêm thông báo cho học sinh.
                          </p>
                        ) : (
                          announcements.map((announcement, index) => (
                            <div key={index} className="bg-white/60 rounded-xl p-4 border border-amber-200 relative group">
                              <p className="text-slate-700 whitespace-pre-wrap break-words pr-12">
                                {announcement}
                              </p>
                              <div className="absolute top-2 right-2 flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                                <button
                                  onClick={() => {
                                    setEditingAnnouncementIndex(index);
                                    setNewAnnouncementText(announcement);
                                  }}
                                  className="w-7 h-7 flex items-center justify-center text-xs text-blue-600 bg-blue-50 rounded-lg hover:bg-blue-100 transition-colors"
                                  title="Sửa"
                                >
                                  ✏️
                                </button>
                                <button
                                  onClick={async () => {
                                    const confirmed = await confirm({
                                      title: 'Xác nhận xóa',
                                      message: 'Bạn có chắc chắn muốn xóa lời nhắn này?',
                                      confirmText: 'Xóa',
                                      cancelText: 'Hủy',
                                      type: 'danger',
                                    });
                                    if (!confirmed || !selectedClassroom) return;
                                    try {
                                      setSavingAnnouncement(true);
                                      const updatedAnnouncements = announcements.filter((_, i) => i !== index);
                                      const announcementJson = JSON.stringify(updatedAnnouncements);
                                      const updated = await classroomService.updateAnnouncement(selectedClassroom.id, announcementJson);
                                      setAnnouncements(updatedAnnouncements);
                                      setClassrooms(classrooms.map(c => c.id === updated.id ? { ...c, announcement: updated.announcement } : c));
                                      showSuccess('Đã xóa thông báo thành công');
                                    } catch (err: any) {
                                      showError('Không thể xóa thông báo: ' + (err.response?.data || err.message));
                                    } finally {
                                      setSavingAnnouncement(false);
                                    }
                                  }}
                                  className="w-7 h-7 flex items-center justify-center text-xs text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors"
                                  title="Xóa"
                                >
                                  🗑️
                                </button>
                              </div>
                            </div>
                          ))
                        )}
                        {announcements.length >= 3 && (
                          <p className="text-xs text-amber-600 italic">
                            Đã đạt tối đa 3 lời nhắn. Vui lòng xóa một lời nhắn để thêm mới.
                          </p>
                        )}
                      </div>
                    )}
                  </div>
                </div>

                {/* Class Info */}
                <div className="mb-5 p-4 bg-slate-50 rounded-xl">
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    <div>
                      <span className="text-sm font-semibold text-slate-600">Mã lớp:</span>
                      <div className="flex items-center gap-2 mt-1">
                        <code className="px-3 py-1 bg-white rounded-lg text-sm font-mono font-semibold text-primary-700">
                          {classStatistics.classCode || 'N/A'}
                        </code>
                        {classStatistics.classCode && (
                          <button
                            onClick={() => {
                              try {
                                copyClassCode(classStatistics.classCode);
                              } catch (err) {
                                console.error('Error copying class code:', err);
                              }
                            }}
                            className="px-2 py-1 bg-primary-100 text-primary-700 rounded-lg text-xs font-semibold hover:bg-primary-200 transition-colors"
                            title="Sao chép mã lớp"
                          >
                            📋
                          </button>
                        )}
                      </div>
                    </div>
                    <div>
                      <span className="text-sm font-semibold text-slate-600">Số học sinh:</span>
                      <p className="text-lg font-bold text-slate-800 mt-1">
                        {classStatistics.totalStudents ?? 0}
                      </p>
                    </div>
                    <div>
                      <span className="text-sm font-semibold text-slate-600">Bài học đã làm:</span>
                      <p className="text-lg font-bold text-slate-800 mt-1">
                        {classStatistics.totalLessonsCompleted ?? 0}
                      </p>
                    </div>
                    <div>
                      <span className="text-sm font-semibold text-slate-600">Bài kiểm tra đã làm:</span>
                      <p className="text-lg font-bold text-slate-800 mt-1">
                        {classStatistics.totalTestsCompleted ?? 0}
                      </p>
                    </div>
                  </div>
                  <div className="mt-4 pt-4 border-t border-slate-200">
                    <span className="text-sm font-semibold text-slate-600">Điểm trung bình:</span>
                    <p className="text-2xl font-bold text-primary-600 mt-1">
                      {(classStatistics.averageScore ?? 0).toFixed(1)} / 100
                    </p>
                  </div>
                </div>

                {/* Classroom Content - Lessons and Tests */}
                <div className="mb-5">
                  <h3 className="text-base font-semibold text-slate-800 mb-3">Bài học và Bài kiểm tra</h3>
                  {loadingContent ? (
                    <div className="text-center py-8">
                      <div className="animate-spin rounded-full h-6 w-6 border-b-2 border-primary-600 mx-auto mb-2"></div>
                      <p className="text-sm text-slate-600">Đang tải nội dung...</p>
                    </div>
                  ) : (
                    <div className="space-y-4">
                      {/* Lessons Section */}
                      <div>
                        <div className="flex items-center justify-between mb-2">
                          <h4 className="text-md font-semibold text-slate-700">📚 Bài học</h4>
                          {lessonTotal > 0 && (
                            <span className="text-sm text-slate-500">
                              Hiển thị {classroomLessons.length} / {lessonTotal} bài học
                            </span>
                          )}
                        </div>
                        {classroomLessons.length === 0 ? (
                          <p className="text-sm text-slate-500 italic">Chưa có bài học nào</p>
                        ) : (
                          <>
                            <div className="space-y-2">
                              {classroomLessons.map((lesson) => (
                              <div key={lesson.id} className="flex items-center justify-between p-3 bg-slate-50 rounded-lg">
                                <div className="flex-1">
                                  <p className="font-medium text-slate-800">{lesson.name}</p>
                                </div>
                                <div className="flex gap-2">
                                  <button
                                    onClick={async () => {
                                      if (selectedClassroom) {
                                        setLoadingProgress(true);
                                        setSelectedLessonId(lesson.id);
                                        setSelectedTestId(null);
                                        try {
                                          const progress = await classroomService.getLessonProgress(selectedClassroom.id, lesson.id);
                                          setLessonProgress(progress);
                                          setTestProgress([]);
                                        } catch (err: any) {
                                          alert('Không thể tải progress: ' + (err.response?.data || err.message));
                                        } finally {
                                          setLoadingProgress(false);
                                        }
                                      }
                                    }}
                                    className="px-3 py-1.5 text-xs font-semibold text-purple-600 bg-purple-50 rounded-lg hover:bg-purple-100 transition-colors"
                                  >
                                    Xem progress
                                  </button>
                                  <button
                                    onClick={() => {
                                      setEditingLessonId(lesson.id);
                                      setShowCreateLessonModal(true);
                                    }}
                                    className="px-3 py-1.5 text-xs font-semibold text-blue-600 bg-blue-50 rounded-lg hover:bg-blue-100 transition-colors"
                                  >
                                    Sửa
                                  </button>
                                  <button
                                    onClick={async () => {
                                      const confirmed = await confirm({
                                        title: 'Xác nhận xóa bài học',
                                        message: `Bạn có chắc chắn muốn xóa bài học "${lesson.name}"?`,
                                        confirmText: 'Xóa',
                                        cancelText: 'Hủy',
                                        type: 'danger',
                                      });
                                      if (confirmed) {
                                        try {
                                          await lessonService.deleteLesson(lesson.id);
                                          // Reload content after deletion
                                          if (selectedClassroom) {
                                            const content = await classroomService.getTeacherClassroomContent(
                                              selectedClassroom.id, 
                                              lessonPage - 1, 
                                              lessonSize, 
                                              testPage - 1, 
                                              testSize
                                            );
                                            setClassroomLessons(content?.lessons || []);
                                            setClassroomTests(content?.tests || []);
                                            setLessonTotal(content?.lessonTotal || 0);
                                            setTestTotal(content?.testTotal || 0);
                                          }
                                          showSuccess('Đã xóa bài học thành công');
                                        } catch (err: any) {
                                          showError('Không thể xóa bài học: ' + (err.response?.data || err.message));
                                        }
                                      }
                                    }}
                                    className="px-3 py-1.5 text-xs font-semibold text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors"
                                  >
                                    Xóa
                                  </button>
                                </div>
                              </div>
                            ))}
                          </div>
                            {lessonTotal > 0 && Math.ceil(lessonTotal / lessonSize) > 1 && (
                              <div className="mt-4">
                                <Pagination
                                  currentPage={lessonPage}
                                  totalPages={Math.ceil(lessonTotal / lessonSize)}
                                  onPageChange={setLessonPage}
                                  itemsPerPage={lessonSize}
                                  totalItems={lessonTotal}
                                />
                              </div>
                            )}
                          </>
                        )}
                      </div>

                      {/* Tests Section */}
                      <div>
                        <div className="flex items-center justify-between mb-2">
                          <h4 className="text-md font-semibold text-slate-700">📝 Bài kiểm tra</h4>
                          {testTotal > 0 && (
                            <span className="text-sm text-slate-500">
                              Hiển thị {classroomTests.length} / {testTotal} bài kiểm tra
                            </span>
                          )}
                        </div>
                        {classroomTests.length === 0 ? (
                          <p className="text-sm text-slate-500 italic">Chưa có bài kiểm tra nào</p>
                        ) : (
                          <>
                            <div className="space-y-2">
                              {classroomTests.map((test) => (
                              <div key={test.id} className="flex items-center justify-between p-3 bg-slate-50 rounded-lg">
                                <div className="flex-1">
                                  <p className="font-medium text-slate-800">{test.name}</p>
                                </div>
                                <div className="flex gap-2">
                                  <button
                                    onClick={async () => {
                                      if (selectedClassroom) {
                                        setLoadingProgress(true);
                                        setSelectedTestId(test.id);
                                        setSelectedLessonId(null);
                                        try {
                                          const progress = await classroomService.getTestProgress(selectedClassroom.id, test.id);
                                          setTestProgress(progress);
                                          setLessonProgress([]);
                                        } catch (err: any) {
                                          showError('Không thể tải progress: ' + (err.response?.data || err.message));
                                        } finally {
                                          setLoadingProgress(false);
                                        }
                                      }
                                    }}
                                    className="px-3 py-1.5 text-xs font-semibold text-purple-600 bg-purple-50 rounded-lg hover:bg-purple-100 transition-colors"
                                  >
                                    Xem progress
                                  </button>
                                  <button
                                    onClick={() => {
                                      setEditingTestId(test.id);
                                      setShowCreateTestModal(true);
                                    }}
                                    className="px-3 py-1.5 text-xs font-semibold text-blue-600 bg-blue-50 rounded-lg hover:bg-blue-100 transition-colors"
                                  >
                                    Sửa
                                  </button>
                                  <button
                                    onClick={async () => {
                                      const confirmed = await confirm({
                                        title: 'Xác nhận xóa bài kiểm tra',
                                        message: `Bạn có chắc chắn muốn xóa bài kiểm tra "${test.name}"?`,
                                        confirmText: 'Xóa',
                                        cancelText: 'Hủy',
                                        type: 'danger',
                                      });
                                      if (confirmed) {
                                        try {
                                          await testService.deleteTest(test.id);
                                          // Reload content after deletion
                                          if (selectedClassroom) {
                                            const content = await classroomService.getTeacherClassroomContent(
                                              selectedClassroom.id, 
                                              lessonPage - 1, 
                                              lessonSize, 
                                              testPage - 1, 
                                              testSize
                                            );
                                            setClassroomLessons(content?.lessons || []);
                                            setClassroomTests(content?.tests || []);
                                            setLessonTotal(content?.lessonTotal || 0);
                                            setTestTotal(content?.testTotal || 0);
                                          }
                                          showSuccess('Đã xóa bài kiểm tra thành công');
                                        } catch (err: any) {
                                          showError('Không thể xóa bài kiểm tra: ' + (err.response?.data || err.message));
                                        }
                                      }
                                    }}
                                    className="px-3 py-1.5 text-xs font-semibold text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors"
                                  >
                                    Xóa
                                  </button>
                                </div>
                              </div>
                            ))}
                          </div>
                            {testTotal > 0 && Math.ceil(testTotal / testSize) > 1 && (
                              <div className="mt-4">
                                <Pagination
                                  currentPage={testPage}
                                  totalPages={Math.ceil(testTotal / testSize)}
                                  onPageChange={setTestPage}
                                  itemsPerPage={testSize}
                                  totalItems={testTotal}
                                />
                              </div>
                            )}
                          </>
                        )}
                      </div>
                    </div>
                  )}
                </div>

                {/* Students Table */}
                <div>
                  <h3 className="text-base font-semibold text-slate-800 mb-3">Danh sách học sinh</h3>
                  {loadingMembers ? (
                    <div className="text-center py-8">
                      <div className="animate-spin rounded-full h-6 w-6 border-b-2 border-primary-600 mx-auto mb-2"></div>
                      <p className="text-sm text-slate-600">Đang tải danh sách thành viên...</p>
                    </div>
                  ) : classMembers && classMembers.length > 0 ? (
                    <div className="overflow-x-auto">
                      <table className="w-full">
                        <thead>
                          <tr className="bg-slate-100">
                            <th className="px-4 py-3 text-left text-sm font-semibold text-slate-700">Tên</th>
                            <th className="px-4 py-3 text-left text-sm font-semibold text-slate-700">Username</th>
                            <th className="px-4 py-3 text-left text-sm font-semibold text-slate-700">Elo Rating</th>
                            <th className="px-4 py-3 text-left text-sm font-semibold text-slate-700">Ngày tham gia</th>
                            <th className="px-4 py-3 text-left text-sm font-semibold text-slate-700">Thao tác</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-200">
                          {classMembers.map((member) => (
                            <tr key={member.accountId} className="hover:bg-slate-50">
                              <td className="px-4 py-3 text-sm font-medium text-slate-800">
                                {member.fullName || 'N/A'}
                              </td>
                              <td className="px-4 py-3 text-sm text-slate-600">@{member.username}</td>
                              <td className="px-4 py-3 text-sm text-slate-600">{member.eloRating || 1500}</td>
                              <td className="px-4 py-3 text-sm text-slate-600">
                                {new Date(member.joinedAt).toLocaleDateString('vi-VN')}
                              </td>
                              <td className="px-4 py-3">
                                <button
                                  onClick={() => handleRemoveMember(selectedClassroom!.id, member.accountId)}
                                  className="px-3 py-1.5 text-xs font-semibold text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors"
                                  disabled={!isTeacher}
                                >
                                  Loại bỏ
                                </button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  ) : (
                    <div className="text-center py-12 bg-slate-50 rounded-xl">
                      <p className="text-slate-600">Chưa có học sinh nào trong lớp học này</p>
                    </div>
                  )}
                </div>

                {/* Progress Details */}
                {(selectedLessonId || selectedTestId) && (
                  <div className="mb-6 p-4 bg-purple-50 border border-purple-200 rounded-xl">
                    <div className="flex justify-between items-center mb-4">
                      <h3 className="text-lg font-semibold text-slate-800">
                        {selectedLessonId ? '📚 Chi tiết Progress Bài học' : '📝 Chi tiết Progress Bài kiểm tra'}
                      </h3>
                      <button
                        onClick={() => {
                          setSelectedLessonId(null);
                          setSelectedTestId(null);
                          setLessonProgress([]);
                          setTestProgress([]);
                        }}
                        className="text-slate-500 hover:text-slate-700"
                      >
                        ✕
                      </button>
                    </div>
                    {loadingProgress ? (
                      <div className="text-center py-8">
                        <div className="animate-spin rounded-full h-6 w-6 border-b-2 border-primary-600 mx-auto mb-2"></div>
                        <p className="text-sm text-slate-600">Đang tải progress...</p>
                      </div>
                    ) : selectedLessonId ? (
                      lessonProgress.length === 0 ? (
                        <p className="text-sm text-slate-500 italic">Chưa có học sinh nào làm bài học này</p>
                      ) : (
                        <div className="overflow-x-auto">
                          <table className="w-full">
                            <thead>
                              <tr className="bg-purple-100">
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Học sinh</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Điểm</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Hoàn thành</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Thời gian</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Ngày làm</th>
                              </tr>
                            </thead>
                            <tbody className="divide-y divide-purple-200">
                              {lessonProgress.map((progress) => (
                                <tr key={progress.id} className="hover:bg-purple-50">
                                  <td className="px-4 py-2 text-sm">
                                    <div>
                                      <p className="font-medium text-slate-800">{progress.fullName}</p>
                                      <p className="text-xs text-slate-500">@{progress.username}</p>
                                    </div>
                                  </td>
                                  <td className="px-4 py-2 text-sm font-semibold text-slate-800">{progress.score}%</td>
                                  <td className="px-4 py-2 text-sm">
                                    {progress.isCompleted ? (
                                      <span className="px-2 py-1 bg-green-100 text-green-700 rounded text-xs font-semibold">✓ Hoàn thành</span>
                                    ) : (
                                      <span className="px-2 py-1 bg-yellow-100 text-yellow-700 rounded text-xs font-semibold">Đang làm</span>
                                    )}
                                  </td>
                                  <td className="px-4 py-2 text-sm text-slate-600">
                                    {progress.timeSpentSeconds ? `${Math.floor(progress.timeSpentSeconds / 60)} phút` : 'N/A'}
                                  </td>
                                  <td className="px-4 py-2 text-sm text-slate-600">
                                    {progress.completedAt ? new Date(progress.completedAt).toLocaleString('vi-VN') : 'Chưa hoàn thành'}
                                  </td>
                                </tr>
                              ))}
                            </tbody>
                          </table>
                        </div>
                      )
                    ) : (
                      testProgress.length === 0 ? (
                        <p className="text-sm text-slate-500 italic">Chưa có học sinh nào làm bài kiểm tra này</p>
                      ) : (
                        <div className="overflow-x-auto">
                          <table className="w-full">
                            <thead>
                              <tr className="bg-purple-100">
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Học sinh</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Điểm</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Elo Rating</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Thời gian</th>
                                <th className="px-4 py-2 text-left text-sm font-semibold text-slate-700">Ngày làm</th>
                              </tr>
                            </thead>
                            <tbody className="divide-y divide-purple-200">
                              {testProgress.map((progress) => (
                                <tr key={progress.id} className="hover:bg-purple-50">
                                  <td className="px-4 py-2 text-sm">
                                    <div>
                                      <p className="font-medium text-slate-800">{progress.fullName}</p>
                                      <p className="text-xs text-slate-500">@{progress.username}</p>
                                    </div>
                                  </td>
                                  <td className="px-4 py-2 text-sm font-semibold text-slate-800">{progress.score}%</td>
                                  <td className="px-4 py-2 text-sm text-slate-600">{progress.eloRating}</td>
                                  <td className="px-4 py-2 text-sm text-slate-600">
                                    {progress.timeSpentSeconds ? `${Math.floor(progress.timeSpentSeconds / 60)} phút` : 'N/A'}
                                  </td>
                                  <td className="px-4 py-2 text-sm text-slate-600">
                                    {progress.completedAt ? new Date(progress.completedAt).toLocaleString('vi-VN') : 'N/A'}
                                  </td>
                                </tr>
                              ))}
                            </tbody>
                          </table>
                        </div>
                      )
                    )}
                  </div>
                )}

                {/* Analytics Dashboard */}
                <div className="mb-6">
                  <div className="flex justify-between items-center mb-4">
                    <h3 className="text-lg font-semibold text-slate-800">📊 Bảng điều khiển học tập</h3>
                    <button
                      onClick={() => setShowAnalytics(!showAnalytics)}
                      className="px-4 py-2 text-sm font-semibold text-primary-600 bg-primary-50 rounded-lg hover:bg-primary-100 transition-colors"
                    >
                      {showAnalytics ? 'Ẩn' : 'Hiển thị'} Analytics
                    </button>
                  </div>
                  {showAnalytics && classroomAnalytics && (
                    <div className="space-y-4">
                      {/* Phân nhóm học sinh */}
                      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                        {/* Nhóm khá */}
                        <div className="p-4 bg-green-50 border border-green-200 rounded-xl">
                          <h4 className="text-md font-semibold text-green-800 mb-2">
                            🏆 Nhóm học sinh khá ({classroomAnalytics.advancedStudents.length})
                          </h4>
                          <p className="text-xs text-green-600 mb-3">Elo Rating ≥ 1400</p>
                          {classroomAnalytics.advancedStudents.length === 0 ? (
                            <p className="text-sm text-green-600 italic">Chưa có học sinh nào</p>
                          ) : (
                            <div className="space-y-2 max-h-48 overflow-y-auto">
                              {classroomAnalytics.advancedStudents.map((student) => (
                                <div key={student.accountId} className="p-2 bg-white rounded-lg">
                                  <p className="text-sm font-medium text-slate-800">{student.fullName}</p>
                                  <p className="text-xs text-slate-500">Elo: {student.eloRating} | Điểm TB: {(student.averageScore ?? 0).toFixed(1)}%</p>
                                </div>
                              ))}
                            </div>
                          )}
                        </div>

                        {/* Nhóm trung bình */}
                        <div className="p-4 bg-yellow-50 border border-yellow-200 rounded-xl">
                          <h4 className="text-md font-semibold text-yellow-800 mb-2">
                            📚 Nhóm trung bình ({classroomAnalytics.averageStudents.length})
                          </h4>
                          <p className="text-xs text-yellow-600 mb-3">1150 ≤ Elo Rating &lt; 1400</p>
                          {classroomAnalytics.averageStudents.length === 0 ? (
                            <p className="text-sm text-yellow-600 italic">Chưa có học sinh nào</p>
                          ) : (
                            <div className="space-y-2 max-h-48 overflow-y-auto">
                              {classroomAnalytics.averageStudents.map((student) => (
                                <div key={student.accountId} className="p-2 bg-white rounded-lg">
                                  <p className="text-sm font-medium text-slate-800">{student.fullName}</p>
                                  <p className="text-xs text-slate-500">Elo: {student.eloRating} | Điểm TB: {(student.averageScore ?? 0).toFixed(1)}%</p>
                                </div>
                              ))}
                            </div>
                          )}
                        </div>

                        {/* Nhóm cần phụ đạo */}
                        <div className="p-4 bg-red-50 border border-red-200 rounded-xl">
                          <h4 className="text-md font-semibold text-red-800 mb-2">
                            💪 Nhóm cần phụ đạo ({classroomAnalytics.needSupportStudents.length})
                          </h4>
                          <p className="text-xs text-red-600 mb-3">Elo Rating &lt; 1150</p>
                          {classroomAnalytics.needSupportStudents.length === 0 ? (
                            <p className="text-sm text-red-600 italic">Chưa có học sinh nào</p>
                          ) : (
                            <div className="space-y-2 max-h-48 overflow-y-auto">
                              {classroomAnalytics.needSupportStudents.map((student) => (
                                <div key={student.accountId} className="p-2 bg-white rounded-lg">
                                  <p className="text-sm font-medium text-slate-800">{student.fullName}</p>
                                  <p className="text-xs text-slate-500">Elo: {student.eloRating} | Điểm TB: {(student.averageScore ?? 0).toFixed(1)}%</p>
                                </div>
                              ))}
                            </div>
                          )}
                        </div>
                      </div>

                      {/* Note về câu hỏi sai nhiều nhất */}
                      <div className="p-4 bg-blue-50 border border-blue-200 rounded-xl">
                        <h4 className="text-md font-semibold text-blue-800 mb-2">💡 Lưu ý</h4>
                        <p className="text-sm text-blue-700">
                          Thống kê câu hỏi sai nhiều nhất sẽ được bổ sung trong phiên bản tiếp theo khi có dữ liệu chi tiết từng câu trả lời.
                        </p>
                      </div>
                    </div>
                  )}
                </div>

                {/* Action Buttons */}
                <div className="mt-6 flex gap-4">
                  <button
                    onClick={() => {
                      setEditingLessonId(null);
                      setShowCreateLessonModal(true);
                    }}
                    className="px-6 py-3 bg-green-600 text-white rounded-xl font-semibold hover:bg-green-700 transition-colors"
                  >
                    Tạo bài học
                  </button>
                  <button
                    onClick={() => {
                      setEditingTestId(null);
                      setShowCreateTestModal(true);
                    }}
                    className="px-6 py-3 bg-orange-600 text-white rounded-xl font-semibold hover:bg-orange-700 transition-colors"
                  >
                    Tạo bài kiểm tra
                  </button>
                  <button
                    onClick={() => {
                      setSelectedClassroom(null);
                      setClassStatistics(null);
                      setSelectedLessonId(null);
                      setSelectedTestId(null);
                      setLessonProgress([]);
                      setTestProgress([]);
                      setShowAnalytics(false);
                      setAnnouncements([]);
                      setEditingAnnouncementIndex(null);
                      setNewAnnouncementText('');
                    }}
                    className="px-6 py-3 border border-slate-300 text-slate-700 rounded-xl font-semibold hover:bg-slate-50 transition-colors"
                  >
                    Đóng
                  </button>
                </div>
              </>
            )}
            </div>
          </div>
        </div>
      )}

      {/* Create/Edit Lesson Modal */}
      {showCreateLessonModal && (
        <div className="fixed inset-0 bg-black/50 flex items-start justify-center z-[60] overflow-y-auto pt-28 pb-8">
          <div className="w-full max-w-5xl mx-4">
            <LessonEditor
              mode="TEACHER"
              editingId={editingLessonId}
              classroomId={selectedClassroom?.id || null}
              onSave={async () => {
                setShowCreateLessonModal(false);
                setEditingLessonId(null);
                if (selectedClassroom) {
                  (async () => {
                    try {
                      setLoadingContent(true);
                      await new Promise(resolve => setTimeout(resolve, 1000));
                      for (let i = 0; i < 3; i++) {
                        try {
                          const content = await classroomService.getTeacherClassroomContent(selectedClassroom.id);
                          if (content && (content.lessons?.length > 0 || content.tests?.length > 0 || i === 2)) {
                            setClassroomLessons(content?.lessons || []);
                            setClassroomTests(content?.tests || []);
                            break;
                          }
                          if (i < 2) {
                            await new Promise(resolve => setTimeout(resolve, 500));
                          }
                        } catch (err) {
                          console.error(`Error reloading classroom content (attempt ${i + 1}):`, err);
                        }
                      }
                    } catch (err) {
                      console.error('Error reloading classroom content:', err);
                    } finally {
                      setLoadingContent(false);
                    }
                  })();
                }
              }}
              onCancel={() => {
                setShowCreateLessonModal(false);
                setEditingLessonId(null);
              }}
            />
          </div>
        </div>
      )}

      {/* Create/Edit Test Modal */}
      {showCreateTestModal && (
        <div className="fixed inset-0 bg-black/50 flex items-start justify-center z-[60] overflow-y-auto pt-28 pb-8">
          <div className="w-full max-w-5xl mx-4">
            <TestEditor
              mode="TEACHER"
              editingId={editingTestId}
              classroomId={selectedClassroom?.id || null}
              onSave={async () => {
                setShowCreateTestModal(false);
                setEditingTestId(null);
                if (selectedClassroom) {
                  (async () => {
                    try {
                      setLoadingContent(true);
                      await new Promise(resolve => setTimeout(resolve, 1000));
                      for (let i = 0; i < 3; i++) {
                        try {
                          const content = await classroomService.getTeacherClassroomContent(selectedClassroom.id);
                          if (content && (content.lessons?.length > 0 || content.tests?.length > 0 || i === 2)) {
                            setClassroomLessons(content?.lessons || []);
                            setClassroomTests(content?.tests || []);
                            break;
                          }
                          if (i < 2) {
                            await new Promise(resolve => setTimeout(resolve, 500));
                          }
                        } catch (err) {
                          console.error(`Error reloading classroom content (attempt ${i + 1}):`, err);
                        }
                      }
                    } catch (err) {
                      console.error('Error reloading classroom content:', err);
                    } finally {
                      setLoadingContent(false);
                    }
                  })();
                }
              }}
              onCancel={() => {
                setShowCreateTestModal(false);
                setEditingTestId(null);
              }}
            />
          </div>
        </div>
      )}
    </div>
    </>
  );
};

export default TeacherDashboard;