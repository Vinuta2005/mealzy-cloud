package com.mealzy.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.*;

@WebServlet("/geo")
public class GeoServlet extends HttpServlet {
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private long last;
    private int used;
    private LocalDate date=LocalDate.now(ZoneOffset.UTC);
    // Conservative per-process budget. Account-level free status must be verified separately.
    synchronized boolean reserve(int cost){
        LocalDate today=LocalDate.now(ZoneOffset.UTC);
        if(!date.equals(today)){date=today;used=0;}
        long now=System.currentTimeMillis();
        if(now-last<260 || used+cost>2300)return false;
        used+=cost;last=now;return true;
    }
    private String point(String s){
        String[] p=s.split(",");
        double x=Double.parseDouble(p[0]),y=Double.parseDouble(p[1]);
        if(!(Math.abs(x)<=90 && Math.abs(y)<=180))throw new IllegalArgumentException();
        return x+","+y;
    }
    protected void doGet(HttpServletRequest q,HttpServletResponse r)throws IOException{
        HttpSession s=q.getSession(false);
        if(s==null||s.getAttribute("userId")==null){r.sendError(401);return;}
        String key=System.getenv("GEOAPIFY_API_KEY");
        if(!"verified-free".equals(System.getenv("MEALZY_MAP_PLAN")) || key==null || key.isBlank()){
            r.setStatus(503);return;
        }
        String op=q.getParameter("op");
        if("enabled".equals(op)){r.setStatus(204);return;}
        try{
            String path=switch(op){
                case "search","lookup" -> {
                    String text=q.getParameter("q").trim();
                    if(text.length()<3||text.length()>170)throw new IllegalArgumentException();
                    yield "v1/geocode/"+("search".equals(op)?"autocomplete":"search")+"?limit=4&text="+URLEncoder.encode(text,StandardCharsets.UTF_8);
                }
                case "reverse" -> {
                    String[] p=point(q.getParameter("p")).split(",");
                    yield "v1/geocode/reverse?lat="+p[0]+"&lon="+p[1];
                }
                case "route" -> "v1/routing?mode=drive&traffic=free_flow&waypoints="+point(q.getParameter("p"))+"%7C"+point(q.getParameter("to"));
                case "tile" -> {
                    String tile=q.getParameter("tile");
                    if(!tile.matches("[0-9]{1,2}/[0-9]{1,7}/[0-9]{1,7}"))throw new IllegalArgumentException();
                    yield "v1/tile/osm-bright/"+tile+".png?scaleFactor=1";
                }
                default -> throw new IllegalArgumentException();
            };
            if(!reserve("route".equals(op)?20:1)){r.setStatus(429);return;}
            var request=HttpRequest.newBuilder(URI.create("https://api.geoapify.com/"+path+"&apiKey="+key))
                    .timeout(Duration.ofSeconds(8)).build();
            var result=client.send(request,HttpResponse.BodyHandlers.ofByteArray());
            if(result.statusCode()!=200){r.setStatus(503);return;}
            r.setContentType("tile".equals(op)?"image/png":"application/json");
            r.getOutputStream().write(result.body());
        }catch(InterruptedException ex){Thread.currentThread().interrupt();r.setStatus(503);}
        catch(IOException ex){r.setStatus(503);}
        catch(RuntimeException ex){r.setStatus(400);}
    }
}
