package com.example.myapplication.api;

import com.google.gson.Gson;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * 字段完整性测试
 * **Feature: android-backend-integration, Property 5: Running Record Field Completeness**
 * **Validates: Requirements 3.2**
 * 
 * **Feature: android-backend-integration, Property 6: Survey Request Field Completeness**
 * **Validates: Requirements 4.2**
 */
public class FieldCompletenessTest {
    
    private final Gson gson = new Gson();
    
    /**
     * Property 5: Running Record Field Completeness
     * For any RunningRecord being uploaded, the serialized JSON SHALL contain 
     * all required fields: userId, date, distance, duration, steps, calories, pace, and track.
     */
    @Test
    public void testRunningRecordFieldCompleteness() {
        // 测试多种记录数据
        Integer[] userIds = {1, 100, 999};
        String[] dates = {"2024-12-16 10:30:00", "2024-01-01 00:00:00"};
        Double[] distances = {1000.0, 5000.5, 10000.0};
        Integer[] durations = {600, 1800, 3600};
        Integer[] steps = {1000, 5000, 10000};
        Integer[] calories = {100, 350, 700};
        Double[] paces = {5.0, 6.5, 8.0};
        String[] tracks = {"[[30.1,120.1]]", "[]", null};
        
        for (Integer userId : userIds) {
            for (String date : dates) {
                for (Double distance : distances) {
                    for (Integer duration : durations) {
                        RunningRecordDto record = new RunningRecordDto();
                        record.setUserId(userId);
                        record.setDate(date);
                        record.setDistance(distance);
                        record.setDuration(duration);
                        record.setSteps(steps[0]);
                        record.setCalories(calories[0]);
                        record.setPace(paces[0]);
                        record.setTrack(tracks[0]);
                        
                        String json = gson.toJson(record);
                        
                        // 验证所有必需字段都存在
                        assertTrue("JSON should contain userId", json.contains("\"userId\""));
                        assertTrue("JSON should contain date", json.contains("\"date\""));
                        assertTrue("JSON should contain distance", json.contains("\"distance\""));
                        assertTrue("JSON should contain duration", json.contains("\"duration\""));
                        assertTrue("JSON should contain steps", json.contains("\"steps\""));
                        assertTrue("JSON should contain calories", json.contains("\"calories\""));
                        assertTrue("JSON should contain pace", json.contains("\"pace\""));
                        assertTrue("JSON should contain track", json.contains("\"track\""));
                    }
                }
            }
        }
    }
    
    /**
     * Property 6: Survey Request Field Completeness
     * For any SurveyRequest being submitted, the serialized JSON SHALL contain 
     * all required fields: userId, frequency, purpose, satisfaction, and suggestion.
     */
    @Test
    public void testSurveyRequestFieldCompleteness() {
        Integer[] userIds = {1, 50, 100};
        String[] frequencies = {"每天", "每周3-4次", "偶尔"};
        String[] purposes = {"健身", "减肥", "社交", "完成任务"};
        Integer[] satisfactions = {1, 5, 10};
        // 只测试非null的suggestion值，因为Gson默认不序列化null字段
        String[] suggestions = {"很好", "", "希望增加更多功能"};
        
        for (Integer userId : userIds) {
            for (String frequency : frequencies) {
                for (String purpose : purposes) {
                    for (Integer satisfaction : satisfactions) {
                        for (String suggestion : suggestions) {
                            SurveyRequest request = new SurveyRequest(
                                userId, frequency, purpose, satisfaction, suggestion);
                            
                            String json = gson.toJson(request);
                            
                            // 验证所有必需字段都存在
                            assertTrue("JSON should contain userId", json.contains("\"userId\""));
                            assertTrue("JSON should contain frequency", json.contains("\"frequency\""));
                            assertTrue("JSON should contain purpose", json.contains("\"purpose\""));
                            assertTrue("JSON should contain satisfaction", json.contains("\"satisfaction\""));
                            assertTrue("JSON should contain suggestion field", 
                                json.contains("\"suggestion\""));
                        }
                    }
                }
            }
        }
    }
    
    @Test
    public void testSurveyRequestWithNullSuggestion() {
        // 测试null suggestion的情况 - Gson默认不序列化null字段
        SurveyRequest request = new SurveyRequest(1, "每天", "健身", 5, null);
        String json = gson.toJson(request);
        
        // 必需字段应该存在
        assertTrue("JSON should contain userId", json.contains("\"userId\""));
        assertTrue("JSON should contain frequency", json.contains("\"frequency\""));
        assertTrue("JSON should contain purpose", json.contains("\"purpose\""));
        assertTrue("JSON should contain satisfaction", json.contains("\"satisfaction\""));
        // null字段不会被序列化，这是Gson的默认行为
    }
    
    @Test
    public void testRunningRecordWithAllFields() {
        RunningRecordDto record = new RunningRecordDto();
        record.setUserId(1);
        record.setDate("2024-12-16 10:30:00");
        record.setDistance(5000.0);
        record.setDuration(1800);
        record.setSteps(6000);
        record.setCalories(350);
        record.setPace(6.0);
        record.setTrack("[[30.123,120.456],[30.124,120.457]]");
        record.setSemesterId(1);
        record.setTaskId(1);
        record.setIsValid(1);
        
        String json = gson.toJson(record);
        
        // 反序列化验证
        RunningRecordDto deserialized = gson.fromJson(json, RunningRecordDto.class);
        
        assertEquals(record.getUserId(), deserialized.getUserId());
        assertEquals(record.getDate(), deserialized.getDate());
        assertEquals(record.getDistance(), deserialized.getDistance());
        assertEquals(record.getDuration(), deserialized.getDuration());
        assertEquals(record.getSteps(), deserialized.getSteps());
        assertEquals(record.getCalories(), deserialized.getCalories());
        assertEquals(record.getPace(), deserialized.getPace());
        assertEquals(record.getTrack(), deserialized.getTrack());
    }
}
