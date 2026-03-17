package com.sg.threedsecure.webauth.repository;

import com.sg.threedsecure.webauth.model.entity.OtpRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<OtpRecord, Long> {
    Optional<OtpRecord> findFirstByCardNumberAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(String cardNumber, String otpCode);
    Optional<OtpRecord> findFirstByCardNumberAndMethodAndExpiredFalseOrderByCreatedAtDesc(String cardNumber, String method);
}
