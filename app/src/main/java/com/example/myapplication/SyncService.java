package com.example.myapplication;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import com.example.myapplication.api.ApiCallback;
import com.example.myapplication.api.AuthManager;
import com.example.myapplication.api.RunningRecordApi;
import com.example.myapplication.api.RunningRecordDto;

import java.util.List;

/**
 * 数据同步服务
 * 负责将本地未同步的跑步记录上传到服务器
 */
public class SyncService extends Service {
    
    private static final String TAG = "SyncService";
    
    private final IBinder binder = new SyncBinder();
    private DatabaseHelper dbHelper;
    private AuthManager authManager;
    private boolean isSyncing = false;
    private SyncListener listener;

    public class SyncBinder extends Binder {
        public SyncService getService() {
            return SyncService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        dbHelper = DatabaseHelper.getInstance(this);
        authManager = AuthManager.getInstance(this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // 启动时自动同步
        syncPendingRecords();
        return START_NOT_STICKY;
    }

    /**
     * 设置同步监听器
     */
    public void setSyncListener(SyncListener listener) {
        this.listener = listener;
    }

    /**
     * 获取待同步记录数
     */
    public int getPendingSyncCount() {
        return dbHelper.getUnsyncedCount();
    }

    /**
     * 同步所有待上传记录
     */
    public void syncPendingRecords() {
        if (isSyncing) {
            Log.d(TAG, "Already syncing, skip");
            return;
        }
        
        if (!authManager.isLoggedIn()) {
            Log.d(TAG, "Not logged in, skip sync");
            return;
        }

        List<DatabaseHelper.RunningRecord> unsyncedRecords = dbHelper.getUnsyncedRecords();
        if (unsyncedRecords.isEmpty()) {
            Log.d(TAG, "No records to sync");
            return;
        }

        isSyncing = true;
        if (listener != null) {
            listener.onSyncStarted();
        }

        int total = unsyncedRecords.size();
        int[] completed = {0};
        int[] success = {0};
        int[] failed = {0};

        for (DatabaseHelper.RunningRecord record : unsyncedRecords) {
            uploadRecord(record, new SyncCallback() {
                @Override
                public void onSuccess(int serverId) {
                    success[0]++;
                    completed[0]++;
                    dbHelper.markAsSynced(record.id, serverId);
                    checkComplete(completed[0], total, success[0], failed[0]);
                }

                @Override
                public void onError(String message) {
                    failed[0]++;
                    completed[0]++;
                    Log.e(TAG, "Sync failed for record " + record.id + ": " + message);
                    checkComplete(completed[0], total, success[0], failed[0]);
                }
            });
        }
    }

    private void checkComplete(int completed, int total, int success, int failed) {
        if (listener != null) {
            listener.onSyncProgress(completed, total);
        }
        
        if (completed >= total) {
            isSyncing = false;
            if (listener != null) {
                listener.onSyncCompleted(success, failed);
            }
            Log.d(TAG, "Sync completed: " + success + " success, " + failed + " failed");
        }
    }

    /**
     * 上传单条记录
     */
    private void uploadRecord(DatabaseHelper.RunningRecord localRecord, SyncCallback callback) {
        // 转换为DTO
        RunningRecordDto dto = new RunningRecordDto();
        dto.setUserId(localRecord.userId);
        dto.setDate(localRecord.date);
        // 将米转换为公里
        dto.setDistance(localRecord.distance / 1000.0);
        dto.setDuration(localRecord.duration);
        dto.setSteps(localRecord.steps);
        dto.setCalories(localRecord.calories);
        dto.setPace(localRecord.pace);
        dto.setTrack(localRecord.track);

        Log.d(TAG, "同步上传: distance=" + dto.getDistance() + "km, duration=" + dto.getDuration() + "s");

        RunningRecordApi.getInstance().uploadRecord(dto, new ApiCallback<RunningRecordDto>() {
            @Override
            public void onSuccess(RunningRecordDto data) {
                if (data != null && data.getId() != null) {
                    callback.onSuccess(data.getId());
                } else {
                    callback.onError("服务器返回数据异常");
                }
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(message);
            }

            @Override
            public void onNetworkError(Exception e) {
                callback.onError("网络连接失败");
            }
        });
    }

    /**
     * 同步回调接口
     */
    private interface SyncCallback {
        void onSuccess(int serverId);
        void onError(String message);
    }

    /**
     * 同步监听器接口
     */
    public interface SyncListener {
        void onSyncStarted();
        void onSyncProgress(int completed, int total);
        void onSyncCompleted(int successCount, int failCount);
    }
}
