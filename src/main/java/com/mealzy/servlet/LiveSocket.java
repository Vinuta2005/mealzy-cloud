package com.mealzy.servlet;
import jakarta.websocket.*;
import jakarta.websocket.server.*;
import jakarta.servlet.http.HttpSession;
import java.util.concurrent.ConcurrentHashMap;
import com.mealzy.dao.Row;

@ServerEndpoint(value="/updates",configurator=LiveSocket.Bind.class)
public class LiveSocket {
    public static class Bind extends ServerEndpointConfig.Configurator {
        public void modifyHandshake(ServerEndpointConfig cfg,HandshakeRequest req,HandshakeResponse res){
            if(req.getHttpSession()!=null) cfg.getUserProperties().put("http",req.getHttpSession());
        }
    }
    // Send invalidations only. Every coordinate read requires a fresh HTTP authorization.
    private static final ConcurrentHashMap<Session,Integer> clients=new ConcurrentHashMap<>();
    @OnMessage public void subscribe(Session ws,String message)throws Exception{
        HttpSession s=(HttpSession)ws.getUserProperties().get("http");
        String[] parts=message.split(":");
        if(s!=null && parts.length==2 && parts[1].equals(s.getAttribute("csrfToken"))){
            Row row=com.mealzy.service.LocationService.assignment(s,Integer.parseInt(parts[0]));
            if(row!=null){clients.put(ws,row.i("assignment_id"));ws.setMaxIdleTimeout(60000);return;}
        }
        ws.close();
    }
    @OnError public void onError(Session ws,Throwable failure){
        clients.remove(ws);
        try{if(ws.isOpen())ws.close();}catch(java.io.IOException ignored){}
    }
    @OnClose public void close(Session ws){clients.remove(ws);}
    static void changed(int assignment){
        clients.forEach((ws,id)->{
            if(id==assignment && ws.isOpen()){
                try{ws.getAsyncRemote().sendText("refresh");}catch(IllegalStateException ex){clients.remove(ws);}
            }
        });
    }
}
