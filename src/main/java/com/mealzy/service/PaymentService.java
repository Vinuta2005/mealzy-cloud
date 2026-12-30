package com.mealzy.service;

import java.math.BigDecimal;

import com.mealzy.dao.PaymentDAO;
import com.mealzy.model.Payment;

public class PaymentService {

    private PaymentDAO paymentDAO = new PaymentDAO();

    public boolean addPayment(Payment payment) {

        if (payment == null) {
            return false;
        }

        if (payment.getOrderId() <= 0) {
            return false;
        }

        if (payment.getPaymentMethod() == null
                || payment.getPaymentMethod().trim().isEmpty()) {
            return false;
        }

        if (payment.getAmount() == null
                || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        return paymentDAO.addPayment(payment);
    }

    public Payment getPaymentByOrderId(int orderId) {

        if (orderId <= 0) {
            return null;
        }

        return paymentDAO.getPaymentByOrderId(orderId);
    }
}
