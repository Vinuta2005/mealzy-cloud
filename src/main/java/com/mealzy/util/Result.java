package com.mealzy.util;

// Small helper used by services to return success/failure + a message
public class Result {

    public final boolean success;
    public final String message;
    public final int id;

    private Result(boolean success, String message, int id) {
        this.success = success;
        this.message = message;
        this.id = id;
    }

    public static Result ok(String message) {
        return new Result(true, message, 0);
    }

    public static Result ok(String message, int id) {
        return new Result(true, message, id);
    }

    public static Result fail(String message) {
        return new Result(false, message, 0);
    }
}
