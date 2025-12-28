package com.example.eventflow.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.eventflow.model.Coupon;
import com.example.eventflow.model.Payment;
import com.example.eventflow.repository.CouponRepository;
import com.example.eventflow.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;
    private final CouponRepository couponRepository;

    public PaymentController(PaymentService paymentService, CouponRepository couponRepo) {
        this.paymentService = paymentService;
        this.couponRepository = couponRepo;
    }

    @PostMapping("/calculate")
    public ResponseEntity<?> calculatePayment(@RequestBody Map<String, Object> payload) {
        try {
            Long eventId = Long.valueOf(payload.get("eventId").toString());
            String couponCode = payload.get("couponCode") != null ? payload.get("couponCode").toString() : null;
            BigDecimal amount = new BigDecimal(payload.get("amount").toString());

            Payment payment = paymentService.calculatePayment(eventId, couponCode, amount);

            Map<String, Object> result = new HashMap<>();
            result.put("baseAmount", payment.getAmount());
            result.put("discountAmount", payment.getDiscountAmount());
            result.put("finalAmount", payment.getFinalAmount());
            result.put("couponApplied", payment.getCouponCode() != null);

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@RequestBody Map<String, Object> payload) {
        try {
            Long eventId = Long.valueOf(payload.get("eventId").toString());
            String name = payload.get("name").toString();
            String email = payload.get("email").toString();
            String paymentMethod = payload.get("paymentMethod").toString();
            String couponCode = payload.get("couponCode") != null ? payload.get("couponCode").toString() : null;
            BigDecimal amount = new BigDecimal(payload.get("amount").toString());

            Payment payment = paymentService.processPayment(
                    eventId, name, email, paymentMethod, couponCode, amount);

            return ResponseEntity.status(HttpStatus.CREATED).body(payment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/invoice/{paymentId}")
    public ResponseEntity<String> getInvoice(@PathVariable Long paymentId) {
        try {
            String invoice = paymentService.generateInvoice(paymentId);
            return ResponseEntity.ok(invoice);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/coupons")
    public ResponseEntity<List<Coupon>> getAllCoupons() {
        return ResponseEntity.ok(couponRepository.findAll());
    }

    @PostMapping("/coupons")
    public ResponseEntity<?> createCoupon(@RequestBody Coupon coupon) {
        try {
            Coupon saved = couponRepository.save(coupon);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}