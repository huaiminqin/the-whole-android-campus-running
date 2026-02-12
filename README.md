# 校园跑步统计系统

基于 Android + Spring Boot + Vue.js 的校园跑步统计系统，包含移动端APP、后端API服务和管理后台。

> 本项目为Android程序设计综合性实验项目，实现了传感器应用、地图功能、问卷调查等多个模块。

---

## 📱 项目概述

这是一个完整的三端分离架构的跑步统计系统：
- **Android APP**：用户端，支持GPS跑步记录、传感器计步、地图轨迹绘制
- **Spring Boot 后端**：RESTful API服务，JWT认证，数据管理
- **Vue.js 管理后台**：管理员端，用户管理、成绩统计、数据导出

---

## 🏗️ 系统架构

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Android App    │────▶│  Spring Boot    │────▶│     MySQL       │
│  (用户端)        │ HTTP │  (后端API)       │ SQL │   (数据库)       │
└─────────────────┘     └─────────────────┘     └─────────────────┘
                               ▲
                               │ HTTP
                        ┌──────┴──────┐
                        │   Vue.js    │
                        │  (管理后台)  │
                        └─────────────┘
```

---

## 🛠️ 技术栈

### Android客户端
- **语言**：Java
- **地图SDK**：高德地图 9.5.0
- **网络请求**：OkHttp3 + Gson
- **本地存储**：SQLite
- **架构**：Activity + Fragment + Service

### 后端服务
- **框架**：Spring Boot 3.x
- **数据库**：MySQL 8.0
- **ORM**：MyBatis-Plus
- **认证**：JWT (JSON Web Token)
- **文档**：Swagger/OpenAPI

### 管理后台
- **框架**：Vue 3 (Composition API)
- **UI组件**：Arco Design
- **语言**：TypeScript
- **构建工具**：Vite

---

## ✨ 核心功能

### Android客户端

#### 1. 用户认证
- 用户名密码登录
- JWT Token自动管理
- 登录状态持久化
- 用户数据隔离

#### 2. 跑步记录（核心功能）
- ✅ 实时GPS定位和地图显示
- ✅ 跑步轨迹实时绘制
- ✅ 实时数据：距离、时长、配速、步数、卡路里
- ✅ 指南针方向指示
- ✅ 开始/暂停/结束控制
- ✅ 前台服务保持后台运行
- ✅ WakeLock防止CPU休眠

#### 3. 传感器应用
- **加速度传感器**：计步功能（波峰检测算法）
- **磁力传感器 + 加速度传感器**：指南针功能
- **GPS传感器**：位置追踪、速度测量

#### 4. 历史记录
- 跑步记录列表展示
- 本地SQLite缓存（离线可用）
- 服务器数据同步
- 支持展开/收起历史记录

#### 5. 数据统计
- 累计数据：总里程、跑步次数、总时长、总步数、消耗卡路里、平均配速
- 本周数据统计

#### 6. 工具模块
- 配速计算器
- 卡路里计算器
- 指南针

#### 7. 其他功能
- 任务中心（查看跑步任务）
- 公告通知
- 问卷调查

### 管理后台

- 用户管理（批量导入、状态管理）
- 跑步记录管理（查询、筛选、删除）
- 任务发布管理
- 成绩统计（按学期/学院筛选、Excel导出）
- 公告管理
- 问卷管理

---

## 🚀 快速开始

### 下载APK
```
app/release/app-debug.apk
```
或
```
app/build/intermediates/apk/debug/app-debug.apk
```

### 运行环境要求

#### Android开发
- Android Studio 2021.1.1+
- Gradle 7.1.2
- JDK 1.8
- minSdk 21, targetSdk 32

#### 后端开发
- JDK 17
- Maven 3.6+
- MySQL 8.0

#### 前端开发
- Node.js 16+
- npm/yarn

---

## 📂 项目结构

### Android客户端
```
app/src/main/java/com/example/myapplication/
├── MainActivity.java           # 主Activity，底部导航
├── LoginActivity.java          # 登录页面
├── TasksActivity.java          # 任务列表
├── AnnouncementsActivity.java  # 公告列表
├── SurveyActivity.java         # 问卷调查
├── RunFragment.java            # 跑步页面（核心）
├── HistoryFragment.java        # 历史记录
├── StatsFragment.java          # 数据统计
├── ToolsFragment.java          # 工具页面
├── RunningService.java         # 跑步前台服务（核心）
├── DatabaseHelper.java         # SQLite数据库
├── RunDataManager.java         # 数据管理
└── api/                        # API接口层
    ├── ApiClient.java          # HTTP客户端
    ├── AuthManager.java        # 认证管理
    ├── RunningRecordApi.java   # 跑步记录API
    └── ...其他DTO类
```

### 后端服务（校园跑文件夹）
```
src/main/java/com/campus/running/
├── controller/                 # REST控制器
├── service/                    # 业务服务
├── mapper/                     # MyBatis映射
├── entity/                     # 实体类
├── security/                   # 安全配置
└── config/                     # 应用配置
```

### 管理后台（校园跑/frontend）
```
src/
├── views/                      # 页面组件
├── api/                        # API接口
├── router/                     # 路由配置
└── components/                 # 公共组件
```

---

## 🔧 本地开发

### Android开发
1. 用 Android Studio 打开项目根目录
2. 点击 `File` → `Sync Project with Gradle Files`
3. 连接设备或启动模拟器
4. 点击 `Run` 运行应用

### 后端开发
```bash
cd 校园跑
mvn clean package -DskipTests
java -jar target/campus-running-admin-1.0.0.jar
```

### 前端开发
```bash
cd 校园跑/frontend
npm install
npm run dev
```

---

## 🔑 核心技术实现

### 1. GPS定位与配速计算
使用GPS直接返回的速度值计算配速，比两点距离除以时间更准确：
```java
float speed = location.getSpeed();  // GPS返回的速度(m/s)
if (speed > 0.5) {
    // 配速(分钟/公里) = 1000米 / 速度 / 60秒
    double pace = (1000.0 / speed) / 60.0;
}
```

### 2. 传感器计步算法
通过加速度传感器检测波峰来识别步数：
```java
float magnitude = (float) Math.sqrt(x*x + y*y + z*z);
float delta = Math.abs(magnitude - SensorManager.GRAVITY_EARTH);

// 波峰检测：上升→下降 = 一步
if (!isRising && delta > STEP_THRESHOLD && delta > lastMagnitude) {
    isRising = true;
} else if (isRising && delta < lastMagnitude) {
    isRising = false;
    if (currentTime - lastStepTime > MIN_INTERVAL) {
        stepCount++;
    }
}
```

### 3. 指南针算法
结合加速度计和磁力计计算方位角：
```java
float[] R = new float[9];
SensorManager.getRotationMatrix(R, null, gravity, geomagnetic);
float[] orientation = new float[3];
SensorManager.getOrientation(R, orientation);
float azimuth = (float) Math.toDegrees(orientation[0]);
```

### 4. 前台服务保持后台运行
```java
@Override
public int onStartCommand(Intent intent, int flags, int startId) {
    startForeground(NOTIFICATION_ID, createNotification());
    return START_STICKY;
}

// 获取WakeLock防止CPU休眠
wakeLock = powerManager.newWakeLock(
    PowerManager.PARTIAL_WAKE_LOCK,
    "RunningApp::WakeLock"
);
wakeLock.acquire();
```

### 5. 数据同步机制
本地SQLite缓存 + 服务器同步，支持离线使用：
```java
// 从服务器同步时删除已删除的本地记录
Set<Integer> serverIds = new HashSet<>();
for (RunningRecordDto dto : serverRecords) {
    serverIds.add(dto.getId());
    dbHelper.insertOrUpdateFromServer(dtoToRecord(dto));
}
dbHelper.deleteRecordsNotInServer(userId, serverIds);
```

---

## 📊 数据库设计

### 服务器数据库（MySQL）

#### 用户表 (users)
- id, student_id, username, password, nickname
- college_id, major_id, class_name, grade
- weight, height, gender, phone, email
- status, created_at

#### 跑步记录表 (running_records)
- id, user_id, semester_id, task_id, route_id
- date, distance, duration, steps, calories
- pace, avg_speed, start_location, end_location
- track, is_valid, created_at

#### 任务表 (running_tasks)
- id, semester_id, name, description
- min_distance, max_distance, min_pace, max_pace
- required_times, start_time, end_time

#### 学期表 (semesters)
- id, name, start_date, end_date, is_current

#### 学生成绩表 (student_achievements)
- id, user_id, semester_id, task_id
- completed_times, total_distance, total_duration
- is_passed, score, updated_at

### 本地数据库（SQLite）

#### running_records (本地缓存)
- id, user_id, server_id, date, distance, duration
- steps, calories, pace, track, is_synced
- semester_id, task_id, is_valid

---

## 🐛 开发中遇到的问题与解决方案

### 1. 跑步轨迹绘制延迟
**问题**：轨迹跟不上用户实际位置  
**解决**：轨迹绘制使用原始GPS坐标，卡尔曼滤波只用于距离计算

### 2. 配速计算不准确
**问题**：显示配速与实际差距大  
**解决**：直接使用GPS返回的速度值计算，而非两点距离/时间

### 3. 后台服务被系统杀死
**问题**：切换APP后跑步中断  
**解决**：使用前台服务 + WakeLock保持运行

### 4. 后台删除记录后APP仍显示
**问题**：管理员删除记录，用户端仍显示  
**解决**：同步时对比服务器数据，删除本地多余记录

### 5. 成绩统计页面新用户不显示
**问题**：新导入用户查不到  
**解决**：SQL查询从users表开始LEFT JOIN

更多问题详见项目文档。

---

## 📱 权限说明

- **位置权限**：GPS定位和轨迹记录
- **传感器权限**：计步器和指南针
- **网络权限**：地图加载和数据同步
- **前台服务权限**：后台跑步记录
- **WakeLock权限**：防止CPU休眠

---

## 📝 注意事项

1. 计步功能需要设备支持加速度传感器
2. 地图功能需要网络连接
3. 首次运行需要授予位置权限
4. 后台跑步需要授予前台服务权限
5. 建议使用真机测试GPS功能，模拟器定位不准确

---

## 🎯 实验要求完成情况

根据 `require.txt` 中的实验要求：

- ✅ **简易计算器功能**：工具页面中的配速计算器、卡路里计算器
- ✅ **传感器功能**：
  - ✅ 加速度传感器测量斜面倾角（指南针功能中实现）
  - ✅ 计步功能（跑步页面实时计步）
  - ✅ 指南针功能（跑步页面和工具页面）
- ✅ **高德地图功能**：地图显示、轨迹绘制、位置查询
- ✅ **问卷功能**：问卷调查页面

---

## 📄 项目文档

- `baogao.txt` - 完整的实验报告（包含截图位置标注）
- `app/` - Android客户端源码
- `校园跑/` - 后端服务和管理后台源码（独立仓库）

---

## 🔐 隐私说明

本项目中的敏感信息已做脱敏处理：
- 服务器地址已替换为 `*.*.*.*`
- 数据库密码已替换为 `****`
- 个人信息已替换为 `****`

---

## 📜 许可证

本项目仅用于学习和研究目的。

---

## 👥 贡献者

本项目为个人学习项目。

---

## 📞 联系方式

如有问题，请通过以下方式联系：
- GitHub Issues
- Email: ****@****.com

---

**最后更新时间**：2025年2月
