-- ============================================================
-- FILE 2: DỮ LIỆU DATABASE (DATA)
-- Chứa tất cả INSERT statements để nạp dữ liệu
-- Dựa trên code thực tế từ các Entity Java
-- ============================================================

USE `englishwebsite`;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- BƯỚC 1: XÓA DỮ LIỆU CŨ (Nếu có)
-- ============================================================
TRUNCATE TABLE answer_options;
TRUNCATE TABLE questions;
TRUNCATE TABLE tests;
TRUNCATE TABLE sentences;
TRUNCATE TABLE conversations;
TRUNCATE TABLE grammars;
TRUNCATE TABLE vocabularies;
TRUNCATE TABLE lesson_progress;
TRUNCATE TABLE test_progress;
TRUNCATE TABLE vocabulary_progress;
TRUNCATE TABLE chat_message;
TRUNCATE TABLE media_assets;
TRUNCATE TABLE pronunciation_samples;
TRUNCATE TABLE lessons;
TRUNCATE TABLE accounts;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- BƯỚC 2: TẠO TÀI KHOẢN MẪU
-- ============================================================
INSERT INTO accounts (id, username, password, full_name, role, elo_rating, grammar_proficiency, vocab_proficiency, listening_proficiency) VALUES
(1, 'admin', '$2a$10$Qktiagu59ee0qVAUE5O8KOQRDUIyevteKYhr6xcrpyDkTInGK9I/6', 'Administrator', 'ADMIN', 1500, 0.0, 0.0, 0.0),
(2, 'testuser', '$2a$10$g.jV/nAGUS2yY.4qBNo5fedTfXG9nprb3s1gMCXtE7gdwOBweVjCe', 'Test User', 'USER', 1500, 0.0, 0.0, 0.0);

-- ============================================================
-- BƯỚC 3: TẠO 25 BÀI HỌC VỚI ĐẦY ĐỦ TRƯỜNG RECOMMENDATION
-- ============================================================
INSERT INTO lessons (id, lesson_number, level, name, audio_url, difficulty_rating, grammar_weight, vocab_weight, listening_weight, is_active) VALUES 
-- LEVEL 1: TỪ LOẠI & THÌ CƠ BẢN (difficulty: 1100-1220, grammar: 0.4, vocab: 0.4, listening: 0.2)
(1, 1, 1, 'Nouns & Articles (Danh từ & Mạo từ)', 'audio/l1.mp3', 1100, 0.4, 0.4, 0.2, TRUE),
(2, 2, 1, 'Pronouns & Present Simple (Đại từ & HT Đơn)', 'audio/l2.mp3', 1120, 0.4, 0.4, 0.2, TRUE),
(3, 3, 1, 'Verbs & Present Continuous (Động từ & HT Tiếp diễn)', 'audio/l3.mp3', 1140, 0.4, 0.4, 0.2, TRUE),
(4, 4, 1, 'Adjectives & Comparisons (Tính từ & So sánh)', 'audio/l4.mp3', 1160, 0.4, 0.4, 0.2, TRUE),
(5, 5, 1, 'Adverbs & Word Order (Trạng từ & Trật tự từ)', 'audio/l5.mp3', 1180, 0.4, 0.4, 0.2, TRUE),
(6, 6, 1, 'Prepositions & Conjunctions (Giới từ & Liên từ)', 'audio/l6.mp3', 1200, 0.4, 0.4, 0.2, TRUE),

-- LEVEL 2: THÌ QUÁ KHỨ, TƯƠNG LAI & CẤU TRÚC CÂU (difficulty: 1300-1450, grammar: 0.35, vocab: 0.35, listening: 0.3)
(7, 7, 2, 'Past Simple (Quá khứ đơn)', 'audio/l7.mp3', 1300, 0.35, 0.35, 0.3, TRUE),
(8, 8, 2, 'Future & Be Going To (Tương lai đơn & Gần)', 'audio/l8.mp3', 1330, 0.35, 0.35, 0.3, TRUE),
(9, 9, 2, 'Passive Voice (Câu bị động)', 'audio/l9.mp3', 1360, 0.35, 0.35, 0.3, TRUE),
(10, 10, 2, 'Conditional Sentences (Câu điều kiện)', 'audio/l10.mp3', 1390, 0.35, 0.35, 0.3, TRUE),
(11, 11, 2, 'Relative Clauses (Mệnh đề quan hệ)', 'audio/l11.mp3', 1420, 0.35, 0.35, 0.3, TRUE),
(12, 12, 2, 'Reported Speech (Câu tường thuật)', 'audio/l12.mp3', 1450, 0.35, 0.35, 0.3, TRUE),

-- LEVEL 3: NÂNG CAO (MỆNH ĐỀ & SỰ HÒA HỢP) (difficulty: 1500-1740, grammar: 0.3, vocab: 0.3, listening: 0.4)
(13, 13, 3, 'Subject-Verb Agreement (Hòa hợp Chủ-Vị)', 'audio/l13.mp3', 1500, 0.3, 0.3, 0.4, TRUE),
(14, 14, 3, 'Parallel Structure (Cấu trúc song song)', 'audio/l14.mp3', 1540, 0.3, 0.3, 0.4, TRUE),
(15, 15, 3, 'Noun Clauses (Mệnh đề danh từ)', 'audio/l15.mp3', 1580, 0.3, 0.3, 0.4, TRUE),
(16, 16, 3, 'Adverbial Clauses (Mệnh đề trạng ngữ)', 'audio/l16.mp3', 1620, 0.3, 0.3, 0.4, TRUE),
(17, 17, 3, 'Sequence of Tenses (Sự phối hợp thì)', 'audio/l17.mp3', 1660, 0.3, 0.3, 0.4, TRUE),
(18, 18, 3, 'Connectors & Linking Words (Từ nối)', 'audio/l18.mp3', 1700, 0.3, 0.3, 0.4, TRUE),

-- LEVEL 4 & 5: CÁC CHỦ ĐỀ THỰC HÀNH KHÁC (difficulty: 1800-2150, grammar: 0.25-0.3, vocab: 0.3, listening: 0.4-0.45)
(19, 19, 4, 'Perfect Tenses (Các thì hoàn thành)', 'audio/l19.mp3', 1800, 0.3, 0.3, 0.4, TRUE),
(20, 20, 4, 'Modal Verbs (Động từ khuyết thiếu)', 'audio/l20.mp3', 1850, 0.3, 0.3, 0.4, TRUE),
(21, 21, 4, 'Gerunds & Infinitives (V-ing & To V)', 'audio/l21.mp3', 1900, 0.3, 0.3, 0.4, TRUE),
(22, 22, 5, 'Inversion (Đảo ngữ)', 'audio/l22.mp3', 2000, 0.25, 0.3, 0.45, TRUE),
(23, 23, 5, 'Phrasal Verbs (Cụm động từ)', 'audio/l23.mp3', 2050, 0.25, 0.3, 0.45, TRUE),
(24, 24, 5, 'Idioms (Thành ngữ)', 'audio/l24.mp3', 2100, 0.25, 0.3, 0.45, TRUE),
(25, 25, 5, 'Collocations (Các cụm từ cố định)', 'audio/l25.mp3', 2150, 0.25, 0.3, 0.45, TRUE);

-- ============================================================
-- BƯỚC 4: CHI TIẾT NỘI DUNG (TỪ BÀI 1 ĐẾN BÀI 25)
-- ============================================================
-- ============================================================
-- BÆ¯á»šC 3: CHI TIáº¾T Ná»˜I DUNG (Tá»ª BÃ€I 1 Äáº¾N BÃ€I 4)
-- ============================================================

-- --- BÃ€I 1: DANH Tá»ª & Máº O Tá»ª (NOUNS & ARTICLES) ---
-- 10 Tá»« vá»±ng
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(1, 'Apple', '/ËˆÃ¦p.lÌ©/', 'Quáº£ tÃ¡o (Danh tá»« Ä‘áº¿m Ä‘Æ°á»£c)', 'I have an apple.', 'TÃ´i cÃ³ má»™t quáº£ tÃ¡o.'),
(1, 'Water', '/ËˆwÉ”Ë.tÉ™r/', 'NÆ°á»›c (Danh tá»« khÃ´ng Ä‘áº¿m Ä‘Æ°á»£c)', 'Water is essential.', 'NÆ°á»›c ráº¥t cáº§n thiáº¿t.'),
(1, 'The Sun', '/Ã°É™ sÊŒn/', 'Máº·t trá»i (DÃ¹ng máº¡o tá»« The)', 'The sun is hot.', 'Máº·t trá»i thÃ¬ nÃ³ng.'),
(1, 'Student', '/ËˆstjuË.dÉ™nt/', 'Há»c sinh', 'He is a student.', 'Cáº­u áº¥y lÃ  má»™t há»c sinh.'),
(1, 'Hour', '/ËˆaÊŠÉ™r/', 'Giá» (DÃ¹ng "an")', 'Wait an hour.', 'Äá»£i má»™t tiáº¿ng nhÃ©.'),
(1, 'University', '/ËŒjuË.nÉªËˆvÉœË.sÉ™.ti/', 'Äáº¡i há»c (DÃ¹ng "a")', 'A university in Hanoi.', 'Má»™t trÆ°á»ng Ä‘áº¡i há»c á»Ÿ HÃ  Ná»™i.'),
(1, 'Information', '/ËŒÉªn.fÉ™ËˆmeÉª.ÊƒÉ™n/', 'ThÃ´ng tin (KhÃ´ng Ä‘áº¿m Ä‘Æ°á»£c)', 'I need some information.', 'TÃ´i cáº§n má»™t vÃ i thÃ´ng tin.'),
(1, 'Women', '/ËˆwÉªm.Éªn/', 'Phá»¥ ná»¯ (Sá»‘ nhiá»u báº¥t quy táº¯c)', 'Two women are talking.', 'Hai ngÆ°á»i phá»¥ ná»¯ Ä‘ang nÃ³i chuyá»‡n.'),
(1, 'City', '/ËˆsÉªt.i/', 'ThÃ nh phá»‘', 'Hanoi is a big city.', 'HÃ  Ná»™i lÃ  má»™t thÃ nh phá»‘ lá»›n.'),
(1, 'Knowledge', '/ËˆnÉ’l.ÉªdÊ’/', 'Kiáº¿n thá»©c', 'Knowledge is power.', 'Kiáº¿n thá»©c lÃ  sá»©c máº¡nh.');

-- Ngá»¯ phÃ¡p (Máº¡o tá»« & Danh tá»«)
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(1, 'Articles: A/An vs The', 'Máº¡o tá»« báº¥t Ä‘á»‹nh (A/An) dÃ¹ng cho váº­t chÆ°a xÃ¡c Ä‘á»‹nh. "An" dÃ¹ng trÆ°á»›c nguyÃªn Ã¢m (u,e,o,a,i) nhÆ°ng dá»±a trÃªn cÃ¡ch phÃ¡t Ã¢m (vd: An hour, A university). Máº¡o tá»« xÃ¡c Ä‘á»‹nh (The) dÃ¹ng cho váº­t duy nháº¥t (The sun) hoáº·c váº­t Ä‘Ã£ Ä‘Æ°á»£c nháº¯c Ä‘áº¿n.'),
(1, 'Nouns: Countable vs Uncountable', 'Danh tá»« Ä‘áº¿m Ä‘Æ°á»£c (Book -> Books) vÃ  KhÃ´ng Ä‘áº¿m Ä‘Æ°á»£c (Water, Rice - KhÃ´ng thÃªm "s").');

-- Há»™i thoáº¡i
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (1, 1, 'At the Grocery Store', 'audio/c1.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(1, 'Alice', 'I need to buy an apple and some water.', 'TÃ´i cáº§n mua má»™t quáº£ tÃ¡o vÃ  Ã­t nÆ°á»›c.'),
(1, 'Bob', 'Look! The apples here are very fresh.', 'NhÃ¬n kÃ¬a! Nhá»¯ng quáº£ tÃ¡o á»Ÿ Ä‘Ã¢y ráº¥t tÆ°Æ¡i.'),
(1, 'Alice', 'Yes, and the water is on that shelf.', 'á»ª, vÃ  nÆ°á»›c thÃ¬ á»Ÿ trÃªn cÃ¡i ká»‡ kia.');

-- --- BÃ€I 2: Äáº I Tá»ª & THÃŒ HIá»†N Táº I ÄÆ N (PRONOUNS & PRESENT SIMPLE) ---
-- 10 Tá»« vá»±ng
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(2, 'I', '/aÉª/', 'TÃ´i (Äáº¡i tá»« nhÃ¢n xÆ°ng)', 'I am a teacher.', 'TÃ´i lÃ  giÃ¡o viÃªn.'),
(2, 'Them', '/Ã°em/', 'Há» (TÃ¢n ngá»¯)', 'I give them a gift.', 'TÃ´i táº·ng há» má»™t mÃ³n quÃ .'),
(2, 'Myself', '/maÉªËˆself/', 'ChÃ­nh tÃ´i (Äáº¡i tá»« pháº£n thÃ¢n)', 'I look at myself.', 'TÃ´i nhÃ¬n chÃ­nh mÃ¬nh.'),
(2, 'Hers', '/hÉœËz/', 'Cá»§a cÃ´ áº¥y (Äáº¡i tá»« sá»Ÿ há»¯u)', 'This bag is hers.', 'CÃ¡i tÃºi nÃ y lÃ  cá»§a cÃ´ áº¥y.'),
(2, 'Always', '/ËˆÉ”Ël.weÉªz/', 'LuÃ´n luÃ´n (Tráº¡ng tá»« táº§n suáº¥t)', 'He always runs.', 'Anh áº¥y luÃ´n cháº¡y bá»™.'),
(2, 'Usually', '/ËˆjuË.Ê’u.É™.li/', 'ThÆ°á»ng xuyÃªn', 'I usually sleep late.', 'TÃ´i thÆ°á»ng ngá»§ muá»™n.'),
(2, 'Work', '/wÉœËk/', 'LÃ m viá»‡c', 'She works at a bank.', 'CÃ´ áº¥y lÃ m viá»‡c táº¡i ngÃ¢n hÃ ng.'),
(2, 'Study', '/ËˆstÊŒd.i/', 'Há»c táº­p', 'We study English.', 'ChÃºng tÃ´i há»c tiáº¿ng Anh.'),
(2, 'Go', '/É¡É™ÊŠ/', 'Äi', 'He goes to school.', 'Anh áº¥y Ä‘i há»c (thÃªm es).'),
(2, 'Have', '/hÃ¦v/', 'CÃ³', 'She has a cat.', 'CÃ´ áº¥y cÃ³ má»™t con mÃ¨o (biáº¿n Ä‘á»•i).');

-- Ngá»¯ phÃ¡p
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(2, 'Present Simple Tense', 'ThÃ¬ hiá»‡n táº¡i Ä‘Æ¡n diá»…n táº£ sá»± tháº­t hiá»ƒn nhiÃªn hoáº·c thÃ³i quen. CÃ´ng thá»©c: S + V(s/es). Vá»›i He/She/It Ä‘á»™ng tá»« thÃªm s/es (Work -> Works, Go -> Goes).'),
(2, 'Pronouns Types', 'Äáº¡i tá»« nhÃ¢n xÆ°ng (I, You, He), TÃ¢n ngá»¯ (Me, You, Him), Sá»Ÿ há»¯u (Mine, Yours, His).');

-- Há»™i thoáº¡i
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (2, 2, 'Daily Habits', 'audio/c2.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(2, 'Tom', 'What do you usually do on Sundays?', 'Báº¡n thÆ°á»ng lÃ m gÃ¬ vÃ o Chá»§ nháº­t?'),
(2, 'Jerry', 'I usually visit my parents. They live nearby.', 'TÃ´i thÆ°á»ng thÄƒm bá»‘ máº¹. Há» sá»‘ng gáº§n Ä‘Ã¢y.'),
(2, 'Tom', 'Does your brother go with you?', 'Anh trai báº¡n cÃ³ Ä‘i cÃ¹ng khÃ´ng?'),
(2, 'Jerry', 'Yes, he always goes with me.', 'CÃ³, anh áº¥y luÃ´n Ä‘i cÃ¹ng tÃ´i.');

-- --- BÃ€I 3: Äá»˜NG Tá»ª & HIá»†N Táº I TIáº¾P DIá»„N (VERBS & PRESENT CONTINUOUS) ---
-- 10 Tá»« vá»±ng
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(3, 'Run', '/rÊŒn/', 'Cháº¡y (Äá»™ng tá»«)', 'He is running.', 'Anh áº¥y Ä‘ang cháº¡y.'),
(3, 'Eat', '/iËt/', 'Ä‚n', 'They are eating lunch.', 'Há» Ä‘ang Äƒn trÆ°a.'),
(3, 'Sleep', '/sliËp/', 'Ngá»§', 'The baby is sleeping.', 'Em bÃ© Ä‘ang ngá»§.'),
(3, 'Write', '/raÉªt/', 'Viáº¿t', 'I am writing an email.', 'TÃ´i Ä‘ang viáº¿t email.'),
(3, 'Listen', '/ËˆlÉªs.É™n/', 'Nghe', 'Are you listening?', 'Báº¡n cÃ³ Ä‘ang nghe khÃ´ng?'),
(3, 'Now', '/naÊŠ/', 'BÃ¢y giá» (Dáº¥u hiá»‡u nháº­n biáº¿t)', 'Do it now.', 'LÃ m ngay bÃ¢y giá» Ä‘i.'),
(3, 'At the moment', '/Ã¦t Ã°É™ ËˆmÉ™ÊŠ.mÉ™nt/', 'Ngay lÃºc nÃ y', 'She is busy at the moment.', 'LÃºc nÃ y cÃ´ áº¥y Ä‘ang báº­n.'),
(3, 'Look', '/lÊŠk/', 'NhÃ¬n kÃ¬a!', 'Look! The bus is coming.', 'NhÃ¬n kÃ¬a! Xe buÃ½t Ä‘ang tá»›i.'),
(3, 'Watch', '/wÉ’tÊƒ/', 'Xem', 'We are watching TV.', 'ChÃºng tÃ´i Ä‘ang xem TV.'),
(3, 'Cook', '/kÊŠk/', 'Náº¥u Äƒn', 'Dad is cooking dinner.', 'Bá»‘ Ä‘ang náº¥u bá»¯a tá»‘i.');

-- Ngá»¯ phÃ¡p
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(3, 'Present Continuous Tense', 'ThÃ¬ hiá»‡n táº¡i tiáº¿p diá»…n táº£ hÃ nh Ä‘á»™ng Ä‘ang xáº£y ra. CÃ´ng thá»©c: S + am/is/are + V-ing. Dáº¥u hiá»‡u: Now, Look!, Listen!, At the moment.'),
(3, 'Action Verbs vs State Verbs', 'Äá»™ng tá»« chá»‰ hÃ nh Ä‘á»™ng (Run, Eat) dÃ¹ng Ä‘Æ°á»£c tiáº¿p diá»…n. Äá»™ng tá»« chá»‰ tráº¡ng thÃ¡i (Love, Know, Need) thÆ°á»ng KHÃ”NG dÃ¹ng V-ing.');

-- Há»™i thoáº¡i
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (3, 3, 'Phone Call', 'audio/c3.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(3, 'Mom', 'Where are you, John?', 'Con Ä‘ang á»Ÿ Ä‘Ã¢u tháº¿ John?'),
(3, 'John', 'I am at the library. I am studying.', 'Con Ä‘ang á»Ÿ thÆ° viá»‡n. Con Ä‘ang há»c bÃ i.'),
(3, 'Mom', 'Are you eating anything?', 'Con cÃ³ Ä‘ang Äƒn gÃ¬ khÃ´ng?'),
(3, 'John', 'No, I am not eating. I am reading a book.', 'KhÃ´ng, con khÃ´ng Äƒn. Con Ä‘ang Ä‘á»c sÃ¡ch.');

-- --- BÃ€I 4: TÃNH Tá»ª & CÃ‚U SO SÃNH (ADJECTIVES & COMPARISONS) ---
-- 10 Tá»« vá»±ng
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(4, 'Tall', '/tÉ”Ël/', 'Cao (TÃ­nh tá»«)', 'He is taller than me.', 'Anh áº¥y cao hÆ¡n tÃ´i.'),
(4, 'Short', '/ÊƒÉ”Ët/', 'Tháº¥p/Ngáº¯n', 'This pencil is short.', 'CÃ¢y bÃºt chÃ¬ nÃ y ngáº¯n.'),
(4, 'Beautiful', '/ËˆbjuË.tÉª.fÉ™l/', 'Äáº¹p (TÃ­nh tá»« dÃ i)', 'She is the most beautiful girl.', 'CÃ´ áº¥y lÃ  cÃ´ gÃ¡i Ä‘áº¹p nháº¥t.'),
(4, 'Fast', '/fÉ‘Ëst/', 'Nhanh', 'A car is faster than a bike.', 'Ã” tÃ´ nhanh hÆ¡n xe Ä‘áº¡p.'),
(4, 'Expensive', '/ÉªkËˆspen.sÉªv/', 'Äáº¯t tiá»n', 'This watch is expensive.', 'CÃ¡i Ä‘á»“ng há»“ nÃ y Ä‘áº¯t tiá»n.'),
(4, 'Good', '/É¡ÊŠd/', 'Tá»‘t', 'He is a good student.', 'Cáº­u áº¥y lÃ  há»c sinh giá»i.'),
(4, 'Better', '/Ëˆbet.É™r/', 'Tá»‘t hÆ¡n (Báº¥t quy táº¯c)', 'This one is better.', 'CÃ¡i nÃ y tá»‘t hÆ¡n.'),
(4, 'Best', '/best/', 'Tá»‘t nháº¥t', 'You are the best.', 'Báº¡n lÃ  tuyá»‡t nháº¥t.'),
(4, 'Bad', '/bÃ¦d/', 'Tá»‡', 'The weather is bad.', 'Thá»i tiáº¿t tá»‡ quÃ¡.'),
(4, 'Interesting', '/ËˆÉªn.trÉ™.stÉªÅ‹/', 'ThÃº vá»‹', 'The movie is interesting.', 'Bá»™ phim ráº¥t thÃº vá»‹.');

-- Ngá»¯ phÃ¡p
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(4, 'Comparative Sentences', 'So sÃ¡nh hÆ¡n: TÃ­nh tá»« ngáº¯n + ER + than (Taller than). TÃ­nh tá»« dÃ i + MORE + adj + than (More beautiful than).'),
(4, 'Superlative Sentences', 'So sÃ¡nh nháº¥t: The + TÃ­nh tá»« ngáº¯n + EST (The tallest). The MOST + TÃ­nh tá»« dÃ i (The most expensive). Báº¥t quy táº¯c: Good -> Better -> Best.');

-- Há»™i thoáº¡i
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (4, 4, 'Shopping for Clothes', 'audio/c4.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(4, 'Customer', 'This shirt is nice, but it is expensive.', 'CÃ¡i Ã¡o nÃ y Ä‘áº¹p, nhÆ°ng Ä‘áº¯t quÃ¡.'),
(4, 'Shopkeeper', 'How about this blue one? It is cheaper.', 'CÃ¡i mÃ u xanh nÃ y thÃ¬ sao? NÃ³ ráº» hÆ¡n Ä‘áº¥y.'),
(4, 'Customer', 'Yes, but the red one is the most beautiful.', 'á»ª, nhÆ°ng cÃ¡i mÃ u Ä‘á» lÃ  Ä‘áº¹p nháº¥t.');

-- --- BÃ€I 5: TRáº NG Tá»ª & TRáº¬T Tá»° Tá»ª (ADVERBS & WORD ORDER) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(5, 'Quickly', '/ËˆkwÉªk.li/', 'Má»™t cÃ¡ch nhanh chÃ³ng (Tráº¡ng tá»«)', 'He runs quickly.', 'Anh áº¥y cháº¡y nhanh.'),
(5, 'Happily', '/ËˆhÃ¦p.Éª.li/', 'Má»™t cÃ¡ch vui váº»', 'They lived happily.', 'Há» sá»‘ng vui váº».'),
(5, 'Well', '/wel/', 'Tá»‘t (Tráº¡ng tá»« cá»§a Good)', 'She sings well.', 'CÃ´ áº¥y hÃ¡t hay.'),
(5, 'Carefully', '/ËˆkeÉ™.fÉ™l.i/', 'Má»™t cÃ¡ch cáº©n tháº­n', 'Drive carefully.', 'LÃ¡i xe cáº©n tháº­n nhÃ©.'),
(5, 'Hard', '/hÉ‘Ëd/', 'ChÄƒm chá»‰/Váº¥t váº£ (TÃ­nh/Tráº¡ng tá»« giá»‘ng nhau)', 'He works hard.', 'Anh áº¥y lÃ m viá»‡c chÄƒm chá»‰.'),
(5, 'Never', '/Ëˆnev.É™r/', 'KhÃ´ng bao giá»', 'I never smoke.', 'TÃ´i khÃ´ng bao giá» hÃºt thuá»‘c.'),
(5, 'Often', '/ËˆÉ’f.É™n/', 'ThÆ°á»ng xuyÃªn', 'Do you often travel?', 'Báº¡n cÃ³ hay Ä‘i du lá»‹ch khÃ´ng?'),
(5, 'Yesterday', '/Ëˆjes.tÉ™.deÉª/', 'HÃ´m qua (Tráº¡ng tá»« thá»i gian)', 'I saw him yesterday.', 'TÃ´i tháº¥y anh áº¥y hÃ´m qua.'),
(5, 'Here', '/hÉªÉ™r/', 'á»ž Ä‘Ã¢y (Tráº¡ng tá»« nÆ¡i chá»‘n)', 'Come here.', 'Láº¡i Ä‘Ã¢y.'),
(5, 'Really', '/ËˆrÉªÉ™.li/', 'Thá»±c sá»± (Tráº¡ng tá»« má»©c Ä‘á»™)', 'I am really tired.', 'TÃ´i thá»±c sá»± má»‡t.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(5, 'Adverbs of Manner', 'Tráº¡ng tá»« chá»‰ cÃ¡ch thá»©c thÆ°á»ng Ä‘á»©ng sau Ä‘á»™ng tá»«. Cáº¥u trÃºc: Adj + ly (Quick -> Quickly). Báº¥t quy táº¯c: Good -> Well, Hard -> Hard.'),
(5, 'Word Order (S-V-O)', 'Tráº­t tá»± tá»« cÆ¡ báº£n: Chá»§ ngá»¯ (S) + Tráº¡ng tá»« táº§n suáº¥t + Äá»™ng tá»« (V) + TÃ¢n ngá»¯ (O) + Tráº¡ng tá»« nÆ¡i chá»‘n + Tráº¡ng tá»« thá»i gian. (VD: He always plays soccer here on Sundays).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (5, 5, 'How do you do it?', 'audio/c5.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(5, 'Anna', 'You speak English very well.', 'Báº¡n nÃ³i tiáº¿ng Anh giá»i quÃ¡.'),
(5, 'Ben', 'Thanks. I study hard every day.', 'Cáº£m Æ¡n. TÃ´i há»c chÄƒm chá»‰ má»—i ngÃ y.'),
(5, 'Anna', 'Do you learn quickly?', 'Báº¡n há»c cÃ³ nhanh khÃ´ng?'),
(5, 'Ben', 'No, I learn slowly but carefully.', 'KhÃ´ng, tÃ´i há»c cháº­m nhÆ°ng cáº©n tháº­n.');


-- --- BÃ€I 6: GIá»šI Tá»ª & LIÃŠN Tá»ª (PREPOSITIONS & CONJUNCTIONS) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(6, 'In', '/Éªn/', 'Trong (Giá»›i tá»«)', 'The cat is in the box.', 'Con mÃ¨o á»Ÿ trong há»™p.'),
(6, 'On', '/É’n/', 'TrÃªn', 'The book is on the table.', 'Quyá»ƒn sÃ¡ch á»Ÿ trÃªn bÃ n.'),
(6, 'At', '/Ã¦t/', 'Táº¡i (Thá»i gian/Äá»‹a Ä‘iá»ƒm cá»¥ thá»ƒ)', 'Meet me at 5 PM.', 'Gáº·p tÃ´i lÃºc 5 giá» chiá»u.'),
(6, 'Under', '/ËˆÊŒn.dÉ™r/', 'DÆ°á»›i', 'Under the tree.', 'á»ž dÆ°á»›i gá»‘c cÃ¢y.'),
(6, 'And', '/Ã¦nd/', 'VÃ  (LiÃªn tá»«)', 'You and I.', 'Báº¡n vÃ  tÃ´i.'),
(6, 'But', '/bÊŒt/', 'NhÆ°ng', 'I like it, but it is expensive.', 'TÃ´i thÃ­ch nÃ³, nhÆ°ng nÃ³ Ä‘áº¯t.'),
(6, 'Because', '/bÉªËˆkÉ’z/', 'Bá»Ÿi vÃ¬', 'I stay home because it rains.', 'TÃ´i á»Ÿ nhÃ  vÃ¬ trá»i mÆ°a.'),
(6, 'So', '/sÉ™ÊŠ/', 'VÃ¬ váº­y/NÃªn', 'He was sick, so he slept.', 'Anh áº¥y á»‘m nÃªn anh áº¥y Ä‘Ã£ ngá»§.'),
(6, 'Although', '/É”ËlËˆÃ°É™ÊŠ/', 'Máº·c dÃ¹', 'Although he is old, he runs fast.', 'Máº·c dÃ¹ Ã´ng áº¥y giÃ , Ã´ng áº¥y cháº¡y nhanh.'),
(6, 'Between', '/bÉªËˆtwiËn/', 'á»ž giá»¯a', 'Between A and B.', 'á»ž giá»¯a A vÃ  B.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(6, 'Prepositions of Time/Place', 'IN (ThÃ¡ng, NÄƒm, MÃ¹a, Trong phÃ²ng), ON (NgÃ y, Thá»©, TrÃªn bá» máº·t), AT (Giá» giáº¥c, Äá»‹a Ä‘iá»ƒm nhá»).'),
(6, 'Conjunctions (FANBOYS)', 'LiÃªn tá»« káº¿t há»£p: And (thÃªm vÃ o), But (ngÆ°á»£c láº¡i), So (káº¿t quáº£), Because (nguyÃªn nhÃ¢n).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (6, 6, 'Meeting Plan', 'audio/c6.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(6, 'Tom', 'Are we meeting on Monday or Tuesday?', 'ChÃºng ta gáº·p nhau vÃ o thá»© Hai hay thá»© Ba?'),
(6, 'Lisa', 'On Monday, at 7 PM.', 'VÃ o thá»© Hai, lÃºc 7 giá» tá»‘i.'),
(6, 'Tom', 'I am busy then, so can we meet in the afternoon?', 'LÃºc Ä‘Ã³ tÃ´i báº­n, nÃªn chÃºng ta gáº·p buá»•i chiá»u Ä‘Æ°á»£c khÃ´ng?');


-- --- BÃ€I 7: QUÃ KHá»¨ ÄÆ N (PAST SIMPLE) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(7, 'Went', '/went/', 'ÄÃ£ Ä‘i (QÃºa khá»© cá»§a Go)', 'I went to Paris.', 'TÃ´i Ä‘Ã£ Ä‘i Paris.'),
(7, 'Did', '/dÉªd/', 'ÄÃ£ lÃ m (QÃºa khá»© cá»§a Do)', 'I did my homework.', 'TÃ´i Ä‘Ã£ lÃ m bÃ i táº­p.'),
(7, 'Was/Were', '/wÉ’z/', 'ÄÃ£ lÃ /ÄÃ£ á»Ÿ (QÃºa khá»© cá»§a To Be)', 'He was happy.', 'Anh áº¥y Ä‘Ã£ ráº¥t vui.'),
(7, 'Bought', '/bÉ”Ët/', 'ÄÃ£ mua (QÃºa khá»© cá»§a Buy)', 'She bought a car.', 'CÃ´ áº¥y Ä‘Ã£ mua xe.'),
(7, 'Saw', '/sÉ”Ë/', 'ÄÃ£ tháº¥y (QÃºa khá»© cá»§a See)', 'I saw a ghost.', 'TÃ´i Ä‘Ã£ tháº¥y ma.'),
(7, 'Yesterday', '/Ëˆjes.tÉ™.deÉª/', 'HÃ´m qua', 'Yesterday was fun.', 'HÃ´m qua ráº¥t vui.'),
(7, 'Last night', '/lÉ‘Ëst naÉªt/', 'Tá»‘i qua', 'I slept late last night.', 'Tá»‘i qua tÃ´i ngá»§ muá»™n.'),
(7, 'Ago', '/É™ËˆÉ¡É™ÊŠ/', 'CÃ¡ch Ä‘Ã¢y', 'Two years ago.', 'CÃ¡ch Ä‘Ã¢y 2 nÄƒm.'),
(7, 'Visited', '/ËˆvÉªz.Éª.tÉªd/', 'ÄÃ£ thÄƒm (CÃ³ quy táº¯c)', 'We visited the museum.', 'ChÃºng tÃ´i Ä‘Ã£ thÄƒm báº£o tÃ ng.'),
(7, 'Played', '/pleÉªd/', 'ÄÃ£ chÆ¡i (CÃ³ quy táº¯c)', 'He played soccer.', 'Anh áº¥y Ä‘Ã£ chÆ¡i bÃ³ng Ä‘Ã¡.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(7, 'Past Simple Tense', 'Diá»…n táº£ hÃ nh Ä‘á»™ng Ä‘Ã£ cháº¥m dá»©t trong quÃ¡ khá»©. Äá»™ng tá»« cÃ³ quy táº¯c thÃªm -ED (Play -> Played). Báº¥t quy táº¯c pháº£i há»c thuá»™c (Go -> Went, See -> Saw). Dáº¥u hiá»‡u: Yesterday, Last..., Ago.'),
(7, 'Negative & Question', 'Phá»§ Ä‘á»‹nh: Didn''t + V_nguyÃªn_thá»ƒ. Nghi váº¥n: Did + S + V_nguyÃªn_thá»ƒ?');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (7, 7, 'Last Weekend', 'audio/c7.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(7, 'A', 'Where did you go yesterday?', 'HÃ´m qua báº¡n Ä‘i Ä‘Ã¢u?'),
(7, 'B', 'I went to the cinema and saw a movie.', 'TÃ´i Ä‘i ráº¡p chiáº¿u phim vÃ  xem má»™t bá»™ phim.'),
(7, 'A', 'Was it good?', 'NÃ³ cÃ³ hay khÃ´ng?'),
(7, 'B', 'Yes, it was amazing.', 'CÃ³, nÃ³ tuyá»‡t láº¯m.');


-- --- BÃ€I 8: TÆ¯Æ NG LAI & BE GOING TO ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(8, 'Will', '/wÉªl/', 'Sáº½ (TÆ°Æ¡ng lai)', 'I will help you.', 'TÃ´i sáº½ giÃºp báº¡n.'),
(8, 'Tomorrow', '/tÉ™ËˆmÉ’r.É™ÊŠ/', 'NgÃ y mai', 'See you tomorrow.', 'Gáº·p báº¡n ngÃ y mai.'),
(8, 'Next week', '/nekst wiËk/', 'Tuáº§n tá»›i', 'I travel next week.', 'TÃ´i Ä‘i du lá»‹ch tuáº§n tá»›i.'),
(8, 'Plan', '/plÃ¦n/', 'Káº¿ hoáº¡ch', 'What is your plan?', 'Káº¿ hoáº¡ch cá»§a báº¡n lÃ  gÃ¬?'),
(8, 'Hope', '/hÉ™ÊŠp/', 'Hy vá»ng', 'I hope it rains.', 'TÃ´i hy vá»ng trá»i mÆ°a.'),
(8, 'Predict', '/prÉªËˆdÉªkt/', 'Dá»± Ä‘oÃ¡n', 'Predict the future.', 'Dá»± Ä‘oÃ¡n tÆ°Æ¡ng lai.'),
(8, 'Probably', '/ËˆprÉ’b.É™.bli/', 'CÃ³ láº½', 'I will probably go.', 'CÃ³ láº½ tÃ´i sáº½ Ä‘i.'),
(8, 'Flight', '/flaÉªt/', 'Chuyáº¿n bay', 'The flight is at 9.', 'Chuyáº¿n bay lÃºc 9 giá».'),
(8, 'Intention', '/ÉªnËˆten.ÊƒÉ™n/', 'Ã Ä‘á»‹nh', 'My intention is to study.', 'Ã Ä‘á»‹nh cá»§a tÃ´i lÃ  há»c táº­p.'),
(8, 'Soon', '/suËn/', 'Sá»›m thÃ´i', 'Get well soon.', 'Sá»›m bÃ¬nh phá»¥c nhÃ©.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(8, 'Future Simple (Will)', 'DÃ¹ng Will + V cho quyáº¿t Ä‘á»‹nh ngay lÃºc nÃ³i hoáº·c dá»± Ä‘oÃ¡n khÃ´ng cÄƒn cá»©. (I think it will rain).'),
(8, 'Be Going To', 'DÃ¹ng Am/Is/Are + Going to + V cho káº¿ hoáº¡ch Ä‘Ã£ Ä‘á»‹nh trÆ°á»›c hoáº·c dá»± Ä‘oÃ¡n cÃ³ cÄƒn cá»©. (Look at the clouds! It is going to rain).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (8, 8, 'Summer Plans', 'audio/c8.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(8, 'John', 'What are you going to do this summer?', 'Báº¡n Ä‘á»‹nh lÃ m gÃ¬ hÃ¨ nÃ y?'),
(8, 'Mary', 'I am going to travel to Japan. I bought the tickets.', 'TÃ´i Ä‘á»‹nh Ä‘i Nháº­t. TÃ´i mua vÃ© rá»“i.'),
(8, 'John', 'Wow. I will probably just stay home.', 'ChÃ . TÃ´i cháº¯c sáº½ chá»‰ á»Ÿ nhÃ  thÃ´i.');

-- --- BÃ€I 9: CÃ‚U Bá»Š Äá»˜NG (PASSIVE VOICE) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(9, 'Built', '/bÉªlt/', 'ÄÆ°á»£c xÃ¢y dá»±ng (P2)', 'The house was built.', 'NgÃ´i nhÃ  Ä‘Æ°á»£c xÃ¢y dá»±ng.'),
(9, 'Written', '/ËˆrÉªt.É™n/', 'ÄÆ°á»£c viáº¿t (P2)', 'The book was written by him.', 'SÃ¡ch Ä‘Æ°á»£c viáº¿t bá»Ÿi anh áº¥y.'),
(9, 'Made', '/meÉªd/', 'ÄÆ°á»£c lÃ m (P2)', 'Made in Vietnam.', 'Sáº£n xuáº¥t táº¡i Viá»‡t Nam.'),
(9, 'Stolen', '/ËˆstÉ™ÊŠ.lÉ™n/', 'Bá»‹ trá»™m (P2)', 'My car was stolen.', 'Xe tÃ´i bá»‹ trá»™m.'),
(9, 'Cleaned', '/kliËnd/', 'ÄÆ°á»£c dá»n dáº¹p', 'The room is cleaned daily.', 'PhÃ²ng Ä‘Æ°á»£c dá»n hÃ ng ngÃ y.'),
(9, 'Done', '/dÊŒn/', 'ÄÆ°á»£c hoÃ n thÃ nh (P2)', 'The work is done.', 'CÃ´ng viá»‡c Ä‘Ã£ xong.'),
(9, 'Invented', '/ÉªnËˆven.tÉªd/', 'ÄÆ°á»£c phÃ¡t minh', 'The bulb was invented by Edison.', 'BÃ³ng Ä‘Ã¨n do Edison phÃ¡t minh.'),
(9, 'Discovered', '/dÉªËˆskÊŒv.É™d/', 'ÄÆ°á»£c khÃ¡m phÃ¡', 'America was discovered.', 'ChÃ¢u Má»¹ Ä‘Ã£ Ä‘Æ°á»£c khÃ¡m phÃ¡.'),
(9, 'Broken', '/ËˆbrÉ™ÊŠ.kÉ™n/', 'Bá»‹ vá»¡ (P2)', 'The glass is broken.', 'CÃ¡i ly bá»‹ vá»¡.'),
(9, 'By', '/baÉª/', 'Bá»Ÿi (Chá»‰ tÃ¡c nhÃ¢n)', 'Written by Shakespeare.', 'Viáº¿t bá»Ÿi Shakespeare.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(9, 'Passive Voice Structure', 'Cáº¥u trÃºc: To Be + V(p2). DÃ¹ng khi muá»‘n nháº¥n máº¡nh vÃ o Ä‘á»‘i tÆ°á»£ng chá»‹u tÃ¡c Ä‘á»™ng hÆ¡n lÃ  ngÆ°á»i thá»±c hiá»‡n. (VD: The letter was sent).'),
(9, 'By + Agent', 'DÃ¹ng "By" Ä‘á»ƒ chá»‰ ngÆ°á»i thá»±c hiá»‡n hÃ nh Ä‘á»™ng náº¿u cáº§n thiáº¿t (By the police, By me...).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (9, 9, 'The Broken Vase', 'audio/c9.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(9, 'Mom', 'What happened here?', 'Chuyá»‡n gÃ¬ xáº£y ra á»Ÿ Ä‘Ã¢y?'),
(9, 'Son', 'The vase was broken, mom.', 'CÃ¡i bÃ¬nh bá»‹ vá»¡ rá»“i máº¹ áº¡.'),
(9, 'Mom', 'Was it broken by the cat?', 'CÃ³ pháº£i bá»‹ con mÃ¨o lÃ m vá»¡ khÃ´ng?'),
(9, 'Son', 'Yes, it was pushed off the table.', 'VÃ¢ng, nÃ³ bá»‹ Ä‘áº©y khá»i bÃ n.');

-- --- BÃ€I 10: CÃ‚U ÄIá»€U KIá»†N (CONDITIONAL SENTENCES) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(10, 'If', '/Éªf/', 'Náº¿u', 'If you study, you pass.', 'Náº¿u báº¡n há»c, báº¡n Ä‘áº­u.'),
(10, 'Unless', '/É™nËˆles/', 'Trá»« khi (Náº¿u khÃ´ng)', 'Unless you run, you will be late.', 'Trá»« khi báº¡n cháº¡y, báº¡n sáº½ muá»™n.'),
(10, 'Pass', '/pÉ‘Ës/', 'Äáº­u (ká»³ thi)', 'Pass the exam.', 'Äáº­u ká»³ thi.'),
(10, 'Fail', '/feÉªl/', 'TrÆ°á»£t', 'Fail the test.', 'TrÆ°á»£t bÃ i kiá»ƒm tra.'),
(10, 'Rich', '/rÉªtÊƒ/', 'GiÃ u cÃ³', 'If I were rich...', 'Náº¿u tÃ´i giÃ u...'),
(10, 'Would', '/wÊŠd/', 'Sáº½ (QuÃ¡ khá»©/Giáº£ Ä‘á»‹nh)', 'I would go.', 'TÃ´i sáº½ Ä‘i.'),
(10, 'Truth', '/truËÎ¸/', 'Sá»± tháº­t', 'Tell the truth.', 'NÃ³i sá»± tháº­t.'),
(10, 'Imagine', '/ÉªËˆmÃ¦dÊ’.Éªn/', 'TÆ°á»Ÿng tÆ°á»£ng', 'Imagine if you could fly.', 'TÆ°á»Ÿng tÆ°á»£ng náº¿u báº¡n biáº¿t bay.'),
(10, 'Real', '/rÉªÉ™l/', 'Tháº­t', 'Is it real?', 'NÃ³ cÃ³ tháº­t khÃ´ng?'),
(10, 'Possible', '/ËˆpÉ’s.É™.bÉ™l/', 'CÃ³ thá»ƒ xáº£y ra', 'It is possible.', 'NÃ³ cÃ³ kháº£ nÄƒng xáº£y ra.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(10, 'Type 1 (Real Present)', 'Äiá»u kiá»‡n cÃ³ thá»ƒ xáº£y ra á»Ÿ hiá»‡n táº¡i/tÆ°Æ¡ng lai. [If + S + V(hiá»‡n táº¡i), S + Will + V]. (If it rains, I will stay home).'),
(10, 'Type 2 (Unreal Present)', 'Äiá»u kiá»‡n khÃ´ng cÃ³ tháº­t á»Ÿ hiá»‡n táº¡i. [If + S + V(quÃ¡ khá»©), S + Would + V]. (If I were you, I would buy it).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (10, 10, 'Dreaming', 'audio/c10.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(10, 'A', 'What would you do if you won the lottery?', 'Báº¡n sáº½ lÃ m gÃ¬ náº¿u trÃºng sá»‘?'),
(10, 'B', 'If I won a million dollars, I would travel the world.', 'Náº¿u tÃ´i trÃºng 1 triá»‡u Ä‘Ã´, tÃ´i sáº½ Ä‘i vÃ²ng quanh tháº¿ giá»›i.'),
(10, 'A', 'If you travel, will you take me?', 'Náº¿u báº¡n Ä‘i, báº¡n sáº½ Ä‘Æ°a tÃ´i Ä‘i cÃ¹ng chá»©?'),
(10, 'B', 'Maybe if you are nice!', 'CÃ³ thá»ƒ náº¿u báº¡n ngoan!');

-- --- BÃ€I 11: Má»†NH Äá»€ QUAN Há»† (RELATIVE CLAUSES) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(11, 'Who', '/huË/', 'NgÆ°á»i mÃ  (Thay cho ngÆ°á»i)', 'The man who called.', 'NgÆ°á»i Ä‘Ã n Ã´ng Ä‘Ã£ gá»i.'),
(11, 'Which', '/wÉªtÊƒ/', 'CÃ¡i mÃ  (Thay cho váº­t)', 'The car which I bought.', 'CÃ¡i xe tÃ´i Ä‘Ã£ mua.'),
(11, 'That', '/Ã°Ã¦t/', 'NgÆ°á»i/CÃ¡i mÃ  (Äa nÄƒng)', 'The book that I read.', 'Quyá»ƒn sÃ¡ch tÃ´i Ä‘Ã£ Ä‘á»c.'),
(11, 'Whose', '/huËz/', 'Cá»§a ngÆ°á»i mÃ  (Sá»Ÿ há»¯u)', 'The boy whose dad is a doctor.', 'Cáº­u bÃ© cÃ³ bá»‘ lÃ  bÃ¡c sÄ©.'),
(11, 'Where', '/weÉ™r/', 'NÆ¡i mÃ ', 'The place where we met.', 'NÆ¡i chÃºng ta gáº·p nhau.'),
(11, 'When', '/wen/', 'Khi mÃ ', 'The day when I was born.', 'NgÃ y tÃ´i sinh ra.'),
(11, 'Person', '/ËˆpÉœË.sÉ™n/', 'NgÆ°á»i', 'He is a nice person.', 'Anh áº¥y lÃ  ngÆ°á»i tá»‘t.'),
(11, 'Thing', '/Î¸ÉªÅ‹/', 'Váº­t/Thá»©', 'It is a good thing.', 'ÄÃ³ lÃ  má»™t Ä‘iá»u tá»‘t.'),
(11, 'Reason', '/ËˆriË.zÉ™n/', 'LÃ½ do', 'The reason why.', 'LÃ½ do táº¡i sao.'),
(11, 'Identify', '/aÉªËˆden.tÉª.faÉª/', 'XÃ¡c Ä‘á»‹nh', 'Identify the thief.', 'Nháº­n diá»‡n káº» trá»™m.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(11, 'Relative Pronouns', 'Who (ngÆ°á»i), Which (váº­t), That (cáº£ hai), Whose (sá»Ÿ há»¯u). DÃ¹ng Ä‘á»ƒ ná»‘i cÃ¢u vÃ  giáº£i thÃ­ch rÃµ hÆ¡n vá» danh tá»« Ä‘á»©ng trÆ°á»›c.'),
(11, 'Defining vs Non-defining', 'Má»‡nh Ä‘á» xÃ¡c Ä‘á»‹nh (báº¯t buá»™c cÃ³) vÃ  Má»‡nh Ä‘á» khÃ´ng xÃ¡c Ä‘á»‹nh (cÃ³ dáº¥u pháº©y, chá»‰ Ä‘á»ƒ bá»• sung thÃ´ng tin). (VD: My dad, who is 50, is a doctor).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (11, 11, 'Lost Item', 'audio/c11.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(11, 'Police', 'Can you describe the bag that you lost?', 'CÃ´ cÃ³ thá»ƒ mÃ´ táº£ cÃ¡i tÃºi cÃ´ bá»‹ máº¥t khÃ´ng?'),
(11, 'Lady', 'It is the bag which has a red star on it.', 'ÄÃ³ lÃ  cÃ¡i tÃºi cÃ³ ngÃ´i sao Ä‘á» á»Ÿ trÃªn.'),
(11, 'Police', 'Is this the man who stole it?', 'ÄÃ¢y cÃ³ pháº£i ngÆ°á»i Ä‘Ã n Ã´ng Ä‘Ã£ trá»™m nÃ³ khÃ´ng?');

-- --- BÃ€I 12: CÃ‚U TÆ¯á»œNG THUáº¬T (REPORTED SPEECH) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(12, 'Say/Said', '/sed/', 'NÃ³i/ÄÃ£ nÃ³i', 'He said he was tired.', 'Anh áº¥y nÃ³i anh áº¥y má»‡t.'),
(12, 'Tell/Told', '/tÉ™ÊŠld/', 'Ká»ƒ/Báº£o', 'She told me to go.', 'CÃ´ áº¥y báº£o tÃ´i Ä‘i.'),
(12, 'Ask/Asked', '/É‘Ëskt/', 'Há»i/YÃªu cáº§u', 'He asked where I lived.', 'Anh áº¥y há»i tÃ´i sá»‘ng á»Ÿ Ä‘Ã¢u.'),
(12, 'Report', '/rÉªËˆpÉ”Ët/', 'BÃ¡o cÃ¡o/TÆ°á»ng thuáº­t', 'Report the news.', 'TÆ°á»ng thuáº­t tin tá»©c.'),
(12, 'Direct', '/daÉªËˆrekt/', 'Trá»±c tiáº¿p', 'Direct speech.', 'Lá»i nÃ³i trá»±c tiáº¿p.'),
(12, 'Previous', '/ËˆpriË.vi.É™s/', 'TrÆ°á»›c Ä‘Ã³', 'The previous day.', 'NgÃ y trÆ°á»›c Ä‘Ã³.'),
(12, 'Following', '/ËˆfÉ’l.É™ÊŠ.ÉªÅ‹/', 'Tiáº¿p theo', 'The following week.', 'Tuáº§n tiáº¿p theo.'),
(12, 'Order', '/ËˆÉ”Ë.dÉ™r/', 'Ra lá»‡nh', 'He ordered him to stop.', 'Anh ta ra lá»‡nh cho háº¯n dá»«ng láº¡i.'),
(12, 'Advise', '/É™dËˆvaÉªz/', 'KhuyÃªn báº£o', 'He advised me to study.', 'Anh áº¥y khuyÃªn tÃ´i há»c.'),
(12, 'Whether', '/ËˆweÃ°.É™r/', 'Liá»‡u ráº±ng (DÃ¹ng trong cÃ¢u há»i Yes/No)', 'He asked whether I liked it.', 'Anh áº¥y há»i liá»‡u tÃ´i cÃ³ thÃ­ch nÃ³ khÃ´ng.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(12, 'Backshift Rules (LÃ¹i thÃ¬)', 'Khi chuyá»ƒn sang giÃ¡n tiáº¿p, lÃ¹i 1 thÃ¬: Hiá»‡n táº¡i -> QuÃ¡ khá»©, QuÃ¡ khá»© -> QuÃ¡ khá»© hoÃ n thÃ nh, Will -> Would, Can -> Could.'),
(12, 'Time & Place Changes', 'Now -> Then, Here -> There, Tomorrow -> The following day, Yesterday -> The previous day.');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (12, 12, 'Gossip', 'audio/c12.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(12, 'A', 'What did Sarah say?', 'Sarah Ä‘Ã£ nÃ³i gÃ¬?'),
(12, 'B', 'She said that she was getting married.', 'CÃ´ áº¥y nÃ³i ráº±ng cÃ´ áº¥y sáº¯p káº¿t hÃ´n.'),
(12, 'A', 'Really? She told me she was single last week!', 'Tháº­t Ã¡? Tuáº§n trÆ°á»›c cÃ´ áº¥y báº£o tÃ´i lÃ  cÃ´ áº¥y Ä‘á»™c thÃ¢n mÃ !');

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- PHáº¦N 3: LEVEL 3 - NÃ‚NG CAO (TIáº¾P Tá»¤C Tá»ª BÃ€I 13)
-- ============================================================

-- --- BÃ€I 13: Sá»° HÃ’A Há»¢P CHá»¦ NGá»® & Äá»˜NG Tá»ª (SUBJECT-VERB AGREEMENT) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(13, 'Everyone', '/Ëˆev.ri.wÊŒn/', 'Má»i ngÆ°á»i (Äi vá»›i V sá»‘ Ã­t)', 'Everyone is here.', 'Má»i ngÆ°á»i Ä‘á»u á»Ÿ Ä‘Ã¢y.'),
(13, 'Everything', '/Ëˆev.ri.Î¸ÉªÅ‹/', 'Má»i thá»© (Äi vá»›i V sá»‘ Ã­t)', 'Everything looks good.', 'Má»i thá»© trÃ´ng cÃ³ váº» á»•n.'),
(13, 'Nobody', '/ËˆnÉ™ÊŠ.bÉ’d.i/', 'KhÃ´ng ai (Äi vá»›i V sá»‘ Ã­t)', 'Nobody knows the answer.', 'KhÃ´ng ai biáº¿t cÃ¢u tráº£ lá»i.'),
(13, 'Team', '/tiËm/', 'Äá»™i (Danh tá»« táº­p há»£p)', 'The team is winning.', 'Äá»™i Ä‘ang chiáº¿n tháº¯ng.'),
(13, 'Police', '/pÉ™ËˆliËs/', 'Cáº£nh sÃ¡t (LuÃ´n sá»‘ nhiá»u)', 'The police are coming.', 'Cáº£nh sÃ¡t Ä‘ang tá»›i.'),
(13, 'News', '/njuËz/', 'Tin tá»©c (LuÃ´n sá»‘ Ã­t)', 'The news is bad.', 'Tin tá»©c nÃ y tá»‡ quÃ¡.'),
(13, 'Mathematics', '/ËŒmÃ¦Î¸ËˆmÃ¦t.Éªks/', 'ToÃ¡n há»c (MÃ´n há»c - Sá»‘ Ã­t)', 'Mathematics is difficult.', 'ToÃ¡n há»c ráº¥t khÃ³.'),
(13, 'Glasses', '/ËˆÉ¡lÉ‘Ë.sÉªz/', 'KÃ­nh máº¯t (LuÃ´n sá»‘ nhiá»u)', 'My glasses are broken.', 'KÃ­nh cá»§a tÃ´i bá»‹ vá»¡.'),
(13, 'Furniture', '/ËˆfÉœË.nÉª.tÊƒÉ™r/', 'Ná»™i tháº¥t (KhÃ´ng Ä‘áº¿m Ä‘Æ°á»£c - Sá»‘ Ã­t)', 'The furniture is new.', 'Ná»™i tháº¥t cÃ²n má»›i.'),
(13, 'Cattle', '/ËˆkÃ¦t.É™l/', 'Gia sÃºc (LuÃ´n sá»‘ nhiá»u)', 'The cattle are eating.', 'Gia sÃºc Ä‘ang Äƒn.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(13, 'Basic Rules', 'Chá»§ ngá»¯ sá»‘ Ã­t -> Äá»™ng tá»« sá»‘ Ã­t (thÃªm s/es). Chá»§ ngá»¯ sá»‘ nhiá»u -> Äá»™ng tá»« sá»‘ nhiá»u (nguyÃªn thá»ƒ).'),
(13, 'Special Cases', 'CÃ¡c Ä‘áº¡i tá»« báº¥t Ä‘á»‹nh (Everyone, Someone, Nothing...) luÃ´n chia sá»‘ Ã­t. CÃ¡c danh tá»« táº­p há»£p (News, Maths, Physics) chia sá»‘ Ã­t. Police, Cattle, Glasses luÃ´n chia sá»‘ nhiá»u.');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (13, 13, 'The News', 'audio/c13.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(13, 'A', 'Have you heard the news? It is shocking.', 'Báº¡n nghe tin chÆ°a? Sá»‘c láº¯m.'),
(13, 'B', 'No, nobody tells me anything.', 'ChÆ°a, cháº£ ai nÃ³i gÃ¬ vá»›i tÃ´i cáº£.'),
(13, 'A', 'The police are investigating a crime nearby.', 'Cáº£nh sÃ¡t Ä‘ang Ä‘iá»u tra má»™t vá»¥ Ã¡n gáº§n Ä‘Ã¢y.');

-- --- BÃ€I 14: Cáº¤U TRÃšC SONG SONG (PARALLEL STRUCTURE) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(14, 'Hiking', '/ËˆhaÉª.kÉªÅ‹/', 'Äi bá»™ Ä‘Æ°á»ng dÃ i', 'I like hiking and swimming.', 'TÃ´i thÃ­ch Ä‘i bá»™ vÃ  bÆ¡i lá»™i.'),
(14, 'Neither', '/ËˆnaÉª.Ã°É™r/', 'KhÃ´ng... (cÅ©ng khÃ´ng)', 'Neither Tom nor Jerry.', 'KhÃ´ng pháº£i Tom cÅ©ng cháº³ng pháº£i Jerry.'),
(14, 'Nor', '/nÉ”Ër/', 'CÅ©ng khÃ´ng', 'I neither smoke nor drink.', 'TÃ´i khÃ´ng hÃºt thuá»‘c cÅ©ng khÃ´ng uá»‘ng rÆ°á»£u.'),
(14, 'Either', '/ËˆaÉª.Ã°É™r/', 'Hoáº·c...', 'Either you or me.', 'Hoáº·c báº¡n hoáº·c tÃ´i.'),
(14, 'Not only', '/nÉ’t ËˆÉ™ÊŠn.li/', 'KhÃ´ng nhá»¯ng...', 'Not only smart...', 'KhÃ´ng nhá»¯ng thÃ´ng minh...'),
(14, 'But also', '/bÊŒt ËˆÉ”Ël.sÉ™ÊŠ/', 'MÃ  cÃ²n...', '...but also kind.', '...mÃ  cÃ²n tá»‘t bá»¥ng.'),
(14, 'Prefer', '/prÉªËˆfÉœËr/', 'ThÃ­ch hÆ¡n', 'I prefer walking to running.', 'TÃ´i thÃ­ch Ä‘i bá»™ hÆ¡n cháº¡y.'),
(14, 'Both', '/bÉ™ÊŠÎ¸/', 'Cáº£ hai', 'Both red and blue.', 'Cáº£ mÃ u Ä‘á» vÃ  xanh.'),
(14, 'Swimming', '/ËˆswÉªm.ÉªÅ‹/', 'BÆ¡i lá»™i', 'He enjoys swimming.', 'Anh áº¥y thÃ­ch bÆ¡i.'),
(14, 'Cooking', '/ËˆkÊŠk.ÉªÅ‹/', 'Náº¥u Äƒn', 'Cooking is fun.', 'Náº¥u Äƒn ráº¥t vui.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(14, 'Parallelism Rule', 'Trong cÃ¢u liá»‡t kÃª, cÃ¡c thÃ nh pháº§n pháº£i cÃ¹ng dáº¡ng (V-ing Ä‘i vá»›i V-ing, To V Ä‘i vá»›i To V, Danh tá»« Ä‘i vá»›i Danh tá»«). Sai: I like swimming and to cook. ÄÃºng: I like swimming and cooking.'),
(14, 'Paired Conjunctions', 'Cáº¥u trÃºc cáº·p: Neither...nor, Either...or, Not only...but also, Both...and. Äá»™ng tá»« chia theo chá»§ ngá»¯ gáº§n nháº¥t (vá»›i or/nor).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (14, 14, 'Hobbies', 'audio/c14.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(14, 'Tom', 'What do you like doing?', 'Báº¡n thÃ­ch lÃ m gÃ¬?'),
(14, 'Anna', 'I like reading, writing, and painting.', 'TÃ´i thÃ­ch Ä‘á»c, viáº¿t vÃ  váº½.'),
(14, 'Tom', 'Not only do you read, but you also write? Wow.', 'Báº¡n khÃ´ng nhá»¯ng Ä‘á»c mÃ  cÃ²n viáº¿t ná»¯a Ã ? Wow.');

-- --- BÃ€I 15: Má»†NH Äá»€ DANH Tá»ª (NOUN CLAUSES) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(15, 'Believe', '/bÉªËˆliËv/', 'Tin ráº±ng', 'I believe that he is right.', 'TÃ´i tin ráº±ng anh áº¥y Ä‘Ãºng.'),
(15, 'Wonder', '/ËˆwÊŒn.dÉ™r/', 'Tá»± há»i', 'I wonder where she is.', 'TÃ´i tá»± há»i cÃ´ áº¥y á»Ÿ Ä‘Ã¢u.'),
(15, 'Fact', '/fÃ¦kt/', 'Sá»± tháº­t', 'The fact that he left.', 'Sá»± tháº­t lÃ  anh áº¥y Ä‘Ã£ Ä‘i.'),
(15, 'Doubt', '/daÊŠt/', 'Nghi ngá»', 'I doubt if it is true.', 'TÃ´i nghi ngá» liá»‡u nÃ³ cÃ³ Ä‘Ãºng khÃ´ng.'),
(15, 'Explain', '/ÉªkËˆspleÉªn/', 'Giáº£i thÃ­ch', 'Explain why you did it.', 'Giáº£i thÃ­ch táº¡i sao báº¡n lÃ m váº­y.'),
(15, 'Guess', '/É¡es/', 'ÄoÃ¡n', 'Guess what I bought.', 'ÄoÃ¡n xem tÃ´i mua gÃ¬.'),
(15, 'Certain', '/ËˆsÉœË.tÉ™n/', 'Cháº¯c cháº¯n', 'I am certain that we won.', 'TÃ´i cháº¯c cháº¯n chÃºng ta Ä‘Ã£ tháº¯ng.'),
(15, 'Realize', '/ËˆrÉªÉ™.laÉªz/', 'Nháº­n ra', 'I realized that I was lost.', 'TÃ´i nháº­n ra mÃ¬nh Ä‘Ã£ bá»‹ láº¡c.'),
(15, 'Forget', '/fÉ™ËˆÉ¡et/', 'QuÃªn', 'Don''t forget what I said.', 'Äá»«ng quÃªn nhá»¯ng gÃ¬ tÃ´i nÃ³i.'),
(15, 'Sure', '/ÊƒÉ”Ër/', 'Cháº¯c cháº¯n', 'Are you sure who he is?', 'Báº¡n cÃ³ cháº¯c anh ta lÃ  ai khÃ´ng?');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(15, 'Definition', 'Má»‡nh Ä‘á» danh tá»« Ä‘Ã³ng vai trÃ² nhÆ° má»™t danh tá»« (lÃ m chá»§ ngá»¯ hoáº·c tÃ¢n ngá»¯). ThÆ°á»ng báº¯t Ä‘áº§u báº±ng: That, What, Where, When, Why, How, Whether/If.'),
(15, 'Structure', 'S + V + (Wh-word/That + S + V). VÃ­ dá»¥: I know [where he lives]. (KhÃ´ng Ä‘áº£o ngá»¯ trong má»‡nh Ä‘á» danh tá»«).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (15, 15, 'The Secret', 'audio/c15.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(15, 'A', 'Do you know why she is crying?', 'Báº¡n cÃ³ biáº¿t táº¡i sao cÃ´ áº¥y khÃ³c khÃ´ng?'),
(15, 'B', 'I guess that she failed the exam.', 'TÃ´i Ä‘oÃ¡n ráº±ng cÃ´ áº¥y trÆ°á»£t bÃ i thi.'),
(15, 'A', 'That explains why she is sad.', 'Äiá»u Ä‘Ã³ giáº£i thÃ­ch táº¡i sao cÃ´ áº¥y buá»“n.');

-- --- BÃ€I 16: Má»†NH Äá»€ TRáº NG NGá»® (ADVERBIAL CLAUSES) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(16, 'While', '/waÉªl/', 'Trong khi', 'While I was sleeping...', 'Trong khi tÃ´i Ä‘ang ngá»§...'),
(16, 'Whereas', '/weÉ™rËˆÃ¦z/', 'Trong khi (NgÆ°á»£c láº¡i)', 'He is rich whereas I am poor.', 'Anh áº¥y giÃ u trong khi tÃ´i nghÃ¨o.'),
(16, 'Since', '/sÉªns/', 'VÃ¬/Tá»« khi', 'Since he is lazy...', 'VÃ¬ anh áº¥y lÆ°á»i...'),
(16, 'Provided', '/prÉ™ËˆvaÉª.dÉªd/', 'Miá»…n lÃ ', 'Provided that you pay.', 'Miá»…n lÃ  báº¡n tráº£ tiá»n.'),
(16, 'Unless', '/É™nËˆles/', 'Trá»« khi', 'Unless you hurry.', 'Trá»« khi báº¡n nhanh lÃªn.'),
(16, 'As soon as', '/Ã¦z suËn Ã¦z/', 'Ngay khi', 'Call me as soon as you arrive.', 'Gá»i tÃ´i ngay khi báº¡n tá»›i.'),
(16, 'Until', '/É™nËˆtÉªl/', 'Cho Ä‘áº¿n khi', 'Wait until I come.', 'Äá»£i cho Ä‘áº¿n khi tÃ´i Ä‘áº¿n.'),
(16, 'Whenever', '/wenËˆev.É™r/', 'Báº¥t cá»© khi nÃ o', 'Visit me whenever you want.', 'ThÄƒm tÃ´i báº¥t cá»© khi nÃ o báº¡n muá»‘n.'),
(16, 'Even if', '/ËˆiË.vÉ™n Éªf/', 'Ngay cáº£ khi', 'Even if it rains, I go.', 'Ngay cáº£ khi trá»i mÆ°a, tÃ´i váº«n Ä‘i.'),
(16, 'In case', '/Éªn keÉªs/', 'PhÃ²ng khi', 'Take an umbrella in case it rains.', 'Mang Ã´ phÃ²ng khi trá»i mÆ°a.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(16, 'Types of Adverbial Clauses', 'Chá»‰ thá»i gian (When, While, Until), NguyÃªn nhÃ¢n (Because, Since), Äiá»u kiá»‡n (If, Unless), NhÆ°á»£ng bá»™ (Although), Má»¥c Ä‘Ã­ch (So that).'),
(16, 'Position', 'CÃ³ thá»ƒ Ä‘á»©ng Ä‘áº§u cÃ¢u (dÃ¹ng dáº¥u pháº©y) hoáº·c cuá»‘i cÃ¢u. (Because I was sick, I stayed home = I stayed home because I was sick).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (16, 16, 'Making Plans', 'audio/c16.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(16, 'A', 'I will wait here until you finish.', 'TÃ´i sáº½ Ä‘á»£i á»Ÿ Ä‘Ã¢y cho Ä‘áº¿n khi báº¡n xong.'),
(16, 'B', 'Thanks. Take this key in case you need to enter.', 'Cáº£m Æ¡n. Cáº§m chÃ¬a khÃ³a nÃ y phÃ²ng khi báº¡n cáº§n vÃ o trong.'),
(16, 'A', 'Call me as soon as you are done.', 'Gá»i tÃ´i ngay khi báº¡n xong nhÃ©.');

-- --- BÃ€I 17: Sá»° PHá»I Há»¢P THÃŒ (SEQUENCE OF TENSES) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(17, 'Before', '/bÉªËˆfÉ”Ër/', 'TrÆ°á»›c khi', 'Before I came, he had left.', 'TrÆ°á»›c khi tÃ´i Ä‘áº¿n, anh áº¥y Ä‘Ã£ Ä‘i rá»“i.'),
(17, 'After', '/ËˆÉ‘Ëf.tÉ™r/', 'Sau khi', 'After I ate, I slept.', 'Sau khi Äƒn, tÃ´i ngá»§.'),
(17, 'By the time', '/baÉª Ã°É™ taÉªm/', 'VÃ o lÃºc/TrÆ°á»›c lÃºc', 'By the time we arrived...', 'TrÆ°á»›c lÃºc chÃºng tÃ´i tá»›i...'),
(17, 'Arrive', '/É™ËˆraÉªv/', 'Äáº¿n', 'When he arrived, I was cooking.', 'Khi anh áº¥y Ä‘áº¿n, tÃ´i Ä‘ang náº¥u Äƒn.'),
(17, 'Leave', '/liËv/', 'Rá»i Ä‘i', 'The train had left.', 'TÃ u Ä‘Ã£ rá»i Ä‘i.'),
(17, 'Meanwhile', '/ËˆmiËn.waÉªl/', 'Trong khi Ä‘Ã³', 'Meanwhile, she was reading.', 'Trong khi Ä‘Ã³, cÃ´ áº¥y Ä‘ang Ä‘á»c sÃ¡ch.'),
(17, 'During', '/ËˆdÊ’ÊŠÉ™.rÉªÅ‹/', 'Trong suá»‘t', 'During the summer.', 'Trong suá»‘t mÃ¹a hÃ¨.'),
(17, 'Already', '/É”ËlËˆred.i/', 'Rá»“i', 'I had already finished.', 'TÃ´i Ä‘Ã£ xong rá»“i.'),
(17, 'Just', '/dÊ’ÊŒst/', 'Vá»«a má»›i', 'He has just left.', 'Anh áº¥y vá»«a má»›i Ä‘i.'),
(17, 'Then', '/Ã°en/', 'Sau Ä‘Ã³', 'I ate, then I worked.', 'TÃ´i Äƒn, sau Ä‘Ã³ tÃ´i lÃ m viá»‡c.');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(17, 'Past & Past Perfect', 'HÃ nh Ä‘á»™ng xáº£y ra trÆ°á»›c 1 hÃ nh Ä‘á»™ng khÃ¡c trong quÃ¡ khá»© dÃ¹ng QuÃ¡ khá»© hoÃ n thÃ nh. (When I arrived, he HAD left).'),
(17, 'Past Continuous & Simple', 'HÃ nh Ä‘á»™ng Ä‘ang xáº£y ra (QÃºa khá»© tiáº¿p diá»…n) thÃ¬ hÃ nh Ä‘á»™ng khÃ¡c chen vÃ o (QÃºa khá»© Ä‘Æ¡n). (I WAS sleeping when he called).');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (17, 17, 'The Accident', 'audio/c17.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(17, 'Police', 'What were you doing when the accident happened?', 'Anh Ä‘ang lÃ m gÃ¬ khi tai náº¡n xáº£y ra?'),
(17, 'Witness', 'I was walking down the street when I saw the car.', 'TÃ´i Ä‘ang Ä‘i bá»™ xuá»‘ng phá»‘ thÃ¬ tÃ´i tháº¥y cÃ¡i xe.'),
(17, 'Police', 'Had the driver seen you?', 'TÃ i xáº¿ cÃ³ tháº¥y anh trÆ°á»›c Ä‘Ã³ khÃ´ng?');

-- --- BÃ€I 18: Tá»ª Ná»I (CONNECTORS & LINKING WORDS) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
(18, 'However', '/haÊŠËˆev.É™r/', 'Tuy nhiÃªn', 'He is old. However, he is strong.', 'Ã”ng áº¥y giÃ . Tuy nhiÃªn, Ã´ng áº¥y khá»e.'),
(18, 'Therefore', '/ËˆÃ°eÉ™.fÉ”Ër/', 'VÃ¬ váº­y', 'It rained. Therefore, we stayed home.', 'Trá»i mÆ°a. VÃ¬ váº­y, chÃºng tÃ´i á»Ÿ nhÃ .'),
(18, 'Moreover', '/ËŒmÉ”ËËˆrÉ™ÊŠ.vÉ™r/', 'HÆ¡n ná»¯a', 'He is rich. Moreover, he is handsome.', 'Anh áº¥y giÃ u. HÆ¡n ná»¯a cÃ²n Ä‘áº¹p trai.'),
(18, 'Otherwise', '/ËˆÊŒÃ°.É™.waÉªz/', 'Náº¿u khÃ´ng thÃ¬', 'Study hard, otherwise you fail.', 'Há»c chÄƒm Ä‘i, náº¿u khÃ´ng báº¡n sáº½ trÆ°á»£t.'),
(18, 'Despite', '/dÉªËˆspaÉªt/', 'Máº·c dÃ¹ (cá»™ng Noun/Ving)', 'Despite the rain...', 'Máº·c dÃ¹ trá»i mÆ°a...'),
(18, 'Consequently', '/ËˆkÉ’n.sÉª.kwÉ™nt.li/', 'Háº­u quáº£ lÃ ', 'He missed the bus. Consequently, he was late.', 'Anh áº¥y lá»¡ xe. Háº­u quáº£ lÃ  anh áº¥y bá»‹ muá»™n.'),
(18, 'Furthermore', '/ËŒfÉœË.Ã°É™ËˆmÉ”Ër/', 'ThÃªm vÃ o Ä‘Ã³', 'Furthermore, it is free.', 'ThÃªm vÃ o Ä‘Ã³, nÃ³ miá»…n phÃ­.'),
(18, 'Thus', '/Ã°ÊŒs/', 'NhÆ° váº­y/Do Ä‘Ã³', 'Thus, we conclude...', 'Do Ä‘Ã³, chÃºng tÃ´i káº¿t luáº­n...'),
(18, 'In addition', '/Éªn É™ËˆdÉªÊƒ.É™n/', 'NgoÃ i ra', 'In addition, I like pizza.', 'NgoÃ i ra, tÃ´i thÃ­ch pizza.'),
(18, 'On the other hand', '/É’n Ã°i ËˆÊŒÃ°.É™r hÃ¦nd/', 'Máº·t khÃ¡c', 'On the other hand, it is cheap.', 'Máº·t khÃ¡c, nÃ³ ráº».');

INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(18, 'Linking Words Usage', 'DÃ¹ng Ä‘á»ƒ ná»‘i cÃ¡c Ã½ hoáº·c cÃ¡c cÃ¢u vÄƒn. However/Therefore thÆ°á»ng Ä‘á»©ng Ä‘áº§u cÃ¢u vÃ  cÃ³ dáº¥u pháº©y. Despite/In spite of + Danh tá»«/V-ing. Although + Má»‡nh Ä‘á».'),
(18, 'Adding & Contrasting', 'ThÃªm Ã½: Moreover, Furthermore, In addition. Äá»‘i láº­p: However, Nevertheless, On the other hand.');

INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (18, 18, 'Debate', 'audio/c18.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(18, 'A', 'I think we should buy a car.', 'TÃ´i nghÄ© ta nÃªn mua xe Ã´ tÃ´.'),
(18, 'B', 'Cars are useful. However, they are expensive.', 'Xe hÆ¡i há»¯u Ã­ch. Tuy nhiÃªn, chÃºng Ä‘áº¯t Ä‘á».'),
(18, 'A', 'True. Otherwise, we have to take the bus every day.', 'ÄÃºng. Náº¿u khÃ´ng thÃ¬ ngÃ y nÃ o ta cÅ©ng pháº£i báº¯t xe buÃ½t.');

-- ============================================================
-- PHáº¦N 4: LEVEL 4 & 5 (BÃ€I 19 - 25)
-- ============================================================

-- --- BÃ€I 19: CÃC THÃŒ HOÃ€N THÃ€NH (PERFECT TENSES) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
(19, 'Recently', '...','Gáº§n Ä‘Ã¢y'), (19, 'Lately', '...','Má»›i Ä‘Ã¢y'), (19, 'Yet', '...','ChÆ°a (dÃ¹ng trong cÃ¢u phá»§ Ä‘á»‹nh/nghi váº¥n)'),
(19, 'Experience', '...','Kinh nghiá»‡m'), (19, 'Ever', '...','ÄÃ£ tá»«ng'), (19, 'Never', '...','ChÆ°a tá»«ng'),
(19, 'Result', '...','Káº¿t quáº£'), (19, 'Finish', '...','HoÃ n thÃ nh'), (19, 'Since', '...','Ká»ƒ tá»« khi'), (19, 'For', '...','Trong khoáº£ng (thá»i gian)');
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(19, 'Present Perfect', 'S + Have/Has + P2. Diá»…n táº£ hÃ nh Ä‘á»™ng vá»«a xáº£y ra, láº·p láº¡i nhiá»u láº§n, hoáº·c báº¯t Ä‘áº§u trong quÃ¡ khá»© kÃ©o dÃ i Ä‘áº¿n hiá»‡n táº¡i.'),
(19, 'Past Perfect', 'S + Had + P2. Diá»…n táº£ hÃ nh Ä‘á»™ng xáº£y ra trÆ°á»›c má»™t hÃ nh Ä‘á»™ng khÃ¡c trong quÃ¡ khá»©.');
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (19, 19, 'Job Interview', 'audio/c19.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(19, 'Interviewer', 'Have you ever worked in a team?', 'Báº¡n Ä‘Ã£ bao giá» lÃ m viá»‡c nhÃ³m chÆ°a?'),
(19, 'Candidate', 'Yes, I have worked in many teams since 2020.', 'Rá»“i, tÃ´i Ä‘Ã£ lÃ m viá»‡c trong nhiá»u nhÃ³m tá»« nÄƒm 2020.');

-- --- BÃ€I 20: Äá»˜NG Tá»ª KHUYáº¾T THIáº¾U (MODAL VERBS) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
(20, 'Must', '...','Pháº£i (Báº¯t buá»™c)'), (20, 'Should', '...','NÃªn (KhuyÃªn)'), (20, 'Can', '...','CÃ³ thá»ƒ (Kháº£ nÄƒng)'),
(20, 'May', '...','CÃ³ láº½ (XÃ¡c suáº¥t 50%)'), (20, 'Might', '...','CÃ³ láº½ (XÃ¡c suáº¥t tháº¥p hÆ¡n)'), (20, 'Ought to', '...','NÃªn'),
(20, 'Permission', '...','Sá»± cho phÃ©p'), (20, 'Ability', '...','Kháº£ nÄƒng'), (20, 'Obligation', '...','NghÄ©a vá»¥'), (20, 'Advice', '...','Lá»i khuyÃªn');
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(20, 'Modals of Obligation', 'Must (Báº¯t buá»™c chá»§ quan), Have to (Báº¯t buá»™c khÃ¡ch quan/Luáº­t lá»‡).'),
(20, 'Modals of Advice', 'Should/Ought to (KhuyÃªn nÃªn lÃ m gÃ¬). Better (NÃªn lÃ m náº¿u khÃ´ng sáº½ cÃ³ háº­u quáº£).');
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (20, 20, 'Doctor Advice', 'audio/c20.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(20, 'Doc', 'You must stop smoking.', 'Anh báº¯t buá»™c pháº£i bá» thuá»‘c.'),
(20, 'Patient', 'I know I should, but it is hard.', 'TÃ´i biáº¿t tÃ´i nÃªn lÃ m tháº¿, nhÆ°ng khÃ³ quÃ¡.');

-- --- BÃ€I 21: GERUNDS & INFINITIVES (V-ING & TO V) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
(21, 'Enjoy', '...','ThÃ­ch (Enjoy + Ving)'), (21, 'Avoid', '...','TrÃ¡nh (Avoid + Ving)'), (21, 'Decide', '...','Quyáº¿t Ä‘á»‹nh (Decide + To V)'),
(21, 'Plan', '...','LÃªn káº¿ hoáº¡ch (Plan + To V)'), (21, 'Suggest', '...','Gá»£i Ã½ (Suggest + Ving)'), (21, 'Promise', '...','Há»©a (Promise + To V)'),
(21, 'Mind', '...','Phiá»n (Mind + Ving)'), (21, 'Refuse', '...','Tá»« chá»‘i (Refuse + To V)'), (21, 'Keep', '...','Tiáº¿p tá»¥c (Keep + Ving)'), (21, 'Want', '...','Muá»‘n (Want + To V)');
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(21, 'Verbs + V-ing', 'Má»™t sá»‘ Ä‘á»™ng tá»« theo sau lÃ  V-ing: Enjoy, Avoid, Suggest, Mind, Keep, Finish.'),
(21, 'Verbs + To V', 'Má»™t sá»‘ Ä‘á»™ng tá»« theo sau lÃ  To V: Want, Decide, Plan, Promise, Refuse, Hope.');
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (21, 21, 'Weekend Plan', 'audio/c21.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(21, 'A', 'I suggest going to the cinema.', 'TÃ´i gá»£i Ã½ Ä‘i xem phim.'),
(21, 'B', 'I decide to stay home instead.', 'TÃ´i quyáº¿t Ä‘á»‹nh á»Ÿ nhÃ  thÃ¬ hÆ¡n.');

-- --- BÃ€I 22: Äáº¢O NGá»® (INVERSION) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
(22, 'Rarely', '...','Hiáº¿m khi'), (22, 'Seldom', '...','Hiáº¿m khi'), (22, 'Never', '...','ChÆ°a bao giá»'),
(22, 'Hardly', '...','Háº§u nhÆ° khÃ´ng'), (22, 'Scarcely', '...','Vá»«a má»›i... thÃ¬...'), (22, 'No sooner', '...','Vá»«a má»›i... thÃ¬...'),
(22, 'Only', '...','Chá»‰ khi'), (22, 'Not until', '...','MÃ£i Ä‘áº¿n khi'), (22, 'Little', '...','Ráº¥t Ã­t khi (phá»§ Ä‘á»‹nh)'), (22, 'Nowhere', '...','KhÃ´ng nÆ¡i nÃ o');
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(22, 'Negative Adverbs Inversion', 'Khi tráº¡ng tá»« phá»§ Ä‘á»‹nh Ä‘á»©ng Ä‘áº§u cÃ¢u, pháº£i Ä‘áº£o ngá»¯: Never have I seen such a thing. (ChÆ°a bao giá» tÃ´i tháº¥y thá»© nhÆ° váº­y).'),
(22, 'Only/Not until', 'Only when I arrived did I know. (Chá»‰ khi tÃ´i Ä‘áº¿n tÃ´i má»›i biáº¿t).');
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (22, 22, 'Surprise', 'audio/c22.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(22, 'A', 'Rarely do we see such a beautiful sunset.', 'Hiáº¿m khi nÃ o chÃºng ta tháº¥y hoÃ ng hÃ´n Ä‘áº¹p tháº¿ nÃ y.'),
(22, 'B', 'Little did I know it would be this nice.', 'TÃ´i khÃ´ng há» biáº¿t lÃ  nÃ³ sáº½ Ä‘áº¹p tháº¿ nÃ y.');

-- --- BÃ€I 23: Cá»¤M Äá»˜NG Tá»ª (PHRASAL VERBS) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
(23, 'Give up', '...','Tá»« bá»'), (23, 'Look for', '...','TÃ¬m kiáº¿m'), (23, 'Look after', '...','ChÄƒm sÃ³c'),
(23, 'Run out of', '...','Háº¿t/Cáº¡n kiá»‡t'), (23, 'Put off', '...','TrÃ¬ hoÃ£n'), (23, 'Call off', '...','Há»§y bá»'),
(23, 'Turn on', '...','Báº­t'), (23, 'Turn off', '...','Táº¯t'), (23, 'Get up', '...','Thá»©c dáº­y'), (23, 'Find out', '...','TÃ¬m ra');
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(23, 'Definition', 'Cá»¥m Ä‘á»™ng tá»« gá»“m Äá»™ng tá»« + Giá»›i tá»«/Tráº¡ng tá»«, mang nghÄ©a khÃ¡c vá»›i Ä‘á»™ng tá»« gá»‘c. (Look = NhÃ¬n, Look after = ChÄƒm sÃ³c).'),
(23, 'Separable vs Inseparable', 'Má»™t sá»‘ cá»¥m cÃ³ thá»ƒ tÃ¡ch rá»i (Turn the light on / Turn on the light). Má»™t sá»‘ khÃ´ng thá»ƒ tÃ¡ch (Look after him).');
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (23, 23, 'Lost Key', 'audio/c23.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(23, 'A', 'What are you looking for?', 'Báº¡n Ä‘ang tÃ¬m cÃ¡i gÃ¬ tháº¿?'),
(23, 'B', 'I am looking for my keys. I can''t find out where they are.', 'TÃ´i Ä‘ang tÃ¬m chÃ¬a khÃ³a. TÃ´i khÃ´ng tÃ¬m ra chÃºng á»Ÿ Ä‘Ã¢u.');

-- --- BÃ€I 24: THÃ€NH NGá»® (IDIOMS) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
(24, 'Piece of cake', '...','Dá»… á»£t'), (24, 'Break a leg', '...','ChÃºc may máº¯n'), (24, 'Under the weather', '...','Cáº£m tháº¥y khÃ´ng khá»e'),
(24, 'Cost an arm and a leg', '...','Ráº¥t Ä‘áº¯t Ä‘á»'), (24, 'Once in a blue moon', '...','Hiáº¿m khi'), (24, 'Spill the beans', '...','Tiáº¿t lá»™ bÃ­ máº­t'),
(24, 'Hit the sack', '...','Äi ngá»§'), (24, 'See eye to eye', '...','Äá»“ng quan Ä‘iá»ƒm'), (24, 'Let the cat out of the bag', '...','Lá»™ bÃ­ máº­t'), (24, 'Feeling blue', '...','Cáº£m tháº¥y buá»“n');
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(24, 'Usage', 'ThÃ nh ngá»¯ khÃ´ng thá»ƒ dá»‹ch nghÄ©a Ä‘en tá»«ng tá»« (Piece of cake = BÃ¡nh ngá»t -> NghÄ©a bÃ³ng: Dá»… dÃ ng). DÃ¹ng thÃ nh ngá»¯ giÃºp tiáº¿ng Anh tá»± nhiÃªn hÆ¡n.'),
(24, 'Context', 'ThÆ°á»ng dÃ¹ng trong vÄƒn nÃ³i (Speaking) thÃ¢n máº­t.');
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (24, 24, 'Exam Day', 'audio/c24.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(24, 'A', 'The exam was a piece of cake.', 'BÃ i thi dá»… á»£t.'),
(24, 'B', 'Really? I was feeling blue because I thought I failed.', 'Tháº­t Ã¡? TÃ´i Ä‘ang buá»“n thiu vÃ¬ tÆ°á»Ÿng trÆ°á»£t.');

-- --- BÃ€I 25: COLLOCATIONS (Cá»¤M Tá»ª Cá» Äá»ŠNH) ---
INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
(25, 'Make a decision', '...','Ra quyáº¿t Ä‘á»‹nh'), (25, 'Do a favor', '...','GiÃºp Ä‘á»¡'), (25, 'Pay attention', '...','ChÃº Ã½'),
(25, 'Take a break', '...','Nghá»‰ giáº£i lao'), (25, 'Catch a cold', '...','Bá»‹ cáº£m láº¡nh'), (25, 'Keep a secret', '...','Giá»¯ bÃ­ máº­t'),
(25, 'Save time', '...','Tiáº¿t kiá»‡m thá»i gian'), (25, 'Waste money', '...','LÃ£ng phÃ­ tiá»n'), (25, 'Have fun', '...','Vui váº»'), (25, 'Make an effort', '...','Ná»— lá»±c');
INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
(25, 'Make vs Do', 'Make: Táº¡o ra cÃ¡i má»›i (Make a cake, Make a mistake). Do: HÃ nh Ä‘á»™ng, cÃ´ng viá»‡c (Do homework, Do exercise).'),
(25, 'Common Collocations', 'CÃ¡c tá»« Ä‘i chung vá»›i nhau theo thÃ³i quen báº£n xá»©: Pay attention (khÃ´ng dÃ¹ng Give attention), Fast food (khÃ´ng dÃ¹ng Quick food).');
INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (25, 25, 'Advice', 'audio/c25.mp3');
INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
(25, 'A', 'Please pay attention to what I say.', 'LÃ m Æ¡n chÃº Ã½ nhá»¯ng gÃ¬ tÃ´i nÃ³i.'),
(25, 'B', 'Okay. Can you do me a favor?', 'Ok. Báº¡n giÃºp tÃ´i má»™t viá»‡c Ä‘Æ°á»£c khÃ´ng?');

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;
-- XÃ³a dá»¯ liá»‡u cÅ© Ä‘á»ƒ náº¡p má»›i cho sáº¡ch
TRUNCATE TABLE answer_options;
TRUNCATE TABLE questions;
TRUNCATE TABLE tests; 
-- (Náº¿u muá»‘n giá»¯ bÃ i há»c thÃ¬ KHÃ”NG truncate lessons/vocabularies)
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- KHá»žI Táº O 15 BÃ€I KIá»‚M TRA
-- ============================================================
INSERT INTO tests (id, name, level, audio_url) VALUES 
(1, 'Test 1: Basic Grammar (Easy)', 1, 'audio/t1.mp3'),
(2, 'Test 2: Tenses Review (Easy)', 1, 'audio/t2.mp3'),
(3, 'Test 3: Nouns & Pronouns (Easy)', 1, 'audio/t3.mp3'),
(4, 'Test 4: Adjectives (Easy)', 1, 'audio/t4.mp3'),
(5, 'Test 5: Vocabulary Check (Easy)', 1, 'audio/t5.mp3'),
(6, 'Test 6: Passive & Future (Medium)', 2, 'audio/t6.mp3'),
(7, 'Test 7: Conditionals (Medium)', 2, 'audio/t7.mp3'),
(8, 'Test 8: Reported Speech (Medium)', 2, 'audio/t8.mp3'),
(9, 'Test 9: Relative Clauses (Medium)', 2, 'audio/t9.mp3'),
(10, 'Test 10: Mixed Grammar (Medium)', 2, 'audio/t10.mp3'),
(11, 'Test 11: Advanced Structure (Hard)', 3, 'audio/t11.mp3'),
(12, 'Test 12: Inversion & Emphasis (Hard)', 3, 'audio/t12.mp3'),
(13, 'Test 13: Idioms & Phrasal Verbs (Hard)', 3, 'audio/t13.mp3'),
(14, 'Test 14: Complex Clauses (Hard)', 3, 'audio/t14.mp3'),
(15, 'Test 15: Proficiency Final (Hard)', 3, 'audio/t15.mp3');

-- ============================================================
-- Ná»˜I DUNG TEST 1 (EASY) - NGá»® PHÃP CÆ  Báº¢N
-- ============================================================
-- Q1: Single Choice
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (1, 1, 'I ___ a student.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (1, 'am', 1), (1, 'is', 0), (1, 'are', 0);

-- Q2: True/False
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (2, 1, '"Apple" is a noun.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (2, 'True', 1), (2, 'False', 0);

-- Q3: Arrange Sentence
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (3, 1, 'Arrange: name / My / John / is', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (3, 'My', 1), (3, 'name', 1), (3, 'is', 1), (3, 'John', 1);

-- Q4: Multiple Choice (Chá»n 2 Ä‘Ã¡p Ã¡n Ä‘Ãºng)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (4, 1, 'Select TWO vowels (nguyÃªn Ã¢m):', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (4, 'A', 1), (4, 'B', 0), (4, 'E', 1), (4, 'Z', 0);

-- Q5: Fill in Blank
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (5, 1, 'She ___ (go) to school everyday.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (5, 'goes', 1);

-- Q6-Q10: Single Choice
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(6, 1, 'Which word is a verb?', 'SINGLE_CHOICE'),
(7, 1, 'He ___ not like pizza.', 'SINGLE_CHOICE'),
(8, 1, 'They ___ playing soccer now.', 'SINGLE_CHOICE'),
(9, 1, 'Choose the plural of "Child":', 'SINGLE_CHOICE'),
(10, 1, 'Is she beautiful? Yes, ___ is.', 'SINGLE_CHOICE');

INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(6, 'Run', 1), (6, 'Red', 0), (6, 'Big', 0),
(7, 'do', 0), (7, 'does', 1), (7, 'is', 0),
(8, 'is', 0), (8, 'are', 1), (8, 'am', 0),
(9, 'Childs', 0), (9, 'Children', 1), (9, 'Childes', 0),
(10, 'he', 0), (10, 'she', 1), (10, 'it', 0);

-- ============================================================
-- Ná»˜I DUNG TEST 6 (MEDIUM) - Bá»Š Äá»˜NG & TÆ¯Æ NG LAI
-- ============================================================
-- Q51: Arrange Sentence (Bá»‹ Ä‘á»™ng)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (51, 6, 'Arrange: car / washed / The / was / dad / by', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(51, 'The', 1), (51, 'car', 1), (51, 'was', 1), (51, 'washed', 1), (51, 'by', 1), (51, 'dad', 1);

-- Q52: Single Choice (Will vs Going to)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (52, 6, 'Look at the clouds! It ___ rain.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (52, 'is going to', 1), (52, 'will', 0), (52, 'shall', 0);

-- Q53: True/False
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (53, 6, '"I will help you" is a prediction.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (53, 'True', 0), (53, 'False', 1); -- NÃ³ lÃ  lá»i há»©a/quyáº¿t Ä‘á»‹nh tá»©c thÃ¬

-- Q54: Multiple Choice (Chá»n cÃ¢u Ä‘Ãºng ngá»¯ phÃ¡p)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (54, 6, 'Select ALL correct passive sentences:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(54, 'The cake was eaten.', 1), 
(54, 'The cake eaten was.', 0), 
(54, 'The letter is written by John.', 1);

-- Q55: Fill in Blank
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (55, 6, 'Passive: The house ___ (build) in 1990.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (55, 'was built', 1);

-- Q56-60: Single Choice
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(56, 6, 'This problem must ___ solved immediately.', 'SINGLE_CHOICE'),
(57, 6, 'I promise I ___ tell anyone.', 'SINGLE_CHOICE'),
(58, 6, 'Next year, I ___ 20 years old.', 'SINGLE_CHOICE'),
(59, 6, 'Active: "Someone stole my bag." -> Passive: "My bag ___."', 'SINGLE_CHOICE'),
(60, 6, 'Choose the correct form: "The room is ___ every day."', 'SINGLE_CHOICE');

INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(56, 'be', 1), (56, 'been', 0), (56, 'being', 0),
(57, 'won''t', 1), (57, 'don''t', 0), (57, 'not', 0),
(58, 'will be', 1), (58, 'am going to be', 0), (58, 'am', 0),
(59, 'was stolen', 1), (59, 'is stolen', 0), (59, 'stole', 0),
(60, 'cleaned', 1), (60, 'clean', 0), (60, 'cleaning', 0);

-- ============================================================
-- Ná»˜I DUNG TEST 11 (HARD) - ADVANCED STRUCTURE
-- ============================================================
-- Q101: Inversion (Äáº£o ngá»¯ - Fill in blank)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (101, 11, 'Never ___ (I / see) such a beautiful bird.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (101, 'have I seen', 1);

-- Q102: Single Choice (Idioms)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (102, 11, 'The exam was a piece of ___. (Very easy)', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (102, 'cake', 1), (102, 'candy', 0), (102, 'pie', 0), (102, 'pizza', 0);

-- Q103: Multiple Choice (Phrasal Verbs - Chá»n 2 nghÄ©a Ä‘Ãºng)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (103, 11, 'Which words can replace "GIVE UP"?', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(103, 'Stop doing something', 1), 
(103, 'Quit', 1), 
(103, 'Continue', 0), 
(103, 'Start', 0);

-- Q104: Arrange Sentence (Conditional Type 3 - Äáº£o ngá»¯)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (104, 11, 'Arrange: known / Had / I / would / come / I / have', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(104, 'Had', 1), (104, 'I', 1), (104, 'known', 1), (104, 'I', 1), (104, 'would', 1), (104, 'have', 1), (104, 'come', 1);

-- Q105: Single Choice (Relative Clause - Advanced)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (105, 11, 'The man, ___ I spoke to, is my boss.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (105, 'whom', 1), (105, 'who', 0), (105, 'which', 0), (105, 'that', 0); -- Whom chuáº©n ngá»¯ phÃ¡p trong non-defining

-- Q106-110: Mixed Advanced
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(106, 11, 'No sooner had I arrived ___ the phone rang.', 'SINGLE_CHOICE'),
(107, 11, 'I wish I ___ (know) the answer yesterday.', 'SINGLE_CHOICE'),
(108, 11, 'It is high time we ___ home.', 'SINGLE_CHOICE'),
(109, 11, 'Neither the teacher nor the students ___ aware of the fire.', 'SINGLE_CHOICE'),
(110, 11, 'Select the correct collocation: "___ an effort"', 'SINGLE_CHOICE');

INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(106, 'than', 1), (106, 'when', 0), (106, 'then', 0),
(107, 'had known', 1), (107, 'knew', 0), (107, 'know', 0),
(108, 'went', 1), (108, 'go', 0), (108, 'gone', 0),
(109, 'were', 1), (109, 'was', 0), (109, 'is', 0),
(110, 'Make', 1), (110, 'Do', 0), (110, 'Create', 0);

-- ============================================================
-- Ná»˜I DUNG TEST 15 (HARD) - FINAL PROFICIENCY
-- ============================================================
-- Q141: Fill in blank (Cleft Sentence)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (141, 15, 'It was Tom ___ broke the window.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (141, 'who', 1);

-- Q142: Single Choice (Advanced Vocab)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (142, 15, 'His explanation was completely ___. (Unbelievable)', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (142, 'implausible', 1), (142, 'impossible', 0), (142, 'imperfect', 0);

-- Q143: Multiple Choice (Synonyms)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (143, 15, 'Select synonyms for "IMPORTANT":', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(143, 'Crucial', 1), 
(143, 'Essential', 1), 
(143, 'Trivial', 0), 
(143, 'Minor', 0);

-- Q144: Arrange Sentence (Inversion with 'Not only')
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (144, 15, 'Arrange: he / Not / play / only / does / piano / well', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(144, 'Not', 1), (144, 'only', 1), (144, 'does', 1), (144, 'he', 1), (144, 'play', 1), (144, 'piano', 1), (144, 'well', 1);

-- Q145: Single Choice (Tag Question)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES (145, 15, 'Let''s go for a walk, ___?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (145, 'shall we', 1), (145, 'will we', 0), (145, 'don''t we', 0);

-- Q146-150: Final Mix
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(146, 15, 'Hardly had I slept when the phone ___.', 'SINGLE_CHOICE'),
(147, 15, 'He suggested ___ for a walk.', 'SINGLE_CHOICE'),
(148, 15, 'Despite ___ tired, he kept working.', 'SINGLE_CHOICE'),
(149, 15, 'I would rather you ___ smoke here.', 'SINGLE_CHOICE'),
(150, 15, 'By the time you arrive, I ___ finished.', 'SINGLE_CHOICE');

INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(146, 'rang', 1), (146, 'ring', 0), (146, 'rung', 0),
(147, 'going', 1), (147, 'to go', 0), (147, 'go', 0),
(148, 'being', 1), (148, 'be', 0), (148, 'was', 0),
(149, 'didn''t', 1), (149, 'don''t', 0), (149, 'not', 0),
(150, 'will have', 1), (150, 'will', 0), (150, 'have', 0);

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 2 (Náº¿u chÆ°a cÃ³ trong báº£ng tests)
-- ============================================================
-- LÆ°u Ã½: Náº¿u báº¡n Ä‘Ã£ cháº¡y lá»‡nh táº¡o Tests trÆ°á»›c Ä‘Ã³ rá»“i thÃ¬ dÃ²ng nÃ y cÃ³ thá»ƒ bÃ¡o trÃ¹ng ID, 
-- nhÆ°ng khÃ´ng sao, MySQL sáº½ bá» qua hoáº·c báº¡n cÃ³ thá»ƒ xÃ³a dÃ²ng INSERT INTO tests nÃ y Ä‘i.
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(2, 'Test 2: Tenses Review (Easy)', 1, 'audio/test2.mp3');

-- ============================================================
-- XÃ“A CÃ‚U Há»ŽI CÅ¨ Cá»¦A TEST 2 (Äá»‚ TRÃNH TRÃ™NG Láº¶P)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 11 AND 20;
DELETE FROM questions WHERE id BETWEEN 11 AND 20;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 2 (ID 11 -> 20)
-- ============================================================

-- CÃ¢u 11: Hiá»‡n táº¡i tiáº¿p diá»…n (Dáº¥u hiá»‡u "Look!")
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(11, 2, 'Look! The bus ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(11, 'come', 0), 
(11, 'is coming', 1), 
(11, 'came', 0);

-- CÃ¢u 12: QuÃ¡ khá»© Ä‘Æ¡n (To Be - born)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(12, 2, 'I ___ born in 2000.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(12, 'was', 1), 
(12, 'were', 0), 
(12, 'am', 0);

-- CÃ¢u 13: Äiá»n tá»« (QuÃ¡ khá»© Ä‘Æ¡n phá»§ Ä‘á»‹nh)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(13, 2, 'She ___ (not/go) to school yesterday.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(13, 'did not go', 1);

-- CÃ¢u 14: Hiá»‡n táº¡i Ä‘Æ¡n (ThÃ³i quen - every summer)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(14, 2, 'We ___ to the beach every summer.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(14, 'go', 1), 
(14, 'going', 0), 
(14, 'went', 0);

-- CÃ¢u 15: Sáº¯p xáº¿p cÃ¢u (Hiá»‡n táº¡i tiáº¿p diá»…n)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(15, 2, 'Arrange: playing / They / now / soccer / are', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(15, 'They', 1), 
(15, 'are', 1), 
(15, 'playing', 1), 
(15, 'soccer', 1), 
(15, 'now', 1);

-- CÃ¢u 16: ÄÃºng/Sai (Ngá»¯ phÃ¡p sai: "goed")
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(16, 2, 'True or False: "I goed to the cinema" is correct.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(16, 'True', 0), 
(16, 'False', 1);

-- CÃ¢u 17: Hiá»‡n táº¡i tiáº¿p diá»…n (at the moment)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(17, 2, 'He ___ his homework at the moment.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(17, 'is doing', 1), 
(17, 'does', 0), 
(17, 'did', 0);

-- CÃ¢u 18: CÃ¢u há»i QuÃ¡ khá»© Ä‘Æ¡n (When did...)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(18, 2, 'When ___ you buy this car?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(18, 'did', 1), 
(18, 'do', 0), 
(18, 'were', 0);

-- CÃ¢u 19: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Dáº¥u hiá»‡u thÃ¬ QuÃ¡ khá»©)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(19, 2, 'Select TWO signal words for Past Simple:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(19, 'Yesterday', 1), 
(19, 'Now', 0), 
(19, 'Ago', 1), 
(19, 'Tomorrow', 0);

-- CÃ¢u 20: QuÃ¡ khá»© Ä‘Æ¡n (Äá»™ng tá»« to be sá»‘ nhiá»u)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(20, 2, 'Where ___ you and Tom last night?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(20, 'was', 0), 
(20, 'were', 1), 
(20, 'are', 0);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 3 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(3, 'Test 3: Nouns & Pronouns (Easy)', 1, 'audio/test3.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 3 (ID 21-30)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 21 AND 30;
DELETE FROM questions WHERE id BETWEEN 21 AND 30;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 3 (ID 21 -> 30)
-- ============================================================

-- CÃ¢u 21: Danh tá»« sá»‘ nhiá»u báº¥t quy táº¯c (Person -> People)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(21, 3, 'There are five ___ in the room.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(21, 'person', 0), 
(21, 'people', 1), 
(21, 'persons', 0);

-- CÃ¢u 22: Äáº¡i tá»« sá»Ÿ há»¯u (Mine)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(22, 3, 'This book belongs to me. It is ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(22, 'my', 0), 
(22, 'mine', 1), 
(22, 'me', 0);

-- CÃ¢u 23: Äáº¡i tá»« pháº£n thÃ¢n (Herself)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(23, 3, 'She looked at ___ in the mirror.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(23, 'herself', 1), 
(23, 'himself', 0), 
(23, 'her', 0);

-- CÃ¢u 24: Tá»« Ä‘á»ƒ há»i (What name)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(24, 3, '___ is your name?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(24, 'What', 1), 
(24, 'Who', 0), 
(24, 'Which', 0);

-- CÃ¢u 25: Sáº¯p xáº¿p cÃ¢u (Sá»Ÿ há»¯u cÃ¡ch)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(25, 3, 'Arrange: car / This / my / father''s / is', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(25, 'This', 1), 
(25, 'is', 1), 
(25, 'my', 1), 
(25, 'father''s', 1), 
(25, 'car', 1);

-- CÃ¢u 26: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Danh tá»« khÃ´ng Ä‘áº¿m Ä‘Æ°á»£c)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(26, 3, 'Select TWO Uncountable Nouns:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(26, 'Water', 1), 
(26, 'Apple', 0), 
(26, 'Information', 1), 
(26, 'Table', 0);

-- CÃ¢u 27: LÆ°á»£ng tá»« (Any trong cÃ¢u phá»§ Ä‘á»‹nh)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(27, 3, 'I don''t have ___ money.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(27, 'any', 1), 
(27, 'some', 0), 
(27, 'many', 0);

-- CÃ¢u 28: LiÃªn tá»« Ä‘Ã´i (Both...and)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(28, 3, '___ Tom and Jerry are friends.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(28, 'Both', 1), 
(28, 'Neither', 0), 
(28, 'Either', 0);

-- CÃ¢u 29: Äiá»n tá»« (TÃ­nh tá»« sá»Ÿ há»¯u - Your)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(29, 3, 'Is this ___ (you) pen?', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(29, 'your', 1);

-- CÃ¢u 30: ÄÃºng/Sai (ChÃ­nh táº£ sá»‘ nhiá»u)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(30, 3, 'True or False: "Childs" is the plural of "Child".', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(30, 'True', 0), 
(30, 'False', 1);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 4 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(4, 'Test 4: Adjectives & Comparisons (Easy)', 1, 'audio/test4.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 4 (ID 31-40)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 31 AND 40;
DELETE FROM questions WHERE id BETWEEN 31 AND 40;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 4 (ID 31 -> 40)
-- ============================================================

-- CÃ¢u 31: Tráº¡ng tá»« báº¥t quy táº¯c (Fast -> Fast)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(31, 4, 'He runs very ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(31, 'fast', 1), 
(31, 'fastly', 0), 
(31, 'fastness', 0);

-- CÃ¢u 32: So sÃ¡nh hÆ¡n báº¥t quy táº¯c (Good -> Better)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(32, 4, 'This movie is ___ than the other one.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(32, 'good', 0), 
(32, 'better', 1), 
(32, 'best', 0);

-- CÃ¢u 33: So sÃ¡nh nháº¥t (TÃ­nh tá»« dÃ i)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(33, 4, 'She is the ___ girl in the class.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(33, 'beautiful', 0), 
(33, 'more beautiful', 0), 
(33, 'most beautiful', 1);

-- CÃ¢u 34: Äiá»n tá»« (TÃ­nh tá»« Ä‘uÃ´i -ed chá»‰ cáº£m xÃºc)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(34, 4, 'I am ___ (tired) because I worked all day.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(34, 'tired', 1);

-- CÃ¢u 35: Sáº¯p xáº¿p cÃ¢u (Tráº­t tá»± tÃ­nh tá»«: Ã kiáº¿n -> MÃ u sáº¯c)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(35, 4, 'Arrange: beautiful / has / She / eyes / blue', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(35, 'She', 1), 
(35, 'has', 1), 
(35, 'beautiful', 1), 
(35, 'blue', 1), 
(35, 'eyes', 1);

-- CÃ¢u 36: Tráº¡ng tá»« chá»‰ cÃ¡ch thá»©c (Good -> Well)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(36, 4, 'He speaks English ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(36, 'good', 0), 
(36, 'well', 1), 
(36, 'goodly', 0);

-- CÃ¢u 37: ÄÃºng/Sai (Ngá»¯ phÃ¡p so sÃ¡nh sai)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(37, 4, 'True or False: "He is more fast than me" is correct.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(37, 'True', 0), 
(37, 'False', 1);

-- CÃ¢u 38: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Tá»« Ä‘á»“ng nghÄ©a - Happy)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(38, 4, 'Select TWO synonyms for "Happy":', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(38, 'Glad', 1), 
(38, 'Sad', 0), 
(38, 'Joyful', 1), 
(38, 'Angry', 0);

-- CÃ¢u 39: Tráº¡ng tá»« bá»• nghÄ©a cho tÃ­nh tá»«
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(39, 4, 'The test was ___ easy.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(39, 'surprise', 0), 
(39, 'surprisingly', 1), 
(39, 'surprising', 0);

-- CÃ¢u 40: So sÃ¡nh hÆ¡n (TÃ­nh tá»« dÃ i - Expensive)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(40, 4, 'Gold is ___ expensive than silver.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(40, 'more', 1), 
(40, 'much', 0), 
(40, 'many', 0);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 5 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(5, 'Test 5: Vocabulary Check (Easy)', 1, 'audio/test5.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 5 (ID 41-50)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 41 AND 50;
DELETE FROM questions WHERE id BETWEEN 41 AND 50;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 5 (ID 41 -> 50)
-- ============================================================

-- CÃ¢u 41: TrÃ¡i nghÄ©a (Hot)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(41, 5, 'Opposite of "Hot"?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(41, 'Cold', 1), 
(41, 'Warm', 0), 
(41, 'Cool', 0);

-- CÃ¢u 42: Tá»« vá»±ng nghá» nghiá»‡p (Hospital)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(42, 5, 'A ___ works in a hospital.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(42, 'Teacher', 0), 
(42, 'Doctor', 1), 
(42, 'Farmer', 0);

-- CÃ¢u 43: Tá»« vá»±ng mÃ u sáº¯c (Banana)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(43, 5, 'Which color is a banana?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(43, 'Red', 0), 
(43, 'Yellow', 1), 
(43, 'Blue', 0);

-- CÃ¢u 44: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Äá»™ng váº­t)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(44, 5, 'Select TWO animals:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(44, 'Cat', 1), 
(44, 'Table', 0), 
(44, 'Dog', 1), 
(44, 'Car', 0);

-- CÃ¢u 45: Tá»« vá»±ng thá»i gian (Breakfast)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(45, 5, 'I eat breakfast in the ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(45, 'morning', 1), 
(45, 'evening', 0), 
(45, 'night', 0);

-- CÃ¢u 46: Dá»‹ch thuáº­t (Gia Ä‘Ã¬nh)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(46, 5, 'Translate: "Gia Ä‘Ã¬nh"', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(46, 'Family', 1), 
(46, 'Friend', 0), 
(46, 'School', 0);

-- CÃ¢u 47: Sáº¯p xáº¿p cÃ¢u (Want to drink)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(47, 5, 'Arrange: drink / I / water / to / want', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(47, 'I', 1), 
(47, 'want', 1), 
(47, 'to', 1), 
(47, 'drink', 1), 
(47, 'water', 1);

-- CÃ¢u 48: Tá»« vá»±ng gia Ä‘Ã¬nh (Aunt)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(48, 5, 'My mother''s sister is my ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(48, 'Uncle', 0), 
(48, 'Aunt', 1), 
(48, 'Cousin', 0);

-- CÃ¢u 49: Tá»« vá»±ng bá»™ pháº­n cÆ¡ thá»ƒ (Ears)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(49, 5, 'We use "ears" to ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(49, 'see', 0), 
(49, 'hear', 1), 
(49, 'touch', 0);

-- CÃ¢u 50: ÄÃºng/Sai (Kiáº¿n thá»©c chung)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(50, 5, 'True or False: "Sunday" is a month.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(50, 'True', 0), 
(50, 'False', 1);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 5 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(5, 'Test 5: Vocabulary Check (Easy)', 1, 'audio/test5.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 5 (ID 41-50)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 41 AND 50;
DELETE FROM questions WHERE id BETWEEN 41 AND 50;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 5 (ID 41 -> 50)
-- ============================================================

-- CÃ¢u 41: TrÃ¡i nghÄ©a (Hot)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(41, 5, 'Opposite of "Hot"?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(41, 'Cold', 1), 
(41, 'Warm', 0), 
(41, 'Cool', 0);

-- CÃ¢u 42: Tá»« vá»±ng nghá» nghiá»‡p (Hospital)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(42, 5, 'A ___ works in a hospital.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(42, 'Teacher', 0), 
(42, 'Doctor', 1), 
(42, 'Farmer', 0);

-- CÃ¢u 43: Tá»« vá»±ng mÃ u sáº¯c (Banana)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(43, 5, 'Which color is a banana?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(43, 'Red', 0), 
(43, 'Yellow', 1), 
(43, 'Blue', 0);

-- CÃ¢u 44: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Äá»™ng váº­t)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(44, 5, 'Select TWO animals:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(44, 'Cat', 1), 
(44, 'Table', 0), 
(44, 'Dog', 1), 
(44, 'Car', 0);

-- CÃ¢u 45: Tá»« vá»±ng thá»i gian (Breakfast)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(45, 5, 'I eat breakfast in the ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(45, 'morning', 1), 
(45, 'evening', 0), 
(45, 'night', 0);

-- CÃ¢u 46: Dá»‹ch thuáº­t (Gia Ä‘Ã¬nh)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(46, 5, 'Translate: "Gia Ä‘Ã¬nh"', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(46, 'Family', 1), 
(46, 'Friend', 0), 
(46, 'School', 0);

-- CÃ¢u 47: Sáº¯p xáº¿p cÃ¢u (Want to drink)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(47, 5, 'Arrange: drink / I / water / to / want', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(47, 'I', 1), 
(47, 'want', 1), 
(47, 'to', 1), 
(47, 'drink', 1), 
(47, 'water', 1);

-- CÃ¢u 48: Tá»« vá»±ng gia Ä‘Ã¬nh (Aunt)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(48, 5, 'My mother''s sister is my ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(48, 'Uncle', 0), 
(48, 'Aunt', 1), 
(48, 'Cousin', 0);

-- CÃ¢u 49: Tá»« vá»±ng bá»™ pháº­n cÆ¡ thá»ƒ (Ears)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(49, 5, 'We use "ears" to ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(49, 'see', 0), 
(49, 'hear', 1), 
(49, 'touch', 0);

-- CÃ¢u 50: ÄÃºng/Sai (Kiáº¿n thá»©c chung)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(50, 5, 'True or False: "Sunday" is a month.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(50, 'True', 0), 
(50, 'False', 1);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 7 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(7, 'Test 7: Conditionals (Medium)', 2, 'audio/test7.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 7 (ID 61-70)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 61 AND 70;
DELETE FROM questions WHERE id BETWEEN 61 AND 70;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 7 (ID 61 -> 70)
-- ============================================================

-- CÃ¢u 61: Äiá»u kiá»‡n loáº¡i 1 (Will)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(61, 7, 'If it rains, I ___ stay home.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(61, 'will', 1), 
(61, 'would', 0), 
(61, 'had', 0);

-- CÃ¢u 62: Äiá»u kiá»‡n loáº¡i 2 (If I were you)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(62, 7, 'If I were you, I ___ buy that car.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(62, 'will', 0), 
(62, 'would', 1), 
(62, 'am', 0);

-- CÃ¢u 63: ÄÃºng/Sai (LÃ½ thuyáº¿t loáº¡i 2)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(63, 7, 'True or False: Type 2 conditional describes real situations in the present.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(63, 'True', 0), 
(63, 'False', 1); -- Sai, loáº¡i 2 lÃ  khÃ´ng cÃ³ tháº­t (unreal)

-- CÃ¢u 64: Cáº¥u trÃºc Unless (Trá»« khi)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(64, 7, 'Unless you hurry, you ___ miss the bus.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(64, 'will', 1), 
(64, 'would', 0), 
(64, 'won''t', 0);

-- CÃ¢u 65: Sáº¯p xáº¿p cÃ¢u (Loáº¡i 2 - If I were rich)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(65, 7, 'Arrange: rich / If / I / were / travel / would / I', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(65, 'If', 1), 
(65, 'I', 1), 
(65, 'were', 1), 
(65, 'rich', 1), 
(65, 'I', 1), 
(65, 'would', 1), 
(65, 'travel', 1);

-- CÃ¢u 66: Äiá»u kiá»‡n loáº¡i 0 (Sá»± tháº­t hiá»ƒn nhiÃªn)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(66, 7, 'If you mix red and blue, you ___ purple.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(66, 'get', 1), 
(66, 'will get', 0), 
(66, 'got', 0);

-- CÃ¢u 67: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (CÃ¢u Ä‘Ãºng ngá»¯ phÃ¡p)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(67, 7, 'Select TWO correct conditional sentences:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(67, 'If I go, I will buy it.', 1),       -- Loáº¡i 1 Ä‘Ãºng
(67, 'If I go, I would buy it.', 0),      -- Sai
(67, 'If I went, I would buy it.', 1),    -- Loáº¡i 2 Ä‘Ãºng
(67, 'If I went, I will buy it.', 0);     -- Sai

-- CÃ¢u 68: Äiá»n tá»« (Chia Ä‘á»™ng tá»« loáº¡i 2)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(68, 7, 'If she ___ (study) harder, she would pass the exam.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(68, 'studied', 1);

-- CÃ¢u 69: Äiá»u kiá»‡n loáº¡i 2 (Äá»™ng tá»« báº¥t quy táº¯c See -> Saw)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(69, 7, 'What would you do if you ___ a ghost?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(69, 'see', 0), 
(69, 'saw', 1), 
(69, 'seen', 0);

-- CÃ¢u 70: Äiá»u kiá»‡n loáº¡i 1 (Váº¿ If chia hiá»‡n táº¡i Ä‘Æ¡n)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(70, 7, 'I will call you if he ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(70, 'comes', 1), 
(70, 'will come', 0), 
(70, 'came', 0);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 8 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(8, 'Test 8: Reported Speech (Medium)', 2, 'audio/test8.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 8 (ID 71-80)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 71 AND 80;
DELETE FROM questions WHERE id BETWEEN 71 AND 80;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 8 (ID 71 -> 80)
-- ============================================================

-- CÃ¢u 71: LÃ¹i thÃ¬ (Hiá»‡n táº¡i Ä‘Æ¡n -> QuÃ¡ khá»© Ä‘Æ¡n)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(71, 8, 'He said: "I am tired." -> He said he ___ tired.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(71, 'was', 1), 
(71, 'is', 0), 
(71, 'were', 0);

-- CÃ¢u 72: CÃ¢u má»‡nh lá»‡nh (Imperative -> To V)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(72, 8, 'She told me ___ close the door.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(72, 'to', 1), 
(72, 'not', 0), 
(72, 'don''t', 0);

-- CÃ¢u 73: CÃ¢u há»i Yes/No (Will -> Would)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(73, 8, 'Direct: "Will you go?" -> Reported: He asked if I ___ go.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(73, 'would', 1), 
(73, 'will', 0), 
(73, 'did', 0);

-- CÃ¢u 74: ÄÃºng/Sai (Äá»•i tráº¡ng tá»« thá»i gian)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(74, 8, 'True or False: In reported speech, "Tomorrow" becomes "The previous day".', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(74, 'True', 0), 
(74, 'False', 1); -- Sai, pháº£i lÃ  "The following day" hoáº·c "The next day"

-- CÃ¢u 75: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Äá»™ng tá»« tráº§n thuáº­t)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(75, 8, 'Select TWO common reporting verbs:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(75, 'Told', 1), 
(75, 'Talked', 0), 
(75, 'Asked', 1), 
(75, 'Spoke', 0);

-- CÃ¢u 76: Tráº­t tá»± tá»« trong cÃ¢u há»i giÃ¡n tiáº¿p (Wh-question)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(76, 8, 'He asked me where ___.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(76, 'I lived', 1), 
(76, 'did I live', 0), 
(76, 'do I live', 0);

-- CÃ¢u 77: Sáº¯p xáº¿p cÃ¢u (Cáº¥u trÃºc Said that)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(77, 8, 'Arrange: said / She / that / she / happy / was', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(77, 'She', 1), 
(77, 'said', 1), 
(77, 'that', 1), 
(77, 'she', 1), 
(77, 'was', 1), 
(77, 'happy', 1);

-- CÃ¢u 78: LÃ¹i thÃ¬ Modal Verbs (Can -> Could)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(78, 8, 'Direct: "I can swim." -> Reported: He said he ___ swim.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(78, 'could', 1), 
(78, 'can', 0), 
(78, 'able', 0);

-- CÃ¢u 79: Äiá»n tá»« (Tá»« ná»‘i If/Whether)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(79, 8, 'She asked: "Do you like it?" -> She asked ___ I liked it.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(79, 'if', 1); 
-- LÆ°u Ã½: Backend nÃªn cháº¥p nháº­n cáº£ 'whether', nhÆ°ng á»Ÿ Ä‘Ã¢y ta set 1 Ä‘Ã¡p Ã¡n chuáº©n 'if' cho dá»….

-- CÃ¢u 80: PhÃ¢n biá»‡t Say vÃ  Tell
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(80, 8, 'He ___ me that he was busy.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(80, 'told', 1), 
(80, 'said', 0), 
(80, 'asked', 0);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 9 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(9, 'Test 9: Relative Clauses (Medium)', 2, 'audio/test9.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 9 (ID 81-90)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 81 AND 90;
DELETE FROM questions WHERE id BETWEEN 81 AND 90;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 9 (ID 81 -> 90)
-- ============================================================

-- CÃ¢u 81: Äáº¡i tá»« quan há»‡ chá»‰ ngÆ°á»i (Chá»§ ngá»¯)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(81, 9, 'The man ___ called yesterday is here.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(81, 'who', 1), 
(81, 'which', 0), 
(81, 'whose', 0);

-- CÃ¢u 82: Äáº¡i tá»« quan há»‡ chá»‰ váº­t
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(82, 9, 'This is the book ___ I bought.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(82, 'which', 1), 
(82, 'who', 0), 
(82, 'where', 0);

-- CÃ¢u 83: Tráº¡ng tá»« quan há»‡ chá»‰ lÃ½ do
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(83, 9, 'Do you know the reason ___ he left?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(83, 'why', 1), 
(83, 'which', 0), 
(83, 'who', 0);

-- CÃ¢u 84: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Äáº¡i tá»« chá»‰ ngÆ°á»i)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(84, 9, 'Select TWO relative pronouns used for people:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(84, 'Who', 1), 
(84, 'Which', 0), 
(84, 'Whom', 1), 
(84, 'Where', 0);

-- CÃ¢u 85: Äáº¡i tá»« quan há»‡ chá»‰ sá»Ÿ há»¯u (Whose)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(85, 9, 'The boy ___ father is a doctor is my friend.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(85, 'whose', 1), 
(85, 'who', 0), 
(85, 'which', 0);

-- CÃ¢u 86: Sáº¯p xáº¿p cÃ¢u (Má»‡nh Ä‘á» quan há»‡ chá»‰ nÆ¡i chá»‘n)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(86, 9, 'Arrange: house / This / the / is / where / live / I', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(86, 'This', 1), 
(86, 'is', 1), 
(86, 'the', 1), 
(86, 'house', 1), 
(86, 'where', 1), 
(86, 'I', 1), 
(86, 'live', 1);

-- CÃ¢u 87: ÄÃºng/Sai (Quy táº¯c dÃ¹ng "That" trong má»‡nh Ä‘á» khÃ´ng xÃ¡c Ä‘á»‹nh)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(87, 9, 'True or False: We can use "That" after a comma (Non-defining clause).', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(87, 'True', 0), 
(87, 'False', 1); -- Sai, khÃ´ng dÃ¹ng "that" sau dáº¥u pháº©y

-- CÃ¢u 88: Äiá»n tá»« (Sá»Ÿ há»¯u)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(88, 9, 'I met a girl ___ (possessive) name was Sarah.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(88, 'whose', 1);

-- CÃ¢u 89: Äáº¡i tá»« quan há»‡ (Váº­t/NÆ¡i chá»‘n - Cáº§n phÃ¢n biá»‡t)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(89, 9, 'The city ___ we visited was beautiful.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(89, 'which', 1), -- VÃ¬ "visited" tÃ¡c Ä‘á»™ng trá»±c tiáº¿p lÃªn "city" (tÃ¢n ngá»¯), khÃ´ng pháº£i "in the city"
(89, 'where', 0), 
(89, 'who', 0);

-- CÃ¢u 90: Ná»‘i cÃ¢u
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(90, 9, 'Combine: "I saw the dog. The dog bit me." -> "I saw the dog ___ bit me."', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(90, 'which', 1), 
(90, 'who', 0), 
(90, 'it', 0);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 9 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(9, 'Test 9: Relative Clauses (Medium)', 2, 'audio/test9.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 9 (ID 81-90)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 81 AND 90;
DELETE FROM questions WHERE id BETWEEN 81 AND 90;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 9 (ID 81 -> 90)
-- ============================================================

-- CÃ¢u 81: Äáº¡i tá»« quan há»‡ chá»‰ ngÆ°á»i (Chá»§ ngá»¯)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(81, 9, 'The man ___ called yesterday is here.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(81, 'who', 1), 
(81, 'which', 0), 
(81, 'whose', 0);

-- CÃ¢u 82: Äáº¡i tá»« quan há»‡ chá»‰ váº­t
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(82, 9, 'This is the book ___ I bought.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(82, 'which', 1), 
(82, 'who', 0), 
(82, 'where', 0);

-- CÃ¢u 83: Tráº¡ng tá»« quan há»‡ chá»‰ lÃ½ do
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(83, 9, 'Do you know the reason ___ he left?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(83, 'why', 1), 
(83, 'which', 0), 
(83, 'who', 0);

-- CÃ¢u 84: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Äáº¡i tá»« chá»‰ ngÆ°á»i)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(84, 9, 'Select TWO relative pronouns used for people:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(84, 'Who', 1), 
(84, 'Which', 0), 
(84, 'Whom', 1), 
(84, 'Where', 0);

-- CÃ¢u 85: Äáº¡i tá»« quan há»‡ chá»‰ sá»Ÿ há»¯u (Whose)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(85, 9, 'The boy ___ father is a doctor is my friend.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(85, 'whose', 1), 
(85, 'who', 0), 
(85, 'which', 0);

-- CÃ¢u 86: Sáº¯p xáº¿p cÃ¢u (Má»‡nh Ä‘á» quan há»‡ chá»‰ nÆ¡i chá»‘n)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(86, 9, 'Arrange: house / This / the / is / where / live / I', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(86, 'This', 1), 
(86, 'is', 1), 
(86, 'the', 1), 
(86, 'house', 1), 
(86, 'where', 1), 
(86, 'I', 1), 
(86, 'live', 1);

-- CÃ¢u 87: ÄÃºng/Sai (Quy táº¯c dÃ¹ng "That" trong má»‡nh Ä‘á» khÃ´ng xÃ¡c Ä‘á»‹nh)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(87, 9, 'True or False: We can use "That" after a comma (Non-defining clause).', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(87, 'True', 0), 
(87, 'False', 1); -- Sai, khÃ´ng dÃ¹ng "that" sau dáº¥u pháº©y

-- CÃ¢u 88: Äiá»n tá»« (Sá»Ÿ há»¯u)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(88, 9, 'I met a girl ___ (possessive) name was Sarah.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(88, 'whose', 1);

-- CÃ¢u 89: Äáº¡i tá»« quan há»‡ (Váº­t/NÆ¡i chá»‘n - Cáº§n phÃ¢n biá»‡t)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(89, 9, 'The city ___ we visited was beautiful.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(89, 'which', 1), -- VÃ¬ "visited" tÃ¡c Ä‘á»™ng trá»±c tiáº¿p lÃªn "city" (tÃ¢n ngá»¯), khÃ´ng pháº£i "in the city"
(89, 'where', 0), 
(89, 'who', 0);

-- CÃ¢u 90: Ná»‘i cÃ¢u
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(90, 9, 'Combine: "I saw the dog. The dog bit me." -> "I saw the dog ___ bit me."', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(90, 'which', 1), 
(90, 'who', 0), 
(90, 'it', 0); -- Pháº£i cÃ³ dáº¥u cháº¥m pháº©y á»Ÿ Ä‘Ã¢y

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 11 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(11, 'Test 11: Advanced Structure (Hard)', 3, 'audio/test11.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 11 (ID 101-110)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 101 AND 110;
DELETE FROM questions WHERE id BETWEEN 101 AND 110;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 11 (ID 101 -> 110)
-- ============================================================

-- CÃ¢u 101: Äáº£o ngá»¯ vá»›i Never (Fill in blank)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(101, 11, 'Never ___ (I / see) such a beautiful bird.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(101, 'have I seen', 1);

-- CÃ¢u 102: ThÃ nh ngá»¯ (Idiom - Piece of cake)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(102, 11, 'The exam was a piece of ___. (Very easy)', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(102, 'cake', 1), 
(102, 'candy', 0), 
(102, 'pie', 0), 
(102, 'pizza', 0);

-- CÃ¢u 103: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Phrasal Verb - Give up)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(103, 11, 'Select TWO meanings/synonyms for "GIVE UP":', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(103, 'Stop doing something', 1), 
(103, 'Quit', 1), 
(103, 'Continue', 0), 
(103, 'Start', 0);

-- CÃ¢u 104: Sáº¯p xáº¿p cÃ¢u (Äáº£o ngá»¯ cÃ¢u Ä‘iá»u kiá»‡n loáº¡i 3)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(104, 11, 'Arrange: known / Had / I / would / come / I / have', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(104, 'Had', 1), 
(104, 'I', 1), 
(104, 'known', 1), 
(104, 'I', 1), 
(104, 'would', 1), 
(104, 'have', 1), 
(104, 'come', 1);

-- CÃ¢u 105: Má»‡nh Ä‘á» quan há»‡ (Whom - TÃ¢n ngá»¯ chá»‰ ngÆ°á»i)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(105, 11, 'The man, ___ I spoke to, is my boss.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(105, 'whom', 1), 
(105, 'who', 0), 
(105, 'which', 0), 
(105, 'that', 0);

-- CÃ¢u 106: Cáº¥u trÃºc Ä‘áº£o ngá»¯ (No sooner... than)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(106, 11, 'No sooner had I arrived ___ the phone rang.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(106, 'than', 1), 
(106, 'when', 0), 
(106, 'then', 0);

-- CÃ¢u 107: CÃ¢u Æ°á»›c (Wish + QuÃ¡ khá»© hoÃ n thÃ nh)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(107, 11, 'I wish I ___ (know) the answer yesterday.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(107, 'had known', 1), 
(107, 'knew', 0), 
(107, 'know', 0);

-- CÃ¢u 108: Cáº¥u trÃºc giáº£ Ä‘á»‹nh (It's high time + Past Simple)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(108, 11, 'It is high time we ___ home.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(108, 'went', 1), 
(108, 'go', 0), 
(108, 'gone', 0);

-- CÃ¢u 109: Sá»± hÃ²a há»£p chá»§ ngá»¯ (Neither...nor)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(109, 11, 'Neither the teacher nor the students ___ aware of the fire.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(109, 'were', 1), -- Chia theo chá»§ ngá»¯ gáº§n nháº¥t (students - sá»‘ nhiá»u)
(109, 'was', 0), 
(109, 'is', 0);

-- CÃ¢u 110: Collocation (Make an effort)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(110, 11, 'Select the correct collocation: "___ an effort"', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(110, 'Make', 1), 
(110, 'Do', 0), 
(110, 'Create', 0);

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 12 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(12, 'Test 12: Inversion & Emphasis (Hard)', 3, 'audio/test12.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 12 (ID 111-120)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 111 AND 120;
DELETE FROM questions WHERE id BETWEEN 111 AND 120;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 12 (ID 111 -> 120)
-- ============================================================

-- CÃ¢u 111: Äáº£o ngá»¯ vá»›i Rarely (Äiá»n tá»«)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(111, 12, 'Rarely ___ (I / eat) sushi.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(111, 'do I eat', 1);

-- CÃ¢u 112: Äáº£o ngá»¯ vá»›i Little (Biáº¿t Ã­t/khÃ´ng biáº¿t gÃ¬)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(112, 12, '___ did I know the truth about him.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(112, 'Little', 1), 
(112, 'Small', 0), 
(112, 'Few', 0);

-- CÃ¢u 113: Äáº£o ngá»¯ vá»›i Not only (Äáº£o to be)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(113, 12, 'Not only ___ smart, but also kind.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(113, 'is he', 1), 
(113, 'he is', 0), 
(113, 'he be', 0);

-- CÃ¢u 114: Sáº¯p xáº¿p cÃ¢u (On no account - KhÃ´ng Ä‘á»i nÃ o)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(114, 12, 'Arrange: account / On / no / you / leave / should', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(114, 'On', 1), 
(114, 'no', 1), 
(114, 'account', 1), 
(114, 'should', 1), 
(114, 'you', 1), 
(114, 'leave', 1);

-- CÃ¢u 115: CÃ¢u cháº» (Cleft Sentence - It was... that)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(115, 12, 'It was in Paris ___ we met, not London.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(115, 'that', 1), 
(115, 'where', 0), 
(115, 'when', 0);

-- CÃ¢u 116: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Tráº¡ng tá»« phá»§ Ä‘á»‹nh dÃ¹ng Ä‘áº£o ngá»¯)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(116, 12, 'Select TWO negative adverbs used in inversion:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(116, 'Seldom', 1), 
(116, 'Always', 0), 
(116, 'Hardly', 1), 
(116, 'Often', 0);

-- CÃ¢u 117: Äáº£o ngá»¯ giá»›i tá»« chá»‰ nÆ¡i chá»‘n (Here comes...)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(117, 12, '___ comes the bus!', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(117, 'Here', 1), 
(117, 'There', 0), 
(117, 'Where', 0);

-- CÃ¢u 118: Äáº£o ngá»¯ vá»›i Only when
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(118, 12, 'Only when I called her ___ she answer.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(118, 'did', 1), 
(118, 'does', 0), 
(118, 'do', 0);

-- CÃ¢u 119: Äáº£o ngá»¯ vá»›i So... that
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(119, 12, 'So beautiful ___ that everyone looked at her.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(119, 'was she', 1), 
(119, 'she was', 0), 
(119, 'is she', 0);

-- CÃ¢u 120: ÄÃºng/Sai (Äáº£o ngá»¯ vá»›i Ä‘áº¡i tá»«)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(120, 12, 'True or False: "Here comes he" is correct.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(120, 'True', 0), 
(120, 'False', 1); 
-- Giáº£i thÃ­ch: Vá»›i Ä‘áº¡i tá»« (he/she/it), khÃ´ng Ä‘áº£o ngá»¯ Ä‘á»™ng tá»« ra trÆ°á»›c. Pháº£i lÃ  "Here he comes".

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 13 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(13, 'Test 13: Idioms & Phrasal Verbs (Hard)', 3, 'audio/test13.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 13 (ID 121-130)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 121 AND 130;
DELETE FROM questions WHERE id BETWEEN 121 AND 130;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 13 (ID 121 -> 130)
-- ============================================================

-- CÃ¢u 121: Phrasal Verb (Quit -> Give up)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(121, 13, 'He decided to ___ smoking. (Quit)', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(121, 'give up', 1), 
(121, 'give in', 0), 
(121, 'give out', 0);

-- CÃ¢u 122: Phrasal Verb (Cancel -> Call off)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(122, 13, 'The meeting was ___ due to rain. (Cancelled)', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(122, 'called off', 1), 
(122, 'put off', 0), 
(122, 'taken off', 0);

-- CÃ¢u 123: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (Idioms mang nghÄ©a ChÃºc may máº¯n)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(123, 13, 'Select TWO idioms meaning "Good luck":', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(123, 'Break a leg', 1), 
(123, 'Fingers crossed', 1), 
(123, 'Miss the boat', 0), 
(123, 'Cold feet', 0);

-- CÃ¢u 124: Giá»›i tá»« Ä‘i vá»›i Look forward (to)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(124, 13, 'I am looking ___ to the holiday.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(124, 'forward', 1), 
(124, 'for', 0), 
(124, 'after', 0);

-- CÃ¢u 125: Sáº¯p xáº¿p cÃ¢u (ThÃ nh ngá»¯: Spill the beans - Lá»™ bÃ­ máº­t)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(125, 13, 'Arrange: beans / He / the / spilled', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(125, 'He', 1), 
(125, 'spilled', 1), 
(125, 'the', 1), 
(125, 'beans', 1);

-- CÃ¢u 126: Phrasal Verb (ÄÃ³n ai Ä‘Ã³ - Pick up)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(126, 13, 'Can you ___ me up at the airport?', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(126, 'pick', 1), 
(126, 'take', 0), 
(126, 'get', 0);

-- CÃ¢u 127: Äiá»n tá»« (Idiom: Cost an arm and a leg - Ráº¥t Ä‘áº¯t)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(127, 13, 'It costs an ___ and a leg.', 'FILL_IN_BLANK');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(127, 'arm', 1);

-- CÃ¢u 128: Idiom (See eye to eye - Äá»“ng quan Ä‘iá»ƒm)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(128, 13, 'I don''t see ___ to eye with him.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(128, 'eye', 1), 
(128, 'ear', 0), 
(128, 'nose', 0);

-- CÃ¢u 129: Phrasal Verb (Háº¿t sáº¡ch - Run out of)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(129, 13, 'We ran ___ of gas.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(129, 'out', 1), 
(129, 'away', 0), 
(129, 'over', 0);

-- CÃ¢u 130: ÄÃºng/Sai (NghÄ©a cá»§a Break a leg)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(130, 13, 'True or False: "Break a leg" means getting hurt.', 'TRUE_FALSE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(130, 'True', 0), 
(130, 'False', 1); -- Sai, nÃ³ cÃ³ nghÄ©a lÃ  ChÃºc may máº¯n

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Táº O BÃ€I TEST Sá» 14 (Náº¿u chÆ°a cÃ³)
-- ============================================================
INSERT IGNORE INTO tests (id, name, level, audio_url) VALUES 
(14, 'Test 14: Complex Clauses (Hard)', 3, 'audio/test14.mp3');

-- ============================================================
-- XÃ“A Dá»® LIá»†U CÅ¨ Cá»¦A TEST 14 (ID 131-140)
-- ============================================================
DELETE FROM answer_options WHERE question_id BETWEEN 131 AND 140;
DELETE FROM questions WHERE id BETWEEN 131 AND 140;

-- ============================================================
-- Ná»˜I DUNG CÃ‚U Há»ŽI TEST 14 (ID 131 -> 140)
-- ============================================================

-- CÃ¢u 131: RÃºt gá»n má»‡nh Ä‘á» cÃ¹ng chá»§ ngá»¯ (Feeling tired)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(131, 14, '___ tired, he went to bed early.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(131, 'Feeling', 1), 
(131, 'Felt', 0), 
(131, 'To feel', 0);

-- CÃ¢u 132: CÃ¢u giáº£ Ä‘á»‹nh vá»›i Suggest (Suggest + S + (should) V-bare)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(132, 14, 'I suggest that he ___ a doctor immediately.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(132, 'see', 1), 
(132, 'sees', 0), 
(132, 'saw', 0);

-- CÃ¢u 133: Chá»n nhiá»u Ä‘Ã¡p Ã¡n (CÃ¢u giáº£ Ä‘á»‹nh Ä‘Ãºng)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(133, 14, 'Select TWO sentences using correct Subjunctive Mood:', 'MULTIPLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(133, 'I wish I were rich.', 1), 
(133, 'I insist he stay here.', 1), 
(133, 'I wish I am rich.', 0), 
(133, 'It is vital that she goes.', 0); -- Pháº£i lÃ  "go"

-- CÃ¢u 134: PhÃ¢n tá»« hoÃ n thÃ nh (Having + P2)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(134, 14, '___ seen the movie twice, I didn''t want to go again.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(134, 'Having', 1), 
(134, 'Have', 0), 
(134, 'Had', 0);

-- CÃ¢u 135: Sáº¯p xáº¿p cÃ¢u (Äáº£o ngá»¯ Ä‘iá»u kiá»‡n loáº¡i 3)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(135, 14, 'Arrange: known / I / had / truth / the / If', 'ARRANGE_SENTENCE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(135, 'If', 1), 
(135, 'I', 1), 
(135, 'had', 1), 
(135, 'known', 1), 
(135, 'the', 1), 
(135, 'truth', 1);

-- CÃ¢u 136: Cáº¥u trÃºc tÃ­nh tá»« + That + S + V-bare (It is essential)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(136, 14, 'It is essential that she ___ on time.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(136, 'be', 1), 
(136, 'is', 0), 
(136, 'was', 0);

-- CÃ¢u 137: Giá»›i tá»« + V-ing (Despite being)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(137, 14, 'Despite ___ late, he finished the job.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(137, 'being', 1), 
(137, 'be', 0), 
(137, 'is', 0);

-- CÃ¢u 138: LiÃªn tá»« thá»i gian (While vs During)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(138, 14, '___ walking down the street, I met John.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(138, 'While', 1), 
(138, 'During', 0), 
(138, 'Since', 0);

-- CÃ¢u 139: Cáº¥u trÃºc As if/As though (NhÆ° thá»ƒ lÃ  - Unreal)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(139, 14, 'He talks as if he ___ the boss.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(139, 'were', 1), 
(139, 'was', 0), 
(139, 'is', 0);

-- CÃ¢u 140: Cá»¥m tá»« cá»‘ Ä‘á»‹nh (Given the...)
INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
(140, 14, 'Given the ___, we should stop now.', 'SINGLE_CHOICE');
INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
(140, 'situation', 1), 
(140, 'place', 0), 
(140, 'time', 0);

SET FOREIGN_KEY_CHECKS = 1;

