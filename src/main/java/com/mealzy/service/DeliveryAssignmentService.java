package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.DeliveryAssignmentDAO;
import com.mealzy.model.DeliveryAssignment;

public class DeliveryAssignmentService {

    private DeliveryAssignmentDAO assignmentDAO =
            new DeliveryAssignmentDAO();

    public boolean addAssignment(DeliveryAssignment assignment) {

        if (assignment == null) {
            return false;
        }

        if (assignment.getDeliveryId() <= 0) {
            return false;
        }

        if (assignment.getPartnerId() <= 0) {
            return false;
        }

        return assignmentDAO.addAssignment(assignment);
    }

    public List<DeliveryAssignment> getAssignmentsByDeliveryId(int deliveryId) {

        if (deliveryId <= 0) {
            return null;
        }

        return assignmentDAO.getAssignmentsByDeliveryId(deliveryId);
    }
}
