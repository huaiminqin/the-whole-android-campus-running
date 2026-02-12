package com.example.myapplication.api;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;

/**
 * API网络请求客户端
 * 单例模式，提供统一的HTTP请求方法
 */
public class ApiClient {
    private static final String TAG = "ApiClient";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    
    private static volatile ApiClient instance;
    private OkHttpClient client;
    private Gson gson;
    private Handler mainHandler;
    private String authToken;

    private ApiClient() {
        // 配置 Gson 序列化所有字段（包括 null 值）
        gson = new com.google.gson.GsonBuilder()
                .serializeNulls()
                .create();
        mainHandler = new Handler(Looper.getMainLooper());
        initClient();
    }

    public static ApiClient getInstance() {
        if (instance == null) {
            synchronized (ApiClient.class) {
                if (instance == null) {
                    instance = new ApiClient();
                }
            }
        }
        return instance;
    }

    private void initClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(ApiConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS);
        
        // 添加认证拦截器
        builder.addInterceptor(new AuthInterceptor());
        
        // 添加日志拦截器
        if (ApiConfig.DEBUG) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(
                message -> Log.d(TAG, message));
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(loggingInterceptor);
        }
        
        client = builder.build();
    }

    /**
     * 设置认证Token
     */
    public void setAuthToken(String token) {
        this.authToken = token;
    }

    /**
     * 获取当前Token
     */
    public String getAuthToken() {
        return authToken;
    }

    /**
     * 清除Token
     */
    public void clearAuthToken() {
        this.authToken = null;
    }

    /**
     * 认证拦截器 - 自动添加Authorization头
     */
    private class AuthInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request original = chain.request();
            Request.Builder builder = original.newBuilder();
            
            // 如果有Token，添加到请求头
            if (authToken != null && !authToken.isEmpty()) {
                builder.header("Authorization", "Bearer " + authToken);
            }
            
            builder.header("Content-Type", "application/json");
            
            return chain.proceed(builder.build());
        }
    }


    /**
     * GET请求
     */
    public <T> void get(String path, Type responseType, ApiCallback<T> callback) {
        String url = ApiConfig.BASE_URL + path;
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        
        executeRequest(request, responseType, callback);
    }

    /**
     * POST请求
     */
    public <T> void post(String path, Object body, Type responseType, ApiCallback<T> callback) {
        String url = ApiConfig.BASE_URL + path;
        String jsonBody = body != null ? gson.toJson(body) : "{}";
        Log.d(TAG, "POST请求体: " + jsonBody);
        
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(jsonBody, JSON))
                .build();
        
        executeRequest(request, responseType, callback);
    }

    /**
     * PUT请求
     */
    public <T> void put(String path, Object body, Type responseType, ApiCallback<T> callback) {
        String url = ApiConfig.BASE_URL + path;
        String jsonBody = body != null ? gson.toJson(body) : "{}";
        
        Request request = new Request.Builder()
                .url(url)
                .put(RequestBody.create(jsonBody, JSON))
                .build();
        
        executeRequest(request, responseType, callback);
    }

    /**
     * DELETE请求
     */
    public <T> void delete(String path, Type responseType, ApiCallback<T> callback) {
        String url = ApiConfig.BASE_URL + path;
        Request request = new Request.Builder()
                .url(url)
                .delete()
                .build();
        
        executeRequest(request, responseType, callback);
    }

    /**
     * 执行请求
     */
    private <T> void executeRequest(Request request, Type responseType, ApiCallback<T> callback) {
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Request failed: " + e.getMessage(), e);
                mainHandler.post(() -> {
                    callback.onNetworkError(new NetworkException("网络连接失败", e));
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                
                mainHandler.post(() -> {
                    try {
                        if (response.isSuccessful()) {
                            // 解析响应
                            ApiResult<T> result = gson.fromJson(responseBody, responseType);
                            if (result != null && result.isSuccess()) {
                                callback.onSuccess(result.getData());
                            } else {
                                int code = result != null ? result.getCode() : response.code();
                                String message = result != null ? result.getMessage() : "请求失败";
                                callback.onError(code, message);
                            }
                        } else {
                            // 尝试解析错误响应
                            try {
                                ApiResult<?> errorResult = gson.fromJson(responseBody, ApiResult.class);
                                if (errorResult != null) {
                                    callback.onError(errorResult.getCode(), errorResult.getMessage());
                                } else {
                                    callback.onError(response.code(), "请求失败: " + response.message());
                                }
                            } catch (Exception e) {
                                callback.onError(response.code(), "请求失败: " + response.message());
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Parse response failed", e);
                        callback.onError(-1, "数据解析失败");
                    }
                });
            }
        });
    }

    /**
     * 同步GET请求（用于测试）
     */
    public Request buildGetRequest(String path) {
        String url = ApiConfig.BASE_URL + path;
        Request.Builder builder = new Request.Builder()
                .url(url)
                .get();
        
        if (authToken != null && !authToken.isEmpty()) {
            builder.header("Authorization", "Bearer " + authToken);
        }
        
        return builder.build();
    }

    /**
     * 同步POST请求（用于测试）
     */
    public Request buildPostRequest(String path, Object body) {
        String url = ApiConfig.BASE_URL + path;
        String jsonBody = body != null ? gson.toJson(body) : "{}";
        
        Request.Builder builder = new Request.Builder()
                .url(url)
                .post(RequestBody.create(jsonBody, JSON));
        
        if (authToken != null && !authToken.isEmpty()) {
            builder.header("Authorization", "Bearer " + authToken);
        }
        
        return builder.build();
    }
}
