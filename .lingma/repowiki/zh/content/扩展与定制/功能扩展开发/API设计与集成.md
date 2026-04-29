# API设计与集成

<cite>
**本文引用的文件**   
- [InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [GlobalExceptionHandler.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java)
- [SaTokenConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java)
- [MybatisPlusConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java)
- [JacksonConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [pom.xml](file://inquiry-system-api/pom.xml)
- [LoginController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java)
- [YcInquiryCarrierController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java)
- [request.ts](file://inquiry-system-web/src/utils/request.ts)
- [01-init.sql](file://docker/mysql/init/01-init.sql)
- [02-auth.sql](file://docker/mysql/init/02-auth.sql)
- [03-base.sql](file://docker/mysql/init/03-base.sql)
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
本文件面向API设计与集成开发，基于现有代码库总结RESTful API设计原则与实现方法，覆盖请求参数设计、响应格式标准化、异常处理机制、统一返回格式、Swagger/OpenAPI接口文档生成、接口权限控制与参数验证、完整API开发示例（GET/POST/PUT/DELETE）、分页查询、批量操作、错误码定义、接口版本管理、接口测试与性能优化等主题。文档同时结合前端Axios封装与后端Spring Boot/Sa-Token/MyBatis-Plus配置，给出可落地的实践建议。

## 项目结构
后端采用Spring Boot工程，模块化组织业务域（system/base/inquiry/order），统一入口位于启动类；前端使用Vue3 + Vite + Element Plus，通过Axios封装统一请求与响应处理。

```mermaid
graph TB
subgraph "后端(inquiry-system-api)"
A["启动类<br/>InquirySystemApplication"]
B["配置<br/>application.yml"]
C["全局异常<br/>GlobalExceptionHandler"]
D["权限拦截<br/>SaTokenConfig"]
E["分页/自动填充<br/>MybatisPlusConfig"]
F["序列化<br/>JacksonConfig"]
G["控制器示例<br/>LoginController / YcInquiryCarrierController"]
end
subgraph "前端(inquiry-system-web)"
H["Axios封装<br/>request.ts"]
end
A --> B
A --> D
A --> E
A --> F
G --> C
H --> G
```

**图表来源**
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [MybatisPlusConfig.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L1-L63)
- [JacksonConfig.java:1-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L1-L43)
- [LoginController.java:1-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L1-L182)
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)

**章节来源**
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 核心组件
- 统一响应体与异常体系
  - 统一响应体R<T>：包含code、message、data、success字段，提供ok/fail静态工厂方法，确保前后端一致的返回格式。
  - 业务异常BizException：继承RuntimeException，携带业务错误码，便于上抛与捕获。
  - 全局异常处理器GlobalExceptionHandler：集中处理未登录、无权限、业务异常、运行时异常与兜底异常，统一转换为R<T>响应。
- 权限与安全
  - Sa-Token拦截器：对/v1/**路径进行登录校验，排除鉴权/SSO/内部接口与文档路径；支持基于注解的权限校验。
- ORM与分页
  - MyBatis-Plus分页插件：内置PaginationInnerInterceptor，自动注入分页能力。
  - 自动填充MetaObjectHandler：统一createdAt/updatedAt/createUser/updateUser/status/isDeleted字段。
- 序列化
  - Jackson配置：Long/BigInteger转String避免精度丢失；LocalDateTime序列化格式化；忽略未知字段；禁用时间戳输出。
- 前后端交互
  - 前端Axios封装：统一设置Authorization头、401自动登出跳转、统一错误提示与响应数据透传。

**章节来源**
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [MybatisPlusConfig.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L1-L63)
- [JacksonConfig.java:1-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L1-L43)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)

## 架构总览
后端以Spring MVC为核心，配合Sa-Token实现认证授权，MyBatis-Plus提供ORM与分页，Knife4j用于OpenAPI文档生成。前端通过Axios统一请求，后端通过全局异常与统一响应体保证接口一致性。

```mermaid
graph TB
Client["客户端/浏览器"] --> API["Spring MVC 控制器层"]
API --> Auth["Sa-Token 拦截器"]
API --> Service["应用服务层"]
Service --> Mapper["MyBatis-Plus Mapper"]
Mapper --> DB["MySQL"]
API --> Resp["统一响应体 R<T>"]
API --> Ex["全局异常处理器"]
Client --> FE["Axios 封装"]
FE --> API
```

**图表来源**
- [application.yml:85-91](file://inquiry-system-api/src/main/resources/application.yml#L85-L91)
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)
- [GlobalExceptionHandler.java:16-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L16-L66)
- [MybatisPlusConfig.java:25-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L25-L30)
- [request.ts:6-26](file://inquiry-system-web/src/utils/request.ts#L6-L26)

## 详细组件分析

### 统一响应体与异常处理
- 设计要点
  - 成功响应：code=200，message="success"，data为业务数据，success=true。
  - 失败响应：code为业务/系统错误码，message为错误描述，success=false。
  - 异常处理：未登录401、无权限403、业务异常按BizException.code返回、运行时异常记录日志并返回通用错误、兜底异常统一提示。
- 实现位置
  - 统一响应体：R<T>。
  - 全局异常：GlobalExceptionHandler。
  - 业务异常：BizException。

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
class BizException {
+int code
+BizException(message)
+BizException(code,message)
+getCode() int
}
class GlobalExceptionHandler {
+handleNotLogin(e) R_T_
+handleNotPermission(e) R_T_
+handleBizException(e) R_T_
+handleRuntime(e) R_T_
+handleException(e) R_T_
}
R_T_ <.. GlobalExceptionHandler : "返回"
BizException <.. GlobalExceptionHandler : "捕获"
```

**图表来源**
- [R.java:10-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L10-L44)
- [BizException.java:6-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L6-L23)
- [GlobalExceptionHandler.java:17-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L17-L66)

**章节来源**
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)

### 接口权限控制与参数验证
- 权限控制
  - Sa-Token拦截器：匹配/v1/**，排除鉴权/SSO/内部接口与文档路径；使用注解@SaCheckPermission进行细粒度权限校验。
- 参数验证
  - 控制器方法使用@Valid对请求体进行参数校验，结合业务异常抛出统一错误。
- 示例
  - 登录接口：POST /v1/auth/login，接收LoginDTO，校验用户名/密码，登录成功写入会话并返回Token与用户信息。
  - 承运商接口：GET/POST/PUT/DELETE /v1/base/carrier/*，均带权限注解与参数校验。

```mermaid
sequenceDiagram
participant C as "客户端"
participant Ctrl as "LoginController"
participant S as "UserService"
participant ST as "Sa-Token"
participant VO as "LoginVO"
C->>Ctrl : POST /v1/auth/login {username,password}
Ctrl->>Ctrl : @Valid 校验
Ctrl->>S : getByUsername(username)
S-->>Ctrl : YcInquiryUser
Ctrl->>Ctrl : 密码匹配校验
Ctrl->>ST : login(userId)
ST-->>Ctrl : token
Ctrl-->>C : R<LoginVO>{token,user,roles,perms}
```

**图表来源**
- [LoginController.java:42-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L97)
- [SaTokenConfig.java:20-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L20-L46)

**章节来源**
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [LoginController.java:1-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L1-L182)

### Swagger/OpenAPI接口文档生成
- 配置启用Knife4j，支持中文语言设置，后端通过Swagger注解标注接口与参数。
- 建议
  - 在控制器类与方法上添加@Api与@ApiOperation注解，明确接口用途与参数说明。
  - 对复杂DTO/VO补充@ApiModel/@ApiModelProperty注解，提升文档可读性。
  - 前后端联调时优先使用Knife4j在线调试，减少沟通成本。

**章节来源**
- [application.yml:85-91](file://inquiry-system-api/src/main/resources/application.yml#L85-L91)
- [YcInquiryCarrierController.java:26-33](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L26-L33)

### 分页查询与批量操作
- 分页
  - 控制器方法接收current与size参数，结合Page对象与Service层分页查询，返回统一R<T>。
  - MyBatis-Plus分页插件自动生效，无需额外分页SQL。
- 批量
  - 建议在Service层聚合处理，使用事务保障一致性；对批量删除/更新增加前置校验与幂等控制。
  - 返回统一R<T>，错误时抛出BizException或全局异常统一处理。

**章节来源**
- [YcInquiryCarrierController.java:40-50](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L50)
- [MybatisPlusConfig.java:25-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L25-L30)

### 错误码定义与统一返回格式
- 错误码策略
  - 未登录：401
  - 无权限：403
  - 业务异常：BizException.code（如401用户名密码错误）
  - 系统异常：默认500
- 统一返回格式
  - R<T>：code/message/success/data，前端Axios在响应拦截器中判断code==200，否则提示错误并401自动登出。

**章节来源**
- [GlobalExceptionHandler.java:23-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L23-L65)
- [R.java:20-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L20-L43)
- [request.ts:30-54](file://inquiry-system-web/src/utils/request.ts#L30-L54)

### 接口版本管理
- 版本策略
  - 采用/v1前缀进行版本隔离，后续新增/变更接口以/v2推进，保持向后兼容或明确迁移路径。
- 建议
  - 在application.yml中统一配置context-path与版本前缀，避免路径散乱。
  - 对废弃接口保留过渡期并标注@Deprecated，逐步下线。

**章节来源**
- [application.yml:13](file://inquiry-system-api/src/main/resources/application.yml#L13)
- [SaTokenConfig.java:23-35](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L23-L35)

### 接口测试方法
- 单元测试
  - 使用Spring Boot Test与H2内存数据库进行单元测试，覆盖控制器与Service逻辑。
- 集成测试
  - 结合Knife4j在线调试与Postman，验证鉴权、参数校验、分页、权限控制等场景。
- 性能测试
  - 使用JMeter或Locust对高频接口进行压力测试，关注分页查询与并发登录场景。

**章节来源**
- [pom.xml:138-148](file://inquiry-system-api/pom.xml#L138-L148)

## 依赖分析
- 后端依赖
  - Spring Web、Validation、Undertow、Redis、MyBatis-Plus、Dynamic DataSource、Druid、Sa-Token、Knife4j、Hutool、BCrypt。
- 前端依赖
  - Vue3 + Vite + Element Plus + Axios，Axios封装统一处理请求与响应。

```mermaid
graph TB
POM["pom.xml 依赖声明"] --> W["spring-boot-starter-web"]
POM --> V["spring-boot-starter-validation"]
POM --> U["spring-boot-starter-undertow"]
POM --> R["spring-boot-starter-data-redis"]
POM --> MP["mybatis-plus-boot-starter"]
POM --> DS["dynamic-datasource-spring-boot-starter"]
POM --> DR["druid-spring-boot-starter"]
POM --> ST["sa-token-spring-boot-starter"]
POM --> K4J["knife4j-openapi2-spring-boot-starter"]
POM --> HT["hutool-all"]
POM --> BC["spring-security-crypto"]
```

**图表来源**
- [pom.xml:42-148](file://inquiry-system-api/pom.xml#L42-L148)

**章节来源**
- [pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)

## 性能考虑
- 服务器与连接池
  - Undertow线程模型与缓冲区配置，开启Gzip压缩，限制最小响应大小。
  - Druid数据源连接池参数（初始/最大活跃/等待/空闲/心跳）。
- ORM与序列化
  - MyBatis-Plus分页插件与自动填充减少重复代码与SQL负担。
  - Jackson序列化Long/BigInteger为字符串，避免前端精度丢失；忽略未知字段降低解析开销。
- 并发与缓存
  - Sa-Token结合Redis实现分布式会话与权限缓存，降低数据库压力。
- 建议
  - 对热点接口增加Redis缓存；对大字段分页查询使用索引优化；对批量导入/导出采用异步任务。

**章节来源**
- [application.yml:5-22](file://inquiry-system-api/src/main/resources/application.yml#L5-L22)
- [application.yml:30-64](file://inquiry-system-api/src/main/resources/application.yml#L30-L64)
- [application.yml:93-101](file://inquiry-system-api/src/main/resources/application.yml#L93-L101)
- [JacksonConfig.java:24-41](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L24-L41)
- [MybatisPlusConfig.java:25-61](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L25-L61)

## 故障排查指南
- 常见问题
  - 未登录/登录过期：全局异常返回401，前端Axios检测到401自动清除本地token并跳转登录页。
  - 无权限访问：返回403，检查权限注解与用户角色/菜单映射。
  - 参数校验失败：@Valid触发，返回统一错误；检查DTO字段约束与前端传参。
  - 数据库连接异常：检查Druid连接池参数与MySQL连通性。
- 排查步骤
  - 查看全局异常日志级别与输出；核对Knife4j文档与实际接口签名；使用Postman验证鉴权头与参数。
  - 对分页慢查询定位索引缺失；对序列化异常检查Jackson配置与字段类型。

**章节来源**
- [GlobalExceptionHandler.java:23-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L23-L65)
- [request.ts:30-54](file://inquiry-system-web/src/utils/request.ts#L30-L54)

## 结论
本项目在统一响应体、全局异常处理、权限控制、分页与序列化等方面形成了较为完善的API基础设施。结合Knife4j文档与前端Axios封装，能够快速构建稳定、可维护、可测试的RESTful接口。建议在后续迭代中持续完善文档注释、扩展批量操作与异步任务、加强缓存与监控埋点，进一步提升系统性能与可观测性。

## 附录

### API开发示例清单
- 登录认证
  - POST /v1/auth/login：账号密码登录，返回Token与用户信息。
  - GET /v1/auth/info：获取当前登录用户信息。
  - GET /v1/auth/menus：获取当前用户菜单树。
  - POST /v1/auth/logout：退出登录。
- 承运商管理
  - GET /v1/base/carrier/list：分页列表，支持关键词、类型、合作状态、评级筛选。
  - GET /v1/base/carrier/detail/{id}：详情（含车辆+线路）。
  - POST /v1/base/carrier/create：新增承运商。
  - POST /v1/base/carrier/update：编辑承运商。
  - POST /v1/base/carrier/delete/{id}：删除承运商（存在报价记录则禁止删除）。

**章节来源**
- [LoginController.java:42-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L182)
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)

### 数据模型概览（部分）
```mermaid
erDiagram
yc_inquiry_user {
bigint id PK
string username UK
string password
string real_name
string phone
string email
bigint dept_id
tinyint status
tinyint is_deleted
}
yc_inquiry_role {
bigint id PK
string role_code UK
string role_name
tinyint status
tinyint is_deleted
}
yc_inquiry_menu {
bigint id PK
bigint parent_id
string menu_code
string menu_name
tinyint menu_type
tinyint status
tinyint is_deleted
}
yc_inquiry_carrier {
bigint id PK
string carrier_code UK
string carrier_name
tinyint carrier_type
tinyint cooperation_status
decimal ontime_rate
decimal damage_rate
tinyint status
tinyint is_deleted
}
yc_inquiry_goods {
bigint id PK
string goods_code UK
string goods_name
bigint category_id
decimal weight
decimal volume
tinyint is_fragile
tinyint is_liquid
tinyint status
tinyint is_deleted
}
```

**图表来源**
- [01-init.sql:15-39](file://docker/mysql/init/01-init.sql#L15-L39)
- [01-init.sql:41-60](file://docker/mysql/init/01-init.sql#L41-L60)
- [01-init.sql:62-87](file://docker/mysql/init/01-init.sql#L62-L87)
- [01-init.sql:209-239](file://docker/mysql/init/01-init.sql#L209-L239)
- [01-init.sql:177-207](file://docker/mysql/init/01-init.sql#L177-L207)