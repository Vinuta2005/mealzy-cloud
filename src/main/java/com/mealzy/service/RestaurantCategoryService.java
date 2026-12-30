package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.RestaurantCategoryDAO;
import com.mealzy.model.RestaurantCategory;

public class RestaurantCategoryService {

    private RestaurantCategoryDAO categoryDAO = new RestaurantCategoryDAO();

    public List<RestaurantCategory> getAllCategories() {

        return categoryDAO.getAllCategories();
    }
}
