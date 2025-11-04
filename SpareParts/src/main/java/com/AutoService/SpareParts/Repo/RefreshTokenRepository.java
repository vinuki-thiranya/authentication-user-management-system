package com.AutoService.SpareParts.Repo;

import com.AutoService.SpareParts.Model.Token.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Override
    Optional<RefreshToken> findById(Long id);

    Optional<RefreshToken> findByToken(String token);

    @Modifying
    @Query("DELETE FROM REFRESH_TOKEN rt WHERE rt.user.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);

}
