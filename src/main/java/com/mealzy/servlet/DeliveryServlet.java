package com.mealzy.servlet;

import java.io.IOException;
import java.util.ArrayList;

import com.mealzy.dao.Row;
import com.mealzy.service.DeliveryPartnerService;
import com.mealzy.service.DeliveryService;
import com.mealzy.util.Constants;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/delivery/dashboard", "/delivery/history",
        "/delivery/claim", "/delivery/advance", "/delivery/availability"})
public class DeliveryServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private DeliveryPartnerService partnerService = new DeliveryPartnerService();
    private DeliveryService deliveryService = new DeliveryService();

    @Override
    protected int requiredRole() {
        return Constants.ROLE_DELIVERY;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Row partner = partnerService.getByUserId(uid(request));

        if (partner == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "No delivery partner profile is linked to this account.");
            return;
        }

        int partnerId = partner.i("partner_id");
        request.setAttribute("partner", partner);

        if ("/delivery/history".equals(request.getServletPath())) {
            request.setAttribute("deliveries", deliveryService.getHistory(partnerId));
            view(request, response, "delivery/history");
            return;
        }

        Row active = deliveryService.getActive(partnerId);

        request.setAttribute("active", active);
        request.setAttribute("waiting",
                active == null && "AVAILABLE".equals(partner.s("availability_status"))
                        ? deliveryService.getWaiting(partner.s("current_city"))
                        : new ArrayList<Row>());
        request.setAttribute("completed", deliveryService.getHistory(partnerId).size());

        view(request, response, "delivery/dashboard");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Row partner = partnerService.getByUserId(uid(request));

        if (partner == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        int partnerId = partner.i("partner_id");
        int deliveryId = num(request, "deliveryId", 0);

        switch (request.getServletPath()) {

            case "/delivery/claim":
                if (deliveryService.claim(deliveryId, partnerId)) {
                    flash(request, true, "Delivery accepted. Go and pick up the order!");
                } else {
                    flash(request, false, "Could not accept this delivery. "
                            + "Another partner may have taken it, or you are not available.");
                }
                break;

            case "/delivery/advance":
                if (deliveryService.advance(deliveryId, partnerId)) {
                    flash(request, true, "Delivery status updated.");
                } else {
                    flash(request, false, "Could not update this delivery.");
                }
                break;

            case "/delivery/availability":
                partnerService.setAvailability(partnerId, "on".equals(request.getParameter("status")));
                flash(request, true, "Your availability was updated.");
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
        }

        go(request, response, "/delivery/dashboard");
    }
}
