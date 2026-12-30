package com.mealzy.util;

public class HtmlUtil {

    // Makes text safe to print inside HTML (prevents XSS)
    public static String escape(String text) {

        if (text == null) {
            return "";
        }

        StringBuilder safe = new StringBuilder(text.length() + 16);

        for (char c : text.toCharArray()) {
            switch (c) {
                case '&':  safe.append("&amp;");  break;
                case '<':  safe.append("&lt;");   break;
                case '>':  safe.append("&gt;");   break;
                case '"':  safe.append("&quot;"); break;
                case '\'': safe.append("&#39;");  break;
                default:   safe.append(c);
            }
        }

        return safe.toString();
    }

    // Money in Indian rupees, always 2 decimals
    public static String money(java.math.BigDecimal amount) {
        if (amount == null) {
            amount = java.math.BigDecimal.ZERO;
        }
        return "\u20B9" + amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    // "READY_FOR_PICKUP" -> "Ready for pickup"
    public static String statusLabel(String status) {
        if (status == null || status.isEmpty()) {
            return "";
        }
        String t = status.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    // CSS class for a status badge
    public static String badge(String status) {
        if (status == null) {
            return "b-gray";
        }
        switch (status) {
            case "DELIVERED": case "APPROVED": case "ACTIVE": case "SUCCESS":
            case "PROCESSED": case "AVAILABLE": case "COMPLETED":
                return "b-green";
            case "CANCELLED": case "REJECTED": case "BLOCKED": case "FAILED":
            case "SUSPENDED":
                return "b-red";
            case "PENDING": case "WAITING": case "OFFLINE":
                return "b-yellow";
            default:
                return "b-blue";
        }
    }

    // Emoji for a food category name (display only)
    public static String emoji(String name) {
        String n = name == null ? "" : name.toLowerCase();
        if (n.contains("pizza")) return "\uD83C\uDF55";
        if (n.contains("burger")) return "\uD83C\uDF54";
        if (n.contains("biryani") || n.contains("rice")) return "\uD83C\uDF5B";
        if (n.contains("dessert") || n.contains("sweet") || n.contains("cake")) return "\uD83C\uDF70";
        if (n.contains("starter") || n.contains("salad")) return "\uD83E\uDD57";
        if (n.contains("chinese") || n.contains("noodle")) return "\uD83C\uDF5C";
        if (n.contains("main")) return "\uD83E\uDD58";
        if (n.contains("beverage") || n.contains("drink") || n.contains("juice")) return "\uD83E\uDD64";
        if (n.contains("bread") || n.contains("roti")) return "\uD83E\uDED3";
        if (n.contains("snack")) return "\uD83C\uDF5F";
        if (n.contains("south")) return "\uD83E\uDD66";
        return "\uD83C\uDF7D\uFE0F";
    }

    public static String stars(int rating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= rating ? '\u2605' : '\u2606');
        }
        return sb.toString();
    }
}
