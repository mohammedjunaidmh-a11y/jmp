// src/main/java/com/example/eventflow/model/Coupon.java
package com.example.eventflow.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String discountType; // PERCENTAGE, FIXED

    @Column(nullable = false)
    private BigDecimal discountValue;

    private BigDecimal minAmount = BigDecimal.ZERO;
    private BigDecimal maxDiscount;

    private LocalDateTime validFrom;
    private LocalDateTime validUntil;

    private Integer usageLimit = 1;
    private Integer usedCount = 0;

    @Column(nullable = false)
    private Boolean active = true;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String type) {
        this.discountType = type;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal value) {
        this.discountValue = value;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal min) {
        this.minAmount = min;
    }

    public BigDecimal getMaxDiscount() {
        return maxDiscount;
    }

    public void setMaxDiscount(BigDecimal max) {
        this.maxDiscount = max;
    }

    public LocalDateTime getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDateTime from) {
        this.validFrom = from;
    }

    public LocalDateTime getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDateTime until) {
        this.validUntil = until;
    }

    public Integer getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(Integer limit) {
        this.usageLimit = limit;
    }

    public Integer getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(Integer count) {
        this.usedCount = count;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        return active &&
                usedCount < usageLimit &&
                (validFrom == null || now.isAfter(validFrom)) &&
                (validUntil == null || now.isBefore(validUntil));
    }
}