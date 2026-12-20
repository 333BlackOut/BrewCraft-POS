package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Invoice {
    private int invoiceId;
    private int orderId;
    private String paymentMode;
    private BigDecimal amountPaid;
    private LocalDateTime issuedAt;
    private String orderStatus;

    public Invoice() {
    }

    public Invoice(int invoiceId, int orderId, String paymentMode,
                   BigDecimal amountPaid, LocalDateTime issuedAt) {
        this.invoiceId = invoiceId;
        this.orderId = orderId;
        this.paymentMode = paymentMode;
        this.amountPaid = amountPaid;
        this.issuedAt = issuedAt;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getIssuedAtFormatted() {
        return issuedAt != null ? issuedAt.toString().replace('T', ' ') : "";
    }

    @Override
    public String toString() {
        return "Invoice{" +
                "invoiceId=" + invoiceId +
                ", orderId=" + orderId +
                ", paymentMode='" + paymentMode + '\'' +
                ", amountPaid=" + amountPaid +
                '}';
    }
}