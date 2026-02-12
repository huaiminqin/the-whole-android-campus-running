package com.example.myapplication.api;

/**
 * API回调接口
 */
public interface ApiCallback<T> {
    /**
     * 请求成功
     * @param data 响应数据
     */
    void onSuccess(T data);
    
    /**
     * 请求失败（服务器返回错误）
     * @param code 错误码
     * @param message 错误信息
     */
    void onError(int code, String message);
    
    /**
     * 网络错误
     * @param e 异常
     */
    void onNetworkError(Exception e);
}
