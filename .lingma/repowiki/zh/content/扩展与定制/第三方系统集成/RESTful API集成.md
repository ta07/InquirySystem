# RESTful API集成

<cite>
**本文引用的文件**
- [InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [SecurityUtil.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [SaTokenConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java)
- [GlobalExceptionHandler.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java)
- [LoginController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java)
- [YcInquiryQuoteController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java)
- [YcInquiryTransportOrderController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java)
- [YcInquiryGoodsController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java)
- [YcInquiryUserController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java)
- [pom.xml](file://inquiry-system-api/pom.xml)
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
本文件面向需要集成本RESTful API的开发者与系统集成方，系统采用Spring Boot + MyBatis-Plus + Undertow + Sa-Token实现，提供认证授权、询价报价、订单管理、用户管理等业务模块的完整接口能力。统一响应体、全局异常处理、基于权限注解的鉴权、以及Knife4j在线文档，便于前后端协作与集成。

## 项目结构
后端服务以模块化方式组织，按业务域划分：基础资料(base)、询价(inquiry)、订单(order)、系统(system)，每个模块包含领域模型、应用服务、持久层与Web控制器。核心配置集中在application.yml中，包含服务器、数据库、Redis、MyBatis-Plus、Knife4j、Sa-Token等配置项。

```mermaid
graph TB
A["启动类<br/>InquirySystemApplication"] --> B["Web层<br/>各模块Controller"]
B --> C["应用服务层<br/>I*Service 实现"]
C --> D["数据访问层<br/>Mapper"]
D --> E["数据库<br/>MySQL"]
B --> F["统一响应体<br/>R<T>"]
B --> G["全局异常处理<br/>GlobalExceptionHandler"]
B --> H["鉴权配置<br/>SaTokenConfig"]
H --> I["认证控制器<br/>LoginController"]
```

图表来源
- [InquirySystemApplication.java:14-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L14-L18)
- [application.yml:5-22](file://inquiry-system-api/src/main/resources/application.yml#L5-L22)
- [SaTokenConfig.java:17-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L17-L46)
- [GlobalExceptionHandler.java:17-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L17-L66)
- [R.java:11-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L11-L43)

章节来源
- [InquirySystemApplication.java:14-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L14-L18)
- [application.yml:5-22](file://inquiry-system-api/src/main/resources/application.yml#L5-L22)

## 核心组件
- 统一响应体R<T>：所有接口返回固定结构，包含状态码、消息、数据与成功标记，便于前端统一处理。
- 全局异常处理：对未登录、无权限、业务异常、运行时异常进行分类处理，返回标准化错误响应。
- 鉴权与会话：基于Sa-Token的登录态校验与权限控制，支持Token名称、超时、并发共享等配置。
- 数据库与缓存：MyBatis-Plus配置、逻辑删除、下划线转驼峰；Redis用于会话与缓存。
- 在线文档：Knife4j启用，支持中文语言与基础认证开关。

章节来源
- [R.java:11-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L11-L43)
- [GlobalExceptionHandler.java:17-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L17-L66)
- [SaTokenConfig.java:17-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L17-L46)
- [application.yml:93-117](file://inquiry-system-api/src/main/resources/application.yml#L93-L117)

## 架构总览
系统采用分层架构，Web层负责HTTP路由与参数绑定，应用服务层编排业务流程，数据访问层封装持久化操作。鉴权拦截器对/v1/**路径进行登录态与权限校验，排除Swagger与内部接口。

```mermaid
graph TB
subgraph "接入层"
FE["前端/客户端"]
end
subgraph "网关/反向代理"
NGINX["Nginx(可选)"]
end
subgraph "应用层"
CTRL["控制器层<br/>LoginController / Quote / Order / Goods / User"]
SVC["应用服务层<br/>I*Service 实现"]
MAPPER["数据访问层<br/>Mapper"]
DB["数据库"]
REDIS["Redis"]
end
subgraph "安全与配置"
AUTH["Sa-Token 拦截器"]
CONF["全局异常处理"]
RESP["统一响应体"]
end
FE --> NGINX --> AUTH --> CTRL
CTRL --> SVC --> MAPPER --> DB
CTRL --> REDIS
CTRL --> RESP
CTRL --> CONF
```

图表来源
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)
- [GlobalExceptionHandler.java:17-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L17-L66)
- [R.java:11-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L11-L43)
- [application.yml:5-22](file://inquiry-system-api/src/main/resources/application.yml#L5-L22)

## 详细组件分析

### 认证与授权
- 登录接口：POST /api/v1/auth/login，接收用户名与密码，验证后生成Token并写入会话，返回用户角色与权限。
- 退出登录：POST /api/v1/auth/logout，清理登录态。
- 获取用户信息：GET /api/v1/auth/info，返回当前用户基本信息及角色权限。
- 获取菜单树：GET /api/v1/auth/menus，根据角色返回菜单树结构。
- 鉴权拦截：/v1/**除特定白名单外均需登录，使用注解@SaCheckPermission进行细粒度权限控制。

```mermaid
sequenceDiagram
participant C as "客户端"
participant L as "LoginController"
participant U as "UserService"
participant S as "Sa-Token"
participant R as "R<T>"
C->>L : POST /api/v1/auth/login
L->>U : 根据用户名查询用户
U-->>L : 返回用户信息
L->>L : 校验密码
L->>S : 执行登录并生成Token
L->>S : 写入会话(租户/用户名/真实名/承运商)
L->>U : 查询角色与权限
L->>S : 缓存权限
L->>R : 包装响应
L-->>C : {code,message,data,success}
```

图表来源
- [LoginController.java:42-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L97)
- [R.java:20-31](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L20-L31)

章节来源
- [LoginController.java:33-143](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L33-L143)
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)

### 询价报价
- 我的询价单列表：GET /api/v1/inquiry/quote/my-sheets，按当前承运商过滤。
- 提交报价：POST /api/v1/inquiry/quote/submit，提交报价实体。
- 修改报价：POST /api/v1/inquiry/quote/update，更新报价。
- 撤回报价：POST /api/v1/inquiry/quote/withdraw/{id}，按ID撤回。

```mermaid
flowchart TD
Start(["提交报价"]) --> Validate["校验参数"]
Validate --> Save["保存/更新报价"]
Save --> Success{"保存成功？"}
Success --> |是| Ok["返回成功响应"]
Success --> |否| Fail["抛出业务异常"]
Fail --> Resp["全局异常处理返回错误"]
Ok --> End(["结束"])
Resp --> End
```

图表来源
- [YcInquiryQuoteController.java:27-57](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L27-L57)
- [GlobalExceptionHandler.java:43-47](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L43-L47)

章节来源
- [YcInquiryQuoteController.java:20-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L20-L59)

### 订单管理
- 订单列表：GET /api/v1/order/manage/list，支持分页、关键词与状态筛选。
- 订单详情：GET /api/v1/order/manage/detail/{id}。
- 创建订单：POST /api/v1/order/manage/create。
- 编辑订单：POST /api/v1/order/manage/update。
- 删除订单：POST /api/v1/order/manage/delete/{id}。

```mermaid
sequenceDiagram
participant C as "客户端"
participant O as "YcInquiryTransportOrderController"
participant S as "IYcInquiryTransportOrderService"
participant M as "Mapper"
participant DB as "数据库"
C->>O : GET /api/v1/order/manage/list
O->>S : 分页查询(当前/大小/关键词/状态)
S->>M : 构建条件查询
M->>DB : 执行SQL
DB-->>M : 结果集
M-->>S : Page结果
S-->>O : Page结果
O->>O : R.ok(Page)
O-->>C : 统一响应
```

图表来源
- [YcInquiryTransportOrderController.java:24-32](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L32)
- [R.java:20-31](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L20-L31)

章节来源
- [YcInquiryTransportOrderController.java:16-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L16-L65)

### 货品管理
- 货品列表：GET /api/v1/base/goods/list，支持分页与多条件筛选。
- 货品详情：GET /api/v1/base/goods/detail/{id}。
- 新增货品：POST /api/v1/base/goods/create。
- 编辑货品：POST /api/v1/base/goods/update。
- 删除货品：POST /api/v1/base/goods/delete/{id}，若被询价单引用则拒绝删除。

```mermaid
flowchart TD
DelStart["删除货品"] --> CheckRef["检查是否被询价单引用"]
CheckRef --> Ref{"存在引用？"}
Ref --> |是| Block["抛出业务异常：禁止删除"]
Ref --> |否| Remove["执行删除"]
Block --> Resp["全局异常处理返回错误"]
Remove --> Done["返回成功"]
Resp --> End(["结束"])
Done --> End
```

图表来源
- [YcInquiryGoodsController.java:66-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L66-L78)
- [GlobalExceptionHandler.java:43-47](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L43-L47)

章节来源
- [YcInquiryGoodsController.java:23-80](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L23-L80)

### 用户管理
- 用户列表：GET /api/v1/system/user/list。
- 用户详情：GET /api/v1/system/user/detail/{id}。
- 新增用户：POST /api/v1/system/user/create，密码使用BCrypt加密。
- 编辑用户：POST /api/v1/system/user/update，若传入新密码则加密更新。
- 删除用户：POST /api/v1/system/user/delete/{id}。

```mermaid
classDiagram
class YcInquiryUserController {
+list(current,size,keyword)
+detail(id)
+create(user)
+update(user)
+delete(id)
}
class BCryptPasswordEncoder {
+encode(raw)
}
YcInquiryUserController --> BCryptPasswordEncoder : "加密密码"
```

图表来源
- [YcInquiryUserController.java:28-76](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L76)

章节来源
- [YcInquiryUserController.java:19-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L19-L77)

## 依赖分析
系统依赖以Maven管理，核心包括Spring Web、MyBatis-Plus、动态数据源(Druid)、Sa-Token、Knife4j、Hutool、Lombok、BCrypt等。构建插件启用Spring Boot Maven插件，排除Lombok以避免运行时问题。

```mermaid
graph TB
POM["pom.xml"] --> WEB["spring-boot-starter-web"]
POM --> VALID["spring-boot-starter-validation"]
POM --> REDIS["spring-boot-starter-data-redis"]
POM --> MP["mybatis-plus-boot-starter"]
POM --> DYN["dynamic-datasource-spring-boot-starter"]
POM --> DRUID["druid-spring-boot-starter"]
POM --> MYSQL["mysql-connector-java"]
POM --> ST["sa-token-spring-boot-starter"]
POM --> STJ["sa-token-redis-jackson"]
POM --> K4J["knife4j-openapi2-spring-boot-starter"]
POM --> HT["hutool-all"]
POM --> LOMBOK["lombok"]
POM --> BC["spring-security-crypto"]
```

图表来源
- [pom.xml:42-149](file://inquiry-system-api/pom.xml#L42-L149)

章节来源
- [pom.xml:21-32](file://inquiry-system-api/pom.xml#L21-L32)

## 性能考虑
- 服务器：采用Undertow，配置IO线程、工作线程、缓冲区与直接内存，适合高并发场景。
- 压缩：开启Gzip压缩，针对JSON类型生效，降低带宽占用。
- 数据库连接池：Druid配置初始连接、最大活跃、最小空闲、最大等待与空闲回收策略。
- Redis：连接池最大活跃数与阻塞等待配置，结合Sa-Token进行会话存储。
- MyBatis-Plus：下划线转驼峰、逻辑删除、插入/更新策略优化，减少冗余字段传输。

章节来源
- [application.yml:7-22](file://inquiry-system-api/src/main/resources/application.yml#L7-L22)
- [application.yml:30-64](file://inquiry-system-api/src/main/resources/application.yml#L30-L64)
- [application.yml:51-61](file://inquiry-system-api/src/main/resources/application.yml#L51-L61)
- [application.yml:67-83](file://inquiry-system-api/src/main/resources/application.yml#L67-L83)

## 故障排查指南
- 未登录/登录过期：全局异常返回401与标准错误消息，检查Authorization头与Token有效期。
- 无权限访问：返回403，确认用户角色与权限点是否具备对应操作权限。
- 业务异常：BizException抛出，返回自定义状态码与消息，查看日志定位具体原因。
- 参数校验失败：控制器层使用@Valid与@RequestParam默认值，确保必填参数与类型正确。
- 菜单树异常：超级管理员与普通用户的菜单来源不同，确认角色标识与关联关系。

章节来源
- [GlobalExceptionHandler.java:23-38](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L23-L38)
- [BizException.java:6-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L6-L23)
- [LoginController.java:125-143](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L125-L143)

## 结论
本系统提供了清晰的RESTful接口体系与完善的鉴权、异常处理与文档能力。建议集成方遵循统一响应体与鉴权头规范，按模块权限点进行功能开发，并利用Knife4j在线文档进行联调测试。

## 附录

### 接口调用示例与规范
- 基础信息
  - 服务端口与上下文：参考server.port与server.servlet.context-path配置。
  - 统一响应体：所有接口返回包含code、message、data、success的结构。
  - 错误处理：未登录返回401，无权限返回403，业务异常返回对应code与message。
- 认证授权
  - 登录：POST /api/v1/auth/login，请求体包含用户名与密码。
  - 请求头：Authorization: Token值。
  - 退出：POST /api/v1/auth/logout。
  - 获取信息：GET /api/v1/auth/info。
  - 获取菜单：GET /api/v1/auth/menus。
- 询价报价
  - 列表：GET /api/v1/inquiry/quote/my-sheets。
  - 提交：POST /api/v1/inquiry/quote/submit，请求体为报价实体。
  - 更新：POST /api/v1/inquiry/quote/update，请求体为报价实体。
  - 撤回：POST /api/v1/inquiry/quote/withdraw/{id}。
- 订单管理
  - 列表：GET /api/v1/order/manage/list?current=1&size=10&keyword=&status=。
  - 详情：GET /api/v1/order/manage/detail/{id}。
  - 创建：POST /api/v1/order/manage/create，请求体为订单实体。
  - 更新：POST /api/v1/order/manage/update，请求体为订单实体。
  - 删除：POST /api/v1/order/manage/delete/{id}。
- 货品管理
  - 列表：GET /api/v1/base/goods/list?current=1&size=10&keyword=&categoryId=&isFragile=&isLiquid=。
  - 详情：GET /api/v1/base/goods/detail/{id}。
  - 新增：POST /api/v1/base/goods/create，请求体为货品实体。
  - 更新：POST /api/v1/base/goods/update，请求体为货品实体。
  - 删除：POST /api/v1/base/goods/delete/{id}。
- 用户管理
  - 列表：GET /api/v1/system/user/list?current=1&size=10&keyword=。
  - 详情：GET /api/v1/system/user/detail/{id}。
  - 新增：POST /api/v1/system/user/create，请求体为用户实体（密码将自动加密）。
  - 更新：POST /api/v1/system/user/update，请求体为用户实体（可选更新密码）。
  - 删除：POST /api/v1/system/user/delete/{id}。

章节来源
- [application.yml:5-22](file://inquiry-system-api/src/main/resources/application.yml#L5-L22)
- [R.java:11-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L11-L43)
- [GlobalExceptionHandler.java:17-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L17-L66)
- [LoginController.java:42-143](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L143)
- [YcInquiryQuoteController.java:27-57](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L27-L57)
- [YcInquiryTransportOrderController.java:24-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L63)
- [YcInquiryGoodsController.java:31-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L31-L78)
- [YcInquiryUserController.java:28-76](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L76)

### 鉴权机制与请求头
- Token名称：Authorization，默认值可在sa-token.token-name配置。
- 登录态校验：拦截器对/v1/**路径进行登录态校验，白名单包括认证、SSO回调、内部接口与文档。
- 权限控制：使用@SaCheckPermission标注细粒度权限点，如inquiry:quote:*、order:manage:*、base:goods:*、system:user:*。

章节来源
- [application.yml:94-99](file://inquiry-system-api/src/main/resources/application.yml#L94-L99)
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)

### 数据格式与转换
- JSON序列化：Jackson配置位于JacksonConfig（文件存在但内容未展示），默认遵循Spring Boot约定。
- 下划线转驼峰：MyBatis-Plus map-underscore-to-camel-case启用。
- 日期时间：建议前后端统一ISO-8601格式，避免时区差异导致的问题。

章节来源
- [application.yml:80-83](file://inquiry-system-api/src/main/resources/application.yml#L80-L83)

### HTTP客户端集成最佳实践
- 请求拦截器：统一注入Authorization头，处理401重定向登录、403权限提示。
- 响应处理：解析R<T>结构，区分success与code，错误分支统一提示与日志记录。
- 异常捕获：区分网络异常、HTTP状态码异常与业务异常，分别处理与上报。
- 重试与退避：对瞬时错误进行指数退避重试，避免雪崩效应。
- 超时与连接池：合理设置连接超时、读取超时与连接池大小，结合服务端配置进行调优。

[本节为通用实践指导，不直接分析具体文件]

### API版本管理与兼容性
- 版本前缀：当前接口统一使用/v1前缀，便于未来扩展/v2而不影响现有客户端。
- 向后兼容：新增字段采用非必填策略，变更字段保持语义不变，避免破坏性改动。
- 渐进式迁移：通过文档与灰度发布逐步引导客户端升级至新版本接口。

[本节为通用实践指导，不直接分析具体文件]