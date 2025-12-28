package com.example.eventflow.service;

import com.example.eventflow.model.*;
import com.example.eventflow.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CouponRepository couponRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public PaymentService(PaymentRepository paymentRepo,
            CouponRepository couponRepo,
            EventRepository eventRepo,
            RegistrationRepository regRepo) {
        this.paymentRepository = paymentRepo;
        this.couponRepository = couponRepo;
        this.eventRepository = eventRepo;
        this.registrationRepository = regRepo;
    }

    // Calculate payment with discount
    public Payment calculatePayment(Long eventId, String couponCode, BigDecimal baseAmount) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        Payment payment = new Payment(event, baseAmount);

        if (couponCode != null && !couponCode.isEmpty()) {
            Coupon coupon = couponRepository.findByCode(couponCode)
                    .orElseThrow(() -> new RuntimeException("Invalid coupon code"));

            if (!coupon.isValid()) {
                throw new RuntimeException("Coupon expired or usage limit reached");
            }

            if (baseAmount.compareTo(coupon.getMinAmount()) < 0) {
                throw new RuntimeException("Minimum amount not met for this coupon");
            }

            BigDecimal discount = calculateDiscount(baseAmount, coupon);
            payment.setDiscountAmount(discount);
            payment.setFinalAmount(baseAmount.subtract(discount));
            payment.setCouponCode(couponCode);
        } else {
            payment.setFinalAmount(baseAmount);
        }

        return payment;
    }

    private BigDecimal calculateDiscount(BigDecimal amount, Coupon coupon) {
        BigDecimal discount;

        if ("PERCENTAGE".equals(coupon.getDiscountType())) {
            discount = amount.multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            if (coupon.getMaxDiscount() != null &&
                    discount.compareTo(coupon.getMaxDiscount()) > 0) {
                discount = coupon.getMaxDiscount();
            }
        } else { // FIXED
            discount = coupon.getDiscountValue();
            if (discount.compareTo(amount) > 0) {
                discount = amount;
            }
        }

        return discount;
    }

    // Process payment (simulation)
    public Payment processPayment(Long eventId, String name, String email,
            String paymentMethod, String couponCode,
            BigDecimal baseAmount) {
        // Calculate final amount
        Payment payment = calculatePayment(eventId, couponCode, baseAmount);
        payment.setPaymentMethod(paymentMethod);

        // Generate transaction ID
        String txnId = "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        payment.setTransactionId(txnId);

        // Simulate payment processing (always success for demo)
        payment.setPaymentStatus("SUCCESS");
        payment.setPaymentDate(LocalDateTime.now());

        // Save payment
        Payment savedPayment = paymentRepository.save(payment);

        // Create registration
        Event event = payment.getEvent();
        Registration registration = new Registration(event, name, email);
        registration.setPaymentId(savedPayment.getId());
        registrationRepository.save(registration);

        savedPayment.setRegistration(registration);
        paymentRepository.save(savedPayment);

        // Update coupon usage
        if (couponCode != null && !couponCode.isEmpty()) {
            Coupon coupon = couponRepository.findByCode(couponCode).orElse(null);
            if (coupon != null) {
                coupon.setUsedCount(coupon.getUsedCount() + 1);
                couponRepository.save(coupon);
            }
        }

        return savedPayment;
    }

    // Generate invoice (simple text-based)
    public String generateInvoice(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        StringBuilder invoice = new StringBuilder();
        invoice.append("========================================\n");
        invoice.append("           EVENT TICKET INVOICE         \n");
        invoice.append("========================================\n\n");
        invoice.append("Transaction ID: ").append(payment.getTransactionId()).append("\n");
        invoice.append("Date: ").append(payment.getPaymentDate()).append("\n\n");
        invoice.append("Event: ").append(payment.getEvent().getName()).append("\n");
        invoice.append("Date: ").append(payment.getEvent().getEventDate()).append("\n");
        invoice.append("Location: ").append(payment.getEvent().getLocation()).append("\n\n");

        if (payment.getRegistration() != null) {
            invoice.append("Participant: ").append(payment.getRegistration().getParticipantName()).append("\n");
            invoice.append("Email: ").append(payment.getRegistration().getParticipantEmail()).append("\n\n");
        }

        invoice.append("----------------------------------------\n");
        invoice.append("Base Amount:        ₹").append(payment.getAmount()).append("\n");

        if (payment.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            invoice.append("Discount (").append(payment.getCouponCode()).append("): -₹")
                    .append(payment.getDiscountAmount()).append("\n");
        }

        invoice.append("----------------------------------------\n");
        invoice.append("TOTAL PAID:         ₹").append(payment.getFinalAmount()).append("\n");
        invoice.append("Payment Method:     ").append(payment.getPaymentMethod()).append("\n");
        invoice.append("Status:             ").append(payment.getPaymentStatus()).append("\n");
        invoice.append("========================================\n");

        payment.setInvoiceGenerated(true);
        paymentRepository.save(payment);

        return invoice.toString();
    }
}