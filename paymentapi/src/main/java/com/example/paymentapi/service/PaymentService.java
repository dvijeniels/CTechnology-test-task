package com.example.paymentapi.service;

import com.example.paymentapi.entity.Payment;
import com.example.paymentapi.entity.User;
import com.example.paymentapi.repository.PaymentRepository;
import com.example.paymentapi.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    // Стандартная сумма платежа
    private static final BigDecimal PAYMENT_AMOUNT = new BigDecimal("1.10");

    public PaymentService(UserRepository userRepository,
            PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Payment processPayment(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Проверяем достаточно ли средств
        if (user.getBalance().compareTo(PAYMENT_AMOUNT) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        // Вычисляем новый баланс
        BigDecimal newBalance = user.getBalance().subtract(PAYMENT_AMOUNT);

        // Обновляем баланс пользователя
        user.setBalance(newBalance);
        userRepository.save(user);

        // Создаем запись о платеже
        Payment payment = new Payment(user, PAYMENT_AMOUNT, newBalance);
        return paymentRepository.save(payment);
    }

    public List<Payment> getUserPaymentHistory(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return paymentRepository.findByUserOrderByTimestampDesc(user);
    }

    public BigDecimal getUserBalance(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getBalance();
    }

    public BigDecimal getTotalPaymentsAmount(Long userId) {
        return paymentRepository.getTotalPaymentsByUserId(userId);
    }
}