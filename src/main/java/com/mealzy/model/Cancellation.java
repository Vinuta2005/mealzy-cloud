package com.mealzy.model;

import java.sql.Timestamp;

public class Cancellation {

    private int cancellationId;
    private int orderId;
    private Integer cancelledByUserId;
    private String cancellationReason;
    private Timestamp cancelledAt;

    public Cancellation() {

    }

    public int getCancellationId() {
        return cancellationId;
    }

    public void setCancellationId(int cancellationId) {
        this.cancellationId = cancellationId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Integer getCancelledByUserId() {
        return cancelledByUserId;
    }

    public void setCancelledByUserId(Integer cancelledByUserId) {
        this.cancelledByUserId = cancelledByUserId;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public Timestamp getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Timestamp cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
}
