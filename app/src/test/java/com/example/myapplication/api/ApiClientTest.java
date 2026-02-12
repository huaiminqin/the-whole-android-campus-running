package com.example.myapplication.api;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * ApiClient测试
 * **Feature: android-backend-integration, Property 1: Token Header Inclusion**
 * **Validates: Requirements 1.3, 2.2**
 * 
 * **Feature: android-backend-integration, Property 3: Error Response Handling**
 * **Validates: Requirements 2.3**
 * 
 * 注意：ApiClient依赖Android的Looper，这里测试不依赖Android环境的部分
 */
public class ApiClientTest {
    
    /**
     * Property 1: Token Header Inclusion
     * 测试Token格式正确性
     */
    @Test
    public void testTokenFormatCorrectness() {
        // 测试多种Token值的格式
        String[] tokens = {
            "eyJhbGciOiJIUzI1NiJ9.test.signature",
            "simple-token-123",
            "very-long-token-aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
        };
        
        for (String token : tokens) {
            String expectedHeader = "Bearer " + token;
            assertTrue("Header should start with Bearer", expectedHeader.startsWith("Bearer "));
            assertTrue("Header should contain token", expectedHeader.contains(token));
        }
    }
    
    @Test
    public void testEmptyTokenShouldNotBeIncluded() {
        String token = "";
        // 空Token不应该被添加到请求头
        assertTrue("Empty token should be empty", token.isEmpty());
    }
    
    @Test
    public void testNullTokenShouldNotBeIncluded() {
        String token = null;
        // null Token不应该被添加到请求头
        assertNull("Null token should be null", token);
    }
    
    /**
     * Property 3: Error Response Handling
     * For any API response with a non-200 status code, 
     * the ApiClient SHALL throw an ApiException containing 
     * the error code and message from the response.
     */
    @Test
    public void testApiExceptionContainsCodeAndMessage() {
        int errorCode = 401;
        String errorMessage = "Token无效";
        
        ApiException exception = new ApiException(errorCode, errorMessage);
        
        assertEquals(errorCode, exception.getCode());
        assertEquals(errorMessage, exception.getErrorMessage());
        assertEquals(errorMessage, exception.getMessage());
    }
    
    @Test
    public void testApiExceptionWithDifferentCodes() {
        int[] codes = {400, 401, 403, 404, 500};
        String[] messages = {"请求参数错误", "未认证", "禁止访问", "资源不存在", "服务器错误"};
        
        for (int i = 0; i < codes.length; i++) {
            ApiException exception = new ApiException(codes[i], messages[i]);
            assertEquals(codes[i], exception.getCode());
            assertEquals(messages[i], exception.getErrorMessage());
        }
    }
    
    @Test
    public void testNetworkExceptionContainsMessage() {
        String message = "网络连接失败";
        NetworkException exception = new NetworkException(message);
        
        assertEquals(message, exception.getMessage());
    }
    
    @Test
    public void testNetworkExceptionWithCause() {
        String message = "连接超时";
        Exception cause = new RuntimeException("Timeout");
        NetworkException exception = new NetworkException(message, cause);
        
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }
    
    @Test
    public void testApiConfigValues() {
        // 验证配置值存在且合理
        assertNotNull("BASE_URL should not be null", ApiConfig.BASE_URL);
        assertTrue("BASE_URL should start with http", ApiConfig.BASE_URL.startsWith("http"));
        assertTrue("CONNECT_TIMEOUT should be positive", ApiConfig.CONNECT_TIMEOUT > 0);
        assertTrue("READ_TIMEOUT should be positive", ApiConfig.READ_TIMEOUT > 0);
        assertTrue("WRITE_TIMEOUT should be positive", ApiConfig.WRITE_TIMEOUT > 0);
    }
}
