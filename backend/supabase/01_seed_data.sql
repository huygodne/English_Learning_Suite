SET search_path TO app;

    -- ============================================================
    -- BƯỚC 1: XÓA DỮ LIỆU CŨ (Nếu có)
    -- ============================================================
    TRUNCATE TABLE answer_options RESTART IDENTITY CASCADE;
    TRUNCATE TABLE questions RESTART IDENTITY CASCADE;
    TRUNCATE TABLE tests RESTART IDENTITY CASCADE;
    TRUNCATE TABLE sentences RESTART IDENTITY CASCADE;
    TRUNCATE TABLE conversations RESTART IDENTITY CASCADE;
    TRUNCATE TABLE grammars RESTART IDENTITY CASCADE;
    TRUNCATE TABLE vocabularies RESTART IDENTITY CASCADE;
    TRUNCATE TABLE lesson_progress RESTART IDENTITY CASCADE;
    TRUNCATE TABLE test_progress RESTART IDENTITY CASCADE;
    TRUNCATE TABLE vocabulary_progress RESTART IDENTITY CASCADE;
    TRUNCATE TABLE chat_message RESTART IDENTITY CASCADE;
    TRUNCATE TABLE media_assets RESTART IDENTITY CASCADE;
    TRUNCATE TABLE pronunciation_samples RESTART IDENTITY CASCADE;
    TRUNCATE TABLE class_members RESTART IDENTITY CASCADE;
    TRUNCATE TABLE classes RESTART IDENTITY CASCADE;
    TRUNCATE TABLE lessons RESTART IDENTITY CASCADE;
    TRUNCATE TABLE accounts RESTART IDENTITY CASCADE;
    -- ============================================================
    -- BƯỚC 2: TẠO TÀI KHOẢN MẪU
    -- ============================================================
    INSERT INTO accounts (id, username, password, full_name, role, elo_rating, grammar_proficiency, vocab_proficiency, listening_proficiency, email) VALUES
        (1, 'admin', '$2a$10$Qktiagu59ee0qVAUE5O8KOQRDUIyevteKYhr6xcrpyDkTInGK9I/6', 'Administrator', 'ADMIN', 1500, 0.0, 0.0, 0.0, 'admin@gmail.com'),
        (2, 'testuser', '$2a$10$g.jV/nAGUS2yY.4qBNo5fedTfXG9nprb3s1gMCXtE7gdwOBweVjCe', 'Test User', 'USER', 1500, 0.0, 0.0, 0.0, 'testuser@gmail.com');

    -- ============================================================
    -- BƯỚC 3: TẠO 25 BÀI HỌC VỚI ĐẦY ĐỦ TRƯỜNG RECOMMENDATION
    -- ============================================================
    INSERT INTO lessons (id, lesson_number, level, name, audio_url, difficulty_rating, grammar_weight, vocab_weight, listening_weight, is_active, is_private, teacher_id, total_attempts, total_correct_answers) VALUES 
    -- LEVEL 1: TỪ LOẠI & THÌ CƠ BẢN (difficulty: 1100-1220, grammar: 0.4, vocab: 0.4, listening: 0.2)
    (1, 1, 1, 'Nouns & Articles', 'audio/l1.mp3', 1100, 0.4, 0.4, 0.2, TRUE, FALSE, NULL, 0, 0),
    (2, 2, 1, 'Pronouns & Present Simple', 'audio/l2.mp3', 1120, 0.4, 0.4, 0.2, TRUE, FALSE, NULL, 0, 0),
    (3, 3, 1, 'Verbs & Present Continuous', 'audio/l3.mp3', 1140, 0.4, 0.4, 0.2, TRUE, FALSE, NULL, 0, 0),
    (4, 4, 1, 'Adjectives & Comparisons', 'audio/l4.mp3', 1160, 0.4, 0.4, 0.2, TRUE, FALSE, NULL, 0, 0),
    (5, 5, 1, 'Adverbs & Word Order', 'audio/l5.mp3', 1180, 0.4, 0.4, 0.2, TRUE, FALSE, NULL, 0, 0),
    (6, 6, 1, 'Prepositions & Conjunctions', 'audio/l6.mp3', 1200, 0.4, 0.4, 0.2, TRUE, FALSE, NULL, 0, 0),

    -- LEVEL 2: THÌ QUÁ KHỨ, TƯƠNG LAI & CẤU TRÚC CÂU (difficulty: 1300-1450, grammar: 0.35, vocab: 0.35, listening: 0.3)
    (7, 7, 2, 'Past Simple', 'audio/l7.mp3', 1300, 0.35, 0.35, 0.3, TRUE, FALSE, NULL, 0, 0),
    (8, 8, 2, 'Future & Be Going To', 'audio/l8.mp3', 1330, 0.35, 0.35, 0.3, TRUE, FALSE, NULL, 0, 0),
    (9, 9, 2, 'Passive Voice', 'audio/l9.mp3', 1360, 0.35, 0.35, 0.3, TRUE, FALSE, NULL, 0, 0),
    (10, 10, 2, 'Conditional Sentences', 'audio/l10.mp3', 1390, 0.35, 0.35, 0.3, TRUE, FALSE, NULL, 0, 0),
    (11, 11, 2, 'Relative Clauses', 'audio/l11.mp3', 1420, 0.35, 0.35, 0.3, TRUE, FALSE, NULL, 0, 0),
    (12, 12, 2, 'Reported Speech', 'audio/l12.mp3', 1450, 0.35, 0.35, 0.3, TRUE, FALSE, NULL, 0, 0),

    -- LEVEL 3: NÂNG CAO (MỆNH ĐỀ & SỰ HÒA HỢP) (difficulty: 1500-1740, grammar: 0.3, vocab: 0.3, listening: 0.4)
    (13, 13, 3, 'Subject-Verb Agreement', 'audio/l13.mp3', 1500, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (14, 14, 3, 'Parallel Structure', 'audio/l14.mp3', 1540, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (15, 15, 3, 'Noun Clauses', 'audio/l15.mp3', 1580, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (16, 16, 3, 'Adverbial Clauses', 'audio/l16.mp3', 1620, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (17, 17, 3, 'Sequence of Tenses', 'audio/l17.mp3', 1660, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (18, 18, 3, 'Connectors & Linking Words', 'audio/l18.mp3', 1700, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),

    -- LEVEL 4 & 5: CÁC CHỦ ĐỀ THỰC HÀNH KHÁC (difficulty: 1800-2150, grammar: 0.25-0.3, vocab: 0.3, listening: 0.4-0.45)
    (19, 19, 4, 'Perfect Tenses', 'audio/l19.mp3', 1800, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (20, 20, 4, 'Modal Verbs', 'audio/l20.mp3', 1850, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (21, 21, 4, 'Gerunds & Infinitives', 'audio/l21.mp3', 1900, 0.3, 0.3, 0.4, TRUE, FALSE, NULL, 0, 0),
    (22, 22, 5, 'Inversion', 'audio/l22.mp3', 2000, 0.25, 0.3, 0.45, TRUE, FALSE, NULL, 0, 0),
    (23, 23, 5, 'Phrasal Verbs', 'audio/l23.mp3', 2050, 0.25, 0.3, 0.45, TRUE, FALSE, NULL, 0, 0),
    (24, 24, 5, 'Idioms', 'audio/l24.mp3', 2100, 0.25, 0.3, 0.45, TRUE, FALSE, NULL, 0, 0),
    (25, 25, 5, 'Collocations', 'audio/l25.mp3', 2150, 0.25, 0.3, 0.45, TRUE, FALSE, NULL, 0, 0);

    -- ============================================================
    -- BƯỚC 3: CHI TIẾT NỘI DUNG (TỪ BÀI 1 ĐẾN BÀI 4)
    -- ============================================================

    -- --- BÀI 1: DANH TỪ & MẠO TỪ (NOUNS & ARTICLES) ---
    -- 10 Từ vựng
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (1, 'Apple', '/ˈæp.l̩/', 'Quả táo', 'I have an apple.', 'Tôi có một quả táo.'),
    (1, 'Water', '/ˈwɔː.tər/', 'Nước', 'Water is essential.', 'Nước rất cần thiết.'),
    (1, 'The Sun', '/ðə sʌn/', 'Mặt trời', 'The sun is hot.', 'Mặt trời thì nóng.'),
    (1, 'Student', '/ˈstjuː.dənt/', 'Học sinh', 'He is a student.', 'Cậu ấy là một học sinh.'),
    (1, 'Hour', '/ˈaʊər/', 'Giờ', 'Wait an hour.', 'Đợi một tiếng nhé.'),
    (1, 'University', '/ˌjuː.nɪˈvɜː.sə.ti/', 'Đại học', 'A university in Hanoi.', 'Một trường đại học ở Hà Nội.'),
    (1, 'Information', '/ˌɪn.fəˈmeɪ.ʃən/', 'Thông tin', 'I need some information.', 'Tôi cần một vài thông tin.'),
    (1, 'Women', '/ˈwɪm.ɪn/', 'Phụ nữ', 'Two women are talking.', 'Hai người phụ nữ đang nói chuyện.'),
    (1, 'City', '/ˈsɪt.i/', 'Thành phố', 'Hanoi is a big city.', 'Hà Nội là một thành phố lớn.'),
    (1, 'Knowledge', '/ˈnɒl.ɪdʒ/', 'Kiến thức', 'Knowledge is power.', 'Kiến thức là sức mạnh.');

    -- Ngữ pháp (Mạo từ & Danh từ)
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (1, 'Articles: A/An vs The', 'Mạo từ bất định (A/An) dùng cho vật chưa xác định. "An" dùng trước nguyên âm (u,e,o,a,i) nhưng dựa trên cách phát âm (vd: An hour, A university). Mạo từ xác định (The) dùng cho vật duy nhất (The sun) hoặc vật đã được nhắc đến.'),
    (1, 'Nouns: Countable vs Uncountable', 'Danh từ đếm được (Book -> Books) và Không đếm được (Water, Rice - Không thêm "s").');

    -- Hội thoại
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (1, 1, 'At the Grocery Store', '/uploads/conversations/c1.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (1, 'Alice', 'I need to buy an apple and some water.', 'Tôi cần mua một quả táo và ít nước.'),
    (1, 'Bob', 'Look! The apples here are very fresh.', 'Nhìn kìa! Những quả táo ở đây rất tươi.'),
    (1, 'Alice', 'Yes, and the water is on that shelf.', 'Ừ, và nước thì ở trên cái kệ kia.');

    -- --- BÀI 2: ĐẠI TỪ & THÌ HIỆN TẠI ĐƠN (PRONOUNS & PRESENT SIMPLE) ---
    -- 10 Từ vựng
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (2, 'I', '/aɪ/', 'Tôi', 'I am a teacher.', 'Tôi là giáo viên.'),
    (2, 'Them', '/ðem/', 'Họ', 'I give them a gift.', 'Tôi tặng họ một món quà.'),
    (2, 'Myself', '/maɪˈself/', 'Chính tôi', 'I look at myself.', 'Tôi nhìn chính mình.'),
    (2, 'Hers', '/hɜːz/', 'Của cô ấy', 'This bag is hers.', 'Cái túi này là của cô ấy.'),
    (2, 'Always', '/ˈɔːl.weɪz/', 'Luôn luôn', 'He always runs.', 'Anh ấy luôn chạy bộ.'),
    (2, 'Usually', '/ˈjuː.ʒu.ə.li/', 'Thường xuyên', 'I usually sleep late.', 'Tôi thường ngủ muộn.'),
    (2, 'Work', '/wɜːk/', 'Làm việc', 'She works at a bank.', 'Cô ấy làm việc tại ngân hàng.'),
    (2, 'Study', '/ˈstʌd.i/', 'Học tập', 'We study English.', 'Chúng tôi học tiếng Anh.'),
    (2, 'Go', '/ɡəʊ/', 'Đi', 'He goes to school.', 'Anh ấy đi học (thêm es).'),
    (2, 'Have', '/hæv/', 'Có', 'She has a cat.', 'Cô ấy có một con mèo (biến đổi).');

    -- Ngữ pháp
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (2, 'Present Simple Tense', 'Thì hiện tại đơn diễn tả sự thật hiển nhiên hoặc thói quen. Công thức: S + V(s/es). Với He/She/It động từ thêm s/es (Work -> Works, Go -> Goes).'),
    (2, 'Pronouns Types', 'Đại từ nhân xưng (I, You, He), Tân ngữ (Me, You, Him), Sở hữu (Mine, Yours, His).');

    -- Hội thoại
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (2, 2, 'Daily Habits', '/uploads/conversations/c2.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (2, 'Tom', 'What do you usually do on Sundays?', 'Bạn thường làm gì vào Chủ nhật?'),
    (2, 'Jerry', 'I usually visit my parents. They live nearby.', 'Tôi thường thăm bố mẹ. Họ sống gần đây.'),
    (2, 'Tom', 'Does your brother go with you?', 'Anh trai bạn có đi cùng không?'),
    (2, 'Jerry', 'Yes, he always goes with me.', 'Có, anh ấy luôn đi cùng tôi.');

    -- --- BÀI 3: ĐỘNG TỪ & HIỆN TẠI TIẾP DIỄN (VERBS & PRESENT CONTINUOUS) ---
    -- 10 Từ vựng
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (3, 'Run', '/rʌn/', 'Chạy', 'He is running.', 'Anh ấy đang chạy.'),
    (3, 'Eat', '/iːt/', 'Ăn', 'They are eating lunch.', 'Họ đang ăn trưa.'),
    (3, 'Sleep', '/sliːp/', 'Ngủ', 'The baby is sleeping.', 'Em bé đang ngủ.'),
    (3, 'Write', '/raɪt/', 'Viết', 'I am writing an email.', 'Tôi đang viết email.'),
    (3, 'Listen', '/ˈlɪs.ən/', 'Nghe', 'Are you listening?', 'Bạn có đang nghe không?'),
    (3, 'Now', '/naʊ/', 'Bây giờ', 'Do it now.', 'Làm ngay bây giờ đi.'),
    (3, 'At the moment', '/æt ðə ˈməʊ.mənt/', 'Ngay lúc này', 'She is busy at the moment.', 'Lúc này cô ấy đang bận.'),
    (3, 'Look', '/lʊk/', 'Nhìn kìa!', 'Look! The bus is coming.', 'Nhìn kìa! Xe buýt đang tới.'),
    (3, 'Watch', '/wɒtʃ/', 'Xem', 'We are watching TV.', 'Chúng tôi đang xem TV.'),
    (3, 'Cook', '/kʊk/', 'Nấu ăn', 'Dad is cooking dinner.', 'Bố đang nấu bữa tối.');

    -- Ngữ pháp
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (3, 'Present Continuous Tense', 'Thì hiện tại tiếp diễn tả hành động đang xảy ra. Công thức: S + am/is/are + V-ing. Dấu hiệu: Now, Look!, Listen!, At the moment.'),
    (3, 'Action Verbs vs State Verbs', 'Động từ chỉ hành động (Run, Eat) dùng được tiếp diễn. Động từ chỉ trạng thái (Love, Know, Need) thường KHÔNG dùng V-ing.');

    -- Hội thoại
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (3, 3, 'Phone Call', '/uploads/conversations/c3.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (3, 'Mom', 'Where are you, John?', 'Con đang ở đâu thế John?'),
    (3, 'John', 'I am at the library. I am studying.', 'Con đang ở thư viện. Con đang học bài.'),
    (3, 'Mom', 'Are you eating anything?', 'Con có đang ăn gì không?'),
    (3, 'John', 'No, I am not eating. I am reading a book.', 'Không, con không ăn. Con đang đọc sách.');

    -- --- BÀI 4: TÍNH TỪ & CÂU SO SÁNH (ADJECTIVES & COMPARISONS) ---
    -- 10 Từ vựng
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (4, 'Tall', '/tɔːl/', 'Cao (Tính từ)', 'He is taller than me.', 'Anh ấy cao hơn tôi.'),
    (4, 'Short', '/ʃɔːt/', 'Thấp/Ngắn', 'This pencil is short.', 'Cây bút chì này ngắn.'),
    (4, 'Beautiful', '/ˈbjuː.tɪ.fəl/', 'Đẹp (Tính từ dài)', 'She is the most beautiful girl.', 'Cô ấy là cô gái đẹp nhất.'),
    (4, 'Fast', '/fɑːst/', 'Nhanh', 'A car is faster than a bike.', 'Ô tô nhanh hơn xe đạp.'),
    (4, 'Expensive', '/ɪkˈspen.sɪv/', 'Đắt tiền', 'This watch is expensive.', 'Cái đồng hồ này đắt tiền.'),
    (4, 'Good', '/ɡʊd/', 'Tốt', 'He is a good student.', 'Cậu ấy là học sinh giỏi.'),
    (4, 'Better', '/ˈbet.ər/', 'Tốt hơn (Bất quy tắc)', 'This one is better.', 'Cái này tốt hơn.'),
    (4, 'Best', '/best/', 'Tốt nhất', 'You are the best.', 'Bạn là tuyệt nhất.'),
    (4, 'Bad', '/bæd/', 'Tệ', 'The weather is bad.', 'Thời tiết tệ quá.'),
    (4, 'Interesting', '/ˈɪn.trə.stɪŋ/', 'Thú vị', 'The movie is interesting.', 'Bộ phim rất thú vị.');

    -- Ngữ pháp
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (4, 'Comparative Sentences', 'So sánh hơn: Tính từ ngắn + ER + than (Taller than). Tính từ dài + MORE + adj + than (More beautiful than).'),
    (4, 'Superlative Sentences', 'So sánh nhất: The + Tính từ ngắn + EST (The tallest). The MOST + Tính từ dài (The most expensive). Bất quy tắc: Good -> Better -> Best.');

    -- Hội thoại
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (4, 4, 'Shopping for Clothes', '/uploads/conversations/c4.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (4, 'Customer', 'This shirt is nice, but it is expensive.', 'Cái áo này đẹp, nhưng đắt quá.'),
    (4, 'Shopkeeper', 'How about this blue one? It is cheaper.', 'Cái màu xanh này thì sao? Nó rẻ hơn đấy.'),
    (4, 'Customer', 'Yes, but the red one is the most beautiful.', 'Ừ, nhưng cái màu đỏ là đẹp nhất.');

    -- --- BÀI 5: TRẠNG TỪ & TRẬT TỰ TỪ (ADVERBS & WORD ORDER) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (5, 'Quickly', '/ˈkwɪk.li/', 'Một cách nhanh chóng', 'He runs quickly.', 'Anh ấy chạy nhanh.'),
    (5, 'Happily', '/ˈhæp.ɪ.li/', 'Một cách vui vẻ', 'They lived happily.', 'Họ sống vui vẻ.'),
    (5, 'Well', '/wel/', 'Tốt', 'She sings well.', 'Cô ấy hát hay.'),
    (5, 'Carefully', '/ˈkeə.fəl.i/', 'Một cách cẩn thận', 'Drive carefully.', 'Lái xe cẩn thận nhé.'),
    (5, 'Hard', '/hɑːd/', 'Chăm chỉ/Vất vả', 'He works hard.', 'Anh ấy làm việc chăm chỉ.'),
    (5, 'Never', '/ˈnev.ər/', 'Không bao giờ', 'I never smoke.', 'Tôi không bao giờ hút thuốc.'),
    (5, 'Often', '/ˈɒf.ən/', 'Thường xuyên', 'Do you often travel?', 'Bạn có hay đi du lịch không?'),
    (5, 'Yesterday', '/ˈjes.tə.deɪ/', 'Hôm qua ', 'I saw him yesterday.', 'Tôi thấy anh ấy hôm qua.'),
    (5, 'Here', '/hɪər/', 'Ở đây', 'Come here.', 'Lại đây.'),
    (5, 'Really', '/ˈrɪə.li/', 'Thực sự', 'I am really tired.', 'Tôi thực sự mệt.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (5, 'Adverbs of Manner', 'Trạng từ chỉ cách thức thường đứng sau động từ. Cấu trúc: Adj + ly (Quick -> Quickly). Bất quy tắc: Good -> Well, Hard -> Hard.'),
    (5, 'Word Order (S-V-O)', 'Trật tự từ cơ bản: Chủ ngữ (S) + Trạng từ tần suất + Động từ (V) + Tân ngữ (O) + Trạng từ nơi chốn + Trạng từ thời gian. (VD: He always plays soccer here on Sundays).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (5, 5, 'How do you do it?', '/uploads/conversations/c5.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (5, 'Anna', 'You speak English very well.', 'Bạn nói tiếng Anh giỏi quá.'),
    (5, 'Ben', 'Thanks. I study hard every day.', 'Cảm ơn. Tôi học chăm chỉ mỗi ngày.'),
    (5, 'Anna', 'Do you learn quickly?', 'Bạn học có nhanh không?'),
    (5, 'Ben', 'No, I learn slowly but carefully.', 'Không, tôi học chậm nhưng cẩn thận.');


    -- --- BÀI 6: GIỚI TỪ & LIÊN TỪ (PREPOSITIONS & CONJUNCTIONS) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (6, 'In', '/ɪn/', 'Trong', 'The cat is in the box.', 'Con mèo ở trong hộp.'),
    (6, 'On', '/ɒn/', 'Trên', 'The book is on the table.', 'Quyển sách ở trên bàn.'),
    (6, 'At', '/æt/', 'Tại ', 'Meet me at 5 PM.', 'Gặp tôi lúc 5 giờ chiều.'),
    (6, 'Under', '/ˈʌn.dər/', 'Dưới', 'Under the tree.', 'Ở dưới gốc cây.'),
    (6, 'And', '/ænd/', 'Và', 'You and I.', 'Bạn và tôi.'),
    (6, 'But', '/bʌt/', 'Nhưng', 'I like it, but it is expensive.', 'Tôi thích nó, nhưng nó đắt.'),
    (6, 'Because', '/bɪˈkɒz/', 'Bởi vì', 'I stay home because it rains.', 'Tôi ở nhà vì trời mưa.'),
    (6, 'So', '/səʊ/', 'Vì vậy/Nên', 'He was sick, so he slept.', 'Anh ấy ốm nên anh ấy đã ngủ.'),
    (6, 'Although', '/ɔːlˈðəʊ/', 'Mặc dù', 'Although he is old, he runs fast.', 'Mặc dù ông ấy già, ông ấy chạy nhanh.'),
    (6, 'Between', '/bɪˈtwiːn/', 'Ở giữa', 'Between A and B.', 'Ở giữa A và B.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (6, 'Prepositions of Time/Place', 'IN (Tháng, Năm, Mùa, Trong phòng), ON (Ngày, Thứ, Trên bề mặt), AT (Giờ giấc, Địa điểm nhỏ).'),
    (6, 'Conjunctions (FANBOYS)', 'Liên từ kết hợp: And (thêm vào), But (ngược lại), So (kết quả), Because (nguyên nhân).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (6, 6, 'Meeting Plan', '/uploads/conversations/c6.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (6, 'Tom', 'Are we meeting on Monday or Tuesday?', 'Chúng ta gặp nhau vào thứ Hai hay thứ Ba?'),
    (6, 'Lisa', 'On Monday, at 7 PM.', 'Vào thứ Hai, lúc 7 giờ tối.'),
    (6, 'Tom', 'I am busy then, so can we meet in the afternoon?', 'Lúc đó tôi bận, nên chúng ta gặp buổi chiều được không?');


    -- --- BÀI 7: QUÁ KHỨ ĐƠN (PAST SIMPLE) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (7, 'Went', '/went/', 'Đã đi', 'I went to Paris.', 'Tôi đã đi Paris.'),
    (7, 'Did', '/dɪd/', 'Đã làm', 'I did my homework.', 'Tôi đã làm bài tập.'),
    (7, 'Was/Were', '/wɒz/', 'Đã là/Đã ở', 'He was happy.', 'Anh ấy đã rất vui.'),
    (7, 'Bought', '/bɔːt/', 'Đã mua', 'She bought a car.', 'Cô ấy đã mua xe.'),
    (7, 'Saw', '/sɔː/', 'Đã thấy', 'I saw a ghost.', 'Tôi đã thấy ma.'),
    (7, 'Yesterday', '/ˈjes.tə.deɪ/', 'Hôm qua', 'Yesterday was fun.', 'Hôm qua rất vui.'),
    (7, 'Last night', '/lɑːst naɪt/', 'Tối qua', 'I slept late last night.', 'Tối qua tôi ngủ muộn.'),
    (7, 'Ago', '/əˈɡəʊ/', 'Cách đây', 'Two years ago.', 'Cách đây 2 năm.'),
    (7, 'Visited', '/ˈvɪz.ɪ.tɪd/', 'Đã thăm', 'We visited the museum.', 'Chúng tôi đã thăm bảo tàng.'),
    (7, 'Played', '/pleɪd/', 'Đã chơi', 'He played soccer.', 'Anh ấy đã chơi bóng đá.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (7, 'Past Simple Tense', 'Diễn tả hành động đã chấm dứt trong quá khứ. Động từ có quy tắc thêm -ED (Play -> Played). Bất quy tắc phải học thuộc (Go -> Went, See -> Saw). Dấu hiệu: Yesterday, Last..., Ago.'),
    (7, 'Negative & Question', 'Phủ định: Didn''t + V_nguyên_thể. Nghi vấn: Did + S + V_nguyên_thể?');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (7, 7, 'Last Weekend', '/uploads/conversations/c7.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (7, 'A', 'Where did you go yesterday?', 'Hôm qua bạn đi đâu?'),
    (7, 'B', 'I went to the cinema and saw a movie.', 'Tôi đi rạp chiếu phim và xem một bộ phim.'),
    (7, 'A', 'Was it good?', 'Nó có hay không?'),
    (7, 'B', 'Yes, it was amazing.', 'Có, nó tuyệt lắm.');


    -- --- BÀI 8: TƯƠNG LAI & BE GOING TO ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (8, 'Will', '/wɪl/', 'Sẽ (Tương lai)', 'I will help you.', 'Tôi sẽ giúp bạn.'),
    (8, 'Tomorrow', '/təˈmɒr.əʊ/', 'Ngày mai', 'See you tomorrow.', 'Gặp bạn ngày mai.'),
    (8, 'Next week', '/nekst wiːk/', 'Tuần tới', 'I travel next week.', 'Tôi đi du lịch tuần tới.'),
    (8, 'Plan', '/plæn/', 'Kế hoạch', 'What is your plan?', 'Kế hoạch của bạn là gì?'),
    (8, 'Hope', '/həʊp/', 'Hy vọng', 'I hope it rains.', 'Tôi hy vọng trời mưa.'),
    (8, 'Predict', '/prɪˈdɪkt/', 'Dự đoán', 'Predict the future.', 'Dự đoán tương lai.'),
    (8, 'Probably', '/ˈprɒb.ə.bli/', 'Có lẽ', 'I will probably go.', 'Có lẽ tôi sẽ đi.'),
    (8, 'Flight', '/flaɪt/', 'Chuyến bay', 'The flight is at 9.', 'Chuyến bay lúc 9 giờ.'),
    (8, 'Intention', '/ɪnˈten.ʃən/', 'Ý định', 'My intention is to study.', 'Ý định của tôi là học tập.'),
    (8, 'Soon', '/suːn/', 'Sớm thôi', 'Get well soon.', 'Sớm bình phục nhé.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (8, 'Future Simple (Will)', 'Dùng Will + V cho quyết định ngay lúc nói hoặc dự đoán không căn cứ. (I think it will rain).'),
    (8, 'Be Going To', 'Dùng Am/Is/Are + Going to + V cho kế hoạch đã định trước hoặc dự đoán có căn cứ. (Look at the clouds! It is going to rain).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (8, 8, 'Summer Plans', '/uploads/conversations/c8.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (8, 'John', 'What are you going to do this summer?', 'Bạn định làm gì hè này?'),
    (8, 'Mary', 'I am going to travel to Japan. I bought the tickets.', 'Tôi định đi Nhật. Tôi mua vé rồi.'),
    (8, 'John', 'Wow. I will probably just stay home.', 'Chà. Tôi chắc sẽ chỉ ở nhà thôi.');

    -- --- BÀI 9: CÂU BỊ ĐỘNG (PASSIVE VOICE) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (9, 'Built', '/bɪlt/', 'Được xây dựng (P2)', 'The house was built.', 'Ngôi nhà được xây dựng.'),
    (9, 'Written', '/ˈrɪt.ən/', 'Được viết (P2)', 'The book was written by him.', 'Sách được viết bởi anh ấy.'),
    (9, 'Made', '/meɪd/', 'Được làm (P2)', 'Made in Vietnam.', 'Sản xuất tại Việt Nam.'),
    (9, 'Stolen', '/ˈstəʊ.lən/', 'Bị trộm (P2)', 'My car was stolen.', 'Xe tôi bị trộm.'),
    (9, 'Cleaned', '/kliːnd/', 'Được dọn dẹp', 'The room is cleaned daily.', 'Phòng được dọn hàng ngày.'),
    (9, 'Done', '/dʌn/', 'Được hoàn thành (P2)', 'The work is done.', 'Công việc đã xong.'),
    (9, 'Invented', '/ɪnˈven.tɪd/', 'Được phát minh', 'The bulb was invented by Edison.', 'Bóng đèn do Edison phát minh.'),
    (9, 'Discovered', '/dɪˈskʌv.əd/', 'Được khám phá', 'America was discovered.', 'Châu Mỹ đã được khám phá.'),
    (9, 'Broken', '/ˈbrəʊ.kən/', 'Bị vỡ (P2)', 'The glass is broken.', 'Cái ly bị vỡ.'),
    (9, 'By', '/baɪ/', 'Bởi (Chỉ tác nhân)', 'Written by Shakespeare.', 'Viết bởi Shakespeare.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (9, 'Passive Voice Structure', 'Cấu trúc: To Be + V(p2). Dùng khi muốn nhấn mạnh vào đối tượng chịu tác động hơn là người thực hiện. (VD: The letter was sent).'),
    (9, 'By + Agent', 'Dùng "By" để chỉ người thực hiện hành động nếu cần thiết (By the police, By me...).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (9, 9, 'The Broken Vase', '/uploads/conversations/c9.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (9, 'Mom', 'What happened here?', 'Chuyện gì xảy ra ở đây?'),
    (9, 'Son', 'The vase was broken, mom.', 'Cái bình bị vỡ rồi mẹ ạ.'),
    (9, 'Mom', 'Was it broken by the cat?', 'Có phải bị con mèo làm vỡ không?'),
    (9, 'Son', 'Yes, it was pushed off the table.', 'Vâng, nó bị đẩy khỏi bàn.');

    -- --- BÀI 10: CÂU ĐIỀU KIỆN (CONDITIONAL SENTENCES) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (10, 'If', '/ɪf/', 'Nếu', 'If you study, you pass.', 'Nếu bạn học, bạn đậu.'),
    (10, 'Unless', '/ənˈles/', 'Trừ khi (Nếu không)', 'Unless you run, you will be late.', 'Trừ khi bạn chạy, bạn sẽ muộn.'),
    (10, 'Pass', '/pɑːs/', 'Đậu (kỳ thi)', 'Pass the exam.', 'Đậu kỳ thi.'),
    (10, 'Fail', '/feɪl/', 'Trượt', 'Fail the test.', 'Trượt bài kiểm tra.'),
    (10, 'Rich', '/rɪtʃ/', 'Giàu có', 'If I were rich...', 'Nếu tôi giàu...'),
    (10, 'Would', '/wʊd/', 'Sẽ (Quá khứ/Giả định)', 'I would go.', 'Tôi sẽ đi.'),
    (10, 'Truth', '/truːθ/', 'Sự thật', 'Tell the truth.', 'Nói sự thật.'),
    (10, 'Imagine', '/ɪˈmædʒ.ɪn/', 'Tưởng tượng', 'Imagine if you could fly.', 'Tưởng tượng nếu bạn biết bay.'),
    (10, 'Real', '/rɪəl/', 'Thật', 'Is it real?', 'Nó có thật không?'),
    (10, 'Possible', '/ˈpɒs.ə.bəl/', 'Có thể xảy ra', 'It is possible.', 'Nó có khả năng xảy ra.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (10, 'Type 1 (Real Present)', 'Điều kiện có thể xảy ra ở hiện tại/tương lai. [If + S + V(hiện tại), S + Will + V]. (If it rains, I will stay home).'),
    (10, 'Type 2 (Unreal Present)', 'Điều kiện không có thật ở hiện tại. [If + S + V(quá khứ), S + Would + V]. (If I were you, I would buy it).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (10, 10, 'Dreaming', '/uploads/conversations/c10.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (10, 'A', 'What would you do if you won the lottery?', 'Bạn sẽ làm gì nếu trúng số?'),
    (10, 'B', 'If I won a million dollars, I would travel the world.', 'Nếu tôi trúng 1 triệu đô, tôi sẽ đi vòng quanh thế giới.'),
    (10, 'A', 'If you travel, will you take me?', 'Nếu bạn đi, bạn sẽ đưa tôi đi cùng chứ?'),
    (10, 'B', 'Maybe if you are nice!', 'Có thể nếu bạn ngoan!');

    -- --- BÀI 11: MỆNH ĐỀ QUAN HỆ (RELATIVE CLAUSES) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (11, 'Who', '/huː/', 'Người mà (Thay cho người)', 'The man who called.', 'Người đàn ông đã gọi.'),
    (11, 'Which', '/wɪtʃ/', 'Cái mà (Thay cho vật)', 'The car which I bought.', 'Cái xe tôi đã mua.'),
    (11, 'That', '/ðæt/', 'Người/Cái mà (Đa năng)', 'The book that I read.', 'Quyển sách tôi đã đọc.'),
    (11, 'Whose', '/huːz/', 'Của người mà (Sở hữu)', 'The boy whose dad is a doctor.', 'Cậu bé có bố là bác sĩ.'),
    (11, 'Where', '/weər/', 'Nơi mà', 'The place where we met.', 'Nơi chúng ta gặp nhau.'),
    (11, 'When', '/wen/', 'Khi mà', 'The day when I was born.', 'Ngày tôi sinh ra.'),
    (11, 'Person', '/ˈpɜː.sən/', 'Người', 'He is a nice person.', 'Anh ấy là người tốt.'),
    (11, 'Thing', '/θɪŋ/', 'Vật/Thứ', 'It is a good thing.', 'Đó là một điều tốt.'),
    (11, 'Reason', '/ˈriː.zən/', 'Lý do', 'The reason why.', 'Lý do tại sao.'),
    (11, 'Identify', '/aɪˈden.tɪ.faɪ/', 'Xác định', 'Identify the thief.', 'Nhận diện kẻ trộm.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (11, 'Relative Pronouns', 'Who (người), Which (vật), That (cả hai), Whose (sở hữu). Dùng để nối câu và giải thích rõ hơn về danh từ đứng trước.'),
    (11, 'Defining vs Non-defining', 'Mệnh đề xác định (bắt buộc có) và Mệnh đề không xác định (có dấu phẩy, chỉ để bổ sung thông tin). (VD: My dad, who is 50, is a doctor).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (11, 11, 'Lost Item', '/uploads/conversations/c11.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (11, 'Police', 'Can you describe the bag that you lost?', 'Cô có thể mô tả cái túi cô bị mất không?'),
    (11, 'Lady', 'It is the bag which has a red star on it.', 'Đó là cái túi có ngôi sao đỏ ở trên.'),
    (11, 'Police', 'Is this the man who stole it?', 'Đây có phải người đàn ông đã trộm nó không?');

    -- --- BÀI 12: CÂU TƯỜNG THUẬT (REPORTED SPEECH) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (12, 'Say/Said', '/sed/', 'Nói/Đã nói', 'He said he was tired.', 'Anh ấy nói anh ấy mệt.'),
    (12, 'Tell/Told', '/təʊld/', 'Kể/Bảo', 'She told me to go.', 'Cô ấy bảo tôi đi.'),
    (12, 'Ask/Asked', '/ɑːskt/', 'Hỏi/Yêu cầu', 'He asked where I lived.', 'Anh ấy hỏi tôi sống ở đâu.'),
    (12, 'Report', '/rɪˈpɔːt/', 'Báo cáo/Tường thuật', 'Report the news.', 'Tường thuật tin tức.'),
    (12, 'Direct', '/daɪˈrekt/', 'Trực tiếp', 'Direct speech.', 'Lời nói trực tiếp.'),
    (12, 'Previous', '/ˈpriː.vi.əs/', 'Trước đó', 'The previous day.', 'Ngày trước đó.'),
    (12, 'Following', '/ˈfɒl.əʊ.ɪŋ/', 'Tiếp theo', 'The following week.', 'Tuần tiếp theo.'),
    (12, 'Order', '/ˈɔː.dər/', 'Ra lệnh', 'He ordered him to stop.', 'Anh ta ra lệnh cho hắn dừng lại.'),
    (12, 'Advise', '/ədˈvaɪz/', 'Khuyên bảo', 'He advised me to study.', 'Anh ấy khuyên tôi học.'),
    (12, 'Whether', '/ˈweð.ər/', 'Liệu rằng (Dùng trong câu hỏi Yes/No)', 'He asked whether I liked it.', 'Anh ấy hỏi liệu tôi có thích nó không.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (12, 'Backshift Rules (Lùi thì)', 'Khi chuyển sang gián tiếp, lùi 1 thì: Hiện tại -> Quá khứ, Quá khứ -> Quá khứ hoàn thành, Will -> Would, Can -> Could.'),
    (12, 'Time & Place Changes', 'Now -> Then, Here -> There, Tomorrow -> The following day, Yesterday -> The previous day.');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (12, 12, 'Gossip', '/uploads/conversations/c12.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (12, 'A', 'What did Sarah say?', 'Sarah đã nói gì?'),
    (12, 'B', 'She said that she was getting married.', 'Cô ấy nói rằng cô ấy sắp kết hôn.'),
    (12, 'A', 'Really? She told me she was single last week!', 'Thật á? Tuần trước cô ấy bảo tôi là cô ấy độc thân mà!');
    -- ============================================================
    -- PHẦN 3: LEVEL 3 - NÂNG CAO (TIẾP TỤC TỪ BÀI 13)
    -- ============================================================

    -- --- BÀI 13: SỰ HÒA HỢP CHỦ NGỮ & ĐỘNG TỪ (SUBJECT-VERB AGREEMENT) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (13, 'Everyone', '/ˈev.ri.wʌn/', 'Mọi người (Đi với V số ít)', 'Everyone is here.', 'Mọi người đều ở đây.'),
    (13, 'Everything', '/ˈev.ri.θɪŋ/', 'Mọi thứ (Đi với V số ít)', 'Everything looks good.', 'Mọi thứ trông có vẻ ổn.'),
    (13, 'Nobody', '/ˈnəʊ.bɒd.i/', 'Không ai (Đi với V số ít)', 'Nobody knows the answer.', 'Không ai biết câu trả lời.'),
    (13, 'Team', '/tiːm/', 'Đội (Danh từ tập hợp)', 'The team is winning.', 'Đội đang chiến thắng.'),
    (13, 'Police', '/pəˈliːs/', 'Cảnh sát (Luôn số nhiều)', 'The police are coming.', 'Cảnh sát đang tới.'),
    (13, 'News', '/njuːz/', 'Tin tức (Luôn số ít)', 'The news is bad.', 'Tin tức này tệ quá.'),
    (13, 'Mathematics', '/ˌmæθˈmæt.ɪks/', 'Toán học (Môn học - Số ít)', 'Mathematics is difficult.', 'Toán học rất khó.'),
    (13, 'Glasses', '/ˈɡlɑː.sɪz/', 'Kính mắt (Luôn số nhiều)', 'My glasses are broken.', 'Kính của tôi bị vỡ.'),
    (13, 'Furniture', '/ˈfɜː.nɪ.tʃər/', 'Nội thất (Không đếm được - Số ít)', 'The furniture is new.', 'Nội thất còn mới.'),
    (13, 'Cattle', '/ˈkæt.əl/', 'Gia súc (Luôn số nhiều)', 'The cattle are eating.', 'Gia súc đang ăn.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (13, 'Basic Rules', 'Chủ ngữ số ít -> Động từ số ít (thêm s/es). Chủ ngữ số nhiều -> Động từ số nhiều (nguyên thể).'),
    (13, 'Special Cases', 'Các đại từ bất định (Everyone, Someone, Nothing...) luôn chia số ít. Các danh từ tập hợp (News, Maths, Physics) chia số ít. Police, Cattle, Glasses luôn chia số nhiều.');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (13, 13, 'The News', '/uploads/conversations/c13.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (13, 'A', 'Have you heard the news? It is shocking.', 'Bạn nghe tin chưa? Sốc lắm.'),
    (13, 'B', 'No, nobody tells me anything.', 'Chưa, chả ai nói gì với tôi cả.'),
    (13, 'A', 'The police are investigating a crime nearby.', 'Cảnh sát đang điều tra một vụ án gần đây.');

    -- --- BÀI 14: CẤU TRÚC SONG SONG (PARALLEL STRUCTURE) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (14, 'Hiking', '/ˈhaɪ.kɪŋ/', 'Đi bộ đường dài', 'I like hiking and swimming.', 'Tôi thích đi bộ và bơi lội.'),
    (14, 'Neither', '/ˈnaɪ.ðər/', 'Không... (cũng không)', 'Neither Tom nor Jerry.', 'Không phải Tom cũng chẳng phải Jerry.'),
    (14, 'Nor', '/nɔːr/', 'Cũng không', 'I neither smoke nor drink.', 'Tôi không hút thuốc cũng không uống rượu.'),
    (14, 'Either', '/ˈaɪ.ðər/', 'Hoặc...', 'Either you or me.', 'Hoặc bạn hoặc tôi.'),
    (14, 'Not only', '/nɒt ˈəʊn.li/', 'Không những...', 'Not only smart...', 'Không những thông minh...'),
    (14, 'But also', '/bʌt ˈɔːl.səʊ/', 'Mà còn...', '...but also kind.', '...mà còn tốt bụng.'),
    (14, 'Prefer', '/prɪˈfɜːr/', 'Thích hơn', 'I prefer walking to running.', 'Tôi thích đi bộ hơn chạy.'),
    (14, 'Both', '/bəʊθ/', 'Cả hai', 'Both red and blue.', 'Cả màu đỏ và xanh.'),
    (14, 'Swimming', '/ˈswɪm.ɪŋ/', 'Bơi lội', 'He enjoys swimming.', 'Anh ấy thích bơi.'),
    (14, 'Cooking', '/ˈkʊk.ɪŋ/', 'Nấu ăn', 'Cooking is fun.', 'Nấu ăn rất vui.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (14, 'Parallelism Rule', 'Trong câu liệt kê, các thành phần phải cùng dạng (V-ing đi với V-ing, To V đi với To V, Danh từ đi với Danh từ). Sai: I like swimming and to cook. Đúng: I like swimming and cooking.'),
    (14, 'Paired Conjunctions', 'Cấu trúc cặp: Neither...nor, Either...or, Not only...but also, Both...and. Động từ chia theo chủ ngữ gần nhất (với or/nor).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (14, 14, 'Hobbies', '/uploads/conversations/c14.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (14, 'Tom', 'What do you like doing?', 'Bạn thích làm gì?'),
    (14, 'Anna', 'I like reading, writing, and painting.', 'Tôi thích đọc, viết và vẽ.'),
    (14, 'Tom', 'Not only do you read, but you also write? Wow.', 'Bạn không những đọc mà còn viết nữa à? Wow.');

    -- --- BÀI 15: MỆNH ĐỀ DANH TỪ (NOUN CLAUSES) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (15, 'Believe', '/bɪˈliːv/', 'Tin rằng', 'I believe that he is right.', 'Tôi tin rằng anh ấy đúng.'),
    (15, 'Wonder', '/ˈwʌn.dər/', 'Tự hỏi', 'I wonder where she is.', 'Tôi tự hỏi cô ấy ở đâu.'),
    (15, 'Fact', '/fækt/', 'Sự thật', 'The fact that he left.', 'Sự thật là anh ấy đã đi.'),
    (15, 'Doubt', '/daʊt/', 'Nghi ngờ', 'I doubt if it is true.', 'Tôi nghi ngờ liệu nó có đúng không.'),
    (15, 'Explain', '/ɪkˈspleɪn/', 'Giải thích', 'Explain why you did it.', 'Giải thích tại sao bạn làm vậy.'),
    (15, 'Guess', '/ɡes/', 'Đoán', 'Guess what I bought.', 'Đoán xem tôi mua gì.'),
    (15, 'Certain', '/ˈsɜː.tən/', 'Chắc chắn', 'I am certain that we won.', 'Tôi chắc chắn chúng ta đã thắng.'),
    (15, 'Realize', '/ˈrɪə.laɪz/', 'Nhận ra', 'I realized that I was lost.', 'Tôi nhận ra mình đã bị lạc.'),
    (15, 'Forget', '/fəˈɡet/', 'Quên', 'Don''t forget what I said.', 'Đừng quên những gì tôi nói.'),
    (15, 'Sure', '/ʃɔːr/', 'Chắc chắn', 'Are you sure who he is?', 'Bạn có chắc anh ta là ai không?');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (15, 'Definition', 'Mệnh đề danh từ đóng vai trò như một danh từ (làm chủ ngữ hoặc tân ngữ). Thường bắt đầu bằng: That, What, Where, When, Why, How, Whether/If.'),
    (15, 'Structure', 'S + V + (Wh-word/That + S + V). Ví dụ: I know [where he lives]. (Không đảo ngữ trong mệnh đề danh từ).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (15, 15, 'The Secret', '/uploads/conversations/c15.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (15, 'A', 'Do you know why she is crying?', 'Bạn có biết tại sao cô ấy khóc không?'),
    (15, 'B', 'I guess that she failed the exam.', 'Tôi đoán rằng cô ấy trượt bài thi.'),
    (15, 'A', 'That explains why she is sad.', 'Điều đó giải thích tại sao cô ấy buồn.');

    -- --- BÀI 16: MỆNH ĐỀ TRẠNG NGỮ (ADVERBIAL CLAUSES) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (16, 'While', '/waɪl/', 'Trong khi', 'While I was sleeping...', 'Trong khi tôi đang ngủ...'),
    (16, 'Whereas', '/weərˈæz/', 'Trong khi (Ngược lại)', 'He is rich whereas I am poor.', 'Anh ấy giàu trong khi tôi nghèo.'),
    (16, 'Since', '/sɪns/', 'Vì/Từ khi', 'Since he is lazy...', 'Vì anh ấy lười...'),
    (16, 'Provided', '/prəˈvaɪ.dɪd/', 'Miễn là', 'Provided that you pay.', 'Miễn là bạn trả tiền.'),
    (16, 'Unless', '/ənˈles/', 'Trừ khi', 'Unless you hurry.', 'Trừ khi bạn nhanh lên.'),
    (16, 'As soon as', '/æz suːn æz/', 'Ngay khi', 'Call me as soon as you arrive.', 'Gọi tôi ngay khi bạn tới.'),
    (16, 'Until', '/ənˈtɪl/', 'Cho đến khi', 'Wait until I come.', 'Đợi cho đến khi tôi đến.'),
    (16, 'Whenever', '/wenˈev.ər/', 'Bất cứ khi nào', 'Visit me whenever you want.', 'Thăm tôi bất cứ khi nào bạn muốn.'),
    (16, 'Even if', '/ˈiː.vən ɪf/', 'Ngay cả khi', 'Even if it rains, I go.', 'Ngay cả khi trời mưa, tôi vẫn đi.'),
    (16, 'In case', '/ɪn keɪs/', 'Phòng khi', 'Take an umbrella in case it rains.', 'Mang ô phòng khi trời mưa.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (16, 'Types of Adverbial Clauses', 'Chỉ thời gian (When, While, Until), Nguyên nhân (Because, Since), Điều kiện (If, Unless), Nhượng bộ (Although), Mục đích (So that).'),
    (16, 'Position', 'Có thể đứng đầu câu (dùng dấu phẩy) hoặc cuối câu. (Because I was sick, I stayed home = I stayed home because I was sick).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (16, 16, 'Making Plans', '/uploads/conversations/c16.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (16, 'A', 'I will wait here until you finish.', 'Tôi sẽ đợi ở đây cho đến khi bạn xong.'),
    (16, 'B', 'Thanks. Take this key in case you need to enter.', 'Cảm ơn. Cầm chìa khóa này phòng khi bạn cần vào trong.'),
    (16, 'A', 'Call me as soon as you are done.', 'Gọi tôi ngay khi bạn xong nhé.');

    -- --- BÀI 17: SỰ PHỐI HỢP THÌ (SEQUENCE OF TENSES) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (17, 'Before', '/bɪˈfɔːr/', 'Trước khi', 'Before I came, he had left.', 'Trước khi tôi đến, anh ấy đã đi rồi.'),
    (17, 'After', '/ˈɑːf.tər/', 'Sau khi', 'After I ate, I slept.', 'Sau khi ăn, tôi ngủ.'),
    (17, 'By the time', '/baɪ ðə taɪm/', 'Vào lúc/Trước lúc', 'By the time we arrived...', 'Trước lúc chúng tôi tới...'),
    (17, 'Arrive', '/əˈraɪv/', 'Đến', 'When he arrived, I was cooking.', 'Khi anh ấy đến, tôi đang nấu ăn.'),
    (17, 'Leave', '/liːv/', 'Rời đi', 'The train had left.', 'Tàu đã rời đi.'),
    (17, 'Meanwhile', '/ˈmiːn.waɪl/', 'Trong khi đó', 'Meanwhile, she was reading.', 'Trong khi đó, cô ấy đang đọc sách.'),
    (17, 'During', '/ˈdʒʊə.rɪŋ/', 'Trong suốt', 'During the summer.', 'Trong suốt mùa hè.'),
    (17, 'Already', '/ɔːlˈred.i/', 'Rồi', 'I had already finished.', 'Tôi đã xong rồi.'),
    (17, 'Just', '/dʒʌst/', 'Vừa mới', 'He has just left.', 'Anh ấy vừa mới đi.'),
    (17, 'Then', '/ðen/', 'Sau đó', 'I ate, then I worked.', 'Tôi ăn, sau đó tôi làm việc.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (17, 'Past & Past Perfect', 'Hành động xảy ra trước 1 hành động khác trong quá khứ dùng Quá khứ hoàn thành. (When I arrived, he HAD left).'),
    (17, 'Past Continuous & Simple', 'Hành động đang xảy ra (Qúa khứ tiếp diễn) thì hành động khác chen vào (Qúa khứ đơn). (I WAS sleeping when he called).');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (17, 17, 'The Accident', '/uploads/conversations/c17.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (17, 'Police', 'What were you doing when the accident happened?', 'Anh đang làm gì khi tai nạn xảy ra?'),
    (17, 'Witness', 'I was walking down the street when I saw the car.', 'Tôi đang đi bộ xuống phố thì tôi thấy cái xe.'),
    (17, 'Police', 'Had the driver seen you?', 'Tài xế có thấy anh trước đó không?');

    -- --- BÀI 18: TỪ NỐI (CONNECTORS & LINKING WORDS) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning, example_sentence_english, example_sentence_vietnamese) VALUES 
    (18, 'However', '/haʊˈev.ər/', 'Tuy nhiên', 'He is old. However, he is strong.', 'Ông ấy già. Tuy nhiên, ông ấy khỏe.'),
    (18, 'Therefore', '/ˈðeə.fɔːr/', 'Vì vậy', 'It rained. Therefore, we stayed home.', 'Trời mưa. Vì vậy, chúng tôi ở nhà.'),
    (18, 'Moreover', '/ˌmɔːˈrəʊ.vər/', 'Hơn nữa', 'He is rich. Moreover, he is handsome.', 'Anh ấy giàu. Hơn nữa còn đẹp trai.'),
    (18, 'Otherwise', '/ˈʌð.ə.waɪz/', 'Nếu không thì', 'Study hard, otherwise you fail.', 'Học chăm đi, nếu không bạn sẽ trượt.'),
    (18, 'Despite', '/dɪˈspaɪt/', 'Mặc dù (cộng Noun/Ving)', 'Despite the rain...', 'Mặc dù trời mưa...'),
    (18, 'Consequently', '/ˈkɒn.sɪ.kwənt.li/', 'Hậu quả là', 'He missed the bus. Consequently, he was late.', 'Anh ấy lỡ xe. Hậu quả là anh ấy bị muộn.'),
    (18, 'Furthermore', '/ˌfɜː.ðəˈmɔːr/', 'Thêm vào đó', 'Furthermore, it is free.', 'Thêm vào đó, nó miễn phí.'),
    (18, 'Thus', '/ðʌs/', 'Như vậy/Do đó', 'Thus, we conclude...', 'Do đó, chúng tôi kết luận...'),
    (18, 'In addition', '/ɪn əˈdɪʃ.ən/', 'Ngoài ra', 'In addition, I like pizza.', 'Ngoài ra, tôi thích pizza.'),
    (18, 'On the other hand', '/ɒn ði ˈʌð.ər hænd/', 'Mặt khác', 'On the other hand, it is cheap.', 'Mặt khác, nó rẻ.');

    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (18, 'Linking Words Usage', 'Dùng để nối các ý hoặc các câu văn. However/Therefore thường đứng đầu câu và có dấu phẩy. Despite/In spite of + Danh từ/V-ing. Although + Mệnh đề.'),
    (18, 'Adding & Contrasting', 'Thêm ý: Moreover, Furthermore, In addition. Đối lập: However, Nevertheless, On the other hand.');

    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (18, 18, 'Debate', '/uploads/conversations/c18.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (18, 'A', 'I think we should buy a car.', 'Tôi nghĩ ta nên mua xe ô tô.'),
    (18, 'B', 'Cars are useful. However, they are expensive.', 'Xe hơi hữu ích. Tuy nhiên, chúng đắt đỏ.'),
    (18, 'A', 'True. Otherwise, we have to take the bus every day.', 'Đúng. Nếu không thì ngày nào ta cũng phải bắt xe buýt.');

    -- ============================================================
    -- PHẦN 4: LEVEL 4 & 5 (BÀI 19 - 25)
    -- ============================================================

    -- --- BÀI 19: CÁC THÌ HOÀN THÀNH (PERFECT TENSES) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
    (19, 'Recently', '...','Gần đây'), (19, 'Lately', '...','Mới đây'), (19, 'Yet', '...','Chưa (dùng trong câu phủ định/nghi vấn)'),
    (19, 'Experience', '...','Kinh nghiệm'), (19, 'Ever', '...','Đã từng'), (19, 'Never', '...','Chưa từng'),
    (19, 'Result', '...','Kết quả'), (19, 'Finish', '...','Hoàn thành'), (19, 'Since', '...','Kể từ khi'), (19, 'For', '...','Trong khoảng (thời gian)');
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (19, 'Present Perfect', 'S + Have/Has + P2. Diễn tả hành động vừa xảy ra, lặp lại nhiều lần, hoặc bắt đầu trong quá khứ kéo dài đến hiện tại.'),
    (19, 'Past Perfect', 'S + Had + P2. Diễn tả hành động xảy ra trước một hành động khác trong quá khứ.');
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (19, 19, 'Job Interview', '/uploads/conversations/c19.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (19, 'Interviewer', 'Have you ever worked in a team?', 'Bạn đã bao giờ làm việc nhóm chưa?'),
    (19, 'Candidate', 'Yes, I have worked in many teams since 2020.', 'Rồi, tôi đã làm việc trong nhiều nhóm từ năm 2020.');

    -- --- BÀI 20: ĐỘNG TỪ KHUYẾT THIẾU (MODAL VERBS) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
    (20, 'Must', '...','Phải (Bắt buộc)'), (20, 'Should', '...','Nên (Khuyên)'), (20, 'Can', '...','Có thể (Khả năng)'),
    (20, 'May', '...','Có lẽ (Xác suất 50%)'), (20, 'Might', '...','Có lẽ (Xác suất thấp hơn)'), (20, 'Ought to', '...','Nên'),
    (20, 'Permission', '...','Sự cho phép'), (20, 'Ability', '...','Khả năng'), (20, 'Obligation', '...','Nghĩa vụ'), (20, 'Advice', '...','Lời khuyên');
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (20, 'Modals of Obligation', 'Must (Bắt buộc chủ quan), Have to (Bắt buộc khách quan/Luật lệ).'),
    (20, 'Modals of Advice', 'Should/Ought to (Khuyên nên làm gì). Better (Nên làm nếu không sẽ có hậu quả).');
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (20, 20, 'Doctor Advice', '/uploads/conversations/c20.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (20, 'Doc', 'You must stop smoking.', 'Anh bắt buộc phải bỏ thuốc.'),
    (20, 'Patient', 'I know I should, but it is hard.', 'Tôi biết tôi nên làm thế, nhưng khó quá.');

    -- --- BÀI 21: GERUNDS & INFINITIVES (V-ING & TO V) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
    (21, 'Enjoy', '...','Thích (Enjoy + Ving)'), (21, 'Avoid', '...','Tránh (Avoid + Ving)'), (21, 'Decide', '...','Quyết định (Decide + To V)'),
    (21, 'Plan', '...','Lên kế hoạch (Plan + To V)'), (21, 'Suggest', '...','Gợi ý (Suggest + Ving)'), (21, 'Promise', '...','Hứa (Promise + To V)'),
    (21, 'Mind', '...','Phiền (Mind + Ving)'), (21, 'Refuse', '...','Từ chối (Refuse + To V)'), (21, 'Keep', '...','Tiếp tục (Keep + Ving)'), (21, 'Want', '...','Muốn (Want + To V)');
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (21, 'Verbs + V-ing', 'Một số động từ theo sau là V-ing: Enjoy, Avoid, Suggest, Mind, Keep, Finish.'),
    (21, 'Verbs + To V', 'Một số động từ theo sau là To V: Want, Decide, Plan, Promise, Refuse, Hope.');
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (21, 21, 'Weekend Plan', '/uploads/conversations/c21.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (21, 'A', 'I suggest going to the cinema.', 'Tôi gợi ý đi xem phim.'),
    (21, 'B', 'I decide to stay home instead.', 'Tôi quyết định ở nhà thì hơn.');

    -- --- BÀI 22: ĐẢO NGỮ (INVERSION) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
    (22, 'Rarely', '...','Hiếm khi'), (22, 'Seldom', '...','Hiếm khi'), (22, 'Never', '...','Chưa bao giờ'),
    (22, 'Hardly', '...','Hầu như không'), (22, 'Scarcely', '...','Vừa mới... thì...'), (22, 'No sooner', '...','Vừa mới... thì...'),
    (22, 'Only', '...','Chỉ khi'), (22, 'Not until', '...','Mãi đến khi'), (22, 'Little', '...','Rất ít khi (phủ định)'), (22, 'Nowhere', '...','Không nơi nào');
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (22, 'Negative Adverbs Inversion', 'Khi trạng từ phủ định đứng đầu câu, phải đảo ngữ: Never have I seen such a thing. (Chưa bao giờ tôi thấy thứ như vậy).'),
    (22, 'Only/Not until', 'Only when I arrived did I know. (Chỉ khi tôi đến tôi mới biết).');
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (22, 22, 'Surprise', '/uploads/conversations/c22.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (22, 'A', 'Rarely do we see such a beautiful sunset.', 'Hiếm khi nào chúng ta thấy hoàng hôn đẹp thế này.'),
    (22, 'B', 'Little did I know it would be this nice.', 'Tôi không hề biết là nó sẽ đẹp thế này.');

    -- --- BÀI 23: CỤM ĐỘNG TỪ (PHRASAL VERBS) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
    (23, 'Give up', '...','Từ bỏ'), (23, 'Look for', '...','Tìm kiếm'), (23, 'Look after', '...','Chăm sóc'),
    (23, 'Run out of', '...','Hết/Cạn kiệt'), (23, 'Put off', '...','Trì hoãn'), (23, 'Call off', '...','Hủy bỏ'),
    (23, 'Turn on', '...','Bật'), (23, 'Turn off', '...','Tắt'), (23, 'Get up', '...','Thức dậy'), (23, 'Find out', '...','Tìm ra');
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (23, 'Definition', 'Cụm động từ gồm Động từ + Giới từ/Trạng từ, mang nghĩa khác với động từ gốc. (Look = Nhìn, Look after = Chăm sóc).'),
    (23, 'Separable vs Inseparable', 'Một số cụm có thể tách rời (Turn the light on / Turn on the light). Một số không thể tách (Look after him).');
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (23, 23, 'Lost Key', '/uploads/conversations/c23.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (23, 'A', 'What are you looking for?', 'Bạn đang tìm cái gì thế?'),
    (23, 'B', 'I am looking for my keys. I can''t find out where they are.', 'Tôi đang tìm chìa khóa. Tôi không tìm ra chúng ở đâu.');

    -- --- BÀI 24: THÀNH NGỮ (IDIOMS) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
    (24, 'Piece of cake', '...','Dễ ợt'), (24, 'Break a leg', '...','Chúc may mắn'), (24, 'Under the weather', '...','Cảm thấy không khỏe'),
    (24, 'Cost an arm and a leg', '...','Rất đắt đỏ'), (24, 'Once in a blue moon', '...','Hiếm khi'), (24, 'Spill the beans', '...','Tiết lộ bí mật'),
    (24, 'Hit the sack', '...','Đi ngủ'), (24, 'See eye to eye', '...','Đồng quan điểm'), (24, 'Let the cat out of the bag', '...','Lộ bí mật'), (24, 'Feeling blue', '...','Cảm thấy buồn');
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (24, 'Usage', 'Thành ngữ không thể dịch nghĩa đen từng từ (Piece of cake = Bánh ngọt -> Nghĩa bóng: Dễ dàng). Dùng thành ngữ giúp tiếng Anh tự nhiên hơn.'),
    (24, 'Context', 'Thường dùng trong văn nói (Speaking) thân mật.');
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (24, 24, 'Exam Day', '/uploads/conversations/c24.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (24, 'A', 'The exam was a piece of cake.', 'Bài thi dễ ợt.'),
    (24, 'B', 'Really? I was feeling blue because I thought I failed.', 'Thật á? Tôi đang buồn thiu vì tưởng trượt.');

    -- --- BÀI 25: COLLOCATIONS (CỤM TỪ CỐ ĐỊNH) ---
    INSERT INTO vocabularies (lesson_id, word_english, phonetic_spelling, vietnamese_meaning) VALUES 
    (25, 'Make a decision', '...','Ra quyết định'), (25, 'Do a favor', '...','Giúp đỡ'), (25, 'Pay attention', '...','Chú ý'),
    (25, 'Take a break', '...','Nghỉ giải lao'), (25, 'Catch a cold', '...','Bị cảm lạnh'), (25, 'Keep a secret', '...','Giữ bí mật'),
    (25, 'Save time', '...','Tiết kiệm thời gian'), (25, 'Waste money', '...','Lãng phí tiền'), (25, 'Have fun', '...','Vui vẻ'), (25, 'Make an effort', '...','Nỗ lực');
    INSERT INTO grammars (lesson_id, explanation_english, explanation_vietnamese) VALUES 
    (25, 'Make vs Do', 'Make: Tạo ra cái mới (Make a cake, Make a mistake). Do: Hành động, công việc (Do homework, Do exercise).'),
    (25, 'Common Collocations', 'Các từ đi chung với nhau theo thói quen bản xứ: Pay attention (không dùng Give attention), Fast food (không dùng Quick food).');
    INSERT INTO conversations (id, lesson_id, title, audio_url) VALUES (25, 25, 'Advice', '/uploads/conversations/c25.mp3');
    INSERT INTO sentences (conversation_id, character_name, text_english, text_vietnamese) VALUES 
    (25, 'A', 'Please pay attention to what I say.', 'Làm ơn chú ý những gì tôi nói.'),
    (25, 'B', 'Okay. Can you do me a favor?', 'Ok. Bạn giúp tôi một việc được không?');
    -- Xóa dữ liệu cũ để nạp mới cho sạch
    TRUNCATE TABLE answer_options RESTART IDENTITY CASCADE;
    TRUNCATE TABLE questions RESTART IDENTITY CASCADE;
    TRUNCATE TABLE tests RESTART IDENTITY CASCADE; 
    -- (Nếu muốn giữ bài học thì KHÔNG truncate lessons/vocabularies)
    -- ============================================================
    -- KHỞI TẠO 15 BÀI KIỂM TRA
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, is_private, teacher_id, difficulty_rating) VALUES 
    (1, 'Test 1: Basic Grammar', 1, 'audio/t1.mp3', FALSE, NULL, 1100),
    (2, 'Test 2: Tenses Review', 1, 'audio/t2.mp3', FALSE, NULL, 1120),
    (3, 'Test 3: Nouns & Pronouns', 1, 'audio/t3.mp3', FALSE, NULL, 1140),
    (4, 'Test 4: Adjectives', 1, 'audio/t4.mp3', FALSE, NULL, 1160),
    (5, 'Test 5: Vocabulary Check', 1, 'audio/t5.mp3', FALSE, NULL, 1180),
    (6, 'Test 6: Passive & Future', 2, 'audio/t6.mp3', FALSE, NULL, 1300),
    (7, 'Test 7: Conditionals', 2, 'audio/t7.mp3', FALSE, NULL, 1330),
    (8, 'Test 8: Reported Speech', 2, 'audio/t8.mp3', FALSE, NULL, 1360),
    (9, 'Test 9: Relative Clauses', 2, 'audio/t9.mp3', FALSE, NULL, 1390),
    (10, 'Test 10: Mixed Grammar', 2, 'audio/t10.mp3', FALSE, NULL, 1420),
    (11, 'Test 11: Advanced Structure', 3, 'audio/t11.mp3', FALSE, NULL, 1500),
    (12, 'Test 12: Inversion & Emphasis', 3, 'audio/t12.mp3', FALSE, NULL, 1540),
    (13, 'Test 13: Idioms & Phrasal Verbs', 3, 'audio/t13.mp3', FALSE, NULL, 1580),
    (14, 'Test 14: Complex Clauses', 3, 'audio/t14.mp3', FALSE, NULL, 1620),
    (15, 'Test 15: Proficiency Final', 3, 'audio/t15.mp3', FALSE, NULL, 1660);

    -- ============================================================
    -- NỘI DUNG TEST 1 (EASY) - NGỮ PHÁP CƠ BẢN
    -- ============================================================
    -- Q1: Single Choice
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (1, 1, 'I ___ a student.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (1, 'am', TRUE), (1, 'is', FALSE), (1, 'are', FALSE);

    -- Q2: True/False
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (2, 1, '"Apple" is a noun.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (2, 'True', TRUE), (2, 'False', FALSE);

    -- Q3: Arrange Sentence
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (3, 1, 'Arrange: name / My / John / is', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (3, 'My', TRUE), (3, 'name', TRUE), (3, 'is', TRUE), (3, 'John', TRUE);

    -- Q4: Multiple Choice (Chọn 2 đáp án đúng)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (4, 1, 'Select TWO vowels (nguyên âm):', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (4, 'A', TRUE), (4, 'B', FALSE), (4, 'E', TRUE), (4, 'Z', FALSE);

    -- Q5: Fill in Blank
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (5, 1, 'She ___ (go) to school everyday.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (5, 'goes', TRUE);

    -- Q6-Q10: Single Choice
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (6, 1, 'Which word is a verb?', 'SINGLE_CHOICE'),
    (7, 1, 'He ___ not like pizza.', 'SINGLE_CHOICE'),
    (8, 1, 'They ___ playing soccer now.', 'SINGLE_CHOICE'),
    (9, 1, 'Choose the plural of "Child":', 'SINGLE_CHOICE'),
    (10, 1, 'Is she beautiful? Yes, ___ is.', 'SINGLE_CHOICE');

    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (6, 'Run', TRUE), (6, 'Red', FALSE), (6, 'Big', FALSE),
    (7, 'do', FALSE), (7, 'does', TRUE), (7, 'is', FALSE),
    (8, 'is', FALSE), (8, 'are', TRUE), (8, 'am', FALSE),
    (9, 'Childs', FALSE), (9, 'Children', TRUE), (9, 'Childes', FALSE),
    (10, 'he', FALSE), (10, 'she', TRUE), (10, 'it', FALSE);

    -- ============================================================
    -- NỘI DUNG TEST 6 (MEDIUM) - BỊ ĐỘNG & TƯƠNG LAI
    -- ============================================================
    -- Q51: Arrange Sentence (Bị động)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (51, 6, 'Arrange: car / washed / The / was / dad / by', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (51, 'The', TRUE), (51, 'car', TRUE), (51, 'was', TRUE), (51, 'washed', TRUE), (51, 'by', TRUE), (51, 'dad', TRUE);

    -- Q52: Single Choice (Will vs Going to)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (52, 6, 'Look at the clouds! It ___ rain.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (52, 'is going to', TRUE), (52, 'will', FALSE), (52, 'shall', FALSE);

    -- Q53: True/False
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (53, 6, '"I will help you" is a prediction.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (53, 'True', FALSE), (53, 'False', TRUE); -- Nó là lời hứa/quyết định tức thì

    -- Q54: Multiple Choice (Chọn câu đúng ngữ pháp)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (54, 6, 'Select ALL correct passive sentences:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (54, 'The cake was eaten.', TRUE), 
    (54, 'The cake eaten was.', FALSE), 
    (54, 'The letter is written by John.', TRUE);

    -- Q55: Fill in Blank
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (55, 6, 'Passive: The house ___ (build) in 1990.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (55, 'was built', TRUE);

    -- Q56-60: Single Choice
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (56, 6, 'This problem must ___ solved immediately.', 'SINGLE_CHOICE'),
    (57, 6, 'I promise I ___ tell anyone.', 'SINGLE_CHOICE'),
    (58, 6, 'Next year, I ___ 20 years old.', 'SINGLE_CHOICE'),
    (59, 6, 'Active: "Someone stole my bag." -> Passive: "My bag ___."', 'SINGLE_CHOICE'),
    (60, 6, 'Choose the correct form: "The room is ___ every day."', 'SINGLE_CHOICE');

    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (56, 'be', TRUE), (56, 'been', FALSE), (56, 'being', FALSE),
    (57, 'won''t', TRUE), (57, 'don''t', FALSE), (57, 'not', FALSE),
    (58, 'will be', TRUE), (58, 'am going to be', FALSE), (58, 'am', FALSE),
    (59, 'was stolen', TRUE), (59, 'is stolen', FALSE), (59, 'stole', FALSE),
    (60, 'cleaned', TRUE), (60, 'clean', FALSE), (60, 'cleaning', FALSE);

    -- ============================================================
    -- NỘI DUNG TEST 11 (HARD) - ADVANCED STRUCTURE
    -- ============================================================
    -- Q101: Inversion (Đảo ngữ - Fill in blank)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (101, 11, 'Never ___ (I / see) such a beautiful bird.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (101, 'have I seen', TRUE);

    -- Q102: Single Choice (Idioms)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (102, 11, 'The exam was a piece of ___. (Very easy)', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (102, 'cake', TRUE), (102, 'candy', FALSE), (102, 'pie', FALSE), (102, 'pizza', FALSE);

    -- Q103: Multiple Choice (Phrasal Verbs - Chọn 2 nghĩa đúng)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (103, 11, 'Which words can replace "GIVE UP"?', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (103, 'Stop doing something', TRUE), 
    (103, 'Quit', TRUE), 
    (103, 'Continue', FALSE), 
    (103, 'Start', FALSE);

    -- Q104: Arrange Sentence (Conditional Type 3 - Đảo ngữ)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (104, 11, 'Arrange: known / Had / I / would / come / I / have', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (104, 'Had', TRUE), (104, 'I', TRUE), (104, 'known', TRUE), (104, 'I', TRUE), (104, 'would', TRUE), (104, 'have', TRUE), (104, 'come', TRUE);

    -- Q105: Single Choice (Relative Clause - Advanced)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (105, 11, 'The man, ___ I spoke to, is my boss.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (105, 'whom', TRUE), (105, 'who', FALSE), (105, 'which', FALSE), (105, 'that', FALSE); -- Whom chuẩn ngữ pháp trong non-defining

    -- Q106-110: Mixed Advanced
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (106, 11, 'No sooner had I arrived ___ the phone rang.', 'SINGLE_CHOICE'),
    (107, 11, 'I wish I ___ (know) the answer yesterday.', 'SINGLE_CHOICE'),
    (108, 11, 'It is high time we ___ home.', 'SINGLE_CHOICE'),
    (109, 11, 'Neither the teacher nor the students ___ aware of the fire.', 'SINGLE_CHOICE'),
    (110, 11, 'Select the correct collocation: "___ an effort"', 'SINGLE_CHOICE');

    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (106, 'than', TRUE), (106, 'when', FALSE), (106, 'then', FALSE),
    (107, 'had known', TRUE), (107, 'knew', FALSE), (107, 'know', FALSE),
    (108, 'went', TRUE), (108, 'go', FALSE), (108, 'gone', FALSE),
    (109, 'were', TRUE), (109, 'was', FALSE), (109, 'is', FALSE),
    (110, 'Make', TRUE), (110, 'Do', FALSE), (110, 'Create', FALSE);

    -- ============================================================
    -- NỘI DUNG TEST 15 (HARD) - FINAL PROFICIENCY
    -- ============================================================
    -- Q141: Fill in blank (Cleft Sentence)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (141, 15, 'It was Tom ___ broke the window.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (141, 'who', TRUE);

    -- Q142: Single Choice (Advanced Vocab)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (142, 15, 'His explanation was completely ___. (Unbelievable)', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (142, 'implausible', TRUE), (142, 'impossible', FALSE), (142, 'imperfect', FALSE);

    -- Q143: Multiple Choice (Synonyms)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (143, 15, 'Select synonyms for "IMPORTANT":', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (143, 'Crucial', TRUE), 
    (143, 'Essential', TRUE), 
    (143, 'Trivial', FALSE), 
    (143, 'Minor', FALSE);

    -- Q144: Arrange Sentence (Inversion with 'Not only')
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (144, 15, 'Arrange: he / Not / play / only / does / piano / well', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (144, 'Not', TRUE), (144, 'only', TRUE), (144, 'does', TRUE), (144, 'he', TRUE), (144, 'play', TRUE), (144, 'piano', TRUE), (144, 'well', TRUE);

    -- Q145: Single Choice (Tag Question)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES (145, 15, 'Let''s go for a walk, ___?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES (145, 'shall we', TRUE), (145, 'will we', FALSE), (145, 'don''t we', FALSE);

    -- Q146-150: Final Mix
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (146, 15, 'Hardly had I slept when the phone ___.', 'SINGLE_CHOICE'),
    (147, 15, 'He suggested ___ for a walk.', 'SINGLE_CHOICE'),
    (148, 15, 'Despite ___ tired, he kept working.', 'SINGLE_CHOICE'),
    (149, 15, 'I would rather you ___ smoke here.', 'SINGLE_CHOICE'),
    (150, 15, 'By the time you arrive, I ___ finished.', 'SINGLE_CHOICE');

    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (146, 'rang', TRUE), (146, 'ring', FALSE), (146, 'rung', FALSE),
    (147, 'going', TRUE), (147, 'to go', FALSE), (147, 'go', FALSE),
    (148, 'being', TRUE), (148, 'be', FALSE), (148, 'was', FALSE),
    (149, 'didn''t', TRUE), (149, 'don''t', FALSE), (149, 'not', FALSE),
    (150, 'will have', TRUE), (150, 'will', FALSE), (150, 'have', FALSE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 2 (Nếu chưa có trong bảng tests)
    -- ============================================================
    -- Lưu ý: Nếu bạn đã chạy lệnh tạo Tests trước đó rồi thì dòng này có thể báo trùng ID, 
    -- nhưng không sao, MySQL sẽ bỏ qua hoặc bạn có thể xóa dòng INSERT INTO tests này đi.
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (2, 'Test 2: Tenses Review (Easy)', 1, 'audio/test2.mp3', 1120)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA CÂU HỎI CŨ CỦA TEST 2 (ĐỂ TRÁNH TRÙNG LẶP)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 11 AND 20;
    DELETE FROM questions WHERE id BETWEEN 11 AND 20;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 2 (ID 11 -> 20)
    -- ============================================================

    -- Câu 11: Hiện tại tiếp diễn (Dấu hiệu "Look!")
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (11, 2, 'Look! The bus ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (11, 'come', FALSE), 
    (11, 'is coming', TRUE), 
    (11, 'came', FALSE);

    -- Câu 12: Quá khứ đơn (To Be - born)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (12, 2, 'I ___ born in 2000.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (12, 'was', TRUE), 
    (12, 'were', FALSE), 
    (12, 'am', FALSE);

    -- Câu 13: Điền từ (Quá khứ đơn phủ định)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (13, 2, 'She ___ (not/go) to school yesterday.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (13, 'did not go', TRUE);

    -- Câu 14: Hiện tại đơn (Thói quen - every summer)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (14, 2, 'We ___ to the beach every summer.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (14, 'go', TRUE), 
    (14, 'going', FALSE), 
    (14, 'went', FALSE);

    -- Câu 15: Sắp xếp câu (Hiện tại tiếp diễn)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (15, 2, 'Arrange: playing / They / now / soccer / are', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (15, 'They', TRUE), 
    (15, 'are', TRUE), 
    (15, 'playing', TRUE), 
    (15, 'soccer', TRUE), 
    (15, 'now', TRUE);

    -- Câu 16: Đúng/Sai (Ngữ pháp sai: "goed")
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (16, 2, 'True or False: "I goed to the cinema" is correct.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (16, 'True', FALSE), 
    (16, 'False', TRUE);

    -- Câu 17: Hiện tại tiếp diễn (at the moment)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (17, 2, 'He ___ his homework at the moment.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (17, 'is doing', TRUE), 
    (17, 'does', FALSE), 
    (17, 'did', FALSE);

    -- Câu 18: Câu hỏi Quá khứ đơn (When did...)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (18, 2, 'When ___ you buy this car?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (18, 'did', TRUE), 
    (18, 'do', FALSE), 
    (18, 'were', FALSE);

    -- Câu 19: Chọn nhiều đáp án (Dấu hiệu thì Quá khứ)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (19, 2, 'Select TWO signal words for Past Simple:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (19, 'Yesterday', TRUE), 
    (19, 'Now', FALSE), 
    (19, 'Ago', TRUE), 
    (19, 'Tomorrow', FALSE);

    -- Câu 20: Quá khứ đơn (Động từ to be số nhiều)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (20, 2, 'Where ___ you and Tom last night?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (20, 'was', FALSE), 
    (20, 'were', TRUE), 
    (20, 'are', FALSE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 3 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (3, 'Test 3: Nouns & Pronouns (Easy)', 1, 'audio/test3.mp3', 1140)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 3 (ID 21-30)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 21 AND 30;
    DELETE FROM questions WHERE id BETWEEN 21 AND 30;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 3 (ID 21 -> 30)
    -- ============================================================

    -- Câu 21: Danh từ số nhiều bất quy tắc (Person -> People)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (21, 3, 'There are five ___ in the room.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (21, 'person', FALSE), 
    (21, 'people', TRUE), 
    (21, 'persons', FALSE);

    -- Câu 22: Đại từ sở hữu (Mine)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (22, 3, 'This book belongs to me. It is ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (22, 'my', FALSE), 
    (22, 'mine', TRUE), 
    (22, 'me', FALSE);

    -- Câu 23: Đại từ phản thân (Herself)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (23, 3, 'She looked at ___ in the mirror.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (23, 'herself', TRUE), 
    (23, 'himself', FALSE), 
    (23, 'her', FALSE);

    -- Câu 24: Từ để hỏi (What name)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (24, 3, '___ is your name?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (24, 'What', TRUE), 
    (24, 'Who', FALSE), 
    (24, 'Which', FALSE);

    -- Câu 25: Sắp xếp câu (Sở hữu cách)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (25, 3, 'Arrange: car / This / my / father''s / is', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (25, 'This', TRUE), 
    (25, 'is', TRUE), 
    (25, 'my', TRUE), 
    (25, 'father''s', TRUE), 
    (25, 'car', TRUE);

    -- Câu 26: Chọn nhiều đáp án (Danh từ không đếm được)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (26, 3, 'Select TWO Uncountable Nouns:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (26, 'Water', TRUE), 
    (26, 'Apple', FALSE), 
    (26, 'Information', TRUE), 
    (26, 'Table', FALSE);

    -- Câu 27: Lượng từ (Any trong câu phủ định)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (27, 3, 'I don''t have ___ money.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (27, 'any', TRUE), 
    (27, 'some', FALSE), 
    (27, 'many', FALSE);

    -- Câu 28: Liên từ đôi (Both...and)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (28, 3, '___ Tom and Jerry are friends.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (28, 'Both', TRUE), 
    (28, 'Neither', FALSE), 
    (28, 'Either', FALSE);

    -- Câu 29: Điền từ (Tính từ sở hữu - Your)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (29, 3, 'Is this ___ (you) pen?', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (29, 'your', TRUE);

    -- Câu 30: Đúng/Sai (Chính tả số nhiều)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (30, 3, 'True or False: "Childs" is the plural of "Child".', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (30, 'True', FALSE), 
    (30, 'False', TRUE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 4 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (4, 'Test 4: Adjectives & Comparisons (Easy)', 1, 'audio/test4.mp3', 1160)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 4 (ID 31-40)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 31 AND 40;
    DELETE FROM questions WHERE id BETWEEN 31 AND 40;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 4 (ID 31 -> 40)
    -- ============================================================

    -- Câu 31: Trạng từ bất quy tắc (Fast -> Fast)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (31, 4, 'He runs very ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (31, 'fast', TRUE), 
    (31, 'fastly', FALSE), 
    (31, 'fastness', FALSE);

    -- Câu 32: So sánh hơn bất quy tắc (Good -> Better)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (32, 4, 'This movie is ___ than the other one.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (32, 'good', FALSE), 
    (32, 'better', TRUE), 
    (32, 'best', FALSE);

    -- Câu 33: So sánh nhất (Tính từ dài)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (33, 4, 'She is the ___ girl in the class.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (33, 'beautiful', FALSE), 
    (33, 'more beautiful', FALSE), 
    (33, 'most beautiful', TRUE);

    -- Câu 34: Điền từ (Tính từ đuôi -ed chỉ cảm xúc)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (34, 4, 'I am ___ (tired) because I worked all day.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (34, 'tired', TRUE);

    -- Câu 35: Sắp xếp câu (Trật tự tính từ: Ý kiến -> Màu sắc)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (35, 4, 'Arrange: beautiful / has / She / eyes / blue', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (35, 'She', TRUE), 
    (35, 'has', TRUE), 
    (35, 'beautiful', TRUE), 
    (35, 'blue', TRUE), 
    (35, 'eyes', TRUE);

    -- Câu 36: Trạng từ chỉ cách thức (Good -> Well)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (36, 4, 'He speaks English ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (36, 'good', FALSE), 
    (36, 'well', TRUE), 
    (36, 'goodly', FALSE);

    -- Câu 37: Đúng/Sai (Ngữ pháp so sánh sai)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (37, 4, 'True or False: "He is more fast than me" is correct.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (37, 'True', FALSE), 
    (37, 'False', TRUE);

    -- Câu 38: Chọn nhiều đáp án (Từ đồng nghĩa - Happy)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (38, 4, 'Select TWO synonyms for "Happy":', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (38, 'Glad', TRUE), 
    (38, 'Sad', FALSE), 
    (38, 'Joyful', TRUE), 
    (38, 'Angry', FALSE);

    -- Câu 39: Trạng từ bổ nghĩa cho tính từ
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (39, 4, 'The test was ___ easy.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (39, 'surprise', FALSE), 
    (39, 'surprisingly', TRUE), 
    (39, 'surprising', FALSE);

    -- Câu 40: So sánh hơn (Tính từ dài - Expensive)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (40, 4, 'Gold is ___ expensive than silver.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (40, 'more', TRUE), 
    (40, 'much', FALSE), 
    (40, 'many', FALSE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 5 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (5, 'Test 5: Vocabulary Check (Easy)', 1, 'audio/test5.mp3', 1180)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 5 (ID 41-50)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 41 AND 50;
    DELETE FROM questions WHERE id BETWEEN 41 AND 50;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 5 (ID 41 -> 50)
    -- ============================================================

    -- Câu 41: Trái nghĩa (Hot)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (41, 5, 'Opposite of "Hot"?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (41, 'Cold', TRUE), 
    (41, 'Warm', FALSE), 
    (41, 'Cool', FALSE);

    -- Câu 42: Từ vựng nghề nghiệp (Hospital)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (42, 5, 'A ___ works in a hospital.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (42, 'Teacher', FALSE), 
    (42, 'Doctor', TRUE), 
    (42, 'Farmer', FALSE);

    -- Câu 43: Từ vựng màu sắc (Banana)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (43, 5, 'Which color is a banana?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (43, 'Red', FALSE), 
    (43, 'Yellow', TRUE), 
    (43, 'Blue', FALSE);

    -- Câu 44: Chọn nhiều đáp án (Động vật)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (44, 5, 'Select TWO animals:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (44, 'Cat', TRUE), 
    (44, 'Table', FALSE), 
    (44, 'Dog', TRUE), 
    (44, 'Car', FALSE);

    -- Câu 45: Từ vựng thời gian (Breakfast)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (45, 5, 'I eat breakfast in the ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (45, 'morning', TRUE), 
    (45, 'evening', FALSE), 
    (45, 'night', FALSE);

    -- Câu 46: Dịch thuật (Gia đình)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (46, 5, 'Translate: "Gia đình"', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (46, 'Family', TRUE), 
    (46, 'Friend', FALSE), 
    (46, 'School', FALSE);

    -- Câu 47: Sắp xếp câu (Want to drink)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (47, 5, 'Arrange: drink / I / water / to / want', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (47, 'I', TRUE), 
    (47, 'want', TRUE), 
    (47, 'to', TRUE), 
    (47, 'drink', TRUE), 
    (47, 'water', TRUE);

    -- Câu 48: Từ vựng gia đình (Aunt)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (48, 5, 'My mother''s sister is my ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (48, 'Uncle', FALSE), 
    (48, 'Aunt', TRUE), 
    (48, 'Cousin', FALSE);

    -- Câu 49: Từ vựng bộ phận cơ thể (Ears)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (49, 5, 'We use "ears" to ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (49, 'see', FALSE), 
    (49, 'hear', TRUE), 
    (49, 'touch', FALSE);

    -- Câu 50: Đúng/Sai (Kiến thức chung)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (50, 5, 'True or False: "Sunday" is a month.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (50, 'True', FALSE), 
    (50, 'False', TRUE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 5 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (5, 'Test 5: Vocabulary Check (Easy)', 1, 'audio/test5.mp3', 1180)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 5 (ID 41-50)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 41 AND 50;
    DELETE FROM questions WHERE id BETWEEN 41 AND 50;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 5 (ID 41 -> 50)
    -- ============================================================

    -- Câu 41: Trái nghĩa (Hot)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (41, 5, 'Opposite of "Hot"?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (41, 'Cold', TRUE), 
    (41, 'Warm', FALSE), 
    (41, 'Cool', FALSE);

    -- Câu 42: Từ vựng nghề nghiệp (Hospital)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (42, 5, 'A ___ works in a hospital.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (42, 'Teacher', FALSE), 
    (42, 'Doctor', TRUE), 
    (42, 'Farmer', FALSE);

    -- Câu 43: Từ vựng màu sắc (Banana)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (43, 5, 'Which color is a banana?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (43, 'Red', FALSE), 
    (43, 'Yellow', TRUE), 
    (43, 'Blue', FALSE);

    -- Câu 44: Chọn nhiều đáp án (Động vật)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (44, 5, 'Select TWO animals:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (44, 'Cat', TRUE), 
    (44, 'Table', FALSE), 
    (44, 'Dog', TRUE), 
    (44, 'Car', FALSE);

    -- Câu 45: Từ vựng thời gian (Breakfast)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (45, 5, 'I eat breakfast in the ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (45, 'morning', TRUE), 
    (45, 'evening', FALSE), 
    (45, 'night', FALSE);

    -- Câu 46: Dịch thuật (Gia đình)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (46, 5, 'Translate: "Gia đình"', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (46, 'Family', TRUE), 
    (46, 'Friend', FALSE), 
    (46, 'School', FALSE);

    -- Câu 47: Sắp xếp câu (Want to drink)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (47, 5, 'Arrange: drink / I / water / to / want', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (47, 'I', TRUE), 
    (47, 'want', TRUE), 
    (47, 'to', TRUE), 
    (47, 'drink', TRUE), 
    (47, 'water', TRUE);

    -- Câu 48: Từ vựng gia đình (Aunt)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (48, 5, 'My mother''s sister is my ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (48, 'Uncle', FALSE), 
    (48, 'Aunt', TRUE), 
    (48, 'Cousin', FALSE);

    -- Câu 49: Từ vựng bộ phận cơ thể (Ears)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (49, 5, 'We use "ears" to ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (49, 'see', FALSE), 
    (49, 'hear', TRUE), 
    (49, 'touch', FALSE);

    -- Câu 50: Đúng/Sai (Kiến thức chung)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (50, 5, 'True or False: "Sunday" is a month.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (50, 'True', FALSE), 
    (50, 'False', TRUE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 7 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (7, 'Test 7: Conditionals (Medium)', 2, 'audio/test7.mp3', 1330)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 7 (ID 61-70)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 61 AND 70;
    DELETE FROM questions WHERE id BETWEEN 61 AND 70;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 7 (ID 61 -> 70)
    -- ============================================================

    -- Câu 61: Điều kiện loại 1 (Will)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (61, 7, 'If it rains, I ___ stay home.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (61, 'will', TRUE), 
    (61, 'would', FALSE), 
    (61, 'had', FALSE);

    -- Câu 62: Điều kiện loại 2 (If I were you)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (62, 7, 'If I were you, I ___ buy that car.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (62, 'will', FALSE), 
    (62, 'would', TRUE), 
    (62, 'am', FALSE);

    -- Câu 63: Đúng/Sai (Lý thuyết loại 2)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (63, 7, 'True or False: Type 2 conditional describes real situations in the present.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (63, 'True', FALSE), 
    (63, 'False', TRUE); -- Sai, loại 2 là không có thật (unreal)

    -- Câu 64: Cấu trúc Unless (Trừ khi)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (64, 7, 'Unless you hurry, you ___ miss the bus.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (64, 'will', TRUE), 
    (64, 'would', FALSE), 
    (64, 'won''t', FALSE);

    -- Câu 65: Sắp xếp câu (Loại 2 - If I were rich)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (65, 7, 'Arrange: rich / If / I / were / travel / would / I', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (65, 'If', TRUE), 
    (65, 'I', TRUE), 
    (65, 'were', TRUE), 
    (65, 'rich', TRUE), 
    (65, 'I', TRUE), 
    (65, 'would', TRUE), 
    (65, 'travel', TRUE);

    -- Câu 66: Điều kiện loại 0 (Sự thật hiển nhiên)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (66, 7, 'If you mix red and blue, you ___ purple.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (66, 'get', TRUE), 
    (66, 'will get', FALSE), 
    (66, 'got', FALSE);

    -- Câu 67: Chọn nhiều đáp án (Câu đúng ngữ pháp)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (67, 7, 'Select TWO correct conditional sentences:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (67, 'If I go, I will buy it.', TRUE),       -- Loại 1 đúng
    (67, 'If I go, I would buy it.', FALSE),      -- Sai
    (67, 'If I went, I would buy it.', TRUE),    -- Loại 2 đúng
    (67, 'If I went, I will buy it.', FALSE);     -- Sai

    -- Câu 68: Điền từ (Chia động từ loại 2)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (68, 7, 'If she ___ (study) harder, she would pass the exam.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (68, 'studied', TRUE);

    -- Câu 69: Điều kiện loại 2 (Động từ bất quy tắc See -> Saw)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (69, 7, 'What would you do if you ___ a ghost?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (69, 'see', FALSE), 
    (69, 'saw', TRUE), 
    (69, 'seen', FALSE);

    -- Câu 70: Điều kiện loại 1 (Vế If chia hiện tại đơn)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (70, 7, 'I will call you if he ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (70, 'comes', TRUE), 
    (70, 'will come', FALSE), 
    (70, 'came', FALSE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 8 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (8, 'Test 8: Reported Speech (Medium)', 2, 'audio/test8.mp3', 1360)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 8 (ID 71-80)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 71 AND 80;
    DELETE FROM questions WHERE id BETWEEN 71 AND 80;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 8 (ID 71 -> 80)
    -- ============================================================

    -- Câu 71: Lùi thì (Hiện tại đơn -> Quá khứ đơn)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (71, 8, 'He said: "I am tired." -> He said he ___ tired.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (71, 'was', TRUE), 
    (71, 'is', FALSE), 
    (71, 'were', FALSE);

    -- Câu 72: Câu mệnh lệnh (Imperative -> To V)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (72, 8, 'She told me ___ close the door.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (72, 'to', TRUE), 
    (72, 'not', FALSE), 
    (72, 'don''t', FALSE);

    -- Câu 73: Câu hỏi Yes/No (Will -> Would)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (73, 8, 'Direct: "Will you go?" -> Reported: He asked if I ___ go.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (73, 'would', TRUE), 
    (73, 'will', FALSE), 
    (73, 'did', FALSE);

    -- Câu 74: Đúng/Sai (Đổi trạng từ thời gian)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (74, 8, 'True or False: In reported speech, "Tomorrow" becomes "The previous day".', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (74, 'True', FALSE), 
    (74, 'False', TRUE); -- Sai, phải là "The following day" hoặc "The next day"

    -- Câu 75: Chọn nhiều đáp án (Động từ trần thuật)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (75, 8, 'Select TWO common reporting verbs:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (75, 'Told', TRUE), 
    (75, 'Talked', FALSE), 
    (75, 'Asked', TRUE), 
    (75, 'Spoke', FALSE);

    -- Câu 76: Trật tự từ trong câu hỏi gián tiếp (Wh-question)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (76, 8, 'He asked me where ___.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (76, 'I lived', TRUE), 
    (76, 'did I live', FALSE), 
    (76, 'do I live', FALSE);

    -- Câu 77: Sắp xếp câu (Cấu trúc Said that)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (77, 8, 'Arrange: said / She / that / she / happy / was', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (77, 'She', TRUE), 
    (77, 'said', TRUE), 
    (77, 'that', TRUE), 
    (77, 'she', TRUE), 
    (77, 'was', TRUE), 
    (77, 'happy', TRUE);

    -- Câu 78: Lùi thì Modal Verbs (Can -> Could)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (78, 8, 'Direct: "I can swim." -> Reported: He said he ___ swim.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (78, 'could', TRUE), 
    (78, 'can', FALSE), 
    (78, 'able', FALSE);

    -- Câu 79: Điền từ (Từ nối If/Whether)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (79, 8, 'She asked: "Do you like it?" -> She asked ___ I liked it.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (79, 'if', TRUE); 
    -- Lưu ý: Backend nên chấp nhận cả 'whether', nhưng ở đây ta set 1 đáp án chuẩn 'if' cho dễ.

    -- Câu 80: Phân biệt Say và Tell
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (80, 8, 'He ___ me that he was busy.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (80, 'told', TRUE), 
    (80, 'said', FALSE), 
    (80, 'asked', FALSE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 9 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (9, 'Test 9: Relative Clauses (Medium)', 2, 'audio/test9.mp3', 1390)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 9 (ID 81-90)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 81 AND 90;
    DELETE FROM questions WHERE id BETWEEN 81 AND 90;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 9 (ID 81 -> 90)
    -- ============================================================

    -- Câu 81: Đại từ quan hệ chỉ người (Chủ ngữ)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (81, 9, 'The man ___ called yesterday is here.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (81, 'who', TRUE), 
    (81, 'which', FALSE), 
    (81, 'whose', FALSE);

    -- Câu 82: Đại từ quan hệ chỉ vật
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (82, 9, 'This is the book ___ I bought.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (82, 'which', TRUE), 
    (82, 'who', FALSE), 
    (82, 'where', FALSE);

    -- Câu 83: Trạng từ quan hệ chỉ lý do
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (83, 9, 'Do you know the reason ___ he left?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (83, 'why', TRUE), 
    (83, 'which', FALSE), 
    (83, 'who', FALSE);

    -- Câu 84: Chọn nhiều đáp án (Đại từ chỉ người)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (84, 9, 'Select TWO relative pronouns used for people:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (84, 'Who', TRUE), 
    (84, 'Which', FALSE), 
    (84, 'Whom', TRUE), 
    (84, 'Where', FALSE);

    -- Câu 85: Đại từ quan hệ chỉ sở hữu (Whose)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (85, 9, 'The boy ___ father is a doctor is my friend.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (85, 'whose', TRUE), 
    (85, 'who', FALSE), 
    (85, 'which', FALSE);

    -- Câu 86: Sắp xếp câu (Mệnh đề quan hệ chỉ nơi chốn)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (86, 9, 'Arrange: house / This / the / is / where / live / I', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (86, 'This', TRUE), 
    (86, 'is', TRUE), 
    (86, 'the', TRUE), 
    (86, 'house', TRUE), 
    (86, 'where', TRUE), 
    (86, 'I', TRUE), 
    (86, 'live', TRUE);

    -- Câu 87: Đúng/Sai (Quy tắc dùng "That" trong mệnh đề không xác định)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (87, 9, 'True or False: We can use "That" after a comma (Non-defining clause).', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (87, 'True', FALSE), 
    (87, 'False', TRUE); -- Sai, không dùng "that" sau dấu phẩy

    -- Câu 88: Điền từ (Sở hữu)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (88, 9, 'I met a girl ___ (possessive) name was Sarah.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (88, 'whose', TRUE);

    -- Câu 89: Đại từ quan hệ (Vật/Nơi chốn - Cần phân biệt)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (89, 9, 'The city ___ we visited was beautiful.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (89, 'which', TRUE), -- Vì "visited" tác động trực tiếp lên "city" (tân ngữ), không phải "in the city"
    (89, 'where', FALSE), 
    (89, 'who', FALSE);

    -- Câu 90: Nối câu
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (90, 9, 'Combine: "I saw the dog. The dog bit me." -> "I saw the dog ___ bit me."', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (90, 'which', TRUE), 
    (90, 'who', FALSE), 
    (90, 'it', FALSE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 9 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (9, 'Test 9: Relative Clauses (Medium)', 2, 'audio/test9.mp3', 1390)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 9 (ID 81-90)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 81 AND 90;
    DELETE FROM questions WHERE id BETWEEN 81 AND 90;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 9 (ID 81 -> 90)
    -- ============================================================

    -- Câu 81: Đại từ quan hệ chỉ người (Chủ ngữ)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (81, 9, 'The man ___ called yesterday is here.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (81, 'who', TRUE), 
    (81, 'which', FALSE), 
    (81, 'whose', FALSE);

    -- Câu 82: Đại từ quan hệ chỉ vật
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (82, 9, 'This is the book ___ I bought.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (82, 'which', TRUE), 
    (82, 'who', FALSE), 
    (82, 'where', FALSE);

    -- Câu 83: Trạng từ quan hệ chỉ lý do
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (83, 9, 'Do you know the reason ___ he left?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (83, 'why', TRUE), 
    (83, 'which', FALSE), 
    (83, 'who', FALSE);

    -- Câu 84: Chọn nhiều đáp án (Đại từ chỉ người)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (84, 9, 'Select TWO relative pronouns used for people:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (84, 'Who', TRUE), 
    (84, 'Which', FALSE), 
    (84, 'Whom', TRUE), 
    (84, 'Where', FALSE);

    -- Câu 85: Đại từ quan hệ chỉ sở hữu (Whose)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (85, 9, 'The boy ___ father is a doctor is my friend.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (85, 'whose', TRUE), 
    (85, 'who', FALSE), 
    (85, 'which', FALSE);

    -- Câu 86: Sắp xếp câu (Mệnh đề quan hệ chỉ nơi chốn)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (86, 9, 'Arrange: house / This / the / is / where / live / I', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (86, 'This', TRUE), 
    (86, 'is', TRUE), 
    (86, 'the', TRUE), 
    (86, 'house', TRUE), 
    (86, 'where', TRUE), 
    (86, 'I', TRUE), 
    (86, 'live', TRUE);

    -- Câu 87: Đúng/Sai (Quy tắc dùng "That" trong mệnh đề không xác định)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (87, 9, 'True or False: We can use "That" after a comma (Non-defining clause).', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (87, 'True', FALSE), 
    (87, 'False', TRUE); -- Sai, không dùng "that" sau dấu phẩy

    -- Câu 88: Điền từ (Sở hữu)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (88, 9, 'I met a girl ___ (possessive) name was Sarah.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (88, 'whose', TRUE);

    -- Câu 89: Đại từ quan hệ (Vật/Nơi chốn - Cần phân biệt)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (89, 9, 'The city ___ we visited was beautiful.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (89, 'which', TRUE), -- Vì "visited" tác động trực tiếp lên "city" (tân ngữ), không phải "in the city"
    (89, 'where', FALSE), 
    (89, 'who', FALSE);

    -- Câu 90: Nối câu
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (90, 9, 'Combine: "I saw the dog. The dog bit me." -> "I saw the dog ___ bit me."', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (90, 'which', TRUE), 
    (90, 'who', FALSE), 
    (90, 'it', FALSE); -- Phải có dấu chấm phẩy ở đây
    -- ============================================================
    -- TẠO BÀI TEST SỐ 11 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (11, 'Test 11: Advanced Structure (Hard)', 3, 'audio/test11.mp3', 1500)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 11 (ID 101-110)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 101 AND 110;
    DELETE FROM questions WHERE id BETWEEN 101 AND 110;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 11 (ID 101 -> 110)
    -- ============================================================

    -- Câu 101: Đảo ngữ với Never (Fill in blank)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (101, 11, 'Never ___ (I / see) such a beautiful bird.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (101, 'have I seen', TRUE);

    -- Câu 102: Thành ngữ (Idiom - Piece of cake)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (102, 11, 'The exam was a piece of ___. (Very easy)', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (102, 'cake', TRUE), 
    (102, 'candy', FALSE), 
    (102, 'pie', FALSE), 
    (102, 'pizza', FALSE);

    -- Câu 103: Chọn nhiều đáp án (Phrasal Verb - Give up)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (103, 11, 'Select TWO meanings/synonyms for "GIVE UP":', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (103, 'Stop doing something', TRUE), 
    (103, 'Quit', TRUE), 
    (103, 'Continue', FALSE), 
    (103, 'Start', FALSE);

    -- Câu 104: Sắp xếp câu (Đảo ngữ câu điều kiện loại 3)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (104, 11, 'Arrange: known / Had / I / would / come / I / have', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (104, 'Had', TRUE), 
    (104, 'I', TRUE), 
    (104, 'known', TRUE), 
    (104, 'I', TRUE), 
    (104, 'would', TRUE), 
    (104, 'have', TRUE), 
    (104, 'come', TRUE);

    -- Câu 105: Mệnh đề quan hệ (Whom - Tân ngữ chỉ người)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (105, 11, 'The man, ___ I spoke to, is my boss.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (105, 'whom', TRUE), 
    (105, 'who', FALSE), 
    (105, 'which', FALSE), 
    (105, 'that', FALSE);

    -- Câu 106: Cấu trúc đảo ngữ (No sooner... than)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (106, 11, 'No sooner had I arrived ___ the phone rang.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (106, 'than', TRUE), 
    (106, 'when', FALSE), 
    (106, 'then', FALSE);

    -- Câu 107: Câu ước (Wish + Quá khứ hoàn thành)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (107, 11, 'I wish I ___ (know) the answer yesterday.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (107, 'had known', TRUE), 
    (107, 'knew', FALSE), 
    (107, 'know', FALSE);

    -- Câu 108: Cấu trúc giả định (It's high time + Past Simple)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (108, 11, 'It is high time we ___ home.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (108, 'went', TRUE), 
    (108, 'go', FALSE), 
    (108, 'gone', FALSE);

    -- Câu 109: Sự hòa hợp chủ ngữ (Neither...nor)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (109, 11, 'Neither the teacher nor the students ___ aware of the fire.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (109, 'were', TRUE), -- Chia theo chủ ngữ gần nhất (students - số nhiều)
    (109, 'was', FALSE), 
    (109, 'is', FALSE);

    -- Câu 110: Collocation (Make an effort)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (110, 11, 'Select the correct collocation: "___ an effort"', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (110, 'Make', TRUE), 
    (110, 'Do', FALSE), 
    (110, 'Create', FALSE);
    -- ============================================================
    -- TẠO BÀI TEST SỐ 12 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (12, 'Test 12: Inversion & Emphasis (Hard)', 3, 'audio/test12.mp3', 1540)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 12 (ID 111-120)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 111 AND 120;
    DELETE FROM questions WHERE id BETWEEN 111 AND 120;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 12 (ID 111 -> 120)
    -- ============================================================

    -- Câu 111: Đảo ngữ với Rarely (Điền từ)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (111, 12, 'Rarely ___ (I / eat) sushi.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (111, 'do I eat', TRUE);

    -- Câu 112: Đảo ngữ với Little (Biết ít/không biết gì)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (112, 12, '___ did I know the truth about him.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (112, 'Little', TRUE), 
    (112, 'Small', FALSE), 
    (112, 'Few', FALSE);

    -- Câu 113: Đảo ngữ với Not only (Đảo to be)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (113, 12, 'Not only ___ smart, but also kind.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (113, 'is he', TRUE), 
    (113, 'he is', FALSE), 
    (113, 'he be', FALSE);

    -- Câu 114: Sắp xếp câu (On no account - Không đời nào)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (114, 12, 'Arrange: account / On / no / you / leave / should', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (114, 'On', TRUE), 
    (114, 'no', TRUE), 
    (114, 'account', TRUE), 
    (114, 'should', TRUE), 
    (114, 'you', TRUE), 
    (114, 'leave', TRUE);

    -- Câu 115: Câu chẻ (Cleft Sentence - It was... that)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (115, 12, 'It was in Paris ___ we met, not London.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (115, 'that', TRUE), 
    (115, 'where', FALSE), 
    (115, 'when', FALSE);

    -- Câu 116: Chọn nhiều đáp án (Trạng từ phủ định dùng đảo ngữ)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (116, 12, 'Select TWO negative adverbs used in inversion:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (116, 'Seldom', TRUE), 
    (116, 'Always', FALSE), 
    (116, 'Hardly', TRUE), 
    (116, 'Often', FALSE);

    -- Câu 117: Đảo ngữ giới từ chỉ nơi chốn (Here comes...)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (117, 12, '___ comes the bus!', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (117, 'Here', TRUE), 
    (117, 'There', FALSE), 
    (117, 'Where', FALSE);

    -- Câu 118: Đảo ngữ với Only when
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (118, 12, 'Only when I called her ___ she answer.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (118, 'did', TRUE), 
    (118, 'does', FALSE), 
    (118, 'do', FALSE);

    -- Câu 119: Đảo ngữ với So... that
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (119, 12, 'So beautiful ___ that everyone looked at her.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (119, 'was she', TRUE), 
    (119, 'she was', FALSE), 
    (119, 'is she', FALSE);

    -- Câu 120: Đúng/Sai (Đảo ngữ với đại từ)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (120, 12, 'True or False: "Here comes he" is correct.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (120, 'True', FALSE), 
    (120, 'False', TRUE); 
    -- Giải thích: Với đại từ (he/she/it), không đảo ngữ động từ ra trước. Phải là "Here he comes".
    -- ============================================================
    -- TẠO BÀI TEST SỐ 13 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (13, 'Test 13: Idioms & Phrasal Verbs (Hard)', 3, 'audio/test13.mp3', 1580)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 13 (ID 121-130)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 121 AND 130;
    DELETE FROM questions WHERE id BETWEEN 121 AND 130;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 13 (ID 121 -> 130)
    -- ============================================================

    -- Câu 121: Phrasal Verb (Quit -> Give up)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (121, 13, 'He decided to ___ smoking. (Quit)', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (121, 'give up', TRUE), 
    (121, 'give in', FALSE), 
    (121, 'give out', FALSE);

    -- Câu 122: Phrasal Verb (Cancel -> Call off)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (122, 13, 'The meeting was ___ due to rain. (Cancelled)', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (122, 'called off', TRUE), 
    (122, 'put off', FALSE), 
    (122, 'taken off', FALSE);

    -- Câu 123: Chọn nhiều đáp án (Idioms mang nghĩa Chúc may mắn)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (123, 13, 'Select TWO idioms meaning "Good luck":', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (123, 'Break a leg', TRUE), 
    (123, 'Fingers crossed', TRUE), 
    (123, 'Miss the boat', FALSE), 
    (123, 'Cold feet', FALSE);

    -- Câu 124: Giới từ đi với Look forward (to)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (124, 13, 'I am looking ___ to the holiday.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (124, 'forward', TRUE), 
    (124, 'for', FALSE), 
    (124, 'after', FALSE);

    -- Câu 125: Sắp xếp câu (Thành ngữ: Spill the beans - Lộ bí mật)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (125, 13, 'Arrange: beans / He / the / spilled', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (125, 'He', TRUE), 
    (125, 'spilled', TRUE), 
    (125, 'the', TRUE), 
    (125, 'beans', TRUE);

    -- Câu 126: Phrasal Verb (Đón ai đó - Pick up)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (126, 13, 'Can you ___ me up at the airport?', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (126, 'pick', TRUE), 
    (126, 'take', FALSE), 
    (126, 'get', FALSE);

    -- Câu 127: Điền từ (Idiom: Cost an arm and a leg - Rất đắt)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (127, 13, 'It costs an ___ and a leg.', 'FILL_IN_BLANK');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (127, 'arm', TRUE);

    -- Câu 128: Idiom (See eye to eye - Đồng quan điểm)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (128, 13, 'I don''t see ___ to eye with him.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (128, 'eye', TRUE), 
    (128, 'ear', FALSE), 
    (128, 'nose', FALSE);

    -- Câu 129: Phrasal Verb (Hết sạch - Run out of)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (129, 13, 'We ran ___ of gas.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (129, 'out', TRUE), 
    (129, 'away', FALSE), 
    (129, 'over', FALSE);

    -- Câu 130: Đúng/Sai (Nghĩa của Break a leg)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (130, 13, 'True or False: "Break a leg" means getting hurt.', 'TRUE_FALSE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (130, 'True', FALSE), 
    (130, 'False', TRUE); -- Sai, nó có nghĩa là Chúc may mắn
    -- ============================================================
    -- TẠO BÀI TEST SỐ 14 (Nếu chưa có)
    -- ============================================================
    INSERT INTO tests (id, name, level, audio_url, difficulty_rating) VALUES 
    (14, 'Test 14: Complex Clauses (Hard)', 3, 'audio/test14.mp3', 1620)
ON CONFLICT (id) DO NOTHING;

    -- ============================================================
    -- XÓA DỮ LIỆU CŨ CỦA TEST 14 (ID 131-140)
    -- ============================================================
    DELETE FROM answer_options WHERE question_id BETWEEN 131 AND 140;
    DELETE FROM questions WHERE id BETWEEN 131 AND 140;

    -- ============================================================
    -- NỘI DUNG CÂU HỎI TEST 14 (ID 131 -> 140)
    -- ============================================================

    -- Câu 131: Rút gọn mệnh đề cùng chủ ngữ (Feeling tired)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (131, 14, '___ tired, he went to bed early.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (131, 'Feeling', TRUE), 
    (131, 'Felt', FALSE), 
    (131, 'To feel', FALSE);

    -- Câu 132: Câu giả định với Suggest (Suggest + S + (should) V-bare)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (132, 14, 'I suggest that he ___ a doctor immediately.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (132, 'see', TRUE), 
    (132, 'sees', FALSE), 
    (132, 'saw', FALSE);

    -- Câu 133: Chọn nhiều đáp án (Câu giả định đúng)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (133, 14, 'Select TWO sentences using correct Subjunctive Mood:', 'MULTIPLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (133, 'I wish I were rich.', TRUE), 
    (133, 'I insist he stay here.', TRUE), 
    (133, 'I wish I am rich.', FALSE), 
    (133, 'It is vital that she goes.', FALSE); -- Phải là "go"

    -- Câu 134: Phân từ hoàn thành (Having + P2)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (134, 14, '___ seen the movie twice, I didn''t want to go again.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (134, 'Having', TRUE), 
    (134, 'Have', FALSE), 
    (134, 'Had', FALSE);

    -- Câu 135: Sắp xếp câu (Đảo ngữ điều kiện loại 3)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (135, 14, 'Arrange: known / I / had / truth / the / If', 'ARRANGE_SENTENCE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (135, 'If', TRUE), 
    (135, 'I', TRUE), 
    (135, 'had', TRUE), 
    (135, 'known', TRUE), 
    (135, 'the', TRUE), 
    (135, 'truth', TRUE);

    -- Câu 136: Cấu trúc tính từ + That + S + V-bare (It is essential)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (136, 14, 'It is essential that she ___ on time.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (136, 'be', TRUE), 
    (136, 'is', FALSE), 
    (136, 'was', FALSE);

    -- Câu 137: Giới từ + V-ing (Despite being)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (137, 14, 'Despite ___ late, he finished the job.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (137, 'being', TRUE), 
    (137, 'be', FALSE), 
    (137, 'is', FALSE);

    -- Câu 138: Liên từ thời gian (While vs During)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (138, 14, '___ walking down the street, I met John.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (138, 'While', TRUE), 
    (138, 'During', FALSE), 
    (138, 'Since', FALSE);

    -- Câu 139: Cấu trúc As if/As though (Như thể là - Unreal)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (139, 14, 'He talks as if he ___ the boss.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (139, 'were', TRUE), 
    (139, 'was', FALSE), 
    (139, 'is', FALSE);

    -- Câu 140: Cụm từ cố định (Given the...)
    INSERT INTO questions (id, test_id, question_text, question_type) VALUES 
    (140, 14, 'Given the ___, we should stop now.', 'SINGLE_CHOICE');
    INSERT INTO answer_options (question_id, option_text, is_correct) VALUES 
    (140, 'situation', TRUE), 
    (140, 'place', FALSE), 
    (140, 'time', FALSE);

    -- ============================================================
    -- BƯỚC 4: TẠO DỮ LIỆU MẪU CHO PRONUNCIATION_SAMPLES
    -- ============================================================
    INSERT INTO pronunciation_samples (category, term, ipa, description, image_url, audio_url) VALUES
    ('Hội họa', 'Paint', '/peɪnt/', 'Màu sơn', 'https://cdn.pixabay.com/photo/2016/03/31/19/58/art-1295507_1280.png', 'https://cdn.pixabay.com/download/audio/2022/03/15/audio_4e084c12b0.mp3?filename=soft-paint-brush-ambient-19417.mp3'),
    ('Hội họa', 'Brush', '/brʌʃ/', 'Cọ vẽ', 'https://cdn.pixabay.com/photo/2017/08/27/10/16/interior-2685521_1280.jpg', 'https://cdn.pixabay.com/download/audio/2022/03/15/audio_a2a82e6a9e.mp3?filename=paint-colors-19415.mp3'),
    ('Thực phẩm', 'Apple', '/ˈæp.l̩/', 'Quả táo', NULL, NULL),
    ('Thực phẩm', 'Water', '/ˈwɔː.tər/', 'Nước', NULL, NULL),
    ('Gia đình', 'Family', '/ˈfæm.əl.i/', 'Gia đình', NULL, NULL),
    ('Gia đình', 'Mother', '/ˈmʌð.ər/', 'Mẹ', NULL, NULL),
    ('Gia đình', 'Father', '/ˈfɑː.ðər/', 'Cha', NULL, NULL),
    ('Màu sắc', 'Red', '/red/', 'Màu đỏ', NULL, NULL),
    ('Màu sắc', 'Blue', '/bluː/', 'Màu xanh dương', NULL, NULL),
    ('Màu sắc', 'Green', '/ɡriːn/', 'Màu xanh lá', NULL, NULL);

    -- ============================================================
    -- BƯỚC 5: TẠO DỮ LIỆU MẪU CHO MEDIA_ASSETS (Nếu cần)
    -- ============================================================
    -- Media assets thường được upload qua admin panel, không cần dữ liệu mẫu
    -- Nếu cần có thể thêm sau

    -- ============================================================
    -- BƯỚC 6: TẠO DỮ LIỆU MẪU CHO CLASSES VÀ CLASS_MEMBERS
    -- ============================================================
    -- Tạo một lớp học mẫu cho teacher1
    INSERT INTO classes (id, class_name, class_code, teacher_id, created_at, announcement) VALUES
    (1, 'English Class A1', 'ABC123', 1, NOW(), 'Chào mừng các bạn đến với lớp học tiếng Anh A1!');

    -- Thêm testuser vào lớp học
    INSERT INTO class_members (class_id, account_id, joined_at) VALUES
    (1, 2, NOW());

-- Explicit IDs above do not advance PostgreSQL identity sequences.
SELECT setval(pg_get_serial_sequence('app.accounts', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM accounts;
SELECT setval(pg_get_serial_sequence('app.lessons', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM lessons;
SELECT setval(pg_get_serial_sequence('app.conversations', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM conversations;
SELECT setval(pg_get_serial_sequence('app.tests', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM tests;
SELECT setval(pg_get_serial_sequence('app.questions', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM questions;
SELECT setval(pg_get_serial_sequence('app.classes', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM classes;
