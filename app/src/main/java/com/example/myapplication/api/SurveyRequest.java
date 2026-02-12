package com.example.myapplication.api;

/**
 * 问卷调查提交请求DTO
 */
public class SurveyRequest {
    private Integer userId;
    private String frequency;
    private String purpose;
    private Integer satisfaction;
    private String suggestion;

    public SurveyRequest() {}

    public SurveyRequest(Integer userId, String frequency, String purpose, 
                         Integer satisfaction, String suggestion) {
        this.userId = userId;
        this.frequency = frequency;
        this.purpose = purpose;
        this.satisfaction = satisfaction;
        this.suggestion = suggestion;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Integer getSatisfaction() {
        return satisfaction;
    }

    public void setSatisfaction(Integer satisfaction) {
        this.satisfaction = satisfaction;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }
}
