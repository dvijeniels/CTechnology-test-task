package com.example.paymentapi.repository;

import com.example.paymentapi.entity.Payment;
import com.example.paymentapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUserOrderByTimestampDesc(User user);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.user.id = :userId")
    BigDecimal getTotalPaymentsByUserId(@Param("userId") Long userId);
}