package com.example.myapplication.api;

/**
 * 网络异常类
 */
public class NetworkException extends Exception {
    
    public NetworkException(String message) {
        super(message);
    }
    
    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
