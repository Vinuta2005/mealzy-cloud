package com.mealzy.service;

import com.mealzy.dao.*;
import jakarta.servlet.http.HttpSession;

public final class LocationService {
    private LocationService(){}
    public static Row pin(boolean home,int id,int uid,boolean write,double lat,double lon){
        if(!(Math.abs(lat)<=90 && Math.abs(lon)<=180)) throw new IllegalArgumentException();
        return LocationDAO.pin(home,id,uid,write,lat,lon);
    }
    public static Row assignment(HttpSession session,int id){
        if(session==null || !(session.getAttribute("userId") instanceof Integer uid)) return null;
        Object role=session.getAttribute("roleId");
        if(!Integer.valueOf(1).equals(role)&&!Integer.valueOf(3).equals(role)) return null;
        return LocationDAO.assignment(id,uid,(Integer)role);
    }
}
