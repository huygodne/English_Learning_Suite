import axios from 'axios';
import { 
  LoginRequest, 
  LoginResponse, 
  Account, 
  AccountDTO, 
  LessonSummary, 
  LessonDetail, 
  TestSummary, 
  TestDetail, 
  TestSubmission,
  UserLessonProgress,
  UserTestProgress,
  ChatMessage,
  ChatRequest,
  ChatResponse,
  VocabularyProgress,
  TranslationPayload,
  TranslationResponse,
  UserProgressSummary,
  MediaAsset,
  AdminDashboard,
  AdminAccountPayload,
  LessonRequestDTO,
  TestRequestDTO,
  StatisticsDTO,
  DetailedStatisticsDTO,
  UserStatisticsDTO,
  UserStats,
  RecommendedLesson,
  SimulateLessonResultRequest,
  AnswerSubmissionRequest,
  AnswerSubmissionResponse,
  LessonProgressDetail,
  TestProgressDetail,
  ClassroomAnalytics
} from '../types';

// Cấu hình axios base URL
const BACKEND_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
const API_BASE_URL = `${BACKEND_URL}/api`;

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor để thêm token vào header
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Interceptor để xử lý response errors
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Log error để debug
    console.error('API Error:', {
      url: error.config?.url,
      method: error.config?.method,
      status: error.response?.status,
      message: error.message,
      data: error.response?.data
    });

    // Chỉ xử lý 401 (Unauthorized) - token không hợp lệ hoặc hết hạn
    // 403 (Forbidden) có thể là do không có quyền truy cập cụ thể, không nhất thiết phải logout
    if (error.response?.status === 401) {
      // 401: Unauthorized - token không hợp lệ hoặc hết hạn
      
      // Không redirect nếu đang gọi recommendations API (cho phép truy cập công khai)
      const isRecommendationsAPI = error.config?.url?.includes('/recommendations');
      if (isRecommendationsAPI) {
        // Chỉ log lỗi, không redirect và không xóa token
        console.warn('Recommendations API error (public access allowed):', error.response?.data);
        return Promise.reject(error);
      }
      
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      // Chỉ redirect nếu không phải đang ở trang login/register/recommendations
      const currentPath = window.location.pathname;
      if (!currentPath.includes('/login') && 
          !currentPath.includes('/register') && 
          !currentPath.includes('/recommendations')) {
        window.location.href = '/login';
      }
    }
    
    // 403: Forbidden - chỉ log, không logout
    // Có thể là do không có quyền truy cập cụ thể (ví dụ: teacher không phải chủ lớp)
    // Nhưng user vẫn đã đăng nhập hợp lệ
    if (error.response?.status === 403) {
      console.warn('403 Forbidden - Access denied:', {
        url: error.config?.url,
        message: error.response?.data
      });
      // Không logout, chỉ reject error để component xử lý
      return Promise.reject(error);
    }
    return Promise.reject(error);
  }
);

// Authentication Services
export const authService = {
  login: async (loginRequest: LoginRequest): Promise<LoginResponse> => {
    const response = await apiClient.post('/auth/login', loginRequest);
    return response.data;
  },

  register: async (account: Account): Promise<AccountDTO> => {
    const response = await apiClient.post('/auth/register', account);
    return response.data;
  },

  getCurrentUser: async (): Promise<AccountDTO> => {
    const response = await apiClient.get('/auth/me');
    return response.data;
  },

  forgotPassword: async (email: string) => {
    // Backend dùng @RequestParam nên ta truyền qua query param
    return apiClient.post(`/auth/forgot-password?email=${encodeURIComponent(email)}`);
  },

  // 2. Đặt lại mật khẩu mới
  resetPassword: async (token: string, newPassword: string) => {
    return apiClient.post('/auth/reset-password', {
      token,
      newPassword
    });
  }
};

// Lesson Services
export const lessonService = {
  getAllLessons: async (page?: number, size?: number): Promise<{ lessons: LessonSummary[]; total: number; page: number; size: number; totalPages: number } | LessonSummary[]> => {
    if (page !== undefined && size !== undefined) {
      const response = await apiClient.get('/lessons', { params: { page, size } });
      return response.data;
    }
    const response = await apiClient.get('/lessons');
    // Backward compatibility: if response is array, return it; otherwise extract lessons from paginated response
    if (Array.isArray(response.data)) {
      return response.data;
    }
    // Nếu là object paginated, trả về array lessons
    return (response.data as any).lessons || [];
  },

  getLessonById: async (id: number): Promise<LessonDetail> => {
    const response = await apiClient.get(`/lessons/${id}`);
    return response.data;
  },

  createLesson: async (lesson: LessonRequestDTO): Promise<LessonDetail> => {
    const response = await apiClient.post('/lessons', lesson);
    return response.data;
  },

  updateLesson: async (id: number, lesson: LessonRequestDTO): Promise<LessonDetail> => {
    const response = await apiClient.put(`/lessons/${id}`, lesson);
    return response.data;
  },

  deleteLesson: async (id: number): Promise<void> => {
    await apiClient.delete(`/lessons/${id}`);
  },

  submitAnswer: async (lessonId: number, submission: AnswerSubmissionRequest): Promise<AnswerSubmissionResponse> => {
    const response = await apiClient.post(`/lessons/${lessonId}/submit-answer`, submission);
    return response.data;
  },
};

// Test Services
export const testService = {
  getAllTests: async (page?: number, size?: number): Promise<{ tests: TestSummary[]; total: number; page: number; size: number; totalPages: number } | TestSummary[]> => {
    if (page !== undefined && size !== undefined) {
      const response = await apiClient.get('/tests', { params: { page, size } });
      return response.data;
    }
    const response = await apiClient.get('/tests');
    // Backward compatibility: if response is array, return it; otherwise extract tests from paginated response
    if (Array.isArray(response.data)) {
      return response.data;
    }
    // Nếu là object paginated, trả về array tests
    return (response.data as any).tests || [];
  },

  getTestById: async (id: number): Promise<TestDetail> => {
    const response = await apiClient.get(`/tests/${id}`);
    return response.data;
  },

  submitTest: async (submission: TestSubmission & { timeSpentSeconds?: number }): Promise<{ score: number }> => {
    const response = await apiClient.post('/tests/submit', submission);
    return response.data;
  },

  createTest: async (test: TestRequestDTO): Promise<TestDetail> => {
    const response = await apiClient.post('/tests', test);
    return response.data;
  },

  updateTest: async (id: number, test: TestRequestDTO): Promise<TestDetail> => {
    const response = await apiClient.put(`/tests/${id}`, test);
    return response.data;
  },

  deleteTest: async (id: number): Promise<void> => {
    await apiClient.delete(`/tests/${id}`);
  },
};

// User Progress Services
export const userProgressService = {
  getLessonProgress: async (accountId: number): Promise<UserLessonProgress[]> => {
    const response = await apiClient.get(`/users/${accountId}/progress/lessons`);
    return response.data;
  },

  getTestProgress: async (accountId: number): Promise<UserTestProgress[]> => {
    const response = await apiClient.get(`/users/${accountId}/progress/tests`);
    return response.data;
  },

  getSummary: async (accountId: number): Promise<UserProgressSummary> => {
    const response = await apiClient.get(`/users/${accountId}/progress/summary`);
    return response.data;
  },
};

export const translationService = {
  translate: async (payload: TranslationPayload): Promise<TranslationResponse> => {
    const response = await apiClient.post('/translate', payload);
    return response.data;
  },
};

export const vocabularyProgressService = {
  markRemembered: async (vocabularyId: number, remembered = true): Promise<VocabularyProgress> => {
    const response = await apiClient.post(`/vocabulary-progress/${vocabularyId}/remember`, null, {
      params: { remembered },
    });
    return response.data;
  },
  getLessonProgress: async (lessonId: number): Promise<VocabularyProgress[]> => {
    const response = await apiClient.get(`/vocabulary-progress/lessons/${lessonId}`);
    return response.data;
  },
};


export const progressService = {
  completeLesson: async (payload: { lessonId: number; score: number; isCompleted: boolean; timeSpentSeconds?: number; completedAt?: string }): Promise<void> => {
    await apiClient.post('/progress/lessons/complete', payload);
  },
};

// Admin Services
export const adminService = {
  getAllUsers: async (): Promise<AccountDTO[]> => {
    const response = await apiClient.get('/admin/users');
    return response.data;
  },

  getDashboard: async (): Promise<AdminDashboard> => {
    const response = await apiClient.get('/admin/dashboard');
    return response.data;
  },

  createUser: async (payload: AdminAccountPayload): Promise<AccountDTO> => {
    const response = await apiClient.post('/admin/users', payload);
    return response.data;
  },

  updateUser: async (id: number, payload: Partial<AdminAccountPayload>): Promise<AccountDTO> => {
    const response = await apiClient.put(`/admin/users/${id}`, payload);
    return response.data;
  },

  deleteUser: async (id: number): Promise<void> => {
    await apiClient.delete(`/admin/users/${id}`);
  },

  getStatistics: async (): Promise<StatisticsDTO> => {
    const response = await apiClient.get('/admin/statistics');
    return response.data;
  },

  getDetailedStatistics: async (): Promise<DetailedStatisticsDTO> => {
    const response = await apiClient.get('/admin/statistics/detailed');
    return response.data;
  },
};

export const leaderboardService = {
  getTopUsersByXp: async (): Promise<UserStatisticsDTO[]> => {
    const response = await apiClient.get('/leaderboard/xp');
    return response.data;
  },
};

export const mediaService = {
  upload: async (payload: { file: File; type: 'IMAGE' | 'AUDIO' | 'VIDEO'; category?: string; description?: string }): Promise<MediaAsset> => {
    const formData = new FormData();
    formData.append('file', payload.file);
    formData.append('type', payload.type);
    if (payload.category) formData.append('category', payload.category);
    if (payload.description) formData.append('description', payload.description);
    const response = await apiClient.post('/media', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  list: async (): Promise<MediaAsset[]> => {
    const response = await apiClient.get('/media');
    return response.data;
  },

  remove: async (id: number): Promise<void> => {
    await apiClient.delete(`/media/${id}`);
  },
};

// Chatbot Services
export const chatbotService = {
  sendMessage: async (request: ChatRequest): Promise<ChatResponse> => {
    const response = await apiClient.post('/chatbot/send', request);
    return response.data;
  },

  getChatHistory: async (): Promise<ChatMessage[]> => {
    const response = await apiClient.get('/chatbot/history');
    return response.data;
  },
};

// Recommendation System Services
export const recommendationService = {
  getRecommendedLessons: async (userId?: number): Promise<RecommendedLesson[]> => {
    const config = userId ? { params: { userId } } : undefined;
    const response = await apiClient.get('/recommendations', config);
    return response.data;
  },

  getRecommendedTests: async (userId?: number): Promise<RecommendedTest[]> => {
    const config = userId ? { params: { userId } } : undefined;
    const response = await apiClient.get('/recommendations/tests', config);
    return response.data;
  },

  simulateLessonResult: async (request: SimulateLessonResultRequest): Promise<string> => {
    const response = await apiClient.post('/recommendations/simulate', request);
    return response.data;
  },

  getUserStats: async (userId?: number): Promise<UserStats> => {
    const config = userId ? { params: { userId } } : undefined;
    const response = await apiClient.get('/recommendations/user-stats', config);
    return response.data;
  },
};

export const importService = {
  importLesson: async (file: File): Promise<any> => {
    const formData = new FormData();
    formData.append('file', file);

    const response = await apiClient.post('/import/lesson', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  importTest: async (file: File): Promise<any> => {
    const formData = new FormData();
    formData.append('file', file);

    const response = await apiClient.post('/import/test', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  }
};

// Classroom Services
export interface ClassroomDTO {
  id: number;
  className: string;
  classCode: string;
  teacherId: number;
  teacherFullName: string;
  createdAt: string;
  memberCount: number;
  announcement?: string;
}

export interface ClassMemberDTO {
  accountId: number;
  fullName: string;
  username: string;
  joinedAt: string;
  eloRating: number;
}

export interface ClassroomLeaderboardDTO {
  accountId: number;
  fullName: string;
  username: string;
  joinedAt?: string;
  eloRating: number;
  totalXp?: number;
  currentLevel?: number;
  completedLessons?: number;
  completedTests?: number;
  averageTestScore?: number;
  currentStreak?: number;
  longestStreak?: number;
  lessonTimeSpentSeconds?: number;
  testTimeSpentSeconds?: number;
}

export interface ClassStatisticsDTO {
  classId: number;
  className: string;
  classCode: string;
  totalStudents: number;
  totalLessonsCompleted: number;
  totalTestsCompleted: number;
  averageScore: number;
  students: StudentStatisticsDTO[];
}

export interface StudentStatisticsDTO {
  accountId: number;
  username: string;
  fullName: string;
  lessonsCompleted: number;
  testsCompleted: number;
  averageScore: number;
  eloRating: number;
}

export const classroomService = {
  createClassroom: async (name: string): Promise<ClassroomDTO> => {
    const response = await apiClient.post('/classes/create', { name });
    return response.data;
  },

  joinClassroom: async (classCode: string): Promise<ClassroomDTO> => {
    const response = await apiClient.post('/classes/join', { classCode });
    return response.data;
  },

  getMyClassrooms: async (): Promise<ClassroomDTO[]> => {
    const response = await apiClient.get('/teacher/my-classes');
    return response.data;
  },

  getMyJoinedClassrooms: async (): Promise<ClassroomDTO[]> => {
    const response = await apiClient.get('/classes/my-classrooms');
    return response.data;
  },

  leaveClassroom: async (classId: number): Promise<void> => {
    await apiClient.delete(`/classes/${classId}/leave`);
  },

  getClassroomMembers: async (classId: number): Promise<ClassMemberDTO[]> => {
    const response = await apiClient.get(`/teacher/classes/${classId}/members`);
    return response.data;
  },

  getClassroomStatistics: async (classId: number): Promise<ClassStatisticsDTO> => {
    try {
      const response = await apiClient.get(`/teacher/classes/${classId}/statistics`);
      // Kiểm tra nếu response.data là string (lỗi từ backend)
      if (typeof response.data === 'string') {
        throw new Error(response.data);
      }
      return response.data;
    } catch (error: any) {
      // Nếu là lỗi từ axios, throw lại với thông tin chi tiết
      if (error.response) {
        const errorMessage = typeof error.response.data === 'string' 
          ? error.response.data 
          : error.response.data?.message || 'Unknown error';
        throw new Error(errorMessage);
      }
      throw error;
    }
  },

  removeMember: async (classId: number, accountId: number): Promise<void> => {
    await apiClient.delete(`/classes/${classId}/members/${accountId}`);
  },

  getClassroomContent: async (
    classId: number,
    lessonPage?: number,
    lessonSize?: number,
    testPage?: number,
    testSize?: number
  ): Promise<{ 
    lessons: LessonSummary[]; 
    tests: TestSummary[];
    lessonTotal?: number;
    lessonPage?: number;
    lessonSize?: number;
    lessonTotalPages?: number;
    testTotal?: number;
    testPage?: number;
    testSize?: number;
    testTotalPages?: number;
  }> => {
    const params: any = {};
    if (lessonPage !== undefined) params.lessonPage = lessonPage;
    if (lessonSize !== undefined) params.lessonSize = lessonSize;
    if (testPage !== undefined) params.testPage = testPage;
    if (testSize !== undefined) params.testSize = testSize;
    const response = await apiClient.get(`/classes/${classId}/content`, { params });
    return response.data;
  },

  getClassroomLeaderboard: async (
    classId: number, 
    sortBy: 'elo' | 'xp' = 'elo', 
    limit: number = 10
  ): Promise<ClassroomLeaderboardDTO[]> => {
    const response = await apiClient.get(`/classes/${classId}/leaderboard`, {
      params: { sortBy, limit }
    });
    return response.data;
  },

  getTeacherClassroomContent: async (
    classId: number,
    lessonPage?: number,
    lessonSize?: number,
    testPage?: number,
    testSize?: number
  ): Promise<{ 
    lessons: LessonSummary[]; 
    tests: TestSummary[];
    lessonTotal?: number;
    lessonPage?: number;
    lessonSize?: number;
    lessonTotalPages?: number;
    testTotal?: number;
    testPage?: number;
    testSize?: number;
    testTotalPages?: number;
  }> => {
    const params: any = {};
    if (lessonPage !== undefined) params.lessonPage = lessonPage;
    if (lessonSize !== undefined) params.lessonSize = lessonSize;
    if (testPage !== undefined) params.testPage = testPage;
    if (testSize !== undefined) params.testSize = testSize;
    const response = await apiClient.get(`/teacher/classes/${classId}/content`, { params });
    return response.data;
  },

  getLessonProgress: async (classId: number, lessonId: number): Promise<LessonProgressDetail[]> => {
    const response = await apiClient.get(`/teacher/classes/${classId}/lessons/${lessonId}/progress`);
    return response.data;
  },

  getTestProgress: async (classId: number, testId: number): Promise<TestProgressDetail[]> => {
    const response = await apiClient.get(`/teacher/classes/${classId}/tests/${testId}/progress`);
    return response.data;
  },

  getClassroomAnalytics: async (classId: number): Promise<ClassroomAnalytics> => {
    const response = await apiClient.get(`/teacher/classes/${classId}/analytics`);
    return response.data;
  },

  updateAnnouncement: async (classId: number, announcement: string): Promise<ClassroomDTO> => {
    const response = await apiClient.put(`/teacher/classes/${classId}/announcement`, { announcement });
    return response.data;
  },
};

// Speaking Services
export const speakingService = {
  saveResult: async (lessonId: number, conversationId: number, score: number) => {
    return apiClient.post('/progress/lessons/speaking', {
      lessonId,
      conversationId,
      score
    });
  }
};

export default apiClient;
