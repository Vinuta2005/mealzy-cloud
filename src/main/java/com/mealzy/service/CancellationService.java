package com.mealzy.service;

import com.mealzy.dao.CancellationDAO;
import com.mealzy.model.Cancellation;

public class CancellationService {

    private CancellationDAO cancellationDAO = new CancellationDAO();

    public boolean addCancellation(Cancellation cancellation) {

        if (cancellation == null) {
            return false;
        }

        if (cancellation.getOrderId() <= 0) {
            return false;
        }

        if (cancellation.getCancellationReason() == null ||
                cancellation.getCancellationReason().trim().isEmpty()) {
            return false;
        }

        return cancellationDAO.addCancellation(cancellation);
    }

    public Cancellation getCancellationByOrderId(int orderId) {

        if (orderId <= 0) {
            return null;
        }

        return cancellationDAO.getCancellationByOrderId(orderId);
    }
}
