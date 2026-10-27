package com.medilink.controller;

import com.medilink.config.JwtUtils;
import com.medilink.dto.*;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.exception.UnauthorizedException;
import com.medilink.model.RefreshToken;
import com.medilink.model.User;
import com.medilink.repository.UserRepository;
import com.medilink.service.AuditLogService;
import com.medilink.service.OtpService;
import com.medilink.service.RefreshTokenService;
import com.medilink.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpServletRequest) {
        
        User registered = userService.registerUser(request);
        String ip = httpServletRequest.getRemoteAddr();
        String userAgent = httpServletRequest.getHeader("User-Agent");

        auditLogService.logEvent(registered, "USER_REGISTER", ip, userAgent, "Registered role: " + registered.getRole());

        ApiResponse<UserResponse> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Registration successful. Please check your email for the verification code.",
                new UserResponse(registered)
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> loginUser(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpServletRequest) {
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            auditLogService.logEvent(null, "LOGIN_FAILED", httpServletRequest.getRemoteAddr(), 
                    httpServletRequest.getHeader("User-Agent"), "Failed login attempt on email: " + request.getEmail());
            throw new BadRequestException("Invalid email or password");
        }

        if (!user.getIsVerified()) {
            throw new UnauthorizedException("Your email is not verified yet. Please verify to sign in.");
        }

        String accessToken = jwtUtils.generateJwtToken(user.getEmail(), user.getRole().name());
        String ip = httpServletRequest.getRemoteAddr();
        String userAgent = httpServletRequest.getHeader("User-Agent");
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId(), userAgent);

        auditLogService.logEvent(user, "USER_LOGIN", ip, userAgent, "Authenticated session created");
        
        // Publish login event
        eventPublisher.publish(new com.medilink.core.events.LoginSuccessEvent(user.getId(), user.getEmail(), ip, userAgent));

        AuthResponse authResponse = new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                new UserResponse(user)
        );

        ApiResponse<AuthResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Login successful",
                authResponse
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenRefreshResponse>> refreshToken(
            @Valid @RequestBody TokenRefreshRequest request,
            HttpServletRequest httpServletRequest) {
        
        String requestRefreshToken = request.getRefreshToken();

        TokenRefreshResponse refreshResponse = refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String accessToken = jwtUtils.generateJwtToken(user.getEmail(), user.getRole().name());
                    auditLogService.logEvent(user, "TOKEN_REFRESH", httpServletRequest.getRemoteAddr(), 
                            httpServletRequest.getHeader("User-Agent"), "Access token rotated successfully");
                    return new TokenRefreshResponse(accessToken, requestRefreshToken);
                })
                .orElseThrow(() -> new BadRequestException("Refresh token is not in database!"));

        ApiResponse<TokenRefreshResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Token refreshed successfully",
                refreshResponse
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<String>> verifyEmail(
            @Valid @RequestBody OtpVerificationRequest request,
            HttpServletRequest httpServletRequest) {
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        otpService.verifyOtp(request.getEmail(), request.getCode(), "EMAIL_VERIFICATION");
        user.setIsVerified(true);
        userRepository.save(user);

        auditLogService.logEvent(user, "EMAIL_VERIFIED", httpServletRequest.getRemoteAddr(), 
                httpServletRequest.getHeader("User-Agent"), "Email verified successfully");

        // Publish verification event
        eventPublisher.publish(new com.medilink.core.events.UserVerifiedEvent(user.getId(), user.getId(), user.getEmail()));

        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Email verified successfully. You can now log in.",
                "VERIFIED"
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<String>> resendOtp(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpServletRequest) {
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getIsVerified()) {
            throw new BadRequestException("Email is already verified");
        }

        otpService.generateOtp(user, "EMAIL_VERIFICATION");
        auditLogService.logEvent(user, "OTP_RESENT", httpServletRequest.getRemoteAddr(), 
                httpServletRequest.getHeader("User-Agent"), "Verification OTP resent");

        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Verification code resent successfully.",
                "SENT"
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpServletRequest) {
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        otpService.generateOtp(user, "PASSWORD_RESET");
        auditLogService.logEvent(user, "FORGOT_PASSWORD_REQUEST", httpServletRequest.getRemoteAddr(), 
                httpServletRequest.getHeader("User-Agent"), "Password reset OTP requested");

        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Password reset verification code sent to your email.",
                "SENT"
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            HttpServletRequest httpServletRequest) {
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        otpService.verifyOtp(request.getEmail(), request.getCode(), "PASSWORD_RESET");
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all existing sessions upon password reset for security
        refreshTokenService.deleteByUser(user.getId());

        auditLogService.logEvent(user, "PASSWORD_RESET", httpServletRequest.getRemoteAddr(), 
                httpServletRequest.getHeader("User-Agent"), "Password reset successfully. Sessions revoked.");

        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Password has been reset successfully.",
                "RESET"
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logoutUser(
            @Valid @RequestBody TokenRefreshRequest request,
            HttpServletRequest httpServletRequest) {
        
        String requestRefreshToken = request.getRefreshToken();
        Optional<RefreshToken> tokenOpt = refreshTokenService.findByToken(requestRefreshToken);

        if (tokenOpt.isPresent()) {
            User user = tokenOpt.get().getUser();
            refreshTokenService.deleteByToken(requestRefreshToken);
            auditLogService.logEvent(user, "USER_LOGOUT", httpServletRequest.getRemoteAddr(), 
                    httpServletRequest.getHeader("User-Agent"), "Logged out device session");
        }

        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Logged out successfully",
                "SUCCESS"
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout-all")
    public ResponseEntity<ApiResponse<String>> logoutAll(
            HttpServletRequest httpServletRequest) {
        
        String authHeader = httpServletRequest.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtils.validateJwtToken(token)) {
                String email = jwtUtils.getEmailFromJwtToken(token);
                User user = userRepository.findByEmail(email).orElse(null);
                if (user != null) {
                    refreshTokenService.deleteByUser(user.getId());
                    auditLogService.logEvent(user, "USER_LOGOUT_ALL", httpServletRequest.getRemoteAddr(), 
                            httpServletRequest.getHeader("User-Agent"), "Logged out of all device sessions");
                }
            }
        }

        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Logged out of all devices successfully",
                "SUCCESS"
        );
        return ResponseEntity.ok(response);
    }
}
