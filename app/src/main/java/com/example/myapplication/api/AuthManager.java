package com.example.myapplication.api;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;

/**
 * 认证管理器
 * 管理用户登录状态、Token存储和用户信息
 */
public class AuthManager {
    private static final String PREF_NAME = "auth_prefs";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_INFO = "user_info";
    private static final String KEY_LOGIN_RESPONSE = "login_response";
    
    private static volatile AuthManager instance;
    private SharedPreferences prefs;
    private Gson gson;
    private Context context;

    private AuthManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public static AuthManager getInstance(Context context) {
        if (instance == null) {
            synchronized (AuthManager.class) {
                if (instance == null) {
                    instance = new AuthManager(context);
                }
            }
        }
        return instance;
    }

    /**
     * 登录
     */
    public void login(String username, String password, AuthCallback callback) {
        LoginRequest request = new LoginRequest(username, password);
        
        Type responseType = new TypeToken<ApiResult<LoginResponse>>(){}.getType();
        
        ApiClient.getInstance().post("/auth/login", request, responseType, 
            new ApiCallback<LoginResponse>() {
                @Override
                public void onSuccess(LoginResponse data) {
                    // 保存Token
                    saveToken(data.getToken());
                    // 保存登录响应
                    saveLoginResponse(data);
                    // 设置ApiClient的Token
                    ApiClient.getInstance().setAuthToken(data.getToken());
                    // 获取完整用户信息
                    fetchUserInfo(null);
                    
                    callback.onSuccess(data);
                }

                @Override
                public void onError(int code, String message) {
                    callback.onError(message);
                }

                @Override
                public void onNetworkError(Exception e) {
                    callback.onError("网络连接失败，请检查网络设置");
                }
            });
    }

    /**
     * 登出
     */
    public void logout() {
        // 清除本地存储
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_INFO)
            .remove(KEY_LOGIN_RESPONSE)
            .apply();
        
        // 清除ApiClient的Token
        ApiClient.getInstance().clearAuthToken();
        
        // 清除RunDataManager中的缓存记录
        new com.example.myapplication.RunDataManager(context).clearRecords();
    }

    /**
     * 检查是否已登录
     */
    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    /**
     * 获取Token
     */
    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    /**
     * 保存Token
     */
    private void saveToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    /**
     * 获取当前用户信息
     */
    public UserInfo getCurrentUser() {
        String json = prefs.getString(KEY_USER_INFO, null);
        if (json != null) {
            return gson.fromJson(json, UserInfo.class);
        }
        return null;
    }

    /**
     * 保存用户信息
     */
    public void saveUserInfo(UserInfo user) {
        String json = gson.toJson(user);
        prefs.edit().putString(KEY_USER_INFO, json).apply();
    }

    /**
     * 获取登录响应
     */
    public LoginResponse getLoginResponse() {
        String json = prefs.getString(KEY_LOGIN_RESPONSE, null);
        if (json != null) {
            return gson.fromJson(json, LoginResponse.class);
        }
        return null;
    }

    /**
     * 保存登录响应
     */
    private void saveLoginResponse(LoginResponse response) {
        String json = gson.toJson(response);
        prefs.edit().putString(KEY_LOGIN_RESPONSE, json).apply();
    }

    /**
     * 获取用户信息（从服务器）
     */
    public void fetchUserInfo(UserInfoCallback callback) {
        Type responseType = new TypeToken<ApiResult<UserInfo>>(){}.getType();
        
        ApiClient.getInstance().get("/auth/info", responseType,
            new ApiCallback<UserInfo>() {
                @Override
                public void onSuccess(UserInfo data) {
                    saveUserInfo(data);
                    if (callback != null) {
                        callback.onSuccess(data);
                    }
                }

                @Override
                public void onError(int code, String message) {
                    if (callback != null) {
                        callback.onError(message);
                    }
                }

                @Override
                public void onNetworkError(Exception e) {
                    if (callback != null) {
                        callback.onError("网络连接失败");
                    }
                }
            });
    }

    /**
     * 初始化（App启动时调用）
     * 恢复Token到ApiClient
     */
    public void init() {
        String token = getToken();
        if (token != null && !token.isEmpty()) {
            ApiClient.getInstance().setAuthToken(token);
        }
    }

    /**
     * 认证回调接口
     */
    public interface AuthCallback {
        void onSuccess(LoginResponse response);
        void onError(String message);
    }

    /**
     * 用户信息回调接口
     */
    public interface UserInfoCallback {
        void onSuccess(UserInfo user);
        void onError(String message);
    }
}
