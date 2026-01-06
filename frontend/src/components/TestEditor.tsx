import React, { useState, useEffect } from 'react';
import { TestRequestDTO, QuestionRequest, AnswerOptionRequest } from '../types';
import { testService, importService } from '../services/api';

interface TestEditorProps {
  mode?: 'ADMIN' | 'TEACHER';
  initialData?: TestRequestDTO;
  editingId?: number | null;
  classroomId?: number | null;
  onSave?: () => void;
  onCancel?: () => void;
}

const TestEditor: React.FC<TestEditorProps> = ({ 
  mode = 'ADMIN', 
  initialData,
  editingId = null,
  classroomId = null,
  onSave,
  onCancel 
}) => {
  const [testForm, setTestForm] = useState<TestRequestDTO>(initialData || {
    name: '',
    level: 1,
    audioUrl: '',
    questions: [],
    analyzeWithAI: false,
    isPrivate: mode === 'TEACHER' ? true : false,
  });
  const [testFormError, setTestFormError] = useState('');
  const [savingTest, setSavingTest] = useState(false);
  const [isImportModalOpen, setIsImportModalOpen] = useState(false);
  const [importFile, setImportFile] = useState<File | null>(null);
  const [isImporting, setIsImporting] = useState(false);
  const [importError, setImportError] = useState('');
  const [loading, setLoading] = useState(false);

  // Load test data when editingId changes
  useEffect(() => {
    const loadTestData = async () => {
      if (editingId) {
        setLoading(true);
        try {
          const test = await testService.getTestById(editingId);
          setTestForm({
            name: test.name,
            level: test.level,
            audioUrl: test.audioUrl || '',
            questions: test.questions?.map(q => ({
              questionText: q.questionText || '',
              questionType: q.questionType as any,
              answerOptions: q.answerOptions?.map(ao => ({
                optionText: ao.optionText || '',
                isCorrect: ao.isCorrect || false
              })) || []
            })) || [],
            analyzeWithAI: false,
            isPrivate: test.isPrivate ?? (mode === 'TEACHER' ? true : false),
          });
        } catch (err: any) {
          console.error('Error loading test:', err);
          setTestFormError('Không thể tải thông tin bài kiểm tra: ' + (err.response?.data?.message || err.message));
        } finally {
          setLoading(false);
        }
      } else if (initialData) {
        // Use initialData if provided
        setTestForm(initialData);
      } else {
        // Reset to default
        setTestForm({
          name: '',
          level: 1,
          audioUrl: '',
          questions: [],
          analyzeWithAI: false,
          isPrivate: mode === 'TEACHER' ? true : false,
        });
      }
    };

    loadTestData();
  }, [editingId, initialData, mode]);

  const openImportModal = () => {
    setImportFile(null);
    setImportError('');
    setIsImportModalOpen(true);
  };

  const closeImportModal = () => {
    setIsImportModalOpen(false);
    setImportFile(null);
  };

  const handleImportFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    if (event.target.files && event.target.files.length > 0) {
      const file = event.target.files[0];
      if (file.type !== 'application/pdf') {
        setImportError('Vui lòng chỉ chọn file PDF.');
        setImportFile(null);
        return;
      }
      setImportFile(file);
      setImportError('');
    }
  };

  const handleImportSubmit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!importFile) {
      setImportError('Vui lòng chọn file để import.');
      return;
    }

    try {
      setIsImporting(true);
      setImportError('');

      const aiData = await importService.importTest(importFile);

      setTestForm({
        name: aiData.name || '',
        level: aiData.level || 1,
        audioUrl: '',
        analyzeWithAI: false,
        isPrivate: mode === 'TEACHER' ? true : false,

        questions: aiData.questions?.map((q: any) => ({
          questionText: q.questionText || '',
          questionType: 'SINGLE_CHOICE',
          answerOptions: q.answerOptions?.map((a: any) => ({
            optionText: a.optionText || '',
            isCorrect: a.isCorrect || false
          })) || []
        })) || []
      });

      closeImportModal();
    } catch (err: any) {
      console.error(err);
      setImportError(err?.response?.data?.message || 'Có lỗi xảy ra khi phân tích file.');
    } finally {
      setIsImporting(false);
    }
  };

  const handleTestFormSubmit = async (event: React.FormEvent) => {
      event.preventDefault();
      setTestFormError('');

      // Validate phía Frontend trước
      if (!testForm.name.trim()) {
        setTestFormError('Vui lòng nhập tên bài kiểm tra');
        return;
      }
      if (testForm.questions.length === 0) {
        setTestFormError('Vui lòng thêm ít nhất một câu hỏi');
        return;
      }
      
      // Validate từng câu hỏi
      for (let i = 0; i < testForm.questions.length; i++) {
        const question = testForm.questions[i];
        
        // Validate questionText
        if (!question.questionText?.trim()) {
          setTestFormError(`Câu hỏi thứ ${i + 1}: Vui lòng nhập nội dung câu hỏi`);
          return;
        }
        
        // Validate answerOptions
        if (!question.answerOptions || question.answerOptions.length === 0) {
          setTestFormError(`Câu hỏi thứ ${i + 1}: Vui lòng thêm ít nhất một đáp án`);
          return;
        }
        
        if (question.answerOptions.length < 2) {
          setTestFormError(`Câu hỏi thứ ${i + 1}: Vui lòng thêm ít nhất 2 đáp án`);
          return;
        }
        
        // Validate mỗi answerOption có optionText
        for (let j = 0; j < question.answerOptions.length; j++) {
          const option = question.answerOptions[j];
          if (!option.optionText?.trim()) {
            setTestFormError(`Câu hỏi thứ ${i + 1}, đáp án thứ ${j + 1}: Vui lòng nhập nội dung đáp án`);
            return;
          }
        }
        
        // Validate có ít nhất 1 đáp án đúng
        const hasCorrectAnswer = question.answerOptions.some(opt => opt.isCorrect === true);
        if (!hasCorrectAnswer) {
          setTestFormError(`Câu hỏi thứ ${i + 1}: Vui lòng chọn ít nhất một đáp án đúng`);
          return;
        }
        
        // Validate SINGLE_CHOICE phải có đúng 1 đáp án đúng
        if (question.questionType === 'SINGLE_CHOICE') {
          const correctCount = question.answerOptions.filter(opt => opt.isCorrect === true).length;
          if (correctCount !== 1) {
            setTestFormError(`Câu hỏi thứ ${i + 1}: Câu hỏi Single Choice phải có đúng 1 đáp án đúng (hiện có ${correctCount} đáp án đúng)`);
            return;
          }
        }
      }

      try {
        setSavingTest(true);

        const payload = {
          ...testForm,
          audioUrl: '',
          isPrivate: mode === 'TEACHER' ? true : (testForm.isPrivate ?? false),
          classroomId: classroomId || undefined,
        };

        if (editingId) {
          await testService.updateTest(editingId, payload);
        } else {
          await testService.createTest(payload);
        }

        // Nếu thành công
        setSavingTest(false);
        if (onSave) {
          onSave();
        }

      } catch (err: any) {
        console.error('Lỗi chi tiết:', err);
        setSavingTest(false);

        let displayMessage = '';

        if (err.response) {
          const data = err.response.data;

          if (data) {
            if (typeof data === 'object') {
              displayMessage = data.message || data.error;
            } else if (typeof data === 'string') {
               displayMessage = data;
            }
          }

          if (!displayMessage && err.response.status === 403) {
             displayMessage = "Lỗi quyền truy cập (403): Hệ thống chặn hiển thị chi tiết lỗi. Vui lòng kiểm tra SecurityConfig.";
          }
        }

        if (!displayMessage) {
          displayMessage = err.message || 'Không thể lưu bài kiểm tra. Vui lòng thử lại.';
        }

        setTestFormError(displayMessage);

        const container = document.getElementById('test-editor-container') || document.querySelector('.overflow-y-auto');
        if (container) {
          container.scrollTop = 0;
        }
      }
    };

  return (
      <>
        <div className={`bg-white rounded-3xl shadow-xl w-full ${onCancel ? 'max-w-5xl max-h-[75vh]' : 'max-w-4xl my-8 max-h-[90vh]'} overflow-hidden flex flex-col`}>
          <div id="test-editor-container" className="overflow-y-auto flex-1 p-6 scroll-smooth">

          <div className="flex justify-between items-center mb-4">
            <h3 className="text-xl font-semibold text-gray-900">
              {editingId ? 'Cập nhật bài kiểm tra' : 'Thêm bài kiểm tra mới'}
            </h3>
            {onCancel && (
              <button onClick={onCancel} className="text-gray-500 hover:text-gray-700">
                ✕
              </button>
            )}
          </div>

          {loading && (
            <div className="text-center py-8">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 mx-auto mb-2"></div>
              <p className="text-slate-600">Đang tải thông tin bài kiểm tra...</p>
            </div>
          )}

        {loading && (
          <div className="text-center py-8">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 mx-auto mb-2"></div>
            <p className="text-slate-600">Đang tải thông tin bài kiểm tra...</p>
          </div>
        )}
        {!loading && testFormError && (
          <div className="bg-red-50 border border-red-200 text-red-600 px-3 py-2 rounded-xl text-sm mb-4">
            {testFormError}
          </div>
        )}
        {!loading && (
          <form className="space-y-4" onSubmit={handleTestFormSubmit}>
          <div className="flex justify-end mb-4">
            <button
              type="button"
              className="px-4 py-2 rounded-lg bg-orange-600 text-white hover:bg-orange-700 flex items-center gap-2"
              onClick={openImportModal}
            >
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
              </svg>
              Import PDF
            </button>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Tên bài kiểm tra *</label>
              <input
                type="text"
                value={testForm.name}
                onChange={(e) => setTestForm(prev => ({ ...prev, name: e.target.value }))}
                className="w-full px-4 py-2 rounded-xl border border-slate-200 focus:ring-2 focus:ring-primary-300 focus:border-transparent"
                disabled={savingTest}
                required
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Cấp độ *</label>
              <select
                value={testForm.level}
                onChange={(e) => setTestForm(prev => ({ ...prev, level: parseInt(e.target.value) }))}
                className="w-full px-4 py-2 rounded-xl border border-slate-200 focus:ring-2 focus:ring-primary-300 focus:border-transparent"
                disabled={savingTest}
                required
              >
                <option value={1}>1 - Dễ</option>
                <option value={2}>2 - Trung bình</option>
                <option value={3}>3 - Khó</option>
              </select>
            </div>
            {mode === 'ADMIN' && (
              <div className="flex items-center gap-2 mt-6">
                <input
                  id="testAnalyzeWithAI"
                  type="checkbox"
                  checked={testForm.analyzeWithAI ?? false}
                  onChange={(e) =>
                    setTestForm(prev => ({ ...prev, analyzeWithAI: e.target.checked }))
                  }
                  className="rounded text-primary-600 focus:ring-primary-500"
                  disabled={savingTest}
                />
                <label htmlFor="testAnalyzeWithAI" className="text-sm text-gray-700">
                  Phân tích AI để tự gán độ khó cho bài kiểm tra
                </label>
              </div>
            )}
            {mode === 'ADMIN' && (
              <div className="flex items-center gap-2">
                <input
                  id="isPrivateTest"
                  type="checkbox"
                  checked={testForm.isPrivate ?? false}
                  onChange={(e) =>
                    setTestForm(prev => ({ ...prev, isPrivate: e.target.checked }))
                  }
                  className="rounded text-primary-600 focus:ring-primary-500"
                  disabled={savingTest}
                />
                <label htmlFor="isPrivateTest" className="text-sm text-gray-700">
                  Đặt làm bài kiểm tra riêng tư (chỉ hiển thị cho học sinh trong lớp của bạn)
                </label>
              </div>
            )}
            {mode === 'TEACHER' && (
              <div className="flex items-center gap-2 mt-6">
                <span className="text-sm text-gray-600">
                  Bài kiểm tra này sẽ được tạo riêng tư cho lớp học của bạn
                </span>
              </div>
            )}
          </div>

          {/* Questions Section */}
          <div className="border-t pt-4">
            <div className="flex justify-between items-center mb-3">
              <h4 className="font-semibold text-gray-900">Câu hỏi</h4>
              <button
                type="button"
                onClick={() => setTestForm(prev => ({
                  ...prev,
                  questions: [...prev.questions, {
                    questionText: '',
                    questionType: 'SINGLE_CHOICE',
                    answerOptions: []
                  }]
                }))}
                className="text-sm text-primary-600 hover:text-primary-800"
              >
                + Thêm câu hỏi
              </button>
            </div>
            <div className="space-y-4 max-h-96 overflow-y-auto">
              {testForm.questions.map((question, qIdx) => (
                <div key={qIdx} className="border rounded-lg p-4 bg-gray-50">
                  <div className="flex justify-between mb-3">
                    <span className="text-sm font-medium text-gray-700">Câu hỏi #{qIdx + 1}</span>
                    <button
                      type="button"
                      onClick={() => setTestForm(prev => ({
                        ...prev,
                        questions: prev.questions.filter((_, i) => i !== qIdx)
                      }))}
                      className="text-red-600 hover:text-red-800 text-sm"
                    >
                      Xóa
                    </button>
                  </div>
                  <div className="space-y-3">
                    <input
                      type="text"
                      placeholder="Nội dung câu hỏi"
                      value={question.questionText}
                      onChange={(e) => {
                        const newQuestions = [...testForm.questions];
                        newQuestions[qIdx].questionText = e.target.value;
                        setTestForm(prev => ({ ...prev, questions: newQuestions }));
                      }}
                      className="w-full px-3 py-2 text-sm rounded border border-slate-200"
                    />
                    <select
                      value={question.questionType}
                      onChange={(e) => {
                        const newQuestions = [...testForm.questions];
                        newQuestions[qIdx].questionType = e.target.value as any;
                        setTestForm(prev => ({ ...prev, questions: newQuestions }));
                      }}
                      className="w-full px-3 py-2 text-sm rounded border border-slate-200"
                    >
                      <option value="SINGLE_CHOICE">Trắc nghiệm 1 đáp án</option>
                      <option value="MULTIPLE_CHOICE">Trắc nghiệm nhiều đáp án</option>
                    </select>
                    <div>
                      <div className="flex justify-between items-center mb-2">
                        <span className="text-xs font-medium text-gray-700">Đáp án</span>
                        <button
                          type="button"
                          onClick={() => {
                            const newQuestions = [...testForm.questions];
                            newQuestions[qIdx].answerOptions.push({
                              optionText: '',
                              isCorrect: false
                            });
                            setTestForm(prev => ({ ...prev, questions: newQuestions }));
                          }}
                          className="text-xs text-primary-600 hover:text-primary-800"
                        >
                          + Thêm đáp án
                        </button>
                      </div>
                      <div className="space-y-2">
                        {question.answerOptions.map((option, optIdx) => (
                          <div key={optIdx} className="flex gap-2 items-center">
                            <input
                              type="text"
                              placeholder="Nội dung đáp án"
                              value={option.optionText}
                              onChange={(e) => {
                                const newQuestions = [...testForm.questions];
                                newQuestions[qIdx].answerOptions[optIdx].optionText = e.target.value;
                                setTestForm(prev => ({ ...prev, questions: newQuestions }));
                              }}
                              className="flex-1 px-3 py-1 text-sm rounded border border-slate-200"
                            />
                            <label className="flex items-center gap-1 text-sm">
                              <input
                                type="checkbox"
                                checked={option.isCorrect}
                                onChange={(e) => {
                                  const newQuestions = [...testForm.questions];
                                  newQuestions[qIdx].answerOptions[optIdx].isCorrect = e.target.checked;
                                  setTestForm(prev => ({ ...prev, questions: newQuestions }));
                                }}
                                className="rounded"
                              />
                              <span className="text-xs">Đúng</span>
                            </label>
                            <button
                              type="button"
                              onClick={() => {
                                const newQuestions = [...testForm.questions];
                                newQuestions[qIdx].answerOptions = newQuestions[qIdx].answerOptions.filter((_, i) => i !== optIdx);
                                setTestForm(prev => ({ ...prev, questions: newQuestions }));
                              }}
                              className="text-red-600 hover:text-red-800 text-xs px-2"
                            >
                              Xóa
                            </button>
                          </div>
                        ))}
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="flex justify-end gap-3 pt-4 border-t">
            {onCancel && (
              <button
                type="button"
                onClick={onCancel}
                className="px-4 py-2 rounded-xl border border-slate-200 text-slate-700 hover:bg-slate-50"
                disabled={savingTest}
              >
                Hủy
              </button>
            )}
            <button
              type="submit"
              className="px-6 py-2 rounded-xl bg-primary-600 text-white font-semibold hover:bg-primary-700 disabled:opacity-60"
              disabled={savingTest}
            >
              {savingTest ? 'Đang lưu...' : editingId ? 'Cập nhật' : 'Tạo mới'}
            </button>
          </div>
        </form>
        )}

      {/* Import Modal */}
      {isImportModalOpen && (
        <div className="fixed inset-0 z-[70] flex items-center justify-center bg-black bg-opacity-40 px-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md p-6">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-xl font-semibold text-gray-900">
                Import Bài kiểm tra từ PDF
              </h3>
              <button onClick={closeImportModal} className="text-gray-500 hover:text-gray-700">
                ✕
              </button>
            </div>

            <form onSubmit={handleImportSubmit} className="space-y-4">
              {importError && (
                <div className="bg-red-50 border border-red-200 text-red-600 px-3 py-2 rounded-xl text-sm">
                  {importError}
                </div>
              )}

              <div className="border-2 border-dashed border-gray-300 rounded-xl p-6 text-center hover:bg-gray-50 transition-colors relative">
                <input
                  type="file"
                  accept=".pdf"
                  onChange={handleImportFileChange}
                  className="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
                  id="pdf-upload"
                  disabled={isImporting}
                />
                <div className="pointer-events-none">
                  <div className="mx-auto w-12 h-12 bg-orange-100 text-orange-600 rounded-full flex items-center justify-center mb-3">
                    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19.428 15.428a2 2 0 00-1.022-.547l-2.384-.477a6 6 0 00-3.86.517l-.318.158a6 6 0 01-3.86.517L6.05 15.21a2 2 0 00-1.806.547M8 4h8l-1 1v5.172a2 2 0 00.586 1.414l5 5c1.26 1.26.367 3.414-1.415 3.414H4.828c-1.782 0-2.674-2.154-1.414-3.414l5-5A2 2 0 009 10.172V5L8 4z" />
                    </svg>
                  </div>
                  <span className="text-gray-900 font-medium hover:underline">
                    {importFile ? importFile.name : 'Chọn file PDF tài liệu'}
                  </span>
                  <p className="text-xs text-gray-500 mt-1">Tối đa 10MB</p>
                </div>
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={closeImportModal}
                  className="px-4 py-2 rounded-xl border border-slate-200 text-slate-700 hover:bg-slate-50"
                  disabled={isImporting}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="px-6 py-2 rounded-xl bg-gradient-to-r from-orange-500 to-pink-500 text-white font-semibold hover:from-orange-600 hover:to-pink-600 disabled:opacity-70 flex items-center gap-2 shadow-lg transition-all"
                  disabled={isImporting || !importFile}
                >
                  {isImporting ? (
                    <>
                      <svg className="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                        <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                        <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                      </svg>
                      AI đang phân tích...
                    </>
                  ) : (
                    <>
                      <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                      </svg>
                      Phân tích
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
        </div>
      </div>
    </>
  );
};

export default TestEditor;

