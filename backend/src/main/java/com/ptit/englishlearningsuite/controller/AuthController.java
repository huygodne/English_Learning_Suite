package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.AccountDTO;
import com.ptit.englishlearningsuite.dto.LoginRequest;
import com.ptit.englishlearningsuite.dto.LoginResponse;
import com.ptit.englishlearningsuite.dto.ResetPasswordRequestDTO;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.service.AccountService;
import com.ptit.englishlearningsuite.service.CustomUserDetailsService;
import com.ptit.englishlearningsuite.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Account account) {
        try {
            AccountDTO accountDto = accountService.registerAccount(account);
            return ResponseEntity.ok(accountDto);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            // Xác thực thông tin đăng nhập
            accountService.login(loginRequest.getUsername(), loginRequest.getPassword());

            // Lấy thông tin UserDetails để tạo token
            final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());

            // Tạo token
            final String jwt = jwtUtil.generateToken(userDetails);

            // Trả về token cho client
            LoginResponse response = new LoginResponse();
            response.setJwt(jwt);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
            }

            String username = authentication.getName();
            Account account = accountService.findByUsername(username);
            
            if (account == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            AccountDTO accountDto = new AccountDTO();
            accountDto.setId(account.getId());
            accountDto.setUsername(account.getUsername());
            accountDto.setFullName(account.getFullName());
            accountDto.setRole(account.getRole());
            
            return ResponseEntity.ok(accountDto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Endpoint để kiểm tra token còn hợp lệ không
     * Frontend có thể gọi endpoint này khi refresh trang để kiểm tra token
     */
    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token không hợp lệ hoặc đã hết hạn");
            }

            String username = authentication.getName();
            Account account = accountService.findByUsername(username);
            
            if (account == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            // Token hợp lệ, trả về thông tin user
            AccountDTO accountDto = new AccountDTO();
            accountDto.setId(account.getId());
            accountDto.setUsername(account.getUsername());
            accountDto.setFullName(account.getFullName());
            accountDto.setRole(account.getRole());
            
            return ResponseEntity.ok(accountDto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token không hợp lệ");
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        try {
            accountService.processForgotPassword(email);
            return ResponseEntity.ok("Vui lòng kiểm tra email để lấy link đặt lại mật khẩu.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // API 2: Đặt mật khẩu mới (Frontend gửi token + pass mới)
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequestDTO request) {
        try {
            accountService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok("Đổi mật khẩu thành công! Bạn có thể đăng nhập ngay.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint debug để kiểm tra authentication và authorities
     */
    @GetMapping("/debug/auth")
    public ResponseEntity<?> debugAuth() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            java.util.Map<String, Object> debugInfo = new java.util.HashMap<>();

            if (authentication == null) {
                debugInfo.put("authenticated", false);
                debugInfo.put("message", "No authentication found");
                return ResponseEntity.ok(debugInfo);
            }

            debugInfo.put("authenticated", authentication.isAuthenticated());
            debugInfo.put("username", authentication.getName());
            debugInfo.put("authorities", authentication.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .collect(java.util.stream.Collectors.toList()));

            // Lấy thông tin từ database
            Account account = accountService.findByUsername(authentication.getName());
            if (account != null) {
                debugInfo.put("databaseRole", account.getRole());
                debugInfo.put("accountId", account.getId());
            }

            return ResponseEntity.ok(debugInfo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}