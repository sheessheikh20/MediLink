package com.medilink.repository;

import com.medilink.model.VerificationOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerificationOtpRepository extends JpaRepository<VerificationOtp, Long> {
    Optional<VerificationOtp> findByEmailAndCodeAndPurposeAndIsUsedFalse(String email, String code, String purpose);
}
