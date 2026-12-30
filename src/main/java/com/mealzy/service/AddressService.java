package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.AddressDAO;
import com.mealzy.dao.Row;
import com.mealzy.model.Address;
import com.mealzy.util.Result;
import com.mealzy.util.Valid;

public class AddressService {

    private AddressDAO addressDAO = new AddressDAO();

    public Result addAddress(Address address) {

        if (address == null || address.getUserId() <= 0) {
            return Result.fail("Invalid address.");
        }
        if (!Valid.text(address.getStreet(), 3, 150)) {
            return Result.fail("Please enter the street / area.");
        }
        if (!Valid.text(address.getCity(), 2, 100)
                || !Valid.text(address.getState(), 2, 100)) {
            return Result.fail("Please enter city and state.");
        }
        if (!Valid.pincode(address.getPincode())) {
            return Result.fail("Please enter a valid pincode.");
        }

        // The first address becomes the default automatically
        if (addressDAO.getAddresses(address.getUserId()).isEmpty()) {
            address.setDefaultAddress(true);
        }

        return addressDAO.addAddress(address)
                ? Result.ok("Address saved.")
                : Result.fail("Could not save the address.");
    }

    public List<Row> getAddresses(int userId) {
        return addressDAO.getAddresses(userId);
    }

    public Result deleteAddress(int addressId, int userId) {
        return addressDAO.deleteAddress(addressId, userId)
                ? Result.ok("Address deleted.")
                : Result.fail("This address cannot be deleted because it is used by an order.");
    }

    public Result setDefault(int addressId, int userId) {
        return addressDAO.setDefault(addressId, userId)
                ? Result.ok("Default address updated.")
                : Result.fail("Could not update the default address.");
    }
}
