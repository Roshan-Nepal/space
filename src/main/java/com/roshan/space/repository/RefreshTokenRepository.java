package com.roshan.space.repository;

import com.roshan.space.entity.RefreshToken;
import com.roshan.space.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    @Query("SELECT r FROM RefreshToken r where r.refreshToken = :refreshedTokenValue")
    Optional<RefreshToken> findByRefreshToken(String refreshedTokenValue);



    @Modifying
    @Query("DELETE FROM RefreshToken r where r.refreshToken = :token ")
    void deleteByRefreshToken(@Param("token") String token);

    @Modifying
    @Query("DELETE FROM RefreshToken r where r.user = :user ")
    void deleteByUser(User user);
}
