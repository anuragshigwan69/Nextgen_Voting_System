package com.nextgen.voting.repository;

import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.entity.OtpToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findFirstByEmailIgnoreCaseAndPurposeAndUsedFalseOrderByIdDesc(String email, OtpPurpose purpose);

    @Modifying
    @Query("delete from OtpToken t where lower(t.email) = lower(:email) and t.purpose = :purpose")
    void deleteAllFor(String email, OtpPurpose purpose);
}
