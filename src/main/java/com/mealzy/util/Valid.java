package com.mealzy.util;

public final class Valid {

    private Valid() {
    }

    public static boolean email(String s) {
        return s != null && s.length() <= 100
                && s.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean phone(String s) {
        if (s == null || !s.matches("(?:[+]91)?[1-9][0-9]{9}")) return false;
        var util = com.google.i18n.phonenumbers.PhoneNumberUtil.getInstance();
        try {
            return util.isValidNumberForRegion(util.parse(s,"IN"),"IN");
        } catch (com.google.i18n.phonenumbers.NumberParseException ex) {
            return false;
        }
    }

    public static boolean password(String s) {
        return s != null && s.length() >= 8 && s.length() <= 72;
    }

    public static boolean text(String s, int min, int max) {
        return s != null && s.trim().length() >= min && s.trim().length() <= max;
    }

    public static boolean pincode(String s) {
        return s != null && s.matches("^[A-Za-z0-9 -]{4,10}$");
    }

    // Empty is allowed. Otherwise it must be an http(s) link.
    public static boolean optionalHttpUrl(String s) {
        if (s == null || s.trim().isEmpty()) {
            return true;
        }
        String t = s.trim().toLowerCase();
        return s.length() <= 255 && (t.startsWith("http://") || t.startsWith("https://"));
    }
}
