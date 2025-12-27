// components/ConversationRoleplay.tsx
import React, { useState, useEffect, useRef } from 'react';
import { speakingService } from '../services/api';

interface Sentence {
  id?: number;
  characterName: string;
  textEnglish: string;
  textVietnamese: string;
  audioUrl?: string;
}

interface Props {
  lessonId: number;
  conversationId: number;
  sentences: Sentence[];
  onExit: () => void;
}

const ConversationRoleplay: React.FC<Props> = ({ lessonId, conversationId, sentences, onExit }) => {
  // --- STATE ---
  const [preferredVoice, setPreferredVoice] = useState<SpeechSynthesisVoice | null>(null);
  const [userRole, setUserRole] = useState<string | null>(null);
  const [currentStep, setCurrentStep] = useState(-1);
  const [isListening, setIsListening] = useState(false);
  const [transcript, setTranscript] = useState("");
  const [feedback, setFeedback] = useState<{score: number, status: string} | null>(null);
  const [historyScores, setHistoryScores] = useState<number[]>([]);
  const [isFinished, setIsFinished] = useState(false);

  const messagesEndRef = useRef<HTMLDivElement>(null);
  const recognitionRef = useRef<any>(null);

  // 1. Load Voice
  useEffect(() => {
    const loadVoices = () => {
      const voices = window.speechSynthesis.getVoices();
      const bestVoice = voices.find(v =>
        (v.name.includes("Google US English") || v.name.includes("Zira")) && v.lang.startsWith("en")
      ) || voices.find(v => v.lang === "en-US");

      if (bestVoice) setPreferredVoice(bestVoice);
    };
    loadVoices();
    if (window.speechSynthesis.onvoiceschanged !== undefined) {
      window.speechSynthesis.onvoiceschanged = loadVoices;
    }
  }, []);

  // 2. TTS Speak Function
  const speak = (text: string, callback: () => void) => {
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    if (preferredVoice) utterance.voice = preferredVoice;
    utterance.lang = 'en-US';
    utterance.rate = 0.9;
    utterance.onend = () => callback();
    utterance.onerror = () => callback();
    window.speechSynthesis.speak(utterance);
  };

  // 3. Scroll & Logic Flow
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [currentStep, transcript]); // Scroll khi đổi bước hoặc khi có text mới

  useEffect(() => {
    if (!userRole || currentStep === -1 || isFinished) return;

    // Nếu đã vượt quá số câu -> Kết thúc
    if (currentStep >= sentences.length) {
       // Logic kết thúc đã được xử lý trong evaluateSpeech,
       // nhưng đây là chốt chặn cuối cùng nếu có lỗi
       return;
    }

    const currentSentence = sentences[currentStep];

    // Lượt MÁY nói
    if (currentSentence.characterName !== userRole) {
      setTimeout(() => {
        speak(currentSentence.textEnglish, () => {
           // Máy nói xong, tự chuyển câu tiếp
           setTimeout(() => {
             if (currentStep < sentences.length - 1) {
                setCurrentStep(prev => prev + 1);
             } else {
                // Nếu máy nói câu cuối cùng -> Kết thúc luôn
                finishConversation();
             }
           }, 800);
        });
      }, 500);
    }
    // Lượt NGƯỜI nói
    else {
       setTranscript("");
       setFeedback(null);
    }
  }, [currentStep, userRole, sentences, isFinished]);

  // --- LOGIC MỚI: CHẤM ĐIỂM THEO TỪNG TỪ (STRICT MODE) ---
  const calculateStrictScore = (target: string, input: string) => {
    // 1. Chuẩn hóa: chữ thường, bỏ dấu câu, bỏ khoảng trắng thừa
    const normalize = (str: string) =>
      str.toLowerCase()
         .replace(/[.,\/#!$%\^&\*;:{}=\-_`~()]/g, "")
         .replace(/\s+/g, " ")
         .trim();

    const targetWords = normalize(target).split(" ");
    const inputWords = normalize(input).split(" ");

    if (targetWords.length === 0) return 0;

    // 2. Đếm số từ khớp (Order-independent check: chỉ cần từ đó có xuất hiện)
    // Nếu muốn khó hơn (đúng thứ tự), logic sẽ khác.
    // Ở đây dùng logic: Có xuất hiện từ đó là tính điểm.
    let matchCount = 0;
    const inputWordSet = new Set(inputWords); // Dùng Set để tra cứu nhanh

    targetWords.forEach(word => {
      if (inputWordSet.has(word)) {
        matchCount++;
      }
    });

    // 3. Tính phần trăm
    return Math.round((matchCount / targetWords.length) * 100);
  };

  const evaluateSpeech = (input: string) => {
    const target = sentences[currentStep].textEnglish;
    const score = calculateStrictScore(target, input);

    // Feedback text
    let status = "Cần cố gắng";
    if (score === 100) status = "Tuyệt đối! 🎉";
    else if (score >= 80) status = "Rất tốt 👌";
    else if (score >= 50) status = "Tạm ổn 👍";

    setFeedback({ score, status });

    // Lưu điểm vào lịch sử (cần dùng biến tạm vì state update chậm)
    const newHistory = [...historyScores, score];
    setHistoryScores(newHistory);

    // --- LOGIC MỚI: XỬ LÝ CHUYỂN CÂU ---

    // 1. Kiểm tra xem đây có phải câu cuối cùng của đoạn hội thoại không?
    // Lưu ý: sentences.length - 1 là index của câu cuối
    const isLastSentence = currentStep === sentences.length - 1;

    if (isLastSentence) {
      // NẾU LÀ CÂU CUỐI: Lưu luôn, không cần đợi điểm cao
      console.log("Câu cuối hoàn thành. Tự động lưu...");
      setTimeout(() => {
        finishConversation(newHistory); // Truyền trực tiếp mảng điểm mới nhất vào
      }, 1500);
    } else {
      // NẾU LÀ CÂU GIỮA: Cần đạt > 30% để qua (tránh mic bắt linh tinh rồi nhảy câu)
      // Bạn có thể sửa thành > 0 nếu muốn mic bắt bất cứ cái gì cũng qua
      if (score > 30) {
        setTimeout(() => {
          setCurrentStep(prev => prev + 1);
        }, 1500);
      }
    }
  };

  const startListening = () => {
    const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    if (!SpeechRecognition) {
      alert("Trình duyệt không hỗ trợ. Hãy dùng Chrome/Edge.");
      return;
    }
    const recognition = new SpeechRecognition();
    recognition.lang = 'en-US';
    recognition.interimResults = false;
    recognition.maxAlternatives = 1;
    recognition.onstart = () => setIsListening(true);
    recognition.onresult = (event: any) => {
      const resultText = event.results[0][0].transcript;
      setTranscript(resultText);
      evaluateSpeech(resultText);
    };
    recognition.onerror = () => setIsListening(false);
    recognition.onend = () => setIsListening(false);
    recognitionRef.current = recognition;
    recognition.start();
  };

  const finishConversation = async (finalScores: number[] = historyScores) => {
    if (isFinished) return; // Tránh gọi 2 lần
    setIsFinished(true);

    // Tính trung bình
    const avgScore = Math.round(finalScores.reduce((a, b) => a + b, 0) / (finalScores.length || 1));

    try {
      await speakingService.saveResult(lessonId, conversationId, avgScore);
      console.log("Đã lưu kết quả:", avgScore);
    } catch (error) {
      console.error("Lỗi lưu kết quả:", error);
    }
  };

  // --- RENDER ---
  const characters = Array.from(new Set(sentences.map(s => s.characterName)));

  if (!userRole) {
    return (
      <div className="bg-white p-8 rounded-2xl shadow text-center">
        <h3 className="text-2xl font-bold mb-6 text-gray-800">Chọn vai của bạn</h3>
        <div className="flex gap-4 justify-center">
          {characters.map(char => (
            <button key={char} onClick={() => { setUserRole(char); setCurrentStep(0); }}
              className="px-8 py-4 bg-primary-600 text-white rounded-xl font-bold text-lg hover:shadow-lg transition-all">
              {char}
            </button>
          ))}
        </div>
      </div>
    );
  }

  if (isFinished) {
      const avgScore = Math.round(historyScores.reduce((a, b) => a + b, 0) / (historyScores.length || 1));
      return (
        <div className="bg-white p-8 rounded-2xl shadow text-center animate-fade-in">
          <h3 className="text-3xl font-bold mb-4 text-primary-600">Hoàn thành!</h3>
          <div className={`w-32 h-32 rounded-full border-8 flex items-center justify-center mx-auto mb-6 bg-primary-50
            ${avgScore >= 80 ? 'border-green-500 text-green-700' : 'border-orange-500 text-orange-700'}`}>
             <span className="text-4xl font-black">{avgScore} pt</span>
          </div>
          <p className="text-gray-600 mb-6">Kết quả luyện nói của bạn đã được lưu.</p>
          <button onClick={onExit} className="px-6 py-3 bg-gray-200 hover:bg-gray-300 rounded-xl font-bold text-gray-700 transition-colors">
            Quay lại bài học
          </button>
        </div>
      );
    }

  return (
    <div className="flex flex-col h-[600px] bg-gray-50 rounded-2xl border border-gray-200 shadow-inner overflow-hidden">
      <div className="bg-white p-4 border-b flex justify-between items-center shadow-sm z-10">
        <div className="flex items-center gap-2">
          <span className="px-3 py-1 bg-blue-100 text-blue-700 rounded-full text-xs font-bold uppercase">Role</span>
          <span className="font-bold text-gray-800 text-lg">{userRole}</span>
        </div>
        <button onClick={onExit} className="text-gray-400 hover:text-red-500 font-medium">Thoát</button>
      </div>

      <div className="flex-1 overflow-y-auto p-4 space-y-4 scroll-smooth">
        {sentences.map((s, idx) => {
          if (idx > currentStep) return null;
          const isUser = s.characterName === userRole;
          const isActive = idx === currentStep;

          return (
            <div key={idx} ref={idx === currentStep ? messagesEndRef : null}
                 className={`flex ${isUser ? 'justify-end' : 'justify-start'} animate-fade-in-up`}>
              <div className={`max-w-[85%] p-5 rounded-2xl shadow-sm relative transition-all duration-300 ${
                 isActive
                   ? (isUser ? 'bg-blue-50 ring-2 ring-blue-500 shadow-md' : 'bg-white ring-2 ring-green-500 shadow-md')
                   : 'bg-gray-100 opacity-60 grayscale'
              }`}>
                <p className="text-xs font-bold text-gray-500 mb-1 uppercase tracking-wide">{s.characterName}</p>
                <p className={`text-xl leading-relaxed ${isActive ? 'font-medium text-gray-900' : 'text-gray-600'}`}>{s.textEnglish}</p>
                <p className="text-sm text-gray-400 mt-2">{s.textVietnamese}</p>

                {isActive && isUser && (
                  <div className="mt-4 pt-3 border-t border-blue-200/50">
                    <div className="flex items-center gap-3">
                      <button onClick={startListening} disabled={isListening}
                        className={`flex-1 py-3 rounded-xl font-bold text-white transition-all flex items-center justify-center gap-2
                          ${isListening ? 'bg-red-500 animate-pulse shadow-red-200' : 'bg-blue-600 hover:bg-blue-700 shadow-lg shadow-blue-200 hover:-translate-y-0.5'}`}>
                        {isListening ? <><span>🛑</span> Đang nghe...</> : <><span>🎙️</span> Bấm để nói</>}
                      </button>
                      <button onClick={() => speak(s.textEnglish, () => {})} className="p-3 bg-white border border-gray-200 rounded-xl text-gray-600 hover:bg-gray-50 hover:text-blue-600 transition-colors" title="Nghe mẫu">
                        🔊
                      </button>
                    </div>
                    {transcript && (
                      <div className="mt-3 p-3 bg-white rounded-lg border border-blue-100">
                        <p className="text-xs text-gray-400 mb-1">Bạn nói:</p>
                        <p className="text-gray-800 italic font-medium">"{transcript}"</p>
                      </div>
                    )}
                    {feedback && (
                      <div className={`mt-2 flex items-center justify-center gap-2 font-bold ${feedback.score === 100 ? 'text-green-600' : feedback.score > 50 ? 'text-blue-600' : 'text-orange-500'}`}>
                        <span>{feedback.status}</span>
                        {/* SỬA Ở ĐÂY: Thay /100 bằng pt */}
                        <span className="bg-gray-100 px-2 py-0.5 rounded text-sm text-gray-800 border">
                          {feedback.score} pt
                        </span>
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default ConversationRoleplay;