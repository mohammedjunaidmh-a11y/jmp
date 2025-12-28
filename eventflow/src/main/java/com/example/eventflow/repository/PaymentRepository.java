package com.example.eventflow.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.eventflow.model.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByEventId(Long eventId);

    Optional<Payment> findByTransactionId(String txnId);

    @Query("SELECT SUM(p.finalAmount) FROM Payment p WHERE p.event.id = :eventId AND p.paymentStatus = 'SUCCESS'")
    BigDecimal getTotalRevenueByEventId(Long eventId);
}
