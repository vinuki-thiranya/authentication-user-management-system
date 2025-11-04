package com.AutoService.SpareParts.Repo;

import com.AutoService.SpareParts.Model.PasswordResetToken;
import com.AutoService.SpareParts.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    @Query("SELECT t FROM PASSWORD_RESET_TOKEN t WHERE t.active = true AND t.user = :user")
    List<PasswordResetToken> findActiveTokensForUser(@Param("user") User user);

    @Modifying
    @Query("DELETE FROM PASSWORD_RESET_TOKEN t WHERE t.user.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
