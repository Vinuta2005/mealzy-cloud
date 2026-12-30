package com.mealzy.dao;

public final class LocationDAO {
    private LocationDAO() {}
    public static Row assignment(int id,int uid,int role){
        return DaoUtil.one("""
            SELECT da.assignment_id, r.latitude AS pickupLat,r.longitude AS pickupLon,
                a.latitude AS destLat,a.longitude AS destLon
            FROM orders o JOIN deliveries d ON d.order_id=o.order_id
            JOIN delivery_assignments da ON da.delivery_id=d.delivery_id
            JOIN delivery_partners p ON da.partner_id=p.partner_id
            JOIN restaurants r ON o.restaurant_id=r.restaurant_id
            JOIN user_addresses a ON a.address_id=o.address_id AND a.user_id=o.user_id
            WHERE o.order_id=? AND da.assignment_status='ACCEPTED'
            AND d.delivery_status='OUT_FOR_DELIVERY' AND o.order_status='OUT_FOR_DELIVERY'
            AND ((?=1 AND o.user_id=?) OR (?=3 AND p.user_id=?))
            """,id,role,uid,role,uid);
    }

    public static Row pin(boolean home,int id,int uid,boolean write,double lat,double lon){
        String target=home?"user_addresses WHERE address_id=? AND user_id=?":"restaurants WHERE restaurant_id=? AND owner_user_id=?";
        if(write){
            String guard=home?" AND NOT EXISTS (SELECT 1 FROM orders WHERE address_id=? AND order_status NOT IN ('CANCELLED','DELIVERED'))":
                " AND NOT EXISTS (SELECT 1 FROM orders WHERE restaurant_id=? AND order_status NOT IN ('CANCELLED','DELIVERED'))";
            if(DaoUtil.update("UPDATE "+target.replace(" WHERE"," SET latitude=?,longitude=? WHERE")+guard,lat,lon,id,uid,id)!=1)return null;
        }
        return DaoUtil.one("SELECT latitude,longitude FROM "+target,id,uid);
    }
}
