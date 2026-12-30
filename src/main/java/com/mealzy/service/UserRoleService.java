package com.mealzy.service;

import com.mealzy.dao.UserRoleDAO;
import com.mealzy.model.UserRole;

public class UserRoleService {

    private UserRoleDAO userRoleDAO = new UserRoleDAO();

    public boolean assignRole(UserRole userRole) {

        if (userRole == null) {
            return false;
        }

        if (userRole.getUserId() <= 0) {
            return false;
        }

        if (userRole.getRoleId() <= 0) {
            return false;
        }

        return userRoleDAO.assignRole(userRole);
    }
}
