package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.dto.AccountDTO;
import com.ptit.englishlearningsuite.dto.AdminAccountRequest;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.PasswordResetToken;
import com.ptit.englishlearningsuite.repository.AccountRepository;
import com.ptit.englishlearningsuite.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    // ... (Giữ nguyên các hàm getCurrentAccount, login, createAccountByAdmin, updateAccountByAdmin, deleteAccountByAdmin, findByUsername, convertToDto, normalizeRole) ...

    public Account getCurrentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("Người dùng chưa đăng nhập!");
        }
        String currentUsername = authentication.getName();
        return accountRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản: " + currentUsername));
    }

    public AccountDTO registerAccount(Account account) {
        if (accountRepository.findByUsername(account.getUsername()).isPresent()) {
            throw new IllegalStateException("Tên đăng nhập '" + account.getUsername() + "' đã tồn tại.");
        }
        if (accountRepository.existsByEmail(account.getEmail())) {
            throw new IllegalStateException("Email '" + account.getEmail() + "' đã được sử dụng.");
        }
        String phone = account.getPhoneNumber();
        if (phone != null && !phone.isEmpty()) {
            if (!phone.matches("\\d+")) {
                throw new IllegalStateException("Số điện thoại không hợp lệ.");
            }
            if (phone.length() < 10 || phone.length() > 11) {
                throw new IllegalStateException("Số điện thoại không hợp lệ (phải từ 10-11 số).");
            }
        }
        String encodedPassword = passwordEncoder.encode(account.getPassword());
        account.setPassword(encodedPassword);
        account.setRole("USER");
        Account savedAccount = accountRepository.save(account);
        return convertToDto(savedAccount);
    }

    public AccountDTO login(String username, String rawPassword) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Sai tên đăng nhập hoặc mật khẩu."));

        if (passwordEncoder.matches(rawPassword, account.getPassword())) {
            return convertToDto(account);
        } else {
            throw new RuntimeException("Sai tên đăng nhập hoặc mật khẩu.");
        }
    }

    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public AccountDTO createAccountByAdmin(AdminAccountRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Tên đăng nhập không được bỏ trống.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được bỏ trống.");
        }

        Optional<Account> existing = accountRepository.findByUsername(request.getUsername());
        if (existing.isPresent()) {
            throw new IllegalStateException("Tên đăng nhập '" + request.getUsername() + "' đã tồn tại.");
        }

        Account account = new Account();
        account.setUsername(request.getUsername().trim());
        account.setFullName(request.getFullName());
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        account.setRole(normalizeRole(request.getRole()));
        
        // Generate default email if not provided (required by database constraint)
        // Format: username@system.local to ensure uniqueness
        String defaultEmail = request.getUsername().trim().toLowerCase() + "@system.local";
        // Check if this email already exists (unlikely but possible)
        int counter = 1;
        while (accountRepository.existsByEmail(defaultEmail)) {
            defaultEmail = request.getUsername().trim().toLowerCase() + counter + "@system.local";
            counter++;
        }
        account.setEmail(defaultEmail);

        return convertToDto(accountRepository.save(account));
    }

    public AccountDTO updateAccountByAdmin(Long id, AdminAccountRequest request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với id: " + id));

        if (request.getFullName() != null) {
            account.setFullName(request.getFullName());
        }
        if (request.getRole() != null) {
            account.setRole(normalizeRole(request.getRole()));
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            account.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return convertToDto(accountRepository.save(account));
    }

    public void deleteAccountByAdmin(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản với id: " + id);
        }
        accountRepository.deleteById(id);
    }

    public Account findByUsername(String username) {
        return accountRepository.findByUsername(username).orElse(null);
    }

    private AccountDTO convertToDto(Account account) {
        AccountDTO dto = new AccountDTO();
        dto.setId(account.getId());
        dto.setUsername(account.getUsername());
        dto.setFullName(account.getFullName());
        dto.setRole(account.getRole());
        return dto;
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "USER";
        }
        return role.trim().toUpperCase();
    }

    @Transactional
    public void processForgotPassword(String email) {
        Account account = accountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với email: " + email));

        Optional<PasswordResetToken> oldTokenOpt = tokenRepository.findByAccount(account);

        if (oldTokenOpt.isPresent()) {
            PasswordResetToken oldToken = oldTokenOpt.get();

            java.time.LocalDateTime expiryDate = oldToken.getExpiryDate();

            java.time.LocalDateTime createdDate = expiryDate.minusMinutes(15);

            java.time.LocalDateTime now = java.time.LocalDateTime.now();

            long secondsPassed = java.time.temporal.ChronoUnit.SECONDS.between(createdDate, now);

            if (secondsPassed < 60) {
                long secondsLeft = 60 - secondsPassed;
                if (secondsLeft < 0) secondsLeft = 0;
                throw new RuntimeException("Bạn gửi yêu cầu quá nhanh. Vui lòng thử lại sau " + secondsLeft + " giây.");
            }

            tokenRepository.delete(oldToken);
            tokenRepository.flush();
        }

        String token = java.util.UUID.randomUUID().toString();
        PasswordResetToken myToken = new PasswordResetToken(token, account);
        tokenRepository.save(myToken);

        String resetUrl = "http://localhost:5173/reset-password?token=" + token;

        emailService.sendResetPasswordEmail(account.getEmail(), resetUrl);
    }

    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Link không hợp lệ hoặc token sai."));

        if (resetToken.isExpired()) {
            throw new RuntimeException("Link đã hết hạn. Vui lòng gửi lại yêu cầu mới.");
        }

        Account account = resetToken.getAccount();
        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(account);

        tokenRepository.delete(resetToken);
    }
}