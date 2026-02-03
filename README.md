# 🎁 营销活动平台

一个功能完善的营销活动管理平台，支持活动管理、用户参与和可扩展的规则引擎。

## ✨ 功能特性

### 1. 营销活动管理
- ✅ 创建、编辑、删除营销活动
- ✅ 多种活动类型：折扣、满减、赠品、积分
- ✅ 活动时间控制（开始/结束时间）
- ✅ 库存管理（总库存、已使用库存）
- ✅ 参与次数限制
- ✅ 活动状态管理（草稿/进行中/暂停/已结束）

### 2. 参与活动
- ✅ 用户可选择活动参与
- ✅ 订单金额输入
- ✅ 渠道选择（网页/APP/小程序）
- ✅ 商品分类选择
- ✅ 实时计算优惠金额
- ✅ 参与记录查询

### 3. 可扩展规则引擎
- ✅ **时间规则**：限制参与时间段、星期几
- ✅ **金额规则**：最低/最高金额限制、满减、折扣
- ✅ **用户类型规则**：VIP等级、新/老用户限制
- ✅ **渠道规则**：允许/禁止特定渠道
- ✅ 规则优先级排序
- ✅ 规则组合（全部通过/任一通过）

### 4. 技术栈

| 技术 | 说明 |
|------|------|
| Spring Boot 3.2 | 后端框架 |
| Spring Data JPA | 数据持久化 |
| MySQL 8+ | 主数据库 |
| Redis | 缓存、计数、库存 |
| Thymeleaf | 模板引擎 |
| HTML/CSS/JS | 前端页面 |

## 🚀 快速开始

### 环境要求
- JDK 11+
- MySQL 8+
- Redis 6+
- Maven 3.6+

### 1. 创建数据库

```sql
CREATE DATABASE marketing_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/marketing_db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
```

### 3. 启动应用

```bash
# Windows
./mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

### 4. 访问系统

打开浏览器访问：`http://localhost:8080`

## 📖 使用说明

### 创建活动示例

1. 进入「活动管理」页面
2. 填写活动信息：
   - 名称：新用户满减活动
   - 类型：满减
   - 时间：2024-01-01 00:00 ~ 2024-12-31 23:59
   - 库存：1000
3. 添加规则：

**时间规则配置**：
```json
{
  "startTime": "09:00",
  "endTime": "22:00",
  "weekdays": [1, 2, 3, 4, 5, 6, 7]
}
```

**金额规则配置**：
```json
{
  "minAmount": 100,
  "fullReduction": {
    "threshold": 200,
    "reduction": 30
  }
}
```

**用户类型规则配置**：
```json
{
  "newUserDays": 7,
  "allowedTypes": ["NORMAL", "VIP"]
}
```

### 参与活动

1. 进入「参与活动」页面
2. 选择要参与的活动
3. 选择用户（测试用户已预置）
4. 输入订单金额
5. 点击「立即参与」

## 🔌 API 接口

### 活动管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/campaigns` | 获取所有活动 |
| GET | `/api/campaigns/{id}` | 获取活动详情 |
| GET | `/api/campaigns/active` | 获取有效活动 |
| POST | `/api/campaigns` | 创建活动 |
| PUT | `/api/campaigns/{id}` | 更新活动 |
| PUT | `/api/campaigns/{id}/status` | 更新状态 |
| DELETE | `/api/campaigns/{id}` | 删除活动 |

### 参与活动

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/participations` | 参与活动 |
| GET | `/api/participations/user/{userId}` | 用户参与记录 |
| GET | `/api/participations/campaign/{campaignId}` | 活动参与记录 |

### 用户管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/users` | 获取所有用户 |
| POST | `/api/users/init` | 初始化测试用户 |

## 🏗️ 项目结构

```
src/main/java/com/example/kimi/
├── entity/           # 实体类
│   ├── Campaign.java    # 活动实体
│   ├── Rule.java        # 规则实体
│   ├── User.java        # 用户实体
│   └── Participation.java # 参与记录实体
├── repository/       # 数据访问层
├── service/          # 业务逻辑层
│   ├── CampaignService.java
│   ├── UserService.java
│   └── ParticipationService.java
├── controller/       # 控制器层
│   ├── CampaignController.java
│   ├── UserController.java
│   ├── ParticipationController.java
│   └── PageController.java
├── rule/             # 规则引擎
│   ├── RuleEngine.java       # 规则引擎核心
│   ├── RuleContext.java      # 规则上下文
│   ├── RuleResult.java       # 规则结果
│   ├── RuleStrategy.java     # 规则策略接口
│   ├── TimeRuleStrategy.java # 时间规则
│   ├── AmountRuleStrategy.java # 金额规则
│   ├── UserTypeRuleStrategy.java # 用户类型规则
│   └── ChannelRuleStrategy.java  # 渠道规则
├── dto/              # 数据传输对象
├── config/           # 配置类
└── KimiApplication.java

src/main/resources/
├── templates/        # HTML模板
│   ├── index.html
│   ├── campaign-manage.html
│   └── participate.html
├── static/css/       # 样式文件
│   └── style.css
├── static/js/        # JavaScript文件
│   └── app.js
└── application.yml   # 配置文件
```

## 🎯 规则引擎设计

规则引擎采用**策略模式**设计，易于扩展新规则：

1. **RuleStrategy** - 规则策略接口
2. **具体策略** - Time/Amount/UserType/Channel RuleStrategy
3. **RuleEngine** - 规则引擎，组合执行多个规则

添加新规则类型：

```java
@Component
public class MyCustomRuleStrategy implements RuleStrategy {
    @Override
    public String getType() {
        return "CUSTOM";
    }
    
    @Override
    public RuleResult evaluate(JsonNode config, RuleContext context) {
        // 实现规则逻辑
        return RuleResult.pass("通过");
    }
}
```

## 📄 许可证

[MIT](LICENSE)
