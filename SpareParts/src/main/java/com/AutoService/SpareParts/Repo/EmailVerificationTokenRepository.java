
package com.AutoService.SpareParts.Repo;

import com.AutoService.SpareParts.Model.Token.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;



public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    @Modifying
    @Query("DELETE FROM EMAIL_VERIFICATION_TOKEN rt WHERE rt.user.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);



    Optional<EmailVerificationToken> findByToken(String token);
}