# 认证授权API

<cite>
**本文引用的文件**
- [InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [LoginController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java)
- [SsoController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java)
- [SaTokenConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java)
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [SecurityUtil.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java)
- [LoginDTO.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/dto/LoginDTO.java)
- [LoginVO.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/LoginVO.java)
- [UserInfoVO.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/UserInfoVO.java)
- [MenuVO.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/MenuVO.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [auth.ts](file://inquiry-system-web/src/api/auth.ts)
- [user.ts](file://inquiry-system-web/src/stores/user.ts)
- [request.ts](file://inquiry-system-web/src/utils/request.ts)
- [index.vue](file://inquiry-system-web/src/pages/login/index.vue)
- [callback.vue](file://inquiry-system-web/src/pages/sso/callback.vue)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向系统认证授权模块，提供完整的API接口文档与实现说明，覆盖以下主题：
- 用户登录与退出
- JWT Token的获取、刷新与验证机制
- 单点登录（SSO）统一认证的回调处理、用户信息同步、登出通知
- 权限校验、角色权限控制与菜单权限过滤
- 认证流程示例、Token使用说明与安全最佳实践

系统采用前后端分离架构，后端基于Spring Boot + Sa-Token进行会话与权限控制，前端基于Vue 3 + Pinia + Axios进行状态管理与HTTP通信。

## 项目结构
后端认证相关模块主要位于 inquiry-system-api 工程中，前端认证相关逻辑位于 inquiry-system-web 工程中。认证相关的关键文件如下：
- 后端
  - 控制器：登录与SSO接口
  - 配置：Sa-Token拦截器与全局响应体
  - 工具：安全上下文工具类
  - 数据传输对象与视图对象
- 前端
  - API封装：认证相关接口
  - 状态管理：用户登录态、权限、菜单
  - 请求拦截器：自动注入Token并处理401

```mermaid
graph TB
subgraph "后端"
A["InquirySystemApplication<br/>应用入口"]
B["LoginController<br/>认证接口"]
C["SsoController<br/>SSO接口"]
D["SaTokenConfig<br/>拦截器配置"]
E["R<br/>统一响应体"]
F["BizException<br/>业务异常"]
G["SecurityUtil<br/>安全工具"]
H["LoginDTO/LoginVO/UserInfoVO/MenuVO<br/>数据模型"]
I["application.yml<br/>配置"]
end
subgraph "前端"
J["auth.ts<br/>认证API"]
K["user.ts<br/>用户状态管理"]
L["request.ts<br/>请求拦截器"]
M["index.vue<br/>登录页"]
N["callback.vue<br/>SSO回调页"]
end
A --> B
A --> C
D --> B
D --> C
B --> E
C --> E
B --> F
G --> B
B --> H
C --> H
I --> D
I --> B
I --> C
J --> K
L --> J
M --> K
N --> K
```

图表来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [LoginController.java:1-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L1-L182)
- [SsoController.java:1-138](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L1-L138)
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)
- [auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [index.vue:1-190](file://inquiry-system-web/src/pages/login/index.vue#L1-L190)
- [callback.vue:1-52](file://inquiry-system-web/src/pages/sso/callback.vue#L1-L52)

章节来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 核心组件
- 登录认证控制器：提供账号密码登录、退出登录、获取当前用户信息、获取菜单树等接口。
- SSO控制器：提供SSO登录回调、用户信息同步、登出通知、获取SSO登录地址等接口。
- Sa-Token拦截器：统一鉴权拦截，排除认证与SSO相关接口。
- 统一响应体与业务异常：标准化响应格式与错误码。
- 安全工具类：从会话中读取当前用户上下文信息。
- 前端认证API与状态管理：封装登录、退出、获取用户信息与菜单，并通过Axios拦截器自动注入Token。

章节来源
- [LoginController.java:1-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L1-L182)
- [SsoController.java:1-138](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L1-L138)
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)

## 架构总览
系统采用“前端请求 → Axios拦截器注入Token → 后端Sa-Token拦截器校验 → 控制器处理”的链路。认证接口与SSO回调接口被明确排除在统一鉴权之外；其他/v1/**接口均需登录态。

```mermaid
sequenceDiagram
participant FE as "前端应用"
participant AX as "Axios拦截器"
participant ST as "Sa-Token拦截器"
participant LC as "LoginController"
participant SC as "SsoController"
FE->>AX : 发起请求
AX->>AX : 注入Authorization头
AX->>ST : 转发到后端
ST->>ST : 匹配/v1/**并排除白名单
ST->>LC : 未命中白名单时校验登录
ST->>SC : 未命中白名单时校验登录
LC-->>FE : 返回统一响应
SC-->>FE : 返回统一响应
```

图表来源
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)
- [LoginController.java:42-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L97)
- [SsoController.java:54-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L54-L78)
- [request.ts:14-26](file://inquiry-system-web/src/utils/request.ts#L14-L26)

## 详细组件分析

### 登录认证接口
- 接口路径与方法
  - POST /v1/auth/login：账号密码登录
  - POST /v1/auth/logout：退出登录
  - GET /v1/auth/info：获取当前登录用户信息
  - GET /v1/auth/menus：获取当前用户菜单树
- 关键行为
  - 登录：查询用户、校验状态与密码、执行会话登录、写入会话属性（租户、用户名、真实名、承运商）、缓存权限、生成Token并返回
  - 退出：根据当前登录ID执行登出
  - 用户信息：查询用户并合并角色与权限
  - 菜单树：超级管理员返回全部菜单，否则按角色过滤；递归构建树并排序
- 参数与返回
  - 登录请求：用户名、密码（非空）
  - 登录响应：Token、用户名、真实名、头像、角色列表、权限列表
  - 用户信息响应：用户基础信息与角色、权限列表
  - 菜单响应：菜单树结构（含排序）

```mermaid
sequenceDiagram
participant FE as "前端"
participant LC as "LoginController"
participant US as "UserService"
participant MS as "MenuService"
participant ST as "Sa-Token"
FE->>LC : POST /v1/auth/login
LC->>US : 根据用户名查询用户
US-->>LC : 用户信息
LC->>LC : 校验状态与密码
LC->>ST : StpUtil.login(userId)
LC->>ST : 写入会话属性与权限
LC->>US : 获取角色与权限
LC-->>FE : 返回LoginVO(Token+信息)
FE->>LC : GET /v1/auth/info
LC->>US : 查询用户与权限
LC-->>FE : 返回UserInfoVO
FE->>LC : GET /v1/auth/menus
LC->>US : 获取角色IDs
LC->>MS : 角色菜单或全部菜单
LC-->>FE : 返回菜单树
```

图表来源
- [LoginController.java:42-143](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L143)
- [LoginDTO.java:1-22](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/dto/LoginDTO.java#L1-L22)
- [LoginVO.java:1-32](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/LoginVO.java#L1-L32)
- [UserInfoVO.java:1-41](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/UserInfoVO.java#L1-L41)
- [MenuVO.java:1-50](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/MenuVO.java#L1-L50)

章节来源
- [LoginController.java:1-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L1-L182)
- [LoginDTO.java:1-22](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/dto/LoginDTO.java#L1-L22)
- [LoginVO.java:1-32](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/LoginVO.java#L1-L32)
- [UserInfoVO.java:1-41](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/UserInfoVO.java#L1-L41)
- [MenuVO.java:1-50](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/vo/MenuVO.java#L1-L50)

### 单点登录（SSO）接口
- 接口路径与方法
  - GET /v1/sso/callback：SSO登录回调（门户跳转）
  - POST /v1/sso/user-sync：用户信息同步（门户推送）
  - POST /v1/sso/logout-notify：单点登出通知（门户推送）
  - GET /v1/sso/login-url：获取门户登录地址
- 关键行为
  - 回调：校验SSO开关，按门户协议换取Token并完成本地登录，重定向至前端回调页并附带Token
  - 同步：校验SSO开关与签名，解析用户变更并同步到本地用户表
  - 登出通知：校验SSO开关与签名，根据用户ID踢出对应会话
  - 登录地址：拼接门户授权地址（示例）
- 配置项
  - inquiry.sso.enabled：是否启用SSO
  - inquiry.sso.portal-url：门户地址
  - inquiry.sso.app-id：应用ID
  - inquiry.sso.app-secret：应用密钥
  - inquiry.sso.callback-url：回调地址
  - inquiry.sso.logout-url：门户登出地址

```mermaid
sequenceDiagram
participant FE as "前端"
participant SC as "SsoController"
participant ST as "Sa-Token"
participant Portal as "SSO门户"
FE->>SC : GET /v1/sso/login-url
SC-->>FE : 返回门户登录地址
FE->>Portal : 浏览器跳转门户登录
Portal-->>SC : 回调 /v1/sso/callback?code/ticket&state
SC->>SC : 校验SSO开关
SC->>Portal : 兑换Token并获取用户信息
SC->>ST : StpUtil.login(userId)
SC-->>FE : 重定向 /sso/callback?token=...
FE->>FE : 写入Token并加载用户信息/菜单
```

图表来源
- [SsoController.java:54-136](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L54-L136)
- [application.yml:102-111](file://inquiry-system-api/src/main/resources/application.yml#L102-L111)

章节来源
- [SsoController.java:1-138](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L1-L138)
- [application.yml:102-111](file://inquiry-system-api/src/main/resources/application.yml#L102-L111)

### 权限与会话管理
- 会话与Token
  - 使用Sa-Token作为会话与Token管理，Token名称为Authorization，默认超时约30天
  - 前端通过Axios拦截器自动在请求头注入Authorization
- 权限与角色
  - 登录时将用户权限列表缓存到会话，前端store维护权限集合
  - 菜单树根据角色过滤，超级管理员可查看全部菜单
- 安全工具
  - 提供获取当前用户ID、租户ID、用户名、真实名、承运商ID的便捷方法

```mermaid
flowchart TD
Start(["进入受保护接口"]) --> Check["Sa-Token拦截器匹配/v1/**"]
Check --> IsWhite{"是否白名单？"}
IsWhite --> |是| Allow["放行"]
IsWhite --> |否| NeedLogin["检查登录态"]
NeedLogin --> HasToken{"是否已登录？"}
HasToken --> |是| Allow
HasToken --> |否| Deny["返回401并清理前端状态"]
```

图表来源
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)
- [request.ts:28-54](file://inquiry-system-web/src/utils/request.ts#L28-L54)

章节来源
- [application.yml:93-101](file://inquiry-system-api/src/main/resources/application.yml#L93-L101)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [request.ts:14-26](file://inquiry-system-web/src/utils/request.ts#L14-L26)

### 前端认证流程
- 登录流程
  - 用户输入用户名/密码，调用登录API，保存Token到本地存储，拉取用户信息与菜单，跳转首页
- SSO流程
  - 点击“门户统一认证登录”，前端提示需配置SSO开关；回调页接收Token并完成初始化
- 会话保持与失效
  - 请求自动注入Token；响应401时清空本地状态并跳转登录页

```mermaid
sequenceDiagram
participant UI as "登录页(index.vue)"
participant Store as "用户状态(user.ts)"
participant API as "认证API(auth.ts)"
participant Req as "请求拦截(request.ts)"
UI->>Store : 调用login(params)
Store->>API : POST /v1/auth/login
API-->>Store : 返回LoginVO(Token+权限)
Store->>Req : 写入localStorage(token)
Store->>API : GET /v1/auth/info
Store->>API : GET /v1/auth/menus
Store-->>UI : 跳转/dashboard
```

图表来源
- [index.vue:100-120](file://inquiry-system-web/src/pages/login/index.vue#L100-L120)
- [user.ts:17-37](file://inquiry-system-web/src/stores/user.ts#L17-L37)
- [auth.ts:9-23](file://inquiry-system-web/src/api/auth.ts#L9-L23)
- [request.ts:14-26](file://inquiry-system-web/src/utils/request.ts#L14-L26)

章节来源
- [index.vue:1-190](file://inquiry-system-web/src/pages/login/index.vue#L1-L190)
- [user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [callback.vue:1-52](file://inquiry-system-web/src/pages/sso/callback.vue#L1-L52)

## 依赖关系分析
- 后端
  - SaTokenConfig注册拦截器，对/v1/**路径生效，排除认证、SSO回调、内部接口与API文档路径
  - LoginController与SsoController依赖UserService与MenuService（通过构造函数注入），并使用BCrypt校验密码
  - SecurityUtil依赖Sa-Token会话读取上下文
- 前端
  - user.ts依赖auth.ts；request.ts拦截请求并注入Authorization头；index.vue与callback.vue消费store

```mermaid
graph LR
STConf["SaTokenConfig"] --> LC["LoginController"]
STConf --> SC["SsoController"]
LC --> Rsp["R(统一响应)"]
SC --> Rsp
LC --> Sec["SecurityUtil"]
LC --> DTO["LoginDTO/LoginVO/UserInfoVO/MenuVO"]
SC --> DTO
FEAuth["auth.ts"] --> FEUser["user.ts"]
FEUser --> FEAPI["request.ts"]
FEIndex["index.vue"] --> FEUser
FECallback["callback.vue"] --> FEUser
```

图表来源
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)
- [LoginController.java:38-40](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L38-L40)
- [SsoController.java:33-33](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L33)
- [SecurityUtil.java:13-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L13-L67)
- [auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [index.vue:1-190](file://inquiry-system-web/src/pages/login/index.vue#L1-L190)
- [callback.vue:1-52](file://inquiry-system-web/src/pages/sso/callback.vue#L1-L52)

章节来源
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [LoginController.java:1-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L1-L182)
- [SsoController.java:1-138](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L1-L138)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [index.vue:1-190](file://inquiry-system-web/src/pages/login/index.vue#L1-L190)
- [callback.vue:1-52](file://inquiry-system-web/src/pages/sso/callback.vue#L1-L52)

## 性能考虑
- 会话与并发
  - Sa-Token开启并发共享与会话共享，适合多实例部署场景
- Token策略
  - 默认超时约30天，建议结合业务需求评估；前端可结合刷新策略优化用户体验
- 前端拦截器
  - 请求头统一注入，减少重复代码；响应401自动清理状态，避免无效请求堆积

章节来源
- [application.yml:93-101](file://inquiry-system-api/src/main/resources/application.yml#L93-L101)
- [request.ts:14-26](file://inquiry-system-web/src/utils/request.ts#L14-L26)

## 故障排查指南
- 登录失败
  - 检查用户名是否存在、状态是否正常、密码是否正确
  - 查看后端日志与统一响应中的错误信息
- 401未登录
  - 前端拦截器检测到401会自动清除本地Token并跳转登录页
  - 确认Authorization头是否正确注入
- SSO未启用
  - 确认配置项inquiry.sso.enabled为true，并正确填写门户地址、应用ID、回调地址等
  - 回调页需接收并写入Token，再加载用户信息与菜单
- 权限不足
  - 确认用户角色与权限是否正确下发到前端store
  - 菜单树仅展示有权限的节点

章节来源
- [LoginController.java:48-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L48-L59)
- [request.ts:32-50](file://inquiry-system-web/src/utils/request.ts#L32-L50)
- [SsoController.java:61-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L61-L67)
- [callback.vue:21-41](file://inquiry-system-web/src/pages/sso/callback.vue#L21-L41)

## 结论
本认证授权模块以Sa-Token为核心，结合前后端协作，实现了完善的登录、会话、权限与SSO对接能力。通过统一响应体与拦截器机制，保障了接口的一致性与安全性。建议在生产环境中完善SSO协议实现细节（如验签、用户映射、登出通知），并持续优化Token策略与前端拦截器行为，确保系统的安全与可用性。

## 附录

### API定义与使用说明
- 登录认证
  - POST /v1/auth/login
    - 请求体：用户名、密码
    - 响应体：Token、用户名、真实名、头像、角色列表、权限列表
  - POST /v1/auth/logout
    - 无请求体
    - 成功返回统一响应
  - GET /v1/auth/info
    - 返回当前用户信息与角色、权限
  - GET /v1/auth/menus
    - 返回菜单树（按角色过滤）
- SSO接口
  - GET /v1/sso/login-url
    - 返回门户登录地址（示例）
  - GET /v1/sso/callback
    - 门户回调，重定向携带Token
  - POST /v1/sso/user-sync
    - 门户推送用户信息同步
  - POST /v1/sso/logout-notify
    - 门户推送登出通知

章节来源
- [LoginController.java:42-143](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L143)
- [SsoController.java:54-136](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/SsoController.java#L54-L136)
- [auth.ts:9-23](file://inquiry-system-web/src/api/auth.ts#L9-L23)

### Token使用与最佳实践
- 前端
  - 登录成功后将Token写入localStorage
  - 请求拦截器自动在Authorization头注入Token
  - 响应401时清理本地状态并跳转登录页
- 后端
  - Sa-Token拦截器统一校验登录态
  - 会话中缓存权限，支持菜单与按钮级权限控制
- 最佳实践
  - 生产环境建议缩短Token有效期并实现刷新机制
  - SSO回调与同步需严格验签与幂等处理
  - 菜单与权限数据需与RBAC模型一致，避免越权

章节来源
- [request.ts:14-26](file://inquiry-system-web/src/utils/request.ts#L14-L26)
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)
- [application.yml:93-101](file://inquiry-system-api/src/main/resources/application.yml#L93-L101)