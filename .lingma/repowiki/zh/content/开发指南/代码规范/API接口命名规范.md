# API接口命名规范

<cite>
**本文档引用的文件**
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [GlobalExceptionHandler.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java)
- [SecurityUtil.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java)
- [YcInquiryUserController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java)
- [YcInquiryGoodsController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java)
- [YcInquiryCarrierController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java)
- [YcInquiryQuoteController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java)
- [YcInquiryTransportOrderController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java)
- [LoginController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
</cite>

## 目录
1. [引言](#引言)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排除指南](#故障排除指南)
9. [结论](#结论)
10. [附录](#附录)

## 引言
本规范旨在统一和标准化本项目的RESTful API设计与实现，确保接口命名、参数传递、响应格式、版本控制、分页与排序、文档生成与测试等方面的一致性与可维护性。通过对现有控制器与通用响应模型的分析，提炼出可落地的命名与行为规范，并提供可视化图示帮助理解。

## 项目结构
后端采用Spring Boot工程，API层位于模块化包结构下，按功能域划分（system、base、inquiry、order），每个模块均包含web/controller、application/service、infrastructure/mapper、domain/entity、web/dto与web/vo等层次。统一通过@RestController暴露HTTP接口，使用Knife4j进行接口文档聚合。

```mermaid
graph TB
subgraph "系统模块(system)"
UC["UserController<br/>/v1/system/user"]
LC["LoginController<br/>/v1/auth"]
end
subgraph "基础模块(base)"
GC["GoodsController<br/>/v1/base/goods"]
CC["CarrierController<br/>/v1/base/carrier"]
end
subgraph "询价模块(inquiry)"
QC["QuoteController<br/>/v1/inquiry/quote"]
end
subgraph "订单模块(order)"
OC["TransportOrderController<br/>/v1/order/manage"]
end
subgraph "通用"
R["统一响应体 R<T>"]
EX["全局异常处理 GlobalExceptionHandler"]
SECU["安全工具 SecurityUtil"]
end
UC --> R
LC --> R
GC --> R
CC --> R
QC --> R
OC --> R
LC --> EX
UC --> EX
GC --> EX
CC --> EX
QC --> EX
OC --> EX
UC --> SECU
LC --> SECU
```

**图表来源**
- [YcInquiryUserController.java:19-76](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L19-L76)
- [LoginController.java:31-181](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L31-L181)
- [YcInquiryGoodsController.java:22-79](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L22-L79)
- [YcInquiryCarrierController.java:29-105](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L29-L105)
- [YcInquiryQuoteController.java:19-58](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L19-L58)
- [YcInquiryTransportOrderController.java:16-64](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L16-L64)
- [R.java:10-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L10-L44)
- [GlobalExceptionHandler.java:16-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L16-L66)
- [SecurityUtil.java:8-68](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L8-L68)

**章节来源**
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 核心组件
- 统一响应体R<T>：定义了统一的成功/失败响应结构，包含状态码、消息、数据与成功标记字段，提供ok()/fail()静态工厂方法，便于控制器直接返回。
- 业务异常BizException：封装业务异常码与消息，配合全局异常处理器转换为统一响应。
- 全局异常处理器GlobalExceptionHandler：集中处理未登录、无权限、业务异常、运行时异常与兜底异常，保证对外响应一致。
- 安全工具SecurityUtil：提供当前用户、租户、用户名、真实名与承运商ID的获取能力，供控制器与服务层使用。

**章节来源**
- [R.java:10-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L10-L44)
- [BizException.java:6-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L6-L23)
- [GlobalExceptionHandler.java:16-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L16-L66)
- [SecurityUtil.java:8-68](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L8-L68)

## 架构总览
以下序列图展示了典型API调用链路：客户端请求经控制器处理，调用服务层，最终返回统一响应体；异常通过全局处理器转换为标准错误响应。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "控制器"
participant Svc as "服务层"
participant Resp as "统一响应体 R<T>"
participant Ex as "全局异常处理器"
Client->>Ctrl : "HTTP 请求"
Ctrl->>Svc : "调用业务逻辑"
Svc-->>Ctrl : "返回数据/抛出异常"
alt 正常返回
Ctrl->>Resp : "R.ok(data)"
Resp-->>Client : "统一成功响应"
else 业务异常
Ctrl->>Ex : "抛出 BizException"
Ex-->>Client : "统一错误响应"
end
```

**图表来源**
- [YcInquiryUserController.java:28-75](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L75)
- [R.java:20-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L20-L43)
- [GlobalExceptionHandler.java:43-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L43-L65)

## 详细组件分析

### 控制器类命名规范
- 命名规则：采用“领域实体 + Controller”形式，如UserController、GoodsController、CarrierController、QuoteController、TransportOrderController。
- 包路径：按模块划分，例如system/base/inquiry/order/web/controller。
- 版本前缀：统一使用@RequestMapping("/v1/{module}/{resource}")，体现版本控制与模块化。

示例参考：
- 用户管理控制器：[YcInquiryUserController.java:19-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L19-L23)
- 货品管理控制器：[YcInquiryGoodsController.java:22-26](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L22-L26)
- 承运商管理控制器：[YcInquiryCarrierController.java:29-33](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L29-L33)
- 运费报价控制器：[YcInquiryQuoteController.java:19-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L19-L23)
- 运输订单控制器：[YcInquiryTransportOrderController.java:16-20](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L16-L20)

**章节来源**
- [YcInquiryUserController.java:19-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L19-L23)
- [YcInquiryGoodsController.java:22-26](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L22-L26)
- [YcInquiryCarrierController.java:29-33](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L29-L33)
- [YcInquiryQuoteController.java:19-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L19-L23)
- [YcInquiryTransportOrderController.java:16-20](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L16-L20)

### 控制器方法命名规范
- 列表查询：list{Resource}s 或 {Resource}List，如listUsers、listGoods、listCarriers。
- 详情查询：get{Resource}ById、{Resource}Detail，如getUserById、getGoodsDetail。
- 创建：create{Resource}、add{Resource}，如createUser、createGoods。
- 更新：update{Resource}、modify{Resource}，如updateUser、updateGoods。
- 删除：delete{Resource}、remove{Resource}，如deleteUserById、removeGoods。

以上命名与实际控制器方法保持一致：
- 用户管理：list/detail/create/update/delete
- 货品管理：list/detail/create/update/delete
- 承运商管理：list/detail/create/update/delete
- 报价管理：mySheets/submit/update/withdraw
- 订单管理：list/detail/create/update/delete

**章节来源**
- [YcInquiryUserController.java:28-75](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L75)
- [YcInquiryGoodsController.java:31-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L31-L78)
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)
- [YcInquiryQuoteController.java:27-57](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L27-L57)
- [YcInquiryTransportOrderController.java:24-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L63)

### URL路径命名规范
- 版本控制：统一以/v1开头，后续按模块/resource组织，如/v1/system/user、/v1/base/goods、/v1/order/manage。
- 资源命名：使用名词复数形式表示集合资源，单个资源使用/{id}路径段。
- 层级结构：清晰表达父子关系，如/v1/base/carrier/{id}包含车辆与线路列表。

示例参考：
- 用户管理：/v1/system/user/{子路径}
- 货品管理：/v1/base/goods/{子路径}
- 承运商管理：/v1/base/carrier/{子路径}
- 报价管理：/v1/inquiry/quote/{子路径}
- 订单管理：/v1/order/manage/{子路径}

**章节来源**
- [YcInquiryUserController.java:20-20](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L20-L20)
- [YcInquiryGoodsController.java:23-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L23-L23)
- [YcInquiryCarrierController.java:30-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L30-L30)
- [YcInquiryQuoteController.java:20-20](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L20-L20)
- [YcInquiryTransportOrderController.java:17-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L17-L17)

### HTTP方法使用规范
- GET：用于获取列表与详情，支持分页与筛选参数。
- POST：用于创建、更新、提交、撤回等操作，请求体携带数据。
- DELETE：用于删除资源，通常结合路径参数{id}。

示例参考：
- GET：/v1/system/user/list、/v1/base/goods/detail/{id}
- POST：/v1/system/user/create、/v1/base/goods/update、/v1/inquiry/quote/submit
- DELETE：/v1/system/user/delete/{id}

**章节来源**
- [YcInquiryUserController.java:28-75](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L75)
- [YcInquiryGoodsController.java:31-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L31-L78)
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)
- [YcInquiryQuoteController.java:27-57](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L27-L57)
- [YcInquiryTransportOrderController.java:24-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L63)

### 参数传递规范
- 路径参数：使用/{id}形式传递主键，如delete/{id}。
- 查询参数：用于分页与筛选，如current、size、keyword、categoryId等，建议提供默认值与必填约束。
- 请求体参数：用于创建/更新/提交等写操作，使用@RequestBody接收对象。

示例参考：
- 分页与筛选：list(current=1, size=10, keyword, categoryId, cooperationStatus, status等)
- 路径参数：detail/{id}、delete/{id}
- 请求体：create/update/submit等

**章节来源**
- [YcInquiryUserController.java:31-34](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L31-L34)
- [YcInquiryGoodsController.java:34-39](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L34-L39)
- [YcInquiryCarrierController.java:43-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L43-L48)
- [YcInquiryTransportOrderController.java:27-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L27-L30)

### 统一响应格式标准
- 成功响应：包含code=200、message="success"、data（可为空）、success=true。
- 失败响应：包含code（业务码或默认500）、message（错误信息）、success=false。
- 统一入口：R.ok(data)/R.ok()/R.fail(code,message)/R.fail(message)。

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
```

**图表来源**
- [R.java:11-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L11-L43)

**章节来源**
- [R.java:20-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L20-L43)

### 错误响应与异常处理
- 未登录/会话过期：返回401，message提示重新登录。
- 无权限访问：返回403，message提示无权访问。
- 业务异常：捕获BizException，返回对应code与message。
- 运行时异常与兜底异常：记录日志并返回统一错误信息。

```mermaid
flowchart TD
Start(["异常发生"]) --> CheckType{"异常类型"}
CheckType --> |未登录| Unauthorized["返回401<br/>R.fail(401, '未登录...')"]
CheckType --> |无权限| Forbidden["返回403<br/>R.fail(403, '无权访问')"]
CheckType --> |业务异常| BizErr["返回BizException.code/message"]
CheckType --> |运行时异常| RuntimeErr["记录日志并返回R.fail(message)"]
CheckType --> |其他异常| SysErr["记录日志并返回R.fail('系统异常...')"]
Unauthorized --> End(["结束"])
Forbidden --> End
BizErr --> End
RuntimeErr --> End
SysErr --> End
```

**图表来源**
- [GlobalExceptionHandler.java:23-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L23-L65)
- [BizException.java:6-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L6-L23)

**章节来源**
- [GlobalExceptionHandler.java:16-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L16-L66)
- [BizException.java:6-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L6-L23)

### API版本控制策略
- 版本号：/v1，未来扩展时采用/v2等递增策略。
- 域名/路径：/api/v1/{module}/{resource}，context-path为/api/，便于反向代理与多版本共存。
- 升级策略：保持向后兼容或通过新版本提供迁移方案。

**章节来源**
- [application.yml:13-13](file://inquiry-system-api/src/main/resources/application.yml#L13-L13)

### 分页参数规范
- 默认current=1、size=10，支持keyword等筛选条件。
- 建议对size设置上限，防止过大请求影响性能。
- 返回数据应包含总数与页码信息（由服务层提供）。

**章节来源**
- [YcInquiryUserController.java:31-34](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L31-L34)
- [YcInquiryGoodsController.java:34-39](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L34-L39)
- [YcInquiryCarrierController.java:43-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L43-L48)
- [YcInquiryTransportOrderController.java:27-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L27-L30)

### 排序参数规范
- 建议提供sort字段（如created_time:desc）与pageable支持。
- 若前端需要自定义排序，可在服务层映射为SQL ORDER BY。

（本节为通用规范建议，不直接分析具体文件）

### API文档生成规范
- 使用Knife4j进行接口文档聚合，语言设置为zh-CN。
- 控制器使用@Api与@ApiOperation标注模块与接口说明。
- 建议为每个接口提供请求/响应示例与权限标识。

**章节来源**
- [application.yml:86-91](file://inquiry-system-api/src/main/resources/application.yml#L86-L91)
- [YcInquiryUserController.java:22-22](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L22-L22)
- [YcInquiryGoodsController.java:25-25](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L25-L25)

### 接口测试规范
- 单元测试：针对控制器方法进行Mock与断言，覆盖正常与异常分支。
- 集成测试：验证完整调用链路，包括鉴权、权限校验、数据库交互与统一响应。
- 文档驱动：基于Knife4j文档编写自动化测试脚本，确保接口一致性。

（本节为通用规范建议，不直接分析具体文件）

## 依赖分析
控制器之间的依赖关系主要体现在模块内协作与跨模块引用（如报价引用承运商、货品被询价单引用等），但API层仍保持清晰的职责边界。

```mermaid
graph LR
UC["UserController"] --> R["R<T>"]
GC["GoodsController"] --> R
CC["CarrierController"] --> R
QC["QuoteController"] --> R
OC["TransportOrderController"] --> R
LC["LoginController"] --> R
LC --> EX["GlobalExceptionHandler"]
UC --> EX
GC --> EX
CC --> EX
QC --> EX
OC --> EX
UC --> SECU["SecurityUtil"]
LC --> SECU
```

**图表来源**
- [YcInquiryUserController.java:10-14](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L10-L14)
- [YcInquiryGoodsController.java:9-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L9-L17)
- [YcInquiryCarrierController.java:11-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L11-L19)
- [YcInquiryQuoteController.java:8-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L8-L11)
- [YcInquiryTransportOrderController.java:9-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L9-L11)
- [LoginController.java:12-21](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L12-L21)
- [R.java:11-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L11-L18)
- [GlobalExceptionHandler.java:17-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L17-L11)
- [SecurityUtil.java:8-68](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L8-L68)

**章节来源**
- [YcInquiryUserController.java:10-14](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L10-L14)
- [YcInquiryGoodsController.java:9-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L9-L17)
- [YcInquiryCarrierController.java:11-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L11-L19)
- [YcInquiryQuoteController.java:8-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L8-L11)
- [YcInquiryTransportOrderController.java:9-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L9-L11)
- [LoginController.java:12-21](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L12-L21)
- [R.java:11-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L11-L18)
- [GlobalExceptionHandler.java:17-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L17-L11)
- [SecurityUtil.java:8-68](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L8-L68)

## 性能考虑
- 分页大小限制：建议在控制器或服务层对size设置上限，避免超大分页导致数据库压力。
- 缓存策略：对高频只读数据（如字典、基础配置）引入Redis缓存。
- 并发与线程：根据配置合理设置IO线程与工作线程，保障高并发下的稳定性。

（本节为通用指导，不直接分析具体文件）

## 故障排除指南
- 401未登录：检查Authorization头与会话是否过期，必要时重新登录。
- 403无权限：确认用户角色与权限点是否具备相应操作权限。
- 业务异常：查看BizException抛出的具体错误码与消息，定位业务规则触发点。
- 系统异常：查看全局异常日志，定位异常堆栈并修复。

**章节来源**
- [GlobalExceptionHandler.java:23-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L23-L65)
- [BizException.java:6-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L6-L23)

## 结论
本规范基于现有控制器与通用响应模型总结而来，明确了RESTful API的命名、参数、响应与异常处理标准，并提供了版本控制、分页与排序的实践建议。建议在后续开发中严格遵循，确保接口一致性与可维护性。

## 附录
- 安全工具使用：通过SecurityUtil获取当前用户、租户、用户名、真实名与承运商ID，便于在控制器中进行上下文判断与权限校验。

**章节来源**
- [SecurityUtil.java:13-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L13-L67)