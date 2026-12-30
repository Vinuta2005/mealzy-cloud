package com.mealzy.dao;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.HashMap;

import com.mealzy.util.HtmlUtil;

// One database row (column name -> value). Used for read-only "joined"
// data shown on pages (order lists, admin tables, reports).
public class Row extends HashMap<String, Object> {

    private static final long serialVersionUID = 1L;

    public String s(String key) {
        Object v = get(key);
        return v == null ? "" : v.toString();
    }

    // Safe to print inside HTML
    public String esc(String key) {
        return HtmlUtil.escape(s(key));
    }

    public int i(String key) {
        Object v = get(key);
        return v instanceof Number ? ((Number) v).intValue() : 0;
    }

    public BigDecimal d(String key) {
        Object v = get(key);
        if (v instanceof BigDecimal) {
            return (BigDecimal) v;
        }
        if (v instanceof Number) {
            return BigDecimal.valueOf(((Number) v).doubleValue());
        }
        return BigDecimal.ZERO;
    }

    public boolean b(String key) {
        Object v = get(key);
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        if (v instanceof Number) {
            return ((Number) v).intValue() != 0;
        }
        return false;
    }

    public String money(String key) {
        return HtmlUtil.money(d(key));
    }

    public String dt(String key) {
        Object v = get(key);
        if (v instanceof java.util.Date) {
            return new SimpleDateFormat("dd MMM yyyy, hh:mm a").format((java.util.Date) v);
        }
        if (v instanceof java.time.LocalDateTime) {
            return ((java.time.LocalDateTime) v).format(
                    java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        }
        return "";
    }
}
