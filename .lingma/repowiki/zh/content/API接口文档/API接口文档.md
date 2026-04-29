# API接口文档

<cite>
**本文档引用的文件**
- [InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [SecurityUtil.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java)
- [LoginController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java)
- [YcInquiryUserController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java)
- [YcInquiryRoleController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java)
- [YcInquiryCarrierController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java)
- [YcInquiryGoodsController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java)
- [YcInquiryGoodsCategoryController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java)
- [YcInquiryQuoteController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java)
- [YcInquirySheetController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java)
- [YcInquiryBidResultController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java)
- [YcInquiryTransportOrderController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java)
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
本文件为物流询价系统的完整API接口文档，覆盖系统管理、基础数据、业务功能、订单管理等模块。文档统一了响应格式、错误码与异常处理机制，并提供接口调用示例、参数校验规则与权限要求，便于前端与第三方系统集成。

## 项目结构
系统采用Spring Boot工程，统一入口类负责启动与扫描Mapper包；配置文件集中管理服务端口、上下文路径、数据库、Redis、MyBatis-Plus、Knife4j文档、Sa-Token鉴权等；各模块按领域划分，控制器位于web/controller层，应用服务在application/service层，实体与Mapper在domain/infrastructure下。

```mermaid
graph TB
A["启动类<br/>InquirySystemApplication"] --> B["配置中心<br/>application.yml"]
B --> C["Web层控制器<br/>各模块Controller"]
C --> D["应用服务层<br/>I*Service 实现"]
D --> E["数据访问层<br/>Mapper 接口"]
E --> F["数据库<br/>MySQL"]
B --> G["缓存<br/>Redis"]
```

图表来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

章节来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 核心组件
- 统一响应体R<T>：封装code、message、data、success字段，提供成功与失败静态工厂方法。
- 业务异常BizException：继承RuntimeException，支持自定义错误码。
- 安全工具SecurityUtil：基于Sa-Token获取当前用户会话信息（用户ID、租户ID、用户名、真实姓名、承运商ID）。
- 全局异常处理：通过全局异常处理器捕获业务异常与运行时异常，统一返回R.fail(...)。

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)

## 架构总览
系统采用前后端分离架构，后端提供RESTful API，使用Knife4j生成在线文档；鉴权采用Sa-Token，权限控制通过注解@SaCheckPermission进行细粒度授权；数据持久化使用MyBatis-Plus与动态数据源。

```mermaid
graph TB
subgraph "客户端"
FE["前端/第三方系统"]
end
subgraph "网关/反向代理"
NGINX["Nginx(可选)"]
end
subgraph "后端服务"
APP["应用服务<br/>Spring Boot"]
CTRL["控制器层<br/>Controller"]
SVC["应用服务层<br/>Service"]
MAPPER["数据访问层<br/>Mapper"]
DB["MySQL"]
REDIS["Redis"]
end
FE --> NGINX --> APP
APP --> CTRL
CTRL --> SVC
SVC --> MAPPER --> DB
APP --> REDIS
```

图表来源
- [application.yml:5-22](file://inquiry-system-api/src/main/resources/application.yml#L5-L22)
- [application.yml:30-64](file://inquiry-system-api/src/main/resources/application.yml#L30-L64)
- [application.yml:51-61](file://inquiry-system-api/src/main/resources/application.yml#L51-L61)
- [application.yml:85-91](file://inquiry-system-api/src/main/resources/application.yml#L85-L91)
- [application.yml:94-100](file://inquiry-system-api/src/main/resources/application.yml#L94-L100)

## 详细组件分析

### 认证与授权模块（/v1/auth）
- 基础路径：/v1/auth
- 鉴权方式：基于Sa-Token的Token认证，Header中携带Authorization
- 权限注解：@SaCheckPermission用于接口级权限控制

接口清单
- POST /v1/auth/login
  - 功能：账号密码登录
  - 请求体：LoginDTO（用户名、密码）
  - 返回：R<LoginVO>（token、用户名、真实姓名、头像、角色、权限）
  - 权限：无需登录
  - 异常：用户名或密码错误（401），账号被禁用
  - 示例：见“接口调用示例”

- POST /v1/auth/logout
  - 功能：退出登录
  - 返回：R<void>
  - 权限：已登录

- GET /v1/auth/info
  - 功能：获取当前登录用户信息
  - 返回：R<UserInfoVO>（用户基本信息+角色+权限）
  - 权限：已登录

- GET /v1/auth/menus
  - 功能：获取当前用户菜单树
  - 返回：R<List<MenuVO>>
  - 权限：已登录

章节来源
- [LoginController.java:42-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L97)
- [LoginController.java:99-123](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L99-L123)
- [LoginController.java:125-143](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L125-L143)

### 系统管理模块（/v1/system）
- 基础路径：/v1/system

用户管理（/v1/system/user）
- GET /v1/system/user/list
  - 功能：用户列表
  - 参数：current、size、keyword
  - 权限：system:user:list
  - 返回：R<Page<YcInquiryUser>>

- GET /v1/system/user/detail/{id}
  - 功能：用户详情
  - 权限：system:user:list
  - 返回：R<YcInquiryUser>

- POST /v1/system/user/create
  - 功能：新增用户（密码自动加密）
  - 权限：system:user:create
  - 返回：R<void>

- POST /v1/system/user/update
  - 功能：编辑用户（传入新密码则加密更新）
  - 权限：system:user:update
  - 返回：R<void>

- POST /v1/system/user/delete/{id}
  - 功能：删除用户
  - 权限：system:user:delete
  - 返回：R<void>

角色管理（/v1/system/role）
- GET /v1/system/role/list
  - 功能：角色列表
  - 权限：system:role:list
  - 返回：R<List<YcInquiryRole>>

- GET /v1/system/role/detail/{id}
  - 功能：角色详情
  - 权限：system:role:list
  - 返回：R<YcInquiryRole>

- POST /v1/system/role/create
  - 功能：新增角色
  - 权限：system:role:create
  - 返回：R<void>

- POST /v1/system/role/update
  - 功能：编辑角色
  - 权限：system:role:update
  - 返回：R<void>

- POST /v1/system/role/delete/{id}
  - 功能：删除角色
  - 权限：system:role:delete
  - 返回：R<void>

章节来源
- [YcInquiryUserController.java:28-75](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L75)
- [YcInquiryRoleController.java:25-61](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java#L25-L61)

### 基础数据模块（/v1/base）
- 基础路径：/v1/base

承运商管理（/v1/base/carrier）
- GET /v1/base/carrier/list
  - 功能：承运商列表（分页）
  - 参数：current、size、keyword、carrierType、cooperationStatus、rating
  - 权限：base:carrier:list
  - 返回：R<Page>

- GET /v1/base/carrier/detail/{id}
  - 功能：承运商详情（含车辆+线路）
  - 权限：base:carrier:list
  - 返回：R<Map>

- POST /v1/base/carrier/create
  - 功能：新增承运商
  - 权限：base:carrier:create
  - 返回：R<void>

- POST /v1/base/carrier/update
  - 功能：编辑承运商
  - 权限：base:carrier:update
  - 返回：R<void>

- POST /v1/base/carrier/delete/{id}
  - 功能：删除承运商
  - 权限：base:carrier:delete
  - 返回：R<void>
  - 异常：若存在报价记录则禁止删除

货品管理（/v1/base/goods）
- GET /v1/base/goods/list
  - 功能：货品列表（分页）
  - 参数：current、size、keyword、categoryId、isFragile、isLiquid
  - 权限：base:goods:list
  - 返回：R<Page>

- GET /v1/base/goods/detail/{id}
  - 功能：货品详情
  - 权限：base:goods:list
  - 返回：R<YcInquiryGoods>

- POST /v1/base/goods/create
  - 功能：新增货品
  - 权限：base:goods:create
  - 返回：R<void>

- POST /v1/base/goods/update
  - 功能：编辑货品
  - 权限：base:goods:update
  - 返回：R<void>

- POST /v1/base/goods/delete/{id}
  - 功能：删除货品
  - 权限：base:goods:delete
  - 返回：R<void>
  - 异常：若已被询价单引用则禁止删除

货品类别管理（/v1/base/goods-category）
- GET /v1/base/goods-category/list
  - 功能：分类列表（启用且未删除，按sort升序）
  - 权限：base:goods-category:list
  - 返回：R<List<YcInquiryGoodsCategory>>

- GET /v1/base/goods-category/detail/{id}
  - 功能：分类详情
  - 权限：base:goods-category:list
  - 返回：R<YcInquiryGoodsCategory>

- POST /v1/base/goods-category/create
  - 功能：新增分类
  - 权限：base:goods-category:create
  - 返回：R<void>

- POST /v1/base/goods-category/update
  - 功能：编辑分类
  - 权限：base:goods-category:update
  - 返回：R<void>

- POST /v1/base/goods-category/delete/{id}
  - 功能：删除分类
  - 权限：base:goods-category:delete
  - 返回：R<void>

章节来源
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)
- [YcInquiryGoodsController.java:31-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L31-L78)
- [YcInquiryGoodsCategoryController.java:26-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java#L26-L66)

### 业务功能模块（/v1/inquiry）
- 基础路径：/v1/inquiry

运费报价（/v1/inquiry/quote）
- GET /v1/inquiry/quote/my-sheets
  - 功能：我的询价单列表（承运商视角）
  - 权限：inquiry:quote:my-sheets
  - 返回：R<List<Map>>

- POST /v1/inquiry/quote/submit
  - 功能：提交报价
  - 权限：inquiry:quote:submit
  - 返回：R<void>

- POST /v1/inquiry/quote/update
  - 功能：修改报价
  - 权限：inquiry:quote:update
  - 返回：R<void>

- POST /v1/inquiry/quote/withdraw/{id}
  - 功能：撤回报价
  - 权限：inquiry:quote:withdraw
  - 返回：R<void>

运输询价单（/v1/inquiry/sheet）
- GET /v1/inquiry/sheet/list
  - 功能：询价单列表（分页）
  - 参数：current、size、keyword、status
  - 权限：inquiry:sheet:list
  - 返回：R<Page>

- GET /v1/inquiry/sheet/detail/{id}
  - 功能：询价单详情
  - 权限：inquiry:sheet:list
  - 返回：R<YcInquirySheet>

- POST /v1/inquiry/sheet/create
  - 功能：创建询价单
  - 权限：inquiry:sheet:create
  - 返回：R<YcInquirySheet>

- POST /v1/inquiry/sheet/update
  - 功能：编辑询价单
  - 权限：inquiry:sheet:update
  - 返回：R<void>

- POST /v1/inquiry/sheet/delete/{id}
  - 功能：删除询价单
  - 权限：inquiry:sheet:delete
  - 返回：R<void>

- POST /v1/inquiry/sheet/submit/{id}
  - 功能：提交审批
  - 权限：inquiry:sheet:submit
  - 返回：R<void>
  - 异常：非草稿状态不可提交

- POST /v1/inquiry/sheet/approve
  - 功能：审批通过/驳回
  - 权限：inquiry:sheet:approve
  - 参数：sheetId、approveStatus、remark
  - 返回：R<void>

- POST /v1/inquiry/sheet/publish/{id}
  - 功能：发布询价
  - 权限：inquiry:sheet:publish
  - 返回：R<void>

- POST /v1/inquiry/sheet/close/{id}
  - 功能：截止报价
  - 权限：inquiry:sheet:close
  - 返回：R<void>

- POST /v1/inquiry/sheet/abort/{id}
  - 功能：废标
  - 权限：inquiry:sheet:abort
  - 参数：reason（可选）
  - 返回：R<void>

中标管理（/v1/inquiry/bid）
- GET /v1/inquiry/bid/detail/{sheetId}
  - 功能：中标详情
  - 权限：inquiry:bid:detail
  - 返回：R<YcInquiryBidResult>

- POST /v1/inquiry/bid/select
  - 功能：选标
  - 权限：inquiry:bid:select
  - 返回：R<void>

章节来源
- [YcInquiryQuoteController.java:27-57](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L27-L57)
- [YcInquirySheetController.java:27-115](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L27-L115)
- [YcInquiryBidResultController.java:23-37](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L23-L37)

### 订单管理模块（/v1/order/manage）
- 基础路径：/v1/order/manage

运输订单（/v1/order/manage）
- GET /v1/order/manage/list
  - 功能：订单列表（分页）
  - 参数：current、size、keyword、status
  - 权限：order:manage:list
  - 返回：R<Page>

- GET /v1/order/manage/detail/{id}
  - 功能：订单详情
  - 权限：order:manage:list
  - 返回：R<YcInquiryTransportOrder>

- POST /v1/order/manage/create
  - 功能：创建订单
  - 权限：order:manage:create
  - 返回：R<void>

- POST /v1/order/manage/update
  - 功能：编辑订单
  - 权限：order:manage:update
  - 返回：R<void>

- POST /v1/order/manage/delete/{id}
  - 功能：删除订单
  - 权限：order:manage:delete
  - 返回：R<void>

章节来源
- [YcInquiryTransportOrderController.java:24-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L63)

### 统一响应格式与错误码
- 统一响应体R<T>
  - 字段：code（整型）、message（字符串）、data（泛型）、success（布尔）
  - 成功：code=200，message="success"，success=true
  - 失败：code=500，message=错误描述，success=false
- 业务异常BizException
  - 支持自定义错误码，默认500
- 异常处理流程
  - 全局异常处理器捕获BizException与运行时异常，统一包装为R.fail(...)
  - 登录/权限相关异常由鉴权框架处理，返回相应状态

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "控制器"
participant Svc as "应用服务"
participant Mapper as "数据访问"
participant DB as "数据库"
Client->>Ctrl : "HTTP请求"
Ctrl->>Svc : "调用业务逻辑"
Svc->>Mapper : "执行数据操作"
Mapper->>DB : "SQL执行"
DB-->>Mapper : "结果集"
Mapper-->>Svc : "实体/集合"
Svc-->>Ctrl : "业务结果"
Ctrl-->>Client : "R<T>统一响应"
```

图表来源
- [R.java:20-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L20-L43)
- [BizException.java:10-22](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L10-L22)

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)

### 接口调用示例
- 登录
  - 方法：POST
  - URL：/api/v1/auth/login
  - 请求头：Content-Type: application/json
  - 请求体：{"username":"admin","password":"123456"}
  - 响应：R<LoginVO>，包含token与用户信息
- 创建询价单
  - 方法：POST
  - URL：/api/v1/inquiry/sheet/create
  - 请求头：Authorization: Bearer <token>, Content-Type: application/json
  - 请求体：YcInquirySheet对象（字段依据实体定义）
  - 响应：R<YcInquirySheet>

章节来源
- [LoginController.java:45-96](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L45-L96)
- [YcInquirySheetController.java:47-49](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L47-L49)

### 参数验证规则
- 控制器层使用@Valid对请求体进行参数校验
- 分页参数默认值：current=1，size=10
- 关键接口参数校验
  - 登录：用户名、密码必填
  - 询价单提交/审批：sheetId、approveStatus必填
  - 删除承运商/货品：前置检查是否被引用，避免破坏数据完整性

章节来源
- [LoginController.java:45-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L45-L59)
- [YcInquirySheetController.java:84-89](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L84-L89)
- [YcInquiryCarrierController.java:96-103](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L96-L103)
- [YcInquiryGoodsController.java:69-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L69-L77)

### 权限要求
- 使用@SaCheckPermission进行接口级权限控制
- 常见权限标识
  - 系统管理：system:user:list、system:user:create、system:user:update、system:user:delete
  - 角色管理：system:role:list、system:role:create、system:role:update、system:role:delete
  - 基础数据：base:carrier:list、base:carrier:create、base:carrier:update、base:carrier:delete
  - 询价单：inquiry:sheet:list、inquiry:sheet:create、inquiry:sheet:update、inquiry:sheet:delete、inquiry:sheet:submit、inquiry:sheet:approve、inquiry:sheet:publish、inquiry:sheet:close、inquiry:sheet:abort
  - 报价：inquiry:quote:my-sheets、inquiry:quote:submit、inquiry:quote:update、inquiry:quote:withdraw
  - 订单：order:manage:list、order:manage:create、order:manage:update、order:manage:delete
  - 中标：inquiry:bid:detail、inquiry:bid:select

章节来源
- [YcInquiryUserController.java:30-34](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L30-L34)
- [YcInquiryRoleController.java:27-29](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java#L27-L29)
- [YcInquiryCarrierController.java:42-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L42-L48)
- [YcInquiryGoodsController.java:33-40](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L33-L40)
- [YcInquiryGoodsCategoryController.java:28-34](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java#L28-L34)
- [YcInquiryQuoteController.java:29-38](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L29-L38)
- [YcInquirySheetController.java:29-34](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L29-L34)
- [YcInquiryBidResultController.java:25-34](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L25-L34)
- [YcInquiryTransportOrderController.java:26-31](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L26-L31)

## 依赖分析
- 启动类扫描Mapper包：top.yskc.inquiry.modules.**.infrastructure.mapper
- Web层统一前缀：/api/
- 数据源与MyBatis-Plus：动态数据源、驼峰映射、逻辑删除、下划线转驼峰
- 缓存：Redis连接配置
- 文档：Knife4j开启，语言设置为中文
- 鉴权：Sa-Token，Token名称Authorization

```mermaid
graph LR
A["启动类<br/>MapperScan"] --> B["数据源/MyBatis-Plus"]
B --> C["数据库"]
A --> D["Knife4j文档"]
A --> E["Sa-Token鉴权"]
A --> F["Redis缓存"]
```

图表来源
- [InquirySystemApplication.java:13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L13)
- [application.yml:13](file://inquiry-system-api/src/main/resources/application.yml#L13)
- [application.yml:67-83](file://inquiry-system-api/src/main/resources/application.yml#L67-L83)
- [application.yml:51-61](file://inquiry-system-api/src/main/resources/application.yml#L51-L61)
- [application.yml:85-91](file://inquiry-system-api/src/main/resources/application.yml#L85-L91)
- [application.yml:94-100](file://inquiry-system-api/src/main/resources/application.yml#L94-L100)

章节来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 性能考虑
- Undertow线程模型：io-threads=16，worker-threads=400，适合高并发场景
- 压缩：开启gzip压缩，提升小体积JSON响应传输效率
- MyBatis-Plus：合理使用分页插件，避免一次性加载大结果集
- Redis：热点数据缓存，减少数据库压力
- 并发与共享：Sa-Token开启并发与共享，提高多实例下的会话一致性

章节来源
- [application.yml:7-22](file://inquiry-system-api/src/main/resources/application.yml#L7-L22)
- [application.yml:67-83](file://inquiry-system-api/src/main/resources/application.yml#L67-L83)
- [application.yml:51-61](file://inquiry-system-api/src/main/resources/application.yml#L51-L61)
- [application.yml:94-100](file://inquiry-system-api/src/main/resources/application.yml#L94-L100)

## 故障排查指南
- 登录失败
  - 现象：返回401或提示用户名/密码错误
  - 排查：确认用户名是否存在、密码是否正确、账号状态是否正常
- 权限不足
  - 现象：返回失败，提示无权限
  - 排查：确认当前用户角色与权限标识是否具备对应@SaCheckPermission
- 删除失败（承运商/货品）
  - 现象：抛出业务异常，提示已被引用
  - 排查：先清理关联数据（报价/询价单），再执行删除
- 询价单状态异常
  - 现象：提交审批失败
  - 排查：确认询价单状态为草稿（1），否则不可提交

章节来源
- [LoginController.java:49-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L49-L59)
- [YcInquiryCarrierController.java:96-103](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L96-L103)
- [YcInquiryGoodsController.java:69-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L69-L77)
- [YcInquirySheetController.java:72-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L72-L78)

## 结论
本API文档覆盖了物流询价系统的主要功能模块，明确了统一响应格式、错误码与异常处理机制，并提供了权限控制与参数校验规则。建议在集成过程中严格遵循鉴权与权限要求，确保接口调用安全与稳定。

## 附录
- 上下文路径：/api/
- 默认分页：current=1，size=10
- 鉴权头：Authorization: Bearer <token>
- 在线文档：Knife4j（中文）