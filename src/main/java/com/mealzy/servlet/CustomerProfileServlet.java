package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.Address;
import com.mealzy.service.AddressService;
import com.mealzy.service.UserService;
import com.mealzy.util.Constants;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Customer profile, password change and saved addresses
@WebServlet(urlPatterns = {"/customer/profile", "/customer/profile/password",
        "/customer/addresses", "/customer/addresses/add",
        "/customer/addresses/delete", "/customer/addresses/default"})
public class CustomerProfileServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService = new UserService();
    private AddressService addressService = new AddressService();

    @Override
    protected int requiredRole() {
        return Constants.ROLE_CUSTOMER;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = uid(request);

        if ("/customer/profile".equals(request.getServletPath())) {
            request.setAttribute("profile", userService.getProfile(userId));
            view(request, response, "customer/profile");
        } else {
            request.setAttribute("addresses", addressService.getAddresses(userId));
            view(request, response, "customer/addresses");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = uid(request);
        String path = request.getServletPath();

        if ("/customer/profile".equals(path)) {

            var result = userService.updateProfile(userId,
                    str(request, "fullName"), str(request, "phone"));
            flash(request, result);

            if (result.success) {
                request.getSession().setAttribute("userName", str(request, "fullName"));
            }
            go(request, response, "/customer/profile");

        } else if ("/customer/profile/password".equals(path)) {

            flash(request, userService.changePassword(userId,
                    request.getParameter("oldPassword"),
                    request.getParameter("newPassword"),
                    request.getParameter("confirmPassword")));
            go(request, response, "/customer/profile");

        } else if ("/customer/addresses/add".equals(path)) {

            Address a = new Address();
            a.setUserId(userId);

            String type = str(request, "addressType");
            a.setAddressType("Work".equals(type) || "Other".equals(type) ? type : "Home");
            a.setHouseNo(str(request, "houseNo"));
            a.setStreet(str(request, "street"));
            a.setLandmark(str(request, "landmark"));
            a.setCity(str(request, "city"));
            a.setState(str(request, "state"));
            a.setPincode(str(request, "pincode"));
            a.setDefaultAddress("1".equals(request.getParameter("isDefault")));

            flash(request, addressService.addAddress(a));
            go(request, response, "/customer/addresses");

        } else if ("/customer/addresses/delete".equals(path)) {

            flash(request, addressService.deleteAddress(num(request, "addressId", 0), userId));
            go(request, response, "/customer/addresses");

        } else if ("/customer/addresses/default".equals(path)) {

            flash(request, addressService.setDefault(num(request, "addressId", 0), userId));
            go(request, response, "/customer/addresses");
        }
    }
}
