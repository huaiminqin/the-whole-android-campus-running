package com.example.myapplication.api;

/**
 * API配置类
 */
public class ApiConfig {
    // 生产环境服务器地址
    public static final String BASE_URL = "http://*.*.*.*:****/api";
    
    // 开发环境 - Android模拟器访问本机
    // public static final String BASE_URL = "http://10.0.2.2:8080/api";
    
    // 开发环境 - 真机调试时使用实际IP地址
    // public static final String BASE_URL = "http://192.168.1.100:8080/api";
    
    // 超时配置（秒）
    public static final int CONNECT_TIMEOUT = 15;
    public static final int READ_TIMEOUT = 30;
    public static final int WRITE_TIMEOUT = 30;
    
    // 是否开启日志（生产环境建议关闭）
    public static final boolean DEBUG = false;
}
