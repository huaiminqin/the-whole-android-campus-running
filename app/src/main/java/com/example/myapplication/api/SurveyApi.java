package com.example.myapplication.api;

import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;

/**
 * 问卷调查API接口
 */
public class SurveyApi {
    
    private static SurveyApi instance;
    private ApiClient apiClient;

    private SurveyApi() {
        apiClient = ApiClient.getInstance();
    }

    public static SurveyApi getInstance() {
        if (instance == null) {
            synchronized (SurveyApi.class) {
                if (instance == null) {
                    instance = new SurveyApi();
                }
            }
        }
        return instance;
    }

    /**
     * 提交问卷
     */
    public void submitSurvey(SurveyRequest request, ApiCallback<Object> callback) {
        Type responseType = new TypeToken<ApiResult<Object>>(){}.getType();
        apiClient.post("/surveys", request, responseType, callback);
    }
}
