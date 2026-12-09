package com.eventmanager.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Simulated payment record for demonstration purposes only; never stores real card details.
 */
public class PaymentDemoRecord implements Identifiable {
    private Long id;
    private Long purchaseId;
    private String demoReference;
    private String paymentChannel = "DEMO_CHECKOUT";
    private String payerDisplayName;
    private BigDecimal amount;
    private PaymentStatus status = PaymentStatus.DEMO_PAID;
    private String note = "Simulated demo payment - no real card data collected";
    private LocalDateTime processedAt;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public Long getPurchaseId() {
        return purchaseId;
    }

    public void setPurchaseId(Long purchaseId) {
        this.purchaseId = purchaseId;
    }

    public String getDemoReference() {
        return demoReference;
    }

    public void setDemoReference(String demoReference) {
        this.demoReference = demoReference;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }

    public String getPayerDisplayName() {
        return payerDisplayName;
    }

    public void setPayerDisplayName(String payerDisplayName) {
        this.payerDisplayName = payerDisplayName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
