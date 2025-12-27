package com.ptit.englishlearningsuite.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendResetPasswordEmail(String toEmail, String resetUrl) {
        // Sử dụng MimeMessage thay vì SimpleMailMessage để gửi HTML
        MimeMessage message = mailSender.createMimeMessage();

        try {
            // true nghĩa là có support multipart (đính kèm file, html...)
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("English Learning Suite <noreply@englishsuite.com>");
            helper.setTo(toEmail);
            helper.setSubject("Yêu cầu đặt lại mật khẩu");

            // Tạo nội dung HTML
            String htmlContent = """
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2 style="color: #2563EB;">Xin chào!</h2>
                    <p>Bạn đã yêu cầu đặt lại mật khẩu cho tài khoản English Learning Suite.</p>
                    <p>Vui lòng nhấn vào nút bên dưới để tạo mật khẩu mới (Link hết hạn sau 15 phút):</p>
                    
                    <a href="%s" style="
                        background-color: #2563EB;
                        color: white;
                        padding: 10px 20px;
                        text-decoration: none;
                        border-radius: 5px;
                        display: inline-block;
                        font-weight: bold;
                        margin: 10px 0;
                    ">
                        Đặt lại mật khẩu ngay
                    </a>
                    
                    <p style="margin-top: 20px; color: #666;">
                        Nếu nút bấm không hoạt động, bạn có thể copy link sau dán vào trình duyệt:<br>
                        <small>%s</small>
                    </p>
                    
                    <p>Nếu bạn không yêu cầu, vui lòng bỏ qua email này.</p>
                </body>
                </html>
                """.formatted(resetUrl, resetUrl); // Điền URL vào 2 chỗ %s

            // setHtml = true
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Lỗi khi gửi email: " + e.getMessage());
        }
    }
}