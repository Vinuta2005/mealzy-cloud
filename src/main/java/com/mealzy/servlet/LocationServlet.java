package com.mealzy.servlet;

import com.mealzy.dao.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.concurrent.*;
import com.mealzy.service.LocationService;

@WebServlet("/location")
public class LocationServlet extends HttpServlet {
    record Fix(double lat,double lon,long time) {}
    static final ConcurrentMap<Integer,Fix> live=new ConcurrentHashMap<>();
    private final ScheduledExecutorService expiry=Executors.newSingleThreadScheduledExecutor();
    public void init(){
        expiry.scheduleAtFixedRate(()->live.entrySet().removeIf(e->System.currentTimeMillis()-e.getValue().time()>45000),5,5,TimeUnit.SECONDS);
    }
    public void destroy(){ expiry.shutdownNow(); live.clear(); }

    protected void doGet(HttpServletRequest req,HttpServletResponse res)throws IOException{
        handle(req,res,false);
    }
    protected void doPost(HttpServletRequest req,HttpServletResponse res)throws IOException{
        handle(req,res,true);
    }
    private void handle(HttpServletRequest req,HttpServletResponse res,boolean write)throws IOException{
        HttpSession s=req.getSession(false);
        if(s==null || !(s.getAttribute("userId") instanceof Integer uid)){res.sendError(401);return;}
        int role=(Integer)s.getAttribute("roleId");
        res.setContentType("application/json");
        try {
            int id=Integer.parseInt(req.getParameter("id"));
            String type=req.getParameter("type");
            double lat=0,lon=0;
            if(write){
                lat=Double.parseDouble(req.getParameter("lat"));
                lon=Double.parseDouble(req.getParameter("lon"));
                if(!(Math.abs(lat)<=90 && Math.abs(lon)<=180)) throw new IllegalArgumentException();
            }
            if("address".equals(type)||"restaurant".equals(type)){
                boolean home="address".equals(type);
                if(role!=(home?1:2)){res.sendError(403);return;}
                Row pin=LocationService.pin(home,id,uid,write,lat,lon);
                if(pin==null){res.sendError(write?409:403);return;}
                res.getWriter().print("["+pin.get("latitude")+","+pin.get("longitude")+"]");
                return;
            }
            Row row=LocationService.assignment(s,id);
            if(row==null || (write && role!=3)){res.sendError(403);return;}
            int key=row.i("assignment_id");
            long now=System.currentTimeMillis();
            if(write){
                long stamp=Long.parseLong(req.getParameter("time"));
                if(stamp<now-30000 || stamp>now+5000) throw new IllegalArgumentException();
                Fix next=new Fix(lat,lon,stamp);
                live.compute(key,(k,old)->old==null||old.time()<stamp?next:old);
                LiveSocket.changed(key);
            }
            Fix f=live.get(key);
            String pos=f==null||now-f.time()>45000?"null":"["+f.lat()+","+f.lon()+","+f.time()+"]";
            res.getWriter().print("["+pos+",["+row.get("pickupLat")+","+row.get("pickupLon")+"],["+row.get("destLat")+","+row.get("destLon")+"]]");
        }catch(IllegalArgumentException|NullPointerException ex){res.sendError(400);}
    }
}
