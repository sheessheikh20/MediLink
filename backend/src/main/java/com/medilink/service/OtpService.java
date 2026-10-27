package com.medilink.service;

import com.medilink.exception.BadRequestException;
import com.medilink.model.User;
import com.medilink.model.VerificationOtp;
import com.medilink.repository.VerificationOtpRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Random;

@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);

    @Autowired
    private VerificationOtpRepository otpRepository;

    @Transactional
    public String generateOtp(User user, String purpose) {
        String code = String.format("%06d", new Random().nextInt(999999));
        Instant expiryTime = Instant.now().plusSeconds(600); // 10 minutes expiry

        VerificationOtp otp = new VerificationOtp(user, user.getEmail(), code, purpose, expiryTime);
        otpRepository.save(otp);

        // Logging the OTP in SLF4J console to mock email sending
        log.info("----------------------------------------------------------------");
        log.info("SMTP MOCK EMAIL: Sending OTP to {} | Purpose: {} | Code: {}", 
                 user.getEmail(), purpose, code);
        log.info("----------------------------------------------------------------");

        return code;
    }

    @Transactional
    public VerificationOtp verifyOtp(String email, String code, String purpose) {
        VerificationOtp otp = otpRepository.findByEmailAndCodeAndPurposeAndIsUsedFalse(email, code, purpose)
                .orElseThrow(() -> new BadRequestException("Invalid or already used verification code"));

        if (otp.getExpiryTime().isBefore(Instant.now())) {
            throw new BadRequestException("Verification code has expired");
        }

        otp.setIsUsed(true);
        return otpRepository.save(otp);
    }
}
