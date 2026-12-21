# LightFoodDiary 展示PPT 设计方案

## 全局视觉约定

### ① 画布与安全区
- 画布尺寸：1280×720
- 页面 padding：上下左右各 60px
- 内容区：1160×600（y 60–660）
- 页眉 A3 模式：主色顶条 + 低透明线稿
- 页脚：y=670，左下单位名，右下页码

### ② 配色方案（学术蓝）
| 角色 | 色值 | 用途 |
|------|------|------|
| 主色 | #1E4FA8 | 顶条、编号、强调 |
| 深色 | #0E3F8C | 深色块、章节 |
| 浅色 | #E8EFF8 | 卡片底 |
| 中色 | #3D7BD9 | 链接、描边 |
| 文本 | #1A2230 / #4A5568 / #8B97A8 | 主/副/辅助 |
| 线框 | #D6DCE5 | 描边、表格线 |
| 背景 | #FFFFFF / #F7F9FC | 主背景 |

### ③ 字体系统
- 中文字体：思源黑（Noto Sans SC）
- 西文字体：思源黑（Noto Sans SC）
- 字号阶梯：
  - 封面主标：64px Bold
  - 页面主标：36px Bold
  - 卡片标题：28px Bold
  - 正文：24px Regular
  - 代码：20px Regular（等宽）
  - 注释：16px Regular

### ④ 视觉母题
- 标题下1px贯通细线（主色）
- 代码块使用浅灰底+左侧主色竖线

---

## 页面设计

### P1 封面
- type: cover
- role: hero
- rhythm: peak
- layout: 居中对称
- visual: 简约蓝色背景 + App名称
- density: 字数约50 / 留白约40%
- anti_pattern: 禁止过多装饰元素

内容：
- 主标：LightFoodDiary
- 副标：轻量饮食记录助手
- 单位：移动开发课程期末大作业
- 汇报人：[姓名]
- 时间：2024年

### P2 目录
- type: catalog
- role: supporting
- rhythm: valley
- layout: 左侧编号列表
- density: 字数约80 / 留白约35%
- anti_pattern: 禁止圆球编号

内容：
1. 技术栈概览
2. 核心功能实现
3. 数据库设计
4. 网络请求与AI集成
5. 应用效果展示

### P3 技术栈概览
- type: content
- role: supporting
- rhythm: valley
- layout: 三栏并列卡片
- visual: 图标+文字说明
- density: 字数约200 / 留白约25%
- anti_pattern: 禁止等宽卡片横排无差异

内容：
- Android开发框架：Fragment架构、RecyclerView、ListView
- 数据存储：SQLite数据库、SharedPreferences
- 网络与AI：HTTP网络请求、DeepSeek API

### P4 项目架构
- type: content
- role: supporting
- rhythm: valley
- layout: 流程图+说明
- visual: 架构示意图
- density: 字数约180 / 留白约30%
- anti_pattern: 禁止纯文字堆叠

内容：
- MainActivity → Fragment切换
- 三大Fragment：今日、统计、我的
- ChatActivity：AI对话界面

### P5 核心代码-Fragment切换
- type: content
- role: supporting
- rhythm: valley
- layout: 左代码右说明
- visual: 代码块+应用截图区域
- density: 字数约150 / 代码约10行 / 留白约25%
- anti_pattern: 禁止代码块过小

内容：
- MainActivity中switchFragment方法
- FragmentTransaction使用
- 对应第十讲：Fragment的使用

### P6 核心代码-RecyclerView
- type: content
- role: supporting
- rhythm: valley
- layout: 左代码右说明
- visual: 代码块+应用截图区域
- density: 字数约150 / 代码约12行 / 留白约25%
- anti_pattern: 禁止代码与说明分离

内容：
- FoodAdapter实现
- ViewHolder模式
- 对应第六讲：RecyclerView的使用

### P7 核心代码-SQLite数据库
- type: content
- role: supporting
- rhythm: valley
- layout: 上代码下说明
- visual: 代码块+数据库表结构
- density: 字数约180 / 代码约15行 / 留白约20%
- anti_pattern: 禁止表格过于简单

内容：
- FoodDbHelper建表
- FoodDao增删改查
- 对应第十一讲：SQLite数据库

### P8 核心代码-网络请求
- type: content
- role: supporting
- rhythm: valley
- layout: 左代码右说明
- visual: 代码块+应用截图区域
- density: 字数约160 / 代码约12行 / 留白约25%
- anti_pattern: 禁止异步流程不清晰

内容：
- HttpURLConnection使用
- 子线程+Handler更新UI
- 对应第七讲：网络请求与异步处理

### P9 核心代码-AI集成
- type: content
- role: supporting
- rhythm: valley
- layout: 流程图+代码
- visual: API调用流程图
- density: 字数约200 / 代码约10行 / 留白约20%
- anti_pattern: 禁止流程与代码脱节

内容：
- DeepSeek API调用
- JSON构建与解析
- 对应第七讲：网络请求实战

### P10 应用效果展示
- type: content
- role: supporting
- rhythm: valley
- layout: 多图并列
- visual: 应用截图区域（预留）
- density: 字数约100 / 图片4张 / 留白约30%
- anti_pattern: 禁止截图模糊

内容：
- 今日页面截图
- 统计页面截图
- 我的页面截图
- AI对话页面截图

### P11 总结与收获
- type: content
- role: supporting
- rhythm: valley
- layout: 要点列表
- density: 字数约150 / 留白约30%
- anti_pattern: 禁止空洞总结

内容：
- 掌握了Fragment架构设计
- 学会了SQLite本地数据存储
- 实现了网络请求与AI集成
- 理解了异步编程的重要性

### P12 感谢页
- type: ending
- role: hero
- rhythm: peak
- layout: 居中
- density: 字数约30 / 留白约50%
- anti_pattern: 禁止过多装饰

内容：
- 感谢聆听
- 欢迎提问