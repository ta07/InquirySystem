# SSO单点登录集成

<cite>
**本文档引用的文件**
- [SsoController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [SaTokenConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java)
- [LoginController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java)
- [YcInquiryUser.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryUser.java)
- [SecurityUtil.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java)
- [user.ts](file://inquiry-system-web/src/stores/user.ts)
- [auth.ts](file://inquiry-system-web/src/api/auth.ts)
- [index.vue](file://inquiry-system-web/src/pages/login/index.vue)
- [callback.vue](file://inquiry-system-web/src/pages/sso/callback.vue)
- [index.ts](file://inquiry-system-web/src/router/index.ts)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构概览](#架构概览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排除指南](#故障排除指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介

本项目实现了基于Sa-Token的SSO单点登录系统，提供了完整的门户统一认证对接能力。系统支持登录回调处理、用户信息同步、单点登出通知等核心功能，并通过配置化的SSO参数实现灵活的门户集成。

SSO系统采用前后端分离架构，后端使用Spring Boot + Sa-Token进行会话管理和安全控制，前端使用Vue.js + Element Plus构建用户界面。系统通过RESTful API实现与门户系统的双向通信。

## 项目结构

SSO单点登录系统主要分布在以下模块中：

```mermaid
graph TB
subgraph "后端API层"
A[SsoController<br/>SSO控制器]
B[LoginController<br/>传统登录控制器]
C[UserService<br/>用户服务]
D[SecurityUtil<br/>安全工具类]
end
subgraph "配置层"
E[application.yml<br/>应用配置]
F[SaTokenConfig<br/>Sa-Token配置]
end
subgraph "前端Web层"
G[login/index.vue<br/>登录页面]
H[sso/callback.vue<br/>回调页面]
I[user.ts<br/>用户状态管理]
J[auth.ts<br/>认证API]
K[index.ts<br/>路由配置]
end
subgraph "数据库层"
L[YcInquiryUser<br/>用户实体]
end
A --> C
B --> C
C --> L
D --> C
E --> A
F --> A
G --> I
H --> I
I --> J
K --> I
```

**图表来源**
- [SsoController.java:1-138](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L1-L138)
- [application.yml:102-112](file://inquiry-system-api/src/main/resources/application.yml#L102-L112)
- [SaTokenConfig.java:16-47](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L16-L47)

**章节来源**
- [SsoController.java:1-138](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L1-L138)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 核心组件

### SSO控制器 (SsoController)

SsoController是SSO系统的核心控制器，提供了四个主要接口：

1. **登录回调接口** (`/v1/sso/callback`)
2. **用户信息同步接口** (`/v1/sso/user-sync`)
3. **单点登出通知接口** (`/v1/sso/logout-notify`)
4. **获取登录地址接口** (`/v1/sso/login-url`)

### Sa-Token配置

系统使用Sa-Token进行会话管理，配置了自动登录验证拦截器，排除了SSO相关接口的登录验证需求。

### 前端集成

前端提供了完整的SSO集成界面，包括登录按钮、回调处理和用户状态管理。

**章节来源**
- [SsoController.java:31-137](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L31-L137)
- [SaTokenConfig.java:16-47](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L16-L47)

## 架构概览

SSO系统采用分层架构设计，实现了门户系统与本地系统的解耦：

```mermaid
sequenceDiagram
participant Portal as 门户系统
participant Frontend as 前端应用
participant Backend as 后端API
participant SaToken as Sa-Token
participant DB as 数据库
Frontend->>Backend : GET /v1/sso/login-url
Backend-->>Frontend : 返回门户登录URL
Frontend->>Portal : 跳转到门户登录页面
Portal->>Frontend : 回调到 /sso/callback?code=xxx
Frontend->>Backend : GET /v1/sso/callback
Backend->>Portal : 验证code并获取用户信息
Backend->>DB : 查询或创建本地用户
Backend->>SaToken : 执行登录并写入会话
Backend-->>Frontend : 重定向到 /sso/callback?token=xxx
Frontend->>Frontend : 存储token并加载用户信息
```

**图表来源**
- [SsoController.java:54-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L54-L78)
- [callback.vue:21-41](file://inquiry-system-web/src/pages/sso/callback.vue#L21-L41)

## 详细组件分析

### SsoController接口实现

#### 登录回调接口 (/v1/sso/callback)

该接口处理门户认证成功后的回调请求：

```mermaid
flowchart TD
Start([收到回调请求]) --> CheckEnabled{"SSO是否启用?"}
CheckEnabled --> |否| RedirectLogin["重定向到登录页"]
CheckEnabled --> |是| LogRequest["记录回调参数"]
LogRequest --> ValidateParams["验证code/ticket/state"]
ValidateParams --> ExchangeToken["向门户换取访问令牌"]
ExchangeToken --> GetUser["获取用户信息"]
GetUser --> SyncUser["同步用户到本地"]
SyncUser --> SaTokenLogin["执行Sa-Token登录"]
SaTokenLogin --> WriteSession["写入会话信息"]
WriteSession --> RedirectCallback["重定向到回调页面"]
RedirectLogin --> End([结束])
RedirectCallback --> End
```

**图表来源**
- [SsoController.java:54-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L54-L78)

#### 用户信息同步接口 (/v1/sso/user-sync)

该接口接收门户推送的用户信息变更：

```mermaid
sequenceDiagram
participant Portal as 门户系统
participant Backend as 后端API
participant Validator as 验签器
participant DB as 数据库
Portal->>Backend : POST /v1/sso/user-sync
Backend->>Validator : 验证签名(appSecret)
Validator-->>Backend : 验证结果
Backend->>Backend : 解析用户变更数据
Backend->>DB : 同步到yc_inquiry_user表
Backend-->>Portal : 返回成功响应
```

**图表来源**
- [SsoController.java:83-99](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L83-L99)

#### 单点登出通知接口 (/v1/sso/logout-notify)

该接口处理门户发起的登出通知：

```mermaid
flowchart TD
Start([收到登出通知]) --> CheckEnabled{"SSO是否启用?"}
CheckEnabled --> |否| ReturnFail["返回失败响应"]
CheckEnabled --> |是| VerifySignature["验签处理"]
VerifySignature --> FindSession["查找用户会话"]
FindSession --> LogoutUser["执行用户登出"]
LogoutUser --> ReturnSuccess["返回成功响应"]
ReturnFail --> End([结束])
ReturnSuccess --> End
```

**图表来源**
- [SsoController.java:104-120](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L104-L120)

#### 获取登录地址接口 (/v1/sso/login-url)

该接口为前端提供门户登录地址：

```mermaid
flowchart TD
Start([收到登录地址请求]) --> CheckEnabled{"SSO是否启用?"}
CheckEnabled --> |否| ReturnFail["返回失败响应"]
CheckEnabled --> |是| BuildUrl["拼接登录URL"]
BuildUrl --> AddParams["添加参数(appId,callback)"]
AddParams --> ReturnUrl["返回登录地址"]
ReturnFail --> End([结束])
ReturnUrl --> End
```

**图表来源**
- [SsoController.java:125-136](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L125-L136)

### Sa-Token会话管理

系统使用Sa-Token进行会话管理，配置了自动登录验证：

```mermaid
classDiagram
class SaTokenConfig {
+addInterceptors(registry)
+SaRouter.match(pattern)
+excludePathPatterns(patterns)
}
class StpUtil {
+login(userId)
+getSession()
+checkLogin()
+getTokenValue()
}
class SecurityUtil {
+getCurrentUserId()
+getCurrentTenantId()
+getCurrentUsername()
+getCurrentRealName()
}
SaTokenConfig --> StpUtil : "配置拦截器"
SecurityUtil --> StpUtil : "封装会话操作"
```

**图表来源**
- [SaTokenConfig.java:16-47](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L16-L47)
- [SecurityUtil.java:8-56](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L8-L56)

### 前端SSO集成

前端提供了完整的SSO集成方案：

```mermaid
graph LR
subgraph "登录页面"
A[login/index.vue]
B[SSO登录按钮]
end
subgraph "回调页面"
C[sso/callback.vue]
D[token处理]
E[用户信息加载]
end
subgraph "状态管理"
F[user.ts]
G[Pinia Store]
H[token存储]
end
subgraph "路由系统"
I[index.ts]
J[路由守卫]
K[权限验证]
end
A --> B
B --> C
C --> D
D --> E
E --> F
F --> G
G --> H
I --> J
J --> K
```

**图表来源**
- [index.vue:96-98](file://inquiry-system-web/src/pages/login/index.vue#L96-L98)
- [callback.vue:21-41](file://inquiry-system-web/src/pages/sso/callback.vue#L21-L41)
- [user.ts:6-69](file://inquiry-system-web/src/stores/user.ts#L6-L69)

**章节来源**
- [SsoController.java:31-137](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L31-L137)
- [SaTokenConfig.java:16-47](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L16-L47)
- [user.ts:6-69](file://inquiry-system-web/src/stores/user.ts#L6-L69)

## 依赖关系分析

SSO系统的关键依赖关系如下：

```mermaid
graph TB
subgraph "外部依赖"
A[门户系统]
B[Redis]
C[MySQL]
end
subgraph "后端服务"
D[SsoController]
E[LoginController]
F[IYcInquiryUserService]
G[SecurityUtil]
end
subgraph "前端应用"
H[login/index.vue]
I[sso/callback.vue]
J[user.ts]
end
subgraph "配置中心"
K[application.yml]
L[SaTokenConfig]
end
A --> D
B --> D
C --> F
D --> F
E --> F
F --> G
H --> J
I --> J
K --> D
L --> D
```

**图表来源**
- [SsoController.java:33-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L33-L45)
- [application.yml:104-111](file://inquiry-system-api/src/main/resources/application.yml#L104-L111)

**章节来源**
- [SsoController.java:33-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L33-L45)
- [application.yml:104-111](file://inquiry-system-api/src/main/resources/application.yml#L104-L111)

## 性能考虑

### 会话管理优化

1. **Redis缓存**：使用Redis存储会话信息，支持分布式部署
2. **Token复用**：Sa-Token支持Token复用，减少重复登录开销
3. **异步处理**：用户信息同步采用异步处理，避免阻塞主线程

### 并发控制

1. **并发登录**：配置了`is-concurrent: true`支持多设备同时登录
2. **会话共享**：配置了`is-share: true`支持跨应用会话共享
3. **Token风格**：使用`ticket`风格的Token提高兼容性

### 数据库优化

1. **连接池配置**：合理配置MySQL连接池参数
2. **Redis连接**：优化Redis连接配置
3. **查询优化**：用户查询使用索引优化

## 故障排除指南

### 常见问题及解决方案

#### SSO功能未启用

**问题现象**：登录回调返回错误提示"SSO功能未启用"

**解决方案**：
1. 检查`inquiry.sso.enabled`配置项
2. 确认SSO相关配置参数正确设置
3. 重启应用使配置生效

#### 登录回调失败

**问题现象**：门户登录后无法回到应用

**排查步骤**：
1. 检查`callback-url`配置是否正确
2. 确认回调地址在门户系统中已注册
3. 查看后端日志获取详细错误信息

#### 用户信息同步异常

**问题现象**：用户信息同步接口返回失败

**排查步骤**：
1. 验证appSecret配置正确性
2. 检查签名算法实现
3. 确认用户数据格式符合要求

#### 会话管理问题

**问题现象**：用户登录状态异常

**排查步骤**：
1. 检查Redis连接状态
2. 验证Token配置
3. 查看Sa-Token日志

**章节来源**
- [SsoController.java:61-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L61-L65)
- [application.yml:104-111](file://inquiry-system-api/src/main/resources/application.yml#L104-L111)

## 结论

本SSO单点登录系统提供了完整的门户统一认证解决方案，具有以下特点：

1. **模块化设计**：清晰的分层架构便于维护和扩展
2. **配置灵活**：通过配置文件实现门户参数的灵活配置
3. **安全可靠**：基于Sa-Token的会话管理和安全控制
4. **易于集成**：标准化的API接口便于与各种门户系统对接

系统目前处于可扩展状态，具体的门户协议实现需要根据实际的门户系统进行定制开发。

## 附录

### 配置参数说明

| 参数名 | 类型 | 必填 | 默认值 | 描述 |
|--------|------|------|--------|------|
| inquiry.sso.enabled | Boolean | 否 | false | 是否启用SSO功能 |
| inquiry.sso.portal-url | String | 是 | 空 | 门户系统地址 |
| inquiry.sso.app-id | String | 是 | 空 | 应用ID |
| inquiry.sso.app-secret | String | 是 | 空 | 应用密钥 |
| inquiry.sso.callback-url | String | 是 | 空 | 回调地址 |
| inquiry.sso.logout-url | String | 否 | 空 | 门户登出地址 |

### API接口定义

#### 登录回调接口
- **路径**：`GET /v1/sso/callback`
- **参数**：`code`(可选)、`ticket`(可选)、`state`(可选)
- **响应**：重定向到`/sso/callback?token=xxx`

#### 用户信息同步接口
- **路径**：`POST /v1/sso/user-sync`
- **请求体**：门户推送的用户变更数据
- **响应**：R对象，包含操作结果

#### 单点登出通知接口
- **路径**：`POST /v1/sso/logout-notify`
- **请求体**：门户推送的登出通知数据
- **响应**：R对象，包含操作结果

#### 获取登录地址接口
- **路径**：`GET /v1/sso/login-url`
- **响应**：门户登录地址字符串

### 集成步骤

1. **配置SSO参数**：在`application.yml`中设置SSO相关配置
2. **实现门户协议**：根据实际门户系统实现回调处理逻辑
3. **前端集成**：在登录页面添加SSO登录按钮
4. **测试验证**：验证完整的SSO登录流程
5. **生产部署**：配置生产环境参数并部署