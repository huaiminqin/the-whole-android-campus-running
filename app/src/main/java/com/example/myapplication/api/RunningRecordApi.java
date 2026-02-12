package com.example.myapplication.api;

import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

/**
 * 跑步记录API接口
 */
public class RunningRecordApi {
    
    private static RunningRecordApi instance;
    private ApiClient apiClient;

    private RunningRecordApi() {
        apiClient = ApiClient.getInstance();
    }

    public static RunningRecordApi getInstance() {
        if (instance == null) {
            synchronized (RunningRecordApi.class) {
                if (instance == null) {
                    instance = new RunningRecordApi();
                }
            }
        }
        return instance;
    }

    /**
     * 上传跑步记录
     */
    public void uploadRecord(RunningRecordDto record, ApiCallback<RunningRecordDto> callback) {
        Type responseType = new TypeToken<ApiResult<RunningRecordDto>>(){}.getType();
        apiClient.post("/records", record, responseType, callback);
    }

    /**
     * 获取跑步记录列表
     */
    public void getRecords(Integer userId, int page, int size, 
                          ApiCallback<PageResponse<RunningRecordDto>> callback) {
        String path = "/records?page=" + page + "&size=" + size;
        if (userId != null) {
            path += "&userId=" + userId;
        }
        
        Type responseType = new TypeToken<ApiResult<PageResponse<RunningRecordDto>>>(){}.getType();
        apiClient.get(path, responseType, callback);
    }

    /**
     * 获取记录详情
     */
    public void getRecordById(int id, ApiCallback<RunningRecordDto> callback) {
        Type responseType = new TypeToken<ApiResult<RunningRecordDto>>(){}.getType();
        apiClient.get("/records/" + id, responseType, callback);
    }

    /**
     * 分页响应包装类
     */
    public static class PageResponse<T> {
        private List<T> records;
        private long total;
        private int page;
        private int size;
        private int pages;

        public List<T> getRecords() {
            return records;
        }

        public void setRecords(List<T> records) {
            this.records = records;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public int getPages() {
            return pages;
        }

        public void setPages(int pages) {
            this.pages = pages;
        }
    }
}
