package com.mealzy.service;

import com.mealzy.dao.DeliveryPartnerDAO;
import com.mealzy.model.DeliveryPartner;

public class DeliveryPartnerService {

    private DeliveryPartnerDAO deliveryPartnerDAO =
            new DeliveryPartnerDAO();

    public boolean addDeliveryPartner(DeliveryPartner partner) {

        if (partner == null) {
            return false;
        }

        if (partner.getUserId() <= 0) {
            return false;
        }

        if (partner.getVehicleType() == null
                || partner.getVehicleType().trim().isEmpty()) {
            return false;
        }

        if (partner.getVehicleNumber() == null
                || partner.getVehicleNumber().trim().isEmpty()) {
            return false;
        }

        if (partner.getCurrentCity() == null
                || partner.getCurrentCity().trim().isEmpty()) {
            return false;
        }

        return deliveryPartnerDAO.addDeliveryPartner(partner);
    }

    // Public sign-up: creates the account and vehicle record together
    public com.mealzy.util.Result register(com.mealzy.model.User user,
                                           com.mealzy.model.DeliveryPartner partner,
                                           String confirmPassword) {

        if (!com.mealzy.util.Valid.text(user.getFullName(), 2, 100)) {
            return com.mealzy.util.Result.fail("Please enter your full name.");
        }
        if (!com.mealzy.util.Valid.email(user.getEmail())) {
            return com.mealzy.util.Result.fail("Please enter a valid email address.");
        }
        if (!com.mealzy.util.Valid.phone(user.getPhone())) {
            return com.mealzy.util.Result.fail("Please enter a valid 10-digit Indian phone number.");
        }
        if (!com.mealzy.util.Valid.password(user.getPassword())) {
            return com.mealzy.util.Result.fail("Password must be 8 to 72 characters.");
        }
        if (!user.getPassword().equals(confirmPassword)) {
            return com.mealzy.util.Result.fail("Passwords do not match.");
        }
        if (!com.mealzy.util.Valid.text(partner.getVehicleType(), 2, 50)
                || !com.mealzy.util.Valid.text(partner.getVehicleNumber(), 3, 30)
                || !com.mealzy.util.Valid.text(partner.getCurrentCity(), 2, 100)) {
            return com.mealzy.util.Result.fail("Please enter vehicle type, vehicle number and city.");
        }

        user.setFullName(user.getFullName().trim());
        user.setEmail(user.getEmail().trim());
        user.setPhone(user.getPhone().trim());
        user.setPassword(com.mealzy.util.PasswordUtil.hashPassword(user.getPassword()));

        return deliveryPartnerDAO.registerPartner(user, partner)
                ? com.mealzy.util.Result.ok("Registered! Please log in.")
                : com.mealzy.util.Result.fail("Registration failed. Email or phone may already be registered.");
    }

    public com.mealzy.dao.Row getByUserId(int userId) {
        return deliveryPartnerDAO.getByUserId(userId);
    }

    public void setAvailability(int partnerId, boolean available) {
        deliveryPartnerDAO.setAvailability(partnerId, available ? "AVAILABLE" : "OFFLINE");
    }
}
