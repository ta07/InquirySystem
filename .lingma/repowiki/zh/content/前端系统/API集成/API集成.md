# API集成

<cite>
**本文引用的文件**
- [inquiry-system-web/src/utils/request.ts](file://inquiry-system-web/src/utils/request.ts)
- [inquiry-system-web/src/stores/user.ts](file://inquiry-system-web/src/stores/user.ts)
- [inquiry-system-web/src/api/auth.ts](file://inquiry-system-web/src/api/auth.ts)
- [inquiry-system-web/src/api/inquiryQuote.ts](file://inquiry-system-web/src/api/inquiryQuote.ts)
- [inquiry-system-web/src/api/order.ts](file://inquiry-system-web/src/api/order.ts)
- [inquiry-system-web/src/api/carrier.ts](file://inquiry-system-web/src/api/carrier.ts)
- [inquiry-system-web/src/types/index.ts](file://inquiry-system-web/src/types/index.ts)
- [inquiry-system-web/vite.config.ts](file://inquiry-system-web/vite.config.ts)
- [inquiry-system-web/package.json](file://inquiry-system-web/package.json)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [inquiry-system-api/src/main/resources/application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件聚焦于前端API集成层的综合设计与实现，覆盖HTTP客户端封装策略、请求/响应拦截器、接口分类与模块化组织、统一错误处理、认证令牌管理、超时控制与代理配置，并结合后端统一响应体与鉴权拦截器，给出状态管理与API交互的同步机制、以及可扩展的数据缓存与离线策略建议。同时提供API文档生成、Mock与联调测试的实践路径。

## 项目结构
前端采用Vue 3 + Vite + Pinia + Axios 的典型组合；后端基于Spring Boot + MyBatis-Plus + Sa-Token + Knife4j。前端通过统一HTTP客户端封装与Pinia状态管理对接后端REST接口；后端通过统一响应体与全局鉴权拦截器保障接口一致性与安全性。

```mermaid
graph TB
FE["前端应用<br/>Vue 3 + Vite + Pinia"] --> AX["Axios 实例<br/>request.ts"]
AX --> API_AUTH["认证接口模块<br/>api/auth.ts"]
AX --> API_INQ["询价报价模块<br/>api/inquiryQuote.ts"]
AX --> API_ORD["订单模块<br/>api/order.ts"]
AX --> API_CARR["承运商模块<br/>api/carrier.ts"]
FE --> STORE["用户状态管理<br/>stores/user.ts"]
FE --> TYPES["类型定义<br/>types/index.ts"]
FE --> PROXY["开发代理配置<br/>vite.config.ts"]
BE["后端应用<br/>Spring Boot"] --> CTRL["控制器层<br/>/v1/**"]
CTRL --> RESP["统一响应体<br/>R<T>"]
CTRL --> AUTHZ["Sa-Token 鉴权拦截器<br/>/v1/**"]
BE --> DOC["Knife4j 文档<br/>/doc.html"]
```

图表来源
- [inquiry-system-web/src/utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [inquiry-system-web/src/api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [inquiry-system-web/src/api/inquiryQuote.ts:1-18](file://inquiry-system-web/src/api/inquiryQuote.ts#L1-L18)
- [inquiry-system-web/src/api/order.ts:1-22](file://inquiry-system-web/src/api/order.ts#L1-L22)
- [inquiry-system-web/src/api/carrier.ts:1-54](file://inquiry-system-web/src/api/carrier.ts#L1-L54)
- [inquiry-system-web/src/stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [inquiry-system-web/src/types/index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)
- [inquiry-system-web/vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)

章节来源
- [inquiry-system-web/src/utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [inquiry-system-web/src/stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [inquiry-system-web/src/api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [inquiry-system-web/src/api/inquiryQuote.ts:1-18](file://inquiry-system-web/src/api/inquiryQuote.ts#L1-L18)
- [inquiry-system-web/src/api/order.ts:1-22](file://inquiry-system-web/src/api/order.ts#L1-L22)
- [inquiry-system-web/src/api/carrier.ts:1-54](file://inquiry-system-web/src/api/carrier.ts#L1-L54)
- [inquiry-system-web/src/types/index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)
- [inquiry-system-web/vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)

## 核心组件
- 统一HTTP客户端：基于Axios创建实例，集中配置基础URL、超时、默认头，以及请求/响应拦截器。
- 接口模块化：按业务域拆分API模块（认证、询价报价、订单、承运商等），每个模块导出函数式接口，便于复用与测试。
- 状态管理：使用Pinia管理用户令牌、用户信息、菜单与权限，自动持久化到本地存储并在401时触发登出。
- 类型体系：统一响应体与业务对象类型定义，确保前后端契约一致。
- 后端统一响应与鉴权：后端提供统一响应体与全局鉴权拦截器，前端据此进行错误处理与重定向。

章节来源
- [inquiry-system-web/src/utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [inquiry-system-web/src/api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [inquiry-system-web/src/api/inquiryQuote.ts:1-18](file://inquiry-system-web/src/api/inquiryQuote.ts#L1-L18)
- [inquiry-system-web/src/api/order.ts:1-22](file://inquiry-system-web/src/api/order.ts#L1-L22)
- [inquiry-system-web/src/api/carrier.ts:1-54](file://inquiry-system-web/src/api/carrier.ts#L1-L54)
- [inquiry-system-web/src/stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [inquiry-system-web/src/types/index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)

## 架构总览
前端通过Axios实例发起HTTP请求，请求拦截器注入认证令牌，响应拦截器解析统一响应体并处理401登出逻辑；各业务API模块以函数形式封装具体端点；Pinia状态管理负责令牌与用户信息的读写与持久化；后端通过统一响应体与鉴权拦截器保证接口一致性与安全访问。

```mermaid
sequenceDiagram
participant View as "视图组件"
participant Store as "用户状态管理"
participant API as "API模块"
participant Req as "HTTP客户端"
participant Ctrl as "后端控制器"
participant Resp as "统一响应体"
View->>Store : 触发登录/加载信息
Store->>API : 调用登录/获取信息接口
API->>Req : 发起HTTP请求
Req->>Req : 注入Authorization头(若存在)
Req->>Ctrl : 请求到达后端
Ctrl-->>Resp : 返回统一响应体
Resp-->>Req : {code,message,data,success}
Req->>Req : 校验code=200
Req-->>API : 返回data或抛错
API-->>Store : 更新状态(令牌/用户/菜单)
Store-->>View : 视图响应更新
```

图表来源
- [inquiry-system-web/src/utils/request.ts:14-54](file://inquiry-system-web/src/utils/request.ts#L14-L54)
- [inquiry-system-web/src/stores/user.ts:17-37](file://inquiry-system-web/src/stores/user.ts#L17-L37)
- [inquiry-system-web/src/api/auth.ts:9-23](file://inquiry-system-web/src/api/auth.ts#L9-L23)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:10-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L10-L44)

## 详细组件分析

### HTTP客户端封装与拦截器
- 客户端实例：设置基础URL、超时时间、默认Content-Type，作为所有业务请求的唯一出口。
- 请求拦截器：从Pinia状态中读取令牌并注入Authorization头，保证受保护接口的访问能力。
- 响应拦截器：解析统一响应体，当code非200时弹出错误消息并根据401触发登出与路由跳转；网络异常时同样弹出提示并处理401登出。

```mermaid
flowchart TD
Start(["请求进入"]) --> AddToken["从状态读取令牌并注入Authorization"]
AddToken --> Send["发送HTTP请求"]
Send --> Resp["收到响应"]
Resp --> CheckCode{"code是否为200"}
CheckCode --> |否| ErrMsg["弹出错误消息"]
ErrMsg --> Is401{"是否401"}
Is401 --> |是| Logout["清空状态并跳转登录"]
Is401 --> |否| Reject["返回错误"]
CheckCode --> |是| ReturnData["返回data"]
Logout --> Reject
ReturnData --> End(["结束"])
Reject --> End
```

图表来源
- [inquiry-system-web/src/utils/request.ts:14-54](file://inquiry-system-web/src/utils/request.ts#L14-L54)
- [inquiry-system-web/src/stores/user.ts:39-50](file://inquiry-system-web/src/stores/user.ts#L39-L50)

章节来源
- [inquiry-system-web/src/utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [inquiry-system-web/src/stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)

### 接口模块化与分类管理
- 认证模块：登录、登出、获取用户信息、获取菜单等，返回统一响应体中的数据部分。
- 询价报价模块：我的报价单列表、提交、更新、撤回等。
- 订单模块：列表、详情、创建、更新、删除等。
- 承运商模块：列表、详情、增删改查及车辆、路线的关联操作。

```mermaid
graph LR
A["认证模块<br/>auth.ts"] --> R["HTTP客户端<br/>request.ts"]
B["询价报价模块<br/>inquiryQuote.ts"] --> R
C["订单模块<br/>order.ts"] --> R
D["承运商模块<br/>carrier.ts"] --> R
```

图表来源
- [inquiry-system-web/src/api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [inquiry-system-web/src/api/inquiryQuote.ts:1-18](file://inquiry-system-web/src/api/inquiryQuote.ts#L1-L18)
- [inquiry-system-web/src/api/order.ts:1-22](file://inquiry-system-web/src/api/order.ts#L1-L22)
- [inquiry-system-web/src/api/carrier.ts:1-54](file://inquiry-system-web/src/api/carrier.ts#L1-L54)
- [inquiry-system-web/src/utils/request.ts:1-12](file://inquiry-system-web/src/utils/request.ts#L1-L12)

章节来源
- [inquiry-system-web/src/api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [inquiry-system-web/src/api/inquiryQuote.ts:1-18](file://inquiry-system-web/src/api/inquiryQuote.ts#L1-L18)
- [inquiry-system-web/src/api/order.ts:1-22](file://inquiry-system-web/src/api/order.ts#L1-L22)
- [inquiry-system-web/src/api/carrier.ts:1-54](file://inquiry-system-web/src/api/carrier.ts#L1-L54)

### 错误处理与统一响应
- 前端：响应拦截器依据统一响应体的code字段判断成功与否；401时强制登出并跳转登录页；网络错误统一提示。
- 后端：统一响应体类提供成功/失败静态工厂方法，默认code=200表示成功，失败时可自定义code与message。
- 鉴权：全局拦截器对/v1/**路径进行登录校验，排除认证、SSO回调、内部接口与文档资源。

```mermaid
classDiagram
class R_T_ {
+int code
+String message
+T data
+boolean success
+ok() R_T_
+ok(data) R_T_
+fail(message) R_T_
+fail(code,message) R_T_
}
class SaTokenConfig {
+addInterceptors(registry)
}
R_T_ <.. SaTokenConfig : "配合使用"
```

图表来源
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:10-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L10-L44)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java:17-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L17-L46)

章节来源
- [inquiry-system-web/src/utils/request.ts:28-54](file://inquiry-system-web/src/utils/request.ts#L28-L54)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)

### 认证令牌管理与状态同步
- 令牌来源：登录成功后从响应中提取token并写入Pinia状态与本地存储。
- 使用策略：请求拦截器自动附加Authorization头；401时清空状态并跳转登录。
- 权限判定：支持基于权限字符串的hasPermission检查，结合后端返回的权限数组进行前端控制。

```mermaid
sequenceDiagram
participant View as "视图"
participant Store as "useUserStore"
participant API as "auth.ts"
participant Req as "request.ts"
View->>Store : 调用login(params)
Store->>API : 调用登录接口
API->>Req : POST /v1/auth/login
Req-->>API : 返回统一响应体
API-->>Store : 返回LoginVO
Store->>Store : 写入token与权限
Store->>Req : 下次请求自动附加Authorization
```

图表来源
- [inquiry-system-web/src/stores/user.ts:17-24](file://inquiry-system-web/src/stores/user.ts#L17-L24)
- [inquiry-system-web/src/api/auth.ts:9-11](file://inquiry-system-web/src/api/auth.ts#L9-L11)
- [inquiry-system-web/src/utils/request.ts:15-22](file://inquiry-system-web/src/utils/request.ts#L15-L22)

章节来源
- [inquiry-system-web/src/stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [inquiry-system-web/src/api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [inquiry-system-web/src/utils/request.ts:14-26](file://inquiry-system-web/src/utils/request.ts#L14-L26)

### 开发代理与超时控制
- 开发代理：Vite服务器将/api前缀转发至后端服务地址，避免跨域问题。
- 超时控制：Axios实例设置了默认超时时间，可根据业务需要在具体请求中覆盖。
- 基础URL：支持环境变量覆盖基础URL，便于多环境部署。

章节来源
- [inquiry-system-web/vite.config.ts:13-21](file://inquiry-system-web/vite.config.ts#L13-L21)
- [inquiry-system-web/src/utils/request.ts:6-12](file://inquiry-system-web/src/utils/request.ts#L6-L12)
- [inquiry-system-web/package.json:13-20](file://inquiry-system-web/package.json#L13-L20)

### 后端统一响应与文档
- 统一响应体：后端提供R<T>统一响应体，前端据此进行错误处理与数据解析。
- 鉴权拦截：对/v1/**路径进行登录校验，排除认证、SSO与文档资源。
- API文档：启用Knife4j，可通过/doc.html访问在线文档。

章节来源
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java:17-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L17-L46)
- [inquiry-system-api/src/main/resources/application.yml:85-92](file://inquiry-system-api/src/main/resources/application.yml#L85-L92)

## 依赖分析
- 前端依赖：Vue 3、Pinia、Element Plus、Axios、Vue Router。
- 后端依赖：Spring Boot、MyBatis-Plus、Sa-Token、Knife4j、Druid数据源、Redis连接池。

```mermaid
graph TB
subgraph "前端依赖"
V["Vue 3"]
P["Pinia"]
E["Element Plus"]
A["Axios"]
R["Vue Router"]
end
subgraph "后端依赖"
SB["Spring Boot"]
MP["MyBatis-Plus"]
ST["Sa-Token"]
KJ["Knife4j"]
DR["Druid"]
RD["Redis"]
end
V --> A
P --> V
E --> V
R --> V
SB --> MP
SB --> ST
SB --> KJ
SB --> DR
SB --> RD
```

图表来源
- [inquiry-system-web/package.json:13-29](file://inquiry-system-web/package.json#L13-L29)
- [inquiry-system-api/src/main/resources/application.yml:30-64](file://inquiry-system-api/src/main/resources/application.yml#L30-L64)

章节来源
- [inquiry-system-web/package.json:1-31](file://inquiry-system-web/package.json#L1-L31)
- [inquiry-system-api/src/main/resources/application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 性能考虑
- 连接池与线程：后端 Undertow 配置IO线程与工作线程数量，适合高并发场景。
- 数据源：Druid连接池参数合理，具备空闲检测与借用/归还校验。
- 缓存：Redis连接池参数已配置，可用于会话缓存与热点数据缓存。
- 响应压缩：开启JSON压缩，减少传输体积。
- 前端超时：Axios默认超时可按需调整，避免长时间阻塞UI。

章节来源
- [inquiry-system-api/src/main/resources/application.yml:7-22](file://inquiry-system-api/src/main/resources/application.yml#L7-L22)
- [inquiry-system-api/src/main/resources/application.yml:30-64](file://inquiry-system-api/src/main/resources/application.yml#L30-L64)
- [inquiry-system-api/src/main/resources/application.yml:51-61](file://inquiry-system-api/src/main/resources/application.yml#L51-L61)
- [inquiry-system-api/src/main/resources/application.yml:19-22](file://inquiry-system-api/src/main/resources/application.yml#L19-L22)
- [inquiry-system-web/src/utils/request.ts:8](file://inquiry-system-web/src/utils/request.ts#L8)

## 故障排查指南
- 登录后仍提示未登录
  - 检查请求拦截器是否正确注入Authorization头。
  - 确认后端鉴权拦截器未将登录接口误拦截。
- 401频繁出现
  - 检查后端令牌有效期与刷新策略。
  - 确认前端在401时执行了登出与路由跳转。
- 网络错误或超时
  - 检查Vite代理配置与后端服务连通性。
  - 调整Axios超时时间或在具体请求中覆盖。
- 响应体不一致
  - 对照后端统一响应体R<T>，确保前端按code与data解析。

章节来源
- [inquiry-system-web/src/utils/request.ts:14-54](file://inquiry-system-web/src/utils/request.ts#L14-L54)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)
- [inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java:10-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L10-L44)

## 结论
该API集成层通过统一HTTP客户端、模块化接口与Pinia状态管理，实现了清晰的职责分离与一致的错误处理机制；后端统一响应体与鉴权拦截器进一步提升了系统的安全性与可维护性。建议在现有基础上引入请求重试、幂等与缓存策略，以增强离线与弱网场景下的用户体验。

## 附录

### API文档生成与联调测试
- 在线文档：后端启用Knife4j，前端通过代理访问/doc.html查看接口说明。
- Mock策略：可在前端Vite中配置更丰富的代理规则或引入Mock服务，模拟不同状态码与延迟。
- 联调流程：前端通过代理访问后端接口，后端鉴权拦截器确保受保护接口的安全性；统一响应体使前后端契约清晰，便于快速定位问题。

章节来源
- [inquiry-system-api/src/main/resources/application.yml:85-92](file://inquiry-system-api/src/main/resources/application.yml#L85-L92)
- [inquiry-system-web/vite.config.ts:15-20](file://inquiry-system-web/vite.config.ts#L15-L20)