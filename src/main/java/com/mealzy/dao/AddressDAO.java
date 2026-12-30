package com.mealzy.dao;

import java.util.List;

import com.mealzy.model.Address;

public class AddressDAO {

    // Save a customer's address (a new default address replaces the old default)
    public boolean addAddress(Address address) {

        return DaoUtil.tx(c -> {

            if (address.isDefaultAddress()) {
                DaoUtil.update(c, "UPDATE user_addresses SET is_default = 0 "
                        + "WHERE user_id = ?", address.getUserId());
            }

            DaoUtil.insert(c, "INSERT INTO user_addresses "
                    + "(user_id, address_type, house_no, street, landmark, "
                    + "city, state, pincode, is_default) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    address.getUserId(), address.getAddressType(),
                    address.getHouseNo(), address.getStreet(),
                    address.getLandmark(), address.getCity(),
                    address.getState(), address.getPincode(),
                    address.isDefaultAddress());

            return true;
        });
    }

    public List<Row> getAddresses(int userId) {
        return DaoUtil.query("SELECT * FROM user_addresses WHERE user_id = ? "
                + "ORDER BY is_default DESC, address_id DESC", userId);
    }

    // Returns null if the address does not belong to this user
    public Row getAddress(int addressId, int userId) {
        return DaoUtil.one("SELECT * FROM user_addresses "
                + "WHERE address_id = ? AND user_id = ?", addressId, userId);
    }

    // Fails when the address is already used by an order (database rule)
    public boolean deleteAddress(int addressId, int userId) {
        return DaoUtil.update("DELETE FROM user_addresses "
                + "WHERE address_id = ? AND user_id = ?", addressId, userId) > 0;
    }

    public boolean setDefault(int addressId, int userId) {

        return DaoUtil.tx(c -> {

            if (DaoUtil.query(c, "SELECT 1 FROM user_addresses "
                    + "WHERE address_id = ? AND user_id = ?",
                    addressId, userId).isEmpty()) {
                return false;
            }

            DaoUtil.update(c, "UPDATE user_addresses SET is_default = 0 "
                    + "WHERE user_id = ?", userId);
            DaoUtil.update(c, "UPDATE user_addresses SET is_default = 1 "
                    + "WHERE address_id = ?", addressId);
            return true;
        });
    }
}
