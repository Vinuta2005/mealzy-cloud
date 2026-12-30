package com.mealzy.service;

import java.math.BigDecimal;

import com.mealzy.dao.RefundDAO;
import com.mealzy.model.Refund;

public class RefundService {

    private RefundDAO refundDAO = new RefundDAO();

    public boolean addRefund(Refund refund) {

        if (refund == null) {
            return false;
        }

        if (refund.getPaymentId() <= 0) {
            return false;
        }

        if (refund.getRefundAmount() == null
                || refund.getRefundAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        return refundDAO.addRefund(refund);
    }

    public Refund getRefundById(int refundId) {

        if (refundId <= 0) {
            return null;
        }

        return refundDAO.getRefundById(refundId);
    }
}
