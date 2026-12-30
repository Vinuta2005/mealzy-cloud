package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.DeliveryPartner;
import com.mealzy.model.User;
import com.mealzy.service.DeliveryPartnerService;
import com.mealzy.util.Result;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Public sign-up page for delivery partners (with vehicle details)
@WebServlet("/delivery-register")
public class DeliveryRegisterServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private DeliveryPartnerService partnerService = new DeliveryPartnerService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        view(request, response, "delivery/register");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = new User();
        user.setFullName(str(request, "fullName"));
        user.setEmail(str(request, "email"));
        user.setPhone(str(request, "phone"));
        user.setPassword(request.getParameter("password"));

        DeliveryPartner partner = new DeliveryPartner();
        partner.setVehicleType(str(request, "vehicleType"));
        partner.setVehicleNumber(str(request, "vehicleNumber"));
        partner.setCurrentCity(str(request, "city"));

        Result result = partnerService.register(user, partner,
                request.getParameter("confirmPassword"));

        if (result.success) {
            go(request, response, "/login.jsp?success=delivery");
        } else {
            flash(request, result);
            go(request, response, "/delivery-register");
        }
    }
}
