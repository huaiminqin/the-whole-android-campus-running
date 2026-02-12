# Requirements Document

## Introduction

本文档定义了校园跑Android App的四个关键问题修复需求：用户数据隔离、轨迹实时性、配速计算精度、以及数据链路完整性。这些问题影响了用户体验和数据准确性，需要系统性地进行修复。

## Glossary

- **Campus_Running_App**: 校园跑Android客户端应用
- **User_Data_Isolation**: 用户数据隔离机制，确保每个用户只能看到自己的数据
- **Track_Rendering**: 轨迹渲染，在地图上实时绘制用户的运动路径
- **Pace_Calculation**: 配速计算，计算用户每公里所需的时间
- **Location_Update_Interval**: 定位更新间隔，GPS定位数据的采集频率
- **Data_Link**: 数据链路，从App到后端服务器的完整数据传输路径
- **Running_Record**: 跑步记录，包含距离、时长、步数、卡路里、轨迹等数据
- **Running_Task**: 跑步任务，管理员发布的跑步要求，包含最低距离、次数等
- **Student_Achievement**: 学生成就记录，记录用户完成任务的进度

## Requirements

### Requirement 1: 用户数据隔离

**User Story:** As a 学生用户, I want to 只看到我自己的跑步历史记录, so that I can 准确了解我个人的运动数据而不会与其他用户混淆。

#### Acceptance Criteria

1. WHEN a user views the history page THEN the Campus_Running_App SHALL only display Running_Records where the userId matches the current logged-in user's ID
2. WHEN a user logs out and another user logs in THEN the Campus_Running_App SHALL clear the previous user's cached data and load the new user's records
3. WHEN saving a new Running_Record THEN the Campus_Running_App SHALL set the userId field to the current logged-in user's ID from AuthManager
4. WHEN fetching records from the server THEN the Campus_Running_App SHALL include the userId parameter to filter records for the current user
5. WHEN the local database contains records from multiple users THEN the Campus_Running_App SHALL filter records by userId before displaying

### Requirement 2: 轨迹实时性优化

**User Story:** As a 学生用户, I want to 看到实时更新的运动轨迹, so that I can 准确了解我当前的位置和已跑过的路线。

#### Acceptance Criteria

1. WHEN a new GPS location is received THEN the Campus_Running_App SHALL update the map display within 100 milliseconds
2. WHEN the location accuracy is below 25 meters THEN the Campus_Running_App SHALL add the point to the track immediately
3. WHEN the location accuracy is above 25 meters THEN the Campus_Running_App SHALL still update the current position marker but apply Kalman filtering before adding to track
4. THE Campus_Running_App SHALL set the location update interval to 500 milliseconds for high-frequency position updates
5. WHEN drawing the track polyline THEN the Campus_Running_App SHALL update the existing polyline points rather than recreating the polyline object

### Requirement 3: 配速计算实时性

**User Story:** As a 学生用户, I want to 看到实时更新的配速数据, so that I can 及时调整我的跑步节奏。

#### Acceptance Criteria

1. WHEN a valid location update is received THEN the Campus_Running_App SHALL recalculate the instantaneous pace based on the distance and time since the last valid point
2. THE Campus_Running_App SHALL update the pace display every time a new valid location point is added to the track
3. THE Campus_Running_App SHALL use a sliding window of the last 3-5 location points to smooth the pace calculation and avoid erratic values
4. WHEN the calculated pace is outside the valid range of 2-30 minutes per kilometer THEN the Campus_Running_App SHALL clamp the value to the nearest boundary
5. THE Campus_Running_App SHALL display both instantaneous pace and average pace to the user

### Requirement 4: 数据链路完整性

**User Story:** As a 学生用户, I want to 能够正常执行已发布的任务并上传运动数据, so that I can 完成跑步任务并获得成绩记录。

#### Acceptance Criteria

1. WHEN a user is imported via admin panel THEN the Backend_API SHALL create a valid user record with all required fields including password hash
2. WHEN a newly registered user uploads a Running_Record THEN the Backend_API SHALL accept the record and create a corresponding Student_Achievement entry if a matching task exists
3. WHEN fetching tasks THEN the Campus_Running_App SHALL use the /api/tasks/my endpoint to get tasks with the current user's completion status
4. WHEN uploading a Running_Record THEN the Campus_Running_App SHALL include the correct userId from the authenticated user's token
5. WHEN the Backend_API receives a Running_Record THEN the system SHALL validate that the userId in the request matches the authenticated user's ID
6. WHEN a Running_Record is created THEN the Backend_API SHALL automatically update the Student_Achievement for the corresponding task if the record meets the task requirements

