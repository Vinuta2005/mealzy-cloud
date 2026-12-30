package com.mealzy.service;

import com.mealzy.dao.RestaurantCategoryMappingDAO;
import com.mealzy.model.RestaurantCategoryMapping;

public class RestaurantCategoryMappingService {

    private RestaurantCategoryMappingDAO mappingDAO =
            new RestaurantCategoryMappingDAO();

    public boolean addCategoryMapping(RestaurantCategoryMapping mapping) {

        if (mapping == null) {
            return false;
        }

        if (mapping.getRestaurantId() <= 0) {
            return false;
        }

        if (mapping.getCategoryId() <= 0) {
            return false;
        }

        return mappingDAO.addCategoryMapping(mapping);
    }
}
