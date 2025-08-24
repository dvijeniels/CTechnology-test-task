package com.example.paymentapi.repository;

import com.example.paymentapi.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    // Посчитать неудачные попытки за период
    @Query("SELECT COUNT(la) FROM LoginAttempt la WHERE la.ipAddress = :ipAddress AND la.successful = false AND la.attemptTime > :since")
    int countFailedAttemptsSince(@Param("ipAddress") String ipAddress,
            @Param("since") LocalDateTime since);

    // Найти все попытки по IP
    List<LoginAttempt> findByIpAddressOrderByAttemptTimeDesc(String ipAddress);

    // Удалить старые записи попыток
    @Query("DELETE FROM LoginAttempt la WHERE la.attemptTime < :expiryTime")
    int deleteOldAttempts(@Param("expiryTime") LocalDateTime expiryTime);
}