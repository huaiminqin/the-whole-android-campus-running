# Design Document

## Overview

本设计文档描述了校园跑Android App四个关键问题的修复方案：用户数据隔离、轨迹实时性优化、配速计算精度提升、以及数据链路完整性修复。这些修复涉及Android客户端和Spring Boot后端的协同改进。

## Architecture

### 问题分析与修复架构

```mermaid
graph TB
    subgraph "问题1: 用户数据隔离"
        H1[HistoryFragment] --> DB1[DatabaseHelper]
        DB1 --> Q1[按userId过滤查询]
        H1 --> API1[RunningRecordApi]
        API1 --> S1[服务器按userId过滤]
    end
    
    subgraph "问题2: 轨迹实时性"
        RS[RunningService] --> LOC[AMapLocationClient]
        LOC --> |500ms间隔| KF[卡尔曼滤波]
        KF --> TRACK[轨迹点列表]
        TRACK --> MAP[地图Polyline更新]
    end
    
    subgraph "问题3: 配速计算"
        LOC2[位置更新] --> PACE[配速计算器]
        PACE --> |滑动窗口| SMOOTH[平滑配速]
        SMOOTH --> |边界限制| DISPLAY[UI显示]
    end
    
    subgraph "问题4: 数据链路"
        APP[Android App] --> |userId from Token| UPLOAD[上传记录]
        UPLOAD --> BACKEND[后端验证]
        BACKEND --> |自动更新| ACHIEVE[Student_Achievement]
    end
```

### 数据流修复

```mermaid
sequenceDiagram
    participant User as 用户
    participant App as Android App
    participant Auth as AuthManager
    participant DB as SQLite
    participant API as Backend API
    
    Note over User,API: 用户数据隔离流程
    User->>App: 查看历史记录
    App->>Auth: getCurrentUser()
    Auth-->>App: UserInfo(id=123)
    App->>DB: getRunningRecordsByUserId(123)
    DB-->>App: 用户123的记录
    App->>API: GET /records?userId=123
    API-->>App: 服务器记录
    
    Note over User,API: 跑步记录上传流程
    User->>App: 结束跑步
    App->>Auth: getCurrentUser()
    Auth-->>App: UserInfo(id=123)
    App->>DB: insertRunningRecord(userId=123, ...)
    App->>API: POST /records {userId:123, ...}
    API->>API: 验证Token中userId==123
    API->>API: 更新StudentAchievement
    API-->>App: 上传成功
```

## Components and Interfaces

### 1. HistoryFragment - 用户数据隔离修复

```java
public class HistoryFragment extends Fragment {
    /**
     * 获取当前登录用户ID
     * @return 用户ID，未登录返回-1
     */
    private int getCurrentUserId() {
        if (authManager != null && authManager.isLoggedIn()) {
            UserInfo user = authManager.getCurrentUser();
            if (user != null && user.getId() != null) {
                return user.getId();
            }
        }
        return -1;
    }
    
    /**
     * 加载本地数据 - 按用户ID过滤
     */
    private void loadLocalData() {
        int currentUserId = getCurrentUserId();
        if (currentUserId > 0) {
            allRecords = dbHelper.getRunningRecordsByUserId(currentUserId);
        } else {
            allRecords = new ArrayList<>();
        }
    }
}
```

### 2. RunningService - 轨迹实时性优化

```java
public class RunningService extends Service {
    // 定位间隔从1000ms减少到500ms
    private static final int LOCATION_INTERVAL_MS = 500;
    
    // 卡尔曼滤波参数优化
    private static final double KALMAN_Q = 0.00001;
    
    /**
     * 位置更新回调 - 优化实时性
     */
    @Override
    public void onLocationChanged(AMapLocation location) {
        // 1. 立即更新位置显示（不等待过滤）
        LatLng rawLocation = new LatLng(lat, lng);
        if (listener != null) {
            listener.onLocationUpdate(rawLocation, trackPoints);
        }
        
        // 2. 应用卡尔曼滤波
        LatLng filteredLocation = applyKalmanFilter(lat, lng, accuracy, currentTime);
        
        // 3. 验证并添加到轨迹
        if (validateGpsPoint(dist, accuracy, speed, timeDiff)) {
            trackPoints.add(filteredLocation);
            totalDistance += dist;
            updateRealtimePace(dist, timeDiff);
        }
    }
}
```

### 3. PaceCalculator - 配速计算优化

```java
public class PaceCalculator {
    private static final int WINDOW_SIZE = 5;
    private static final double MIN_PACE = 2.0;  // 最快2分钟/公里
    private static final double MAX_PACE = 30.0; // 最慢30分钟/公里
    
    private LinkedList<PacePoint> recentPoints = new LinkedList<>();
    
    /**
     * 计算平滑配速
     * @param distance 距离（米）
     * @param timeMs 时间（毫秒）
     * @return 配速（分钟/公里）
     */
    public double calculateSmoothedPace(double distance, long timeMs) {
        // 添加到滑动窗口
        recentPoints.add(new PacePoint(distance, timeMs));
        if (recentPoints.size() > WINDOW_SIZE) {
            recentPoints.removeFirst();
        }
        
        // 计算窗口内平均配速
        double totalDist = 0, totalTime = 0;
        for (PacePoint p : recentPoints) {
            totalDist += p.distance;
            totalTime += p.timeMs;
        }
        
        if (totalDist <= 0) return MAX_PACE;
        
        double pace = (totalTime / 60000.0) / (totalDist / 1000.0);
        
        // 边界限制
        return Math.max(MIN_PACE, Math.min(MAX_PACE, pace));
    }
}
```

### 4. 后端数据链路修复

```java
// RunningRecordController - 添加用户验证
@PostMapping
public Result<RunningRecord> createRecord(@RequestBody CreateRecordRequest request) {
    // 从Token获取当前用户ID
    Integer tokenUserId = getCurrentUserId();
    
    // 验证请求中的userId与Token匹配
    if (tokenUserId != null && !tokenUserId.equals(request.getUserId())) {
        // 使用Token中的userId覆盖请求中的userId
        request.setUserId(tokenUserId);
    }
    
    RunningRecord record = createRecordFromRequest(request);
    RunningRecord created = runningRecordService.createRecord(record);
    
    // 自动更新StudentAchievement
    updateStudentAchievement(created);
    
    return Result.success("上传成功", created);
}

// RunningRecordService - 添加成就更新
public void updateStudentAchievement(RunningRecord record) {
    // 查找匹配的任务
    List<RunningTask> tasks = taskMapper.selectActiveTasks(record.getDate());
    
    for (RunningTask task : tasks) {
        if (recordMeetsTaskRequirements(record, task)) {
            // 更新或创建StudentAchievement
            StudentAchievement achievement = achievementMapper
                .selectByUserIdAndTaskId(record.getUserId(), task.getId());
            
            if (achievement == null) {
                achievement = new StudentAchievement();
                achievement.setUserId(record.getUserId());
                achievement.setTaskId(task.getId());
                achievement.setCompletedTimes(1);
                achievement.setTotalDistance(record.getDistance());
                achievementMapper.insert(achievement);
            } else {
                achievement.setCompletedTimes(achievement.getCompletedTimes() + 1);
                achievement.setTotalDistance(
                    achievement.getTotalDistance().add(record.getDistance()));
                achievementMapper.updateById(achievement);
            }
        }
    }
}
```

## Data Models

### 配速计算数据点

```java
public class PacePoint {
    public double distance;  // 米
    public long timeMs;      // 毫秒
    
    public PacePoint(double distance, long timeMs) {
        this.distance = distance;
        this.timeMs = timeMs;
    }
}
```

### 位置更新配置

```java
public class LocationConfig {
    public static final int UPDATE_INTERVAL_MS = 500;      // 定位间隔
    public static final float MIN_ACCURACY = 25.0f;        // 最小精度要求
    public static final double MAX_SPEED_MPS = 12.0;       // 最大速度（米/秒）
    public static final double MIN_DISTANCE_M = 0.5;       // 最小距离阈值
}
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: User Data Filtering
*For any* user viewing the history page, all displayed Running_Records SHALL have a userId field that matches the current logged-in user's ID.
**Validates: Requirements 1.1, 1.5**

### Property 2: User Session Data Isolation
*For any* logout followed by login with a different user, the displayed records SHALL only belong to the newly logged-in user and contain no records from the previous user.
**Validates: Requirements 1.2**

### Property 3: Record UserId Assignment
*For any* Running_Record saved while a user is logged in, the userId field SHALL equal the ID returned by AuthManager.getCurrentUser().
**Validates: Requirements 1.3, 4.4**

### Property 4: Accuracy-Based Track Update
*For any* GPS location with accuracy below 25 meters, the location SHALL be added to the track points; for accuracy above 25 meters, the location SHALL be filtered through Kalman filter before consideration.
**Validates: Requirements 2.2, 2.3**

### Property 5: Pace Calculation Correctness
*For any* sequence of valid location points, the calculated pace SHALL equal the time difference divided by distance difference, smoothed over a sliding window of recent points.
**Validates: Requirements 3.1, 3.3**

### Property 6: Pace Boundary Clamping
*For any* calculated pace value, the final displayed pace SHALL be within the range [2, 30] minutes per kilometer.
**Validates: Requirements 3.4**

### Property 7: Backend UserId Validation
*For any* Running_Record upload request, the Backend_API SHALL use the userId from the authenticated token, ignoring any userId in the request body if it differs.
**Validates: Requirements 4.5**

### Property 8: Achievement Auto-Update
*For any* Running_Record that meets a task's requirements (distance, pace, time), the Backend_API SHALL create or update the corresponding Student_Achievement entry.
**Validates: Requirements 4.2, 4.6**

## Error Handling

### 用户数据隔离错误
- **未登录状态**: 返回空记录列表，不显示任何历史数据
- **用户ID为空**: 使用默认值-1，确保不会加载其他用户数据

### 轨迹更新错误
- **GPS精度过低**: 仅更新位置标记，不添加到轨迹
- **位置跳变**: 通过速度验证过滤异常点

### 配速计算错误
- **距离为零**: 返回最大配速值30分钟/公里
- **时间为零**: 跳过本次计算，保持上次配速

### 数据上传错误
- **Token过期**: 返回401，App跳转登录页
- **userId不匹配**: 使用Token中的userId覆盖

## Testing Strategy

### 测试框架选择
- **单元测试**: JUnit 4 + Mockito
- **属性测试**: jqwik (Java Property-Based Testing)
- **集成测试**: AndroidX Test

### 属性测试要求
- 每个属性测试必须运行至少100次迭代
- 使用jqwik的@Property注解
- 每个测试必须注释引用的正确性属性编号
- 格式: `**Feature: data-isolation-and-tracking-fixes, Property {number}: {property_text}**`

### 单元测试覆盖
1. HistoryFragment的用户ID过滤逻辑
2. RunningService的位置更新和轨迹处理
3. 配速计算的滑动窗口和边界处理
4. 后端userId验证和成就更新逻辑

### 测试数据生成
- 使用jqwik生成随机用户ID和记录
- 生成各种精度的GPS位置数据
- 生成边界条件的配速数据
