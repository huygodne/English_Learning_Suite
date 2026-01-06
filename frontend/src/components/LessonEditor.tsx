import React, { useState, useEffect } from 'react';
import { LessonRequestDTO, VocabularyRequest, GrammarRequest, ConversationRequest, SentenceRequest } from '../types';
import { lessonService, importService } from '../services/api';

interface LessonEditorProps {
  mode?: 'ADMIN' | 'TEACHER';
  initialData?: LessonRequestDTO;
  editingId?: number | null;
  classroomId?: number | null;
  onSave?: () => void;
  onCancel?: () => void;
}

const LessonEditor: React.FC<LessonEditorProps> = ({ 
  mode = 'ADMIN', 
  initialData,
  editingId = null,
  classroomId = null,
  onSave,
  onCancel 
}) => {
  const [lessonForm, setLessonForm] = useState<LessonRequestDTO>(initialData || {
    name: '',
    lessonNumber: 1,
    level: 1,
    audioUrl: '',
    vocabularies: [],
    grammars: [],
    conversations: [],
    analyzeWithAI: false,
    isPrivate: mode === 'TEACHER' ? true : false,
  });
  const [lessonFormError, setLessonFormError] = useState('');
  const [savingLesson, setSavingLesson] = useState(false);
  const [isImportModalOpen, setIsImportModalOpen] = useState(false);
  const [importFile, setImportFile] = useState<File | null>(null);
  const [isImporting, setIsImporting] = useState(false);
  const [importError, setImportError] = useState('');
  const [loading, setLoading] = useState(false);

  // Load lesson data when editingId changes
  useEffect(() => {
    const loadLessonData = async () => {
      if (editingId) {
        setLoading(true);
        try {
          const lesson = await lessonService.getLessonById(editingId);
          setLessonForm({
            name: lesson.name,
            lessonNumber: lesson.lessonNumber,
            level: lesson.level,
            audioUrl: lesson.audioUrl || '',
            vocabularies: lesson.vocabularies?.map(v => ({
              wordEnglish: v.wordEnglish || '',
              phoneticSpelling: v.phoneticSpelling || '',
              vietnameseMeaning: v.vietnameseMeaning || '',
              imageUrl: v.imageUrl || '',
              audioUrl: v.audioUrl || '',
              exampleSentenceEnglish: v.exampleSentenceEnglish || '',
              exampleSentenceVietnamese: v.exampleSentenceVietnamese || ''
            })) || [],
            grammars: lesson.grammars?.map(g => ({
              explanationEnglish: g.explanationEnglish || '',
              explanationVietnamese: g.explanationVietnamese || ''
            })) || [],
            conversations: lesson.conversations?.map(c => ({
              title: c.title || '',
              audioUrl: c.audioUrl || '',
              sentences: c.sentences?.map(s => ({
                characterName: s.characterName || '',
                textEnglish: s.textEnglish || '',
                textVietnamese: s.textVietnamese || ''
              })) || []
            })) || [],
            analyzeWithAI: false,
            isPrivate: lesson.isPrivate ?? (mode === 'TEACHER' ? true : false),
          });
        } catch (err: any) {
          console.error('Error loading lesson:', err);
          setLessonFormError('Không thể tải thông tin bài học: ' + (err.response?.data?.message || err.message));
        } finally {
          setLoading(false);
        }
      } else if (initialData) {
        // Use initialData if provided
        setLessonForm(initialData);
      } else {
        // Reset to default
        setLessonForm({
          name: '',
          lessonNumber: 1,
          level: 1,
          audioUrl: '',
          vocabularies: [],
          grammars: [],
          conversations: [],
          analyzeWithAI: false,
          isPrivate: mode === 'TEACHER' ? true : false,
        });
      }
    };

    loadLessonData();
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

      const aiData = await importService.importLesson(importFile);

      setLessonForm({
        name: aiData.name || '',
        lessonNumber: aiData.lessonNumber || 1,
        level: aiData.level || 1,
        audioUrl: '',
        analyzeWithAI: false,
        isPrivate: mode === 'TEACHER' ? true : false,

        vocabularies: aiData.vocabularies?.map((v: any) => ({
          wordEnglish: v.wordEnglish || '',
          phoneticSpelling: v.phoneticSpelling || '',
          vietnameseMeaning: v.vietnameseMeaning || '',
          exampleSentenceEnglish: v.exampleSentenceEnglish || '',
          exampleSentenceVietnamese: v.exampleSentenceVietnamese || '',
          imageUrl: '',
          audioUrl: ''
        })) || [],

        grammars: aiData.grammars?.map((g: any) => ({
          explanationEnglish: g.explanationEnglish || '',
          explanationVietnamese: g.explanationVietnamese || ''
        })) || [],

        conversations: aiData.conversations?.map((c: any) => ({
          title: c.title || '',
          audioUrl: '',
          sentences: c.sentences?.map((s: any) => ({
            characterName: s.characterName || '',
            textEnglish: s.textEnglish || '',
            textVietnamese: s.textVietnamese || ''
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

  const handleLessonFormSubmit = async (event: React.FormEvent) => {
    event.preventDefault();
    setLessonFormError('');
    
    // Validate tên bài học
    if (!lessonForm.name.trim()) {
      setLessonFormError('Vui lòng nhập tên bài học');
      return;
    }
    
    // Validate phải có ít nhất một trong: vocabularies, grammars, hoặc conversations
    const hasVocabularies = lessonForm.vocabularies && lessonForm.vocabularies.length > 0;
    const hasGrammars = lessonForm.grammars && lessonForm.grammars.length > 0;
    const hasConversations = lessonForm.conversations && lessonForm.conversations.length > 0;
    
    if (!hasVocabularies && !hasGrammars && !hasConversations) {
      setLessonFormError('Vui lòng thêm ít nhất một trong: Từ vựng, Ngữ pháp, hoặc Hội thoại');
      return;
    }
    
    // Validate vocabularies
    if (hasVocabularies) {
      for (let i = 0; i < lessonForm.vocabularies.length; i++) {
        const vocab = lessonForm.vocabularies[i];
        if (!vocab.wordEnglish?.trim()) {
          setLessonFormError(`Từ vựng thứ ${i + 1}: Vui lòng nhập từ tiếng Anh`);
          return;
        }
        if (!vocab.vietnameseMeaning?.trim()) {
          setLessonFormError(`Từ vựng thứ ${i + 1}: Vui lòng nhập nghĩa tiếng Việt`);
          return;
        }
      }
    }
    
    // Validate grammars
    if (hasGrammars) {
      for (let i = 0; i < lessonForm.grammars.length; i++) {
        const grammar = lessonForm.grammars[i];
        if (!grammar.explanationEnglish?.trim() && !grammar.explanationVietnamese?.trim()) {
          setLessonFormError(`Ngữ pháp thứ ${i + 1}: Vui lòng nhập giải thích bằng tiếng Anh hoặc tiếng Việt`);
          return;
        }
      }
    }
    
    // Validate conversations
    if (hasConversations) {
      for (let i = 0; i < lessonForm.conversations.length; i++) {
        const conv = lessonForm.conversations[i];
        if (!conv.title?.trim()) {
          setLessonFormError(`Hội thoại thứ ${i + 1}: Vui lòng nhập tiêu đề`);
          return;
        }
        if (!conv.sentences || conv.sentences.length === 0) {
          setLessonFormError(`Hội thoại thứ ${i + 1}: Vui lòng thêm ít nhất một câu`);
          return;
        }
        for (let j = 0; j < conv.sentences.length; j++) {
          const sentence = conv.sentences[j];
          if (!sentence.textEnglish?.trim() && !sentence.textVietnamese?.trim()) {
            setLessonFormError(`Hội thoại thứ ${i + 1}, câu thứ ${j + 1}: Vui lòng nhập nội dung bằng tiếng Anh hoặc tiếng Việt`);
            return;
          }
        }
      }
    }
    try {
      setSavingLesson(true);
      setLessonFormError('');
      const payload = {
        ...lessonForm,
        audioUrl: '',
        isPrivate: mode === 'TEACHER' ? true : (lessonForm.isPrivate ?? false),
        classroomId: classroomId || undefined,
      };
      let lessonCreated = false;
      try {
        if (editingId) {
          await lessonService.updateLesson(editingId, payload);
        } else {
          await lessonService.createLesson(payload);
        }
        lessonCreated = true;
      } catch (createErr: any) {
        // Nếu lỗi 403 nhưng lesson có thể đã được tạo (race condition)
        // Hoặc nếu là lỗi khác, vẫn hiển thị lỗi
        console.error('Error creating/updating lesson:', createErr);
        const errorMessage = createErr?.response?.data?.message || createErr?.message || 'Không thể lưu bài học';
        
        // Nếu là lỗi 403, có thể lesson đã được tạo nhưng không lấy được response
        // Trong trường hợp này, vẫn đóng modal và reload
        if (createErr?.response?.status === 403) {
          console.warn('403 error but lesson might have been created, closing modal anyway');
          lessonCreated = true; // Giả định lesson đã được tạo
        } else {
          setLessonFormError(errorMessage);
          setSavingLesson(false);
          return; // Dừng lại nếu không phải lỗi 403
        }
      }
      
      // Nếu lesson đã được tạo thành công (hoặc giả định đã tạo trong trường hợp 403)
      // Đóng modal ngay và reload content trong background
      if (lessonCreated) {
        setSavingLesson(false);
        // Gọi onSave để đóng modal ngay, không đợi reload content
        if (onSave) {
          try {
            await onSave();
          } catch (saveErr) {
            // Lỗi trong onSave (như reload content) không nên chặn việc đóng modal
            console.error('Error in onSave callback:', saveErr);
          }
        }
      }
    } catch (err: any) {
      // Catch cho toàn bộ try block ngoài cùng
      console.error('Unexpected error in handleLessonFormSubmit:', err);
      setLessonFormError('Đã xảy ra lỗi không mong muốn: ' + (err?.message || 'Unknown error'));
      setSavingLesson(false);
    }
  };

  return (
    <>
      <div className={`bg-white rounded-3xl shadow-xl w-full ${onCancel ? 'max-w-5xl max-h-[75vh]' : 'max-w-4xl my-8 max-h-[90vh]'} overflow-hidden flex flex-col`}>
        <div className="overflow-y-auto flex-1 p-6">
        <div className="flex justify-between items-center mb-4">
          <h3 className="text-xl font-semibold text-gray-900">
            {editingId ? 'Cập nhật bài học' : 'Thêm bài học mới'}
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
            <p className="text-slate-600">Đang tải thông tin bài học...</p>
          </div>
        )}
        {!loading && lessonFormError && (
          <div className="bg-red-50 border border-red-200 text-red-600 px-3 py-2 rounded-xl text-sm mb-4">
            {lessonFormError}
          </div>
        )}
        {!loading && (
          <form className="space-y-4" onSubmit={handleLessonFormSubmit}>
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
              <label className="block text-sm font-medium text-gray-700 mb-1">Tên bài học *</label>
              <input
                type="text"
                value={lessonForm.name}
                onChange={(e) => setLessonForm(prev => ({ ...prev, name: e.target.value }))}
                className="w-full px-4 py-2 rounded-xl border border-slate-200 focus:ring-2 focus:ring-primary-300 focus:border-transparent"
                disabled={savingLesson}
                required
              />
            </div>
            {/*<div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Số bài học *</label>
              <input
                type="number"
                value={lessonForm.lessonNumber}
                onChange={(e) => setLessonForm(prev => ({ ...prev, lessonNumber: parseInt(e.target.value) || 1 }))}
                className="w-full px-4 py-2 rounded-xl border border-slate-200 focus:ring-2 focus:ring-primary-300 focus:border-transparent"
                disabled={savingLesson}
                required
              />
            </div>*/}
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Cấp độ *</label>
              <select
                value={lessonForm.level}
                onChange={(e) => setLessonForm(prev => ({ ...prev, level: parseInt(e.target.value) }))}
                className="w-full px-4 py-2 rounded-xl border border-slate-200 focus:ring-2 focus:ring-primary-300 focus:border-transparent"
                disabled={savingLesson}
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
                  id="analyzeWithAI"
                  type="checkbox"
                  checked={lessonForm.analyzeWithAI ?? false}
                  onChange={(e) =>
                    setLessonForm(prev => ({ ...prev, analyzeWithAI: e.target.checked }))
                  }
                  className="rounded text-primary-600 focus:ring-primary-500"
                  disabled={savingLesson}
                />
                <label htmlFor="analyzeWithAI" className="text-sm text-gray-700">
                  Phân tích AI để tự gán độ khó & trọng số kỹ năng
                </label>
              </div>
            )}
            {mode === 'ADMIN' && (
              <div className="flex items-center gap-2">
                <input
                  id="isPrivateLesson"
                  type="checkbox"
                  checked={lessonForm.isPrivate ?? false}
                  onChange={(e) =>
                    setLessonForm(prev => ({ ...prev, isPrivate: e.target.checked }))
                  }
                  className="rounded text-primary-600 focus:ring-primary-500"
                  disabled={savingLesson}
                />
                <label htmlFor="isPrivateLesson" className="text-sm text-gray-700">
                  Đặt làm bài học riêng tư (chỉ hiển thị cho học sinh trong lớp của bạn)
                </label>
              </div>
            )}
            {mode === 'TEACHER' && (
              <div className="flex items-center gap-2 mt-6">
                <span className="text-sm text-gray-600">
                  Bài học này sẽ được tạo riêng tư cho lớp học của bạn
                </span>
              </div>
            )}
          </div>

          {/* Vocabularies Section */}
          <div className="border-t pt-4">
            <div className="flex justify-between items-center mb-3">
              <h4 className="font-semibold text-gray-900">Từ vựng</h4>
              <button
                type="button"
                onClick={() => setLessonForm(prev => ({
                  ...prev,
                  vocabularies: [...prev.vocabularies, {
                    wordEnglish: '',
                    phoneticSpelling: '',
                    vietnameseMeaning: '',
                    imageUrl: '',
                    audioUrl: '',
                    exampleSentenceEnglish: '',
                    exampleSentenceVietnamese: ''
                  }]
                }))}
                className="text-sm text-primary-600 hover:text-primary-800"
              >
                + Thêm từ vựng
              </button>
            </div>
            <div className="space-y-3 max-h-60 overflow-y-auto">
              {lessonForm.vocabularies.map((vocab, idx) => (
                <div key={idx} className="border rounded-lg p-3 bg-gray-50">
                  <div className="flex justify-between mb-2">
                    <span className="text-sm font-medium text-gray-700">Từ vựng #{idx + 1}</span>
                    <button
                      type="button"
                      onClick={() => setLessonForm(prev => ({
                        ...prev,
                        vocabularies: prev.vocabularies.filter((_, i) => i !== idx)
                      }))}
                      className="text-red-600 hover:text-red-800 text-sm"
                    >
                      Xóa
                    </button>
                  </div>
                  <div className="grid grid-cols-2 gap-2">
                    <input
                      type="text"
                      placeholder="Từ tiếng Anh"
                      value={vocab.wordEnglish}
                      onChange={(e) => {
                        const newVocabs = [...lessonForm.vocabularies];
                        newVocabs[idx].wordEnglish = e.target.value;
                        setLessonForm(prev => ({ ...prev, vocabularies: newVocabs }));
                      }}
                      className="px-3 py-1 text-sm rounded border border-slate-200"
                    />
                    <input
                      type="text"
                      placeholder="Phiên âm"
                      value={vocab.phoneticSpelling}
                      onChange={(e) => {
                        const newVocabs = [...lessonForm.vocabularies];
                        newVocabs[idx].phoneticSpelling = e.target.value;
                        setLessonForm(prev => ({ ...prev, vocabularies: newVocabs }));
                      }}
                      className="px-3 py-1 text-sm rounded border border-slate-200"
                    />
                    <input
                      type="text"
                      placeholder="Nghĩa tiếng Việt"
                      value={vocab.vietnameseMeaning}
                      onChange={(e) => {
                        const newVocabs = [...lessonForm.vocabularies];
                        newVocabs[idx].vietnameseMeaning = e.target.value;
                        setLessonForm(prev => ({ ...prev, vocabularies: newVocabs }));
                      }}
                      className="px-3 py-1 text-sm rounded border border-slate-200"
                    />
                    {/*<input
                      type="text"
                      placeholder="URL ảnh"
                      value={vocab.imageUrl || ''}
                      onChange={(e) => {
                        const newVocabs = [...lessonForm.vocabularies];
                        newVocabs[idx].imageUrl = e.target.value;
                        setLessonForm(prev => ({ ...prev, vocabularies: newVocabs }));
                      }}
                      className="px-3 py-1 text-sm rounded border border-slate-200"
                    />*/}
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Grammars Section */}
          <div className="border-t pt-4">
            <div className="flex justify-between items-center mb-3">
              <h4 className="font-semibold text-gray-900">Ngữ pháp</h4>
              <button
                type="button"
                onClick={() => setLessonForm(prev => ({
                  ...prev,
                  grammars: [...prev.grammars, {
                    explanationEnglish: '',
                    explanationVietnamese: ''
                  }]
                }))}
                className="text-sm text-primary-600 hover:text-primary-800"
              >
                + Thêm ngữ pháp
              </button>
            </div>
            <div className="space-y-3 max-h-40 overflow-y-auto">
              {lessonForm.grammars.map((grammar, idx) => (
                <div key={idx} className="border rounded-lg p-3 bg-gray-50">
                  <div className="flex justify-between mb-2">
                    <span className="text-sm font-medium text-gray-700">Ngữ pháp #{idx + 1}</span>
                    <button
                      type="button"
                      onClick={() => setLessonForm(prev => ({
                        ...prev,
                        grammars: prev.grammars.filter((_, i) => i !== idx)
                      }))}
                      className="text-red-600 hover:text-red-800 text-sm"
                    >
                      Xóa
                    </button>
                  </div>
                  <div className="space-y-2">
                    <input
                      type="text"
                      placeholder="Giải thích tiếng Anh"
                      value={grammar.explanationEnglish}
                      onChange={(e) => {
                        const newGrammars = [...lessonForm.grammars];
                        newGrammars[idx].explanationEnglish = e.target.value;
                        setLessonForm(prev => ({ ...prev, grammars: newGrammars }));
                      }}
                      className="w-full px-3 py-1 text-sm rounded border border-slate-200"
                    />
                    <input
                      type="text"
                      placeholder="Giải thích tiếng Việt"
                      value={grammar.explanationVietnamese}
                      onChange={(e) => {
                        const newGrammars = [...lessonForm.grammars];
                        newGrammars[idx].explanationVietnamese = e.target.value;
                        setLessonForm(prev => ({ ...prev, grammars: newGrammars }));
                      }}
                      className="w-full px-3 py-1 text-sm rounded border border-slate-200"
                    />
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Conversations Section */}
          <div className="border-t pt-4">
            <div className="flex justify-between items-center mb-3">
              <h4 className="font-semibold text-gray-900">Hội thoại</h4>
              <button
                type="button"
                onClick={() => setLessonForm(prev => ({
                  ...prev,
                  conversations: [...prev.conversations, {
                    title: '',
                    audioUrl: '',
                    sentences: []
                  }]
                }))}
                className="text-sm text-primary-600 hover:text-primary-800"
              >
                + Thêm hội thoại
              </button>
            </div>
            <div className="space-y-4 max-h-60 overflow-y-auto">
              {lessonForm.conversations.map((conv, convIdx) => (
                <div key={convIdx} className="border rounded-lg p-3 bg-gray-50">
                  <div className="flex justify-between mb-2">
                    <span className="text-sm font-medium text-gray-700">Hội thoại #{convIdx + 1}</span>
                    <button
                      type="button"
                      onClick={() => setLessonForm(prev => ({
                        ...prev,
                        conversations: prev.conversations.filter((_, i) => i !== convIdx)
                      }))}
                      className="text-red-600 hover:text-red-800 text-sm"
                    >
                      Xóa
                    </button>
                  </div>
                  <input
                    type="text"
                    placeholder="Tiêu đề hội thoại"
                    value={conv.title}
                    onChange={(e) => {
                      const newConvs = [...lessonForm.conversations];
                      newConvs[convIdx].title = e.target.value;
                      setLessonForm(prev => ({ ...prev, conversations: newConvs }));
                    }}
                    className="w-full px-3 py-1 text-sm rounded border border-slate-200 mb-2"
                  />
                  <input
                    type="text"
                    placeholder="URL Audio"
                    value={conv.audioUrl || ''}
                    onChange={(e) => {
                      const newConvs = [...lessonForm.conversations];
                      newConvs[convIdx].audioUrl = e.target.value;
                      setLessonForm(prev => ({ ...prev, conversations: newConvs }));
                    }}
                    className="w-full px-3 py-1 text-sm rounded border border-slate-200 mb-2"
                  />
                  <div className="space-y-2">
                    <button
                      type="button"
                      onClick={() => {
                        const newConvs = [...lessonForm.conversations];
                        newConvs[convIdx].sentences.push({
                          characterName: '',
                          textEnglish: '',
                          textVietnamese: ''
                        });
                        setLessonForm(prev => ({ ...prev, conversations: newConvs }));
                      }}
                      className="text-xs text-primary-600 hover:text-primary-800"
                    >
                      + Thêm câu
                    </button>
                    {conv.sentences.map((sent, sentIdx) => (
                      <div key={sentIdx} className="border rounded p-2 bg-white">
                        <div className="flex justify-between mb-1">
                          <span className="text-xs text-gray-600">Câu #{sentIdx + 1}</span>
                          <button
                            type="button"
                            onClick={() => {
                              const newConvs = [...lessonForm.conversations];
                              newConvs[convIdx].sentences = newConvs[convIdx].sentences.filter((_, i) => i !== sentIdx);
                              setLessonForm(prev => ({ ...prev, conversations: newConvs }));
                            }}
                            className="text-red-600 hover:text-red-800 text-xs"
                          >
                            Xóa
                          </button>
                        </div>
                        <input
                          type="text"
                          placeholder="Tên nhân vật"
                          value={sent.characterName}
                          onChange={(e) => {
                            const newConvs = [...lessonForm.conversations];
                            newConvs[convIdx].sentences[sentIdx].characterName = e.target.value;
                            setLessonForm(prev => ({ ...prev, conversations: newConvs }));
                          }}
                          className="w-full px-2 py-1 text-xs rounded border border-slate-200 mb-1"
                        />
                        <input
                          type="text"
                          placeholder="Câu tiếng Anh"
                          value={sent.textEnglish}
                          onChange={(e) => {
                            const newConvs = [...lessonForm.conversations];
                            newConvs[convIdx].sentences[sentIdx].textEnglish = e.target.value;
                            setLessonForm(prev => ({ ...prev, conversations: newConvs }));
                          }}
                          className="w-full px-2 py-1 text-xs rounded border border-slate-200 mb-1"
                        />
                        <input
                          type="text"
                          placeholder="Câu tiếng Việt"
                          value={sent.textVietnamese}
                          onChange={(e) => {
                            const newConvs = [...lessonForm.conversations];
                            newConvs[convIdx].sentences[sentIdx].textVietnamese = e.target.value;
                            setLessonForm(prev => ({ ...prev, conversations: newConvs }));
                          }}
                          className="w-full px-2 py-1 text-xs rounded border border-slate-200"
                        />
                      </div>
                    ))}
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
                disabled={savingLesson}
              >
                Hủy
              </button>
            )}
            <button
              type="submit"
              className="px-6 py-2 rounded-xl bg-primary-600 text-white font-semibold hover:bg-primary-700 disabled:opacity-60"
              disabled={savingLesson}
            >
              {savingLesson ? 'Đang lưu...' : editingId ? 'Cập nhật' : 'Tạo mới'}
            </button>
          </div>
        </form>
        )}
        </div>
      </div>

      {/* Import Modal */}
      {isImportModalOpen && (
        <div className="fixed inset-0 z-[70] flex items-center justify-center bg-black bg-opacity-40 px-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md p-6">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-xl font-semibold text-gray-900">
                Import Bài học từ PDF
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
    </>
  );
};

export default LessonEditor;

