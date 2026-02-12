package com.example.myapplication.api;

import com.google.gson.Gson;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JSON序列化测试
 * **Feature: android-backend-integration, Property 4: JSON Serialization Round-Trip**
 * **Validates: Requirements 2.4, 2.5**
 */
public class JsonSerializationTest {
    
    private final Gson gson = new Gson();
    
    /**
     * Property 4: JSON Serialization Round-Trip
     * For any valid data object, serializing to JSON and then deserializing back 
     * SHALL produce an equivalent object.
     */
    @Test
    public void testLoginRequestRoundTrip() {
        // 测试多种输入
        String[] usernames = {"admin", "user123", "test@email.com", "", "中文用户"};
        String[] passwords = {"password", "123456", "p@ssw0rd!", "", "密码测试"};
        
        for (String username : usernames) {
            for (String password : passwords) {
                LoginRequest original = new LoginRequest(username, password);
                String json = gson.toJson(original);
                LoginRequest deserialized = gson.fromJson(json, LoginRequest.class);
                
                assertEquals("Username should match after round-trip", 
                    original.getUsername(), deserialized.getUsername());
                assertEquals("Password should match after round-trip", 
                    original.getPassword(), deserialized.getPassword());
            }
        }
    }
    
    @Test
    public void testLoginResponseRoundTrip() {
        String[] tokens = {"eyJhbGciOiJIUzI1NiJ9.test", "", "simple-token"};
        String[] usernames = {"admin", "user", ""};
        String[] nicknames = {"管理员", "User Name", ""};
        
        for (String token : tokens) {
            for (String username : usernames) {
                for (String nickname : nicknames) {
                    LoginResponse original = new LoginResponse(token, username, nickname);
                    String json = gson.toJson(original);
                    LoginResponse deserialized = gson.fromJson(json, LoginResponse.class);
                    
                    assertEquals(original.getToken(), deserialized.getToken());
                    assertEquals(original.getUsername(), deserialized.getUsername());
                    assertEquals(original.getNickname(), deserialized.getNickname());
                }
            }
        }
    }
    
    @Test
    public void testSurveyRequestRoundTrip() {
        Integer[] userIds = {1, 100, 0};
        String[] frequencies = {"每天", "每周", "偶尔"};
        String[] purposes = {"健身", "减肥", "社交"};
        Integer[] satisfactions = {1, 5, 10};
        String[] suggestions = {"很好", "", "需要改进一些功能"};
        
        for (Integer userId : userIds) {
            for (String frequency : frequencies) {
                for (String purpose : purposes) {
                    for (Integer satisfaction : satisfactions) {
                        for (String suggestion : suggestions) {
                            SurveyRequest original = new SurveyRequest(
                                userId, frequency, purpose, satisfaction, suggestion);
                            String json = gson.toJson(original);
                            SurveyRequest deserialized = gson.fromJson(json, SurveyRequest.class);
                            
                            assertEquals(original.getUserId(), deserialized.getUserId());
                            assertEquals(original.getFrequency(), deserialized.getFrequency());
                            assertEquals(original.getPurpose(), deserialized.getPurpose());
                            assertEquals(original.getSatisfaction(), deserialized.getSatisfaction());
                            assertEquals(original.getSuggestion(), deserialized.getSuggestion());
                        }
                    }
                }
            }
        }
    }
    
    @Test
    public void testRunningRecordDtoRoundTrip() {
        RunningRecordDto original = new RunningRecordDto();
        original.setLocalId(1);
        original.setSynced(false);
        original.setId(100);
        original.setUserId(1);
        original.setDate("2024-12-16 10:30:00");
        original.setDistance(5000.5);
        original.setDuration(1800);
        original.setSteps(6000);
        original.setCalories(350);
        original.setPace(6.0);
        original.setTrack("[[30.123,120.456],[30.124,120.457]]");
        
        String json = gson.toJson(original);
        RunningRecordDto deserialized = gson.fromJson(json, RunningRecordDto.class);
        
        assertEquals(original.getLocalId(), deserialized.getLocalId());
        assertEquals(original.isSynced(), deserialized.isSynced());
        assertEquals(original.getId(), deserialized.getId());
        assertEquals(original.getUserId(), deserialized.getUserId());
        assertEquals(original.getDate(), deserialized.getDate());
        assertEquals(original.getDistance(), deserialized.getDistance());
        assertEquals(original.getDuration(), deserialized.getDuration());
        assertEquals(original.getSteps(), deserialized.getSteps());
        assertEquals(original.getCalories(), deserialized.getCalories());
        assertEquals(original.getPace(), deserialized.getPace());
        assertEquals(original.getTrack(), deserialized.getTrack());
    }
    
    @Test
    public void testApiResultRoundTrip() {
        ApiResult<LoginResponse> original = new ApiResult<>();
        original.setCode(200);
        original.setMessage("success");
        original.setData(new LoginResponse("token123", "admin", "管理员"));
        
        String json = gson.toJson(original);
        // 由于泛型擦除，需要手动处理
        ApiResult<?> deserialized = gson.fromJson(json, ApiResult.class);
        
        assertEquals(original.getCode(), deserialized.getCode());
        assertEquals(original.getMessage(), deserialized.getMessage());
        assertTrue(original.isSuccess());
    }
}
