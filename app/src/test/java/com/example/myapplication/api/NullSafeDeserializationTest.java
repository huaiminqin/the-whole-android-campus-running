package com.example.myapplication.api;

import com.google.gson.Gson;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * 空值安全反序列化测试
 * **Feature: android-backend-integration, Property 11: Null-Safe Deserialization**
 * **Validates: Requirements 8.4**
 */
public class NullSafeDeserializationTest {
    
    private final Gson gson = new Gson();
    
    /**
     * Property 11: Null-Safe Deserialization
     * For any valid API response JSON with null or missing optional fields,
     * deserialization SHALL complete without throwing an exception.
     */
    @Test
    public void testUserInfoWithNullFields() {
        // JSON with many null/missing fields
        String json = "{\"id\":1,\"username\":\"test\"}";
        
        UserInfo user = gson.fromJson(json, UserInfo.class);
        
        assertNotNull("Deserialization should succeed", user);
        assertEquals(Integer.valueOf(1), user.getId());
        assertEquals("test", user.getUsername());
        assertNull("Missing field should be null", user.getNickname());
        assertNull("Missing field should be null", user.getPhone());
        assertNull("Missing field should be null", user.getCollegeName());
    }
    
    @Test
    public void testUserInfoWithExplicitNulls() {
        String json = "{\"id\":1,\"username\":\"test\",\"nickname\":null,\"phone\":null,\"weight\":null}";
        
        UserInfo user = gson.fromJson(json, UserInfo.class);
        
        assertNotNull(user);
        assertEquals(Integer.valueOf(1), user.getId());
        assertNull(user.getNickname());
        assertNull(user.getPhone());
        assertNull(user.getWeight());
    }
    
    @Test
    public void testLoginResponseWithNullFields() {
        String json = "{\"token\":\"abc123\"}";
        
        LoginResponse response = gson.fromJson(json, LoginResponse.class);
        
        assertNotNull(response);
        assertEquals("abc123", response.getToken());
        assertNull(response.getUsername());
        assertNull(response.getNickname());
    }
    
    @Test
    public void testRunningRecordDtoWithNullFields() {
        String json = "{\"id\":1,\"userId\":100,\"distance\":5000.0}";
        
        RunningRecordDto record = gson.fromJson(json, RunningRecordDto.class);
        
        assertNotNull(record);
        assertEquals(Integer.valueOf(1), record.getId());
        assertEquals(Integer.valueOf(100), record.getUserId());
        assertEquals(Double.valueOf(5000.0), record.getDistance());
        assertNull(record.getTrack());
        assertNull(record.getDate());
        assertNull(record.getSemesterId());
    }
    
    @Test
    public void testApiResultWithNullData() {
        String json = "{\"code\":200,\"message\":\"success\",\"data\":null}";
        
        ApiResult<?> result = gson.fromJson(json, ApiResult.class);
        
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNull(result.getData());
        assertTrue(result.isSuccess());
    }
    
    @Test
    public void testApiResultWithMissingFields() {
        String json = "{\"code\":200}";
        
        ApiResult<?> result = gson.fromJson(json, ApiResult.class);
        
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNull(result.getMessage());
    }
    
    @Test
    public void testSurveyRequestWithNullFields() {
        String json = "{\"userId\":1,\"satisfaction\":5}";
        
        SurveyRequest request = gson.fromJson(json, SurveyRequest.class);
        
        assertNotNull(request);
        assertEquals(Integer.valueOf(1), request.getUserId());
        assertEquals(Integer.valueOf(5), request.getSatisfaction());
        assertNull(request.getFrequency());
        assertNull(request.getPurpose());
        assertNull(request.getSuggestion());
    }
    
    @Test
    public void testEmptyJsonObject() {
        String json = "{}";
        
        // All these should not throw exceptions
        UserInfo user = gson.fromJson(json, UserInfo.class);
        LoginResponse login = gson.fromJson(json, LoginResponse.class);
        RunningRecordDto record = gson.fromJson(json, RunningRecordDto.class);
        SurveyRequest survey = gson.fromJson(json, SurveyRequest.class);
        
        assertNotNull(user);
        assertNotNull(login);
        assertNotNull(record);
        assertNotNull(survey);
    }
    
    @Test
    public void testUnknownFieldsIgnored() {
        // JSON with extra unknown fields
        String json = "{\"id\":1,\"username\":\"test\",\"unknownField\":\"value\",\"anotherUnknown\":123}";
        
        UserInfo user = gson.fromJson(json, UserInfo.class);
        
        assertNotNull(user);
        assertEquals(Integer.valueOf(1), user.getId());
        assertEquals("test", user.getUsername());
        // Unknown fields should be silently ignored
    }
}
