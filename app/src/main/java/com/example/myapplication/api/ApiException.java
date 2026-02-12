package com.example.myapplication.api;

/**
 * API异常类
 */
public class ApiException extends Exception {
    private int code;
    private String errorMessage;

    public ApiException(int code, String message) {
        super(message);
        this.code = code;
        this.errorMessage = message;
    }

    public int getCode() {
        return code;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
