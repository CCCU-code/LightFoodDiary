# 轻食记 - 功能说明文档

## 项目简介

轻食记是一款基于Android开发的轻量级健康生活打卡应用。应用以饮食记录为核心，结合每日饮食追踪与健康小贴士，帮助用户养成良好的饮食习惯和健康生活方式。

## 核心功能

### 1. 饮食记录功能
- 食物添加：支持添加食物名称、热量、蛋白质、脂肪、碳水化合物等营养信息
- 食物列表展示：使用RecyclerView展示今日饮食记录
- 删除功能：支持删除已记录的食物
- 数据持久化：使用SQLite数据库存储用户饮食数据

### 2. 数据统计功能
- 热量统计：统计最近7天的热量摄入情况
- 图表展示：使用ListView和进度条直观展示统计数据
- 趋势分析：帮助用户了解饮食趋势

### 3. AI饮食助手
- 智能分析：集成DeepSeek API，提供智能饮食分析
- 聊天界面：支持用户与AI助手对话，获取饮食建议
- 个性化推荐：根据用户饮食数据提供健康建议

### 4. 个人中心
- 热量目标设置：用户可自定义每日热量目标
- 健康小贴士：通过网络请求获取健康建议
- 数据管理：支持数据导出和管理

## 技术栈

### 开发环境
- 开发语言：Java
- 开发工具：Android Studio
- 最低支持版本：Android API 21+
- 目标版本：Android API 34

### 架构设计
- UI架构：ViewPager + Fragment架构
- 数据层：SQLite本地数据库
- 网络层：HttpURLConnection + Handler异步网络请求
- 数据持久化：SharedPreferences

### 主要依赖库
```gradle
// 基础依赖
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.9.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

// 网络请求
implementation 'com.squareup.okhttp3:okhttp:4.11.0'

// AI API集成
implementation 'com.google.code.gson:gson:2.10.1'
```

### 核心组件
- RecyclerView：自定义列表展示
- Fragment：界面模块化管理
- SQLite：本地数据存储
- Handler：异步消息处理

## 项目结构

```
LightFoodDiary/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/lightfooddiary/
│   │   │   ├── MainActivity.java          # 主界面
│   │   │   ├── TodayFragment.java         # 今日打卡页面
│   │   │   ├── StatsFragment.java         # 统计页面
│   │   │   ├── MineFragment.java          # 个人中心
│   │   │   ├── ChatActivity.java          # AI聊天界面
│   │   │   ├── Food.java                  # 食物实体类
│   │   │   ├── FoodDao.java               # 数据访问对象
│   │   │   ├── FoodDbHelper.java          # 数据库帮助类
│   │   │   ├── FoodAdapter.java           # 列表适配器
│   │   │   └── ChatAdapter.java           # 聊天适配器
│   │   └── res/
│   │       ├── layout/                    # 布局文件
│   │       ├── drawable/                  # 图片资源
│   │       └── values/                    # 字符串、颜色、主题
│   └── build.gradle.kts                   # 模块构建配置
├── gradle/
│   └── libs.versions.toml                 # 版本配置
├── build.gradle.kts                       # 项目构建配置
└── settings.gradle.kts                    # 项目设置
```

## 部署说明

### 环境要求
- JDK：11或更高版本
- Android Studio：4.0或更高版本
- Android SDK：API 21-34
- Gradle：7.0+

### 开发环境配置

1. 克隆项目
```bash
git clone https://github.com/CCCU-code/LightFoodDiary.git
cd LightFoodDiary
```

2. 导入项目
- 打开Android Studio
- 选择"Open an existing Android Studio project"
- 选择项目根目录

3. 配置SDK
- 确保已安装Android SDK API 21-34
- 配置本地.properties文件（如需要）

### 构建和运行

1. 同步Gradle
```bash
./gradlew build
```

2. 运行应用
- 连接Android设备或启动模拟器
- 点击运行按钮或执行：
```bash
./gradlew installDebug
```

### 发布版本

1. 生成签名APK
```bash
./gradlew assembleRelease
```

2. 发布到应用商店
- 生成AAB文件：`./gradlew bundleRelease`
- 上传到Google Play Store

## 功能演示

### 主要界面流程
1. 启动应用，显示主界面
2. 今日打卡，添加饮食记录
3. 数据统计，查看热量统计
4. 个人中心，设置热量目标，查看健康贴士
5. AI助手，与AI对话获取饮食建议

### 数据流程
1. 用户输入食物信息
2. 保存到SQLite数据库
3. 实时计算营养摄入
4. 生成统计图表
5. AI分析提供建议

## 配置说明

### API配置
- DeepSeek API：需要在代码中配置API密钥
- 网络权限：需要在AndroidManifest.xml中添加网络权限

### 数据库配置
- 数据库名称：light_food.db
- 表结构：foods表存储食物信息
- 字段：id, name, calories, protein, fat, carbs, timestamp

## 开发规范

### 代码规范
- 使用Java编码规范
- 遵循Android开发最佳实践
- 代码注释清晰

### 版本控制
- 使用Git进行版本控制
- 遵循Git提交规范
- 定期推送到远程仓库

## 常见问题

### 编译问题
- 确保SDK版本正确
- 检查依赖库版本兼容性
- 清理项目重新构建

### 运行问题
- 检查设备兼容性
- 确认权限配置正确
- 查看日志信息

## 许可证

本项目采用MIT许可证开源。

## 开发者

- 开发者：CCCU-code
- 邮箱：1187134490@qq.com
- 项目地址：https://github.com/CCCU-code/LightFoodDiary

## 更新日志

### v1.0.0
- 实现基础饮食记录功能
- 完成数据统计模块
- 集成AI饮食助手
- 实现个人中心功能
- 优化用户体验

---

注意：本项目仅供学习和研究使用，请勿用于商业目的。