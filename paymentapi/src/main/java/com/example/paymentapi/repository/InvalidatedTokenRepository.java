package com.example.paymentapi.repository;

import com.example.paymentapi.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, Long> {

    Optional<InvalidatedToken> findByToken(String token);

    boolean existsByToken(String token);

    @Transactional
    @Modifying
    @Query("DELETE FROM InvalidatedToken it WHERE it.expirationDate < :currentTime")
    void deleteExpiredTokens(@Param("currentTime") LocalDateTime currentTime);

    @Transactional
    @Modifying
    @Query("DELETE FROM InvalidatedToken")
    void deleteAllTokens();
}