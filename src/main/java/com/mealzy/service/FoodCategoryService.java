package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.FoodCategoryDAO;
import com.mealzy.model.FoodCategory;

public class FoodCategoryService {

    private FoodCategoryDAO foodCategoryDAO = new FoodCategoryDAO();

    public List<FoodCategory> getAllFoodCategories() {

        return foodCategoryDAO.getAllFoodCategories();
    }
}
