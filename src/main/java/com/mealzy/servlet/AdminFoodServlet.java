package com.mealzy.servlet;

import com.mealzy.dao.DaoUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;

@WebServlet("/admin/foods")
public class AdminFoodServlet extends BaseServlet {
    protected int requiredRole(){ return 4; }
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException,ServletException{
        req.setAttribute("foods",DaoUtil.query("SELECT f.*,r.restaurant_name FROM food_items f JOIN restaurants r USING(restaurant_id) ORDER BY r.restaurant_name,f.item_name"));
        view(req,res,"admin/foods");
    }
    protected void doPost(HttpServletRequest req,HttpServletResponse res)throws IOException{
        int available=num(req,"available",-1);
        if(available!=0 && available!=1){res.sendError(400);return;}
        int changed=DaoUtil.update("UPDATE food_items SET is_available=? WHERE food_item_id=?",available,num(req,"id",0));
        flash(req,changed==1,changed==1?"Menu availability updated.":"Item unavailable.");
        go(req,res,"/admin/foods");
    }
}
