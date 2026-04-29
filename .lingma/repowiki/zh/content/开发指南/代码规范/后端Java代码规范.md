# 后端Java代码规范

<cite>
**本文引用的文件**
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [OperationLog.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/annotation/OperationLog.java)
- [SecurityUtil.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java)
- [GlobalExceptionHandler.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java)
- [JacksonConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java)
- [MybatisPlusConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java)
- [InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [YcInquiryCarrierController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java)
- [IYcInquiryCarrierService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java)
- [YcInquiryCarrier.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java)
- [YcInquiryCarrierMapper.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/infrastructure/mapper/YcInquiryCarrierMapper.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [pom.xml](file://inquiry-system-api/pom.xml)
- [DEVELOPMENT.md](file://DEVELOPMENT.md)
</cite>

## 目录
1. [引言](#引言)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [组件详解](#组件详解)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可维护性](#性能与可维护性)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 引言
本规范面向后端Java团队，基于现有代码库提炼出统一的命名、注释、分层职责、接口设计、异常与响应、配置与工具链等标准，旨在提升代码一致性、可读性与可维护性。规范内容均以仓库中的实际文件为依据，避免主观臆断。

## 项目结构
项目采用多模块与按功能域分层的组织方式：
- 模块划分：后端API模块为 inquiry-system-api，前端工程为 inquiry-system-web。
- 包结构按领域分层：modules/<module>/application（应用层）、modules/<module>/domain（领域模型）、modules/<module>/infrastructure（基础设施/数据访问）、modules/<module>/web（表现层/控制器）。
- 配置与通用能力：common（通用响应体、异常、工具）、config（全局异常、JSON序列化、MyBatis-Plus、安全配置）。

```mermaid
graph TB
subgraph "API模块"
A["common<br/>通用响应体/异常/注解/工具"]
B["config<br/>全局异常/JSON/MyBatis-Plus/安全配置"]
C["modules<br/>按功能域分层"]
D["web/controller<br/>HTTP入口"]
E["application/service<br/>业务服务接口与实现"]
F["domain/entity<br/>领域模型"]
G["infrastructure/mapper<br/>数据访问"]
end
A --> B
B --> C
C --> D
C --> E
C --> F
C --> G
```

图表来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

章节来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 核心组件
- 统一响应体 R<T>：所有HTTP接口统一返回 R<T>，包含code、message、data、success四个字段；提供成功与失败静态工厂方法。
- 业务异常 BizException：继承RuntimeException，支持自定义错误码与消息。
- 全局异常处理器 GlobalExceptionHandler：集中处理鉴权、业务、运行时与兜底异常，统一返回 R<T>。
- JSON序列化配置 JacksonConfig：Long/BigInteger序列化为字符串、时间格式化、忽略未知字段、禁用时间戳输出。
- MyBatis-Plus配置 MybatisPlusConfig：分页插件、自动填充（创建/更新时间与用户）。
- 安全工具 SecurityUtil：从会话中提取当前用户上下文信息。
- 操作日志注解 OperationLog：标注在Controller方法上，自动记录操作日志。

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)
- [JacksonConfig.java:1-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L1-L43)
- [MybatisPlusConfig.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L1-L63)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [OperationLog.java:1-36](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/annotation/OperationLog.java#L1-L36)

## 架构总览
后端遵循经典的分层架构：Web层（Controller）负责HTTP请求与参数校验；Service层承载业务逻辑；Mapper层封装数据访问；Entity层定义数据模型。统一通过R<T>返回结果，异常由全局处理器拦截并标准化输出。

```mermaid
graph TB
Client["客户端"] --> Ctrl["Controller"]
Ctrl --> Svc["Service"]
Svc --> Mapper["Mapper"]
Mapper --> DB["数据库"]
Ctrl --> Resp["R<T> 响应体"]
Svc --> Resp
Mapper --> Resp
Ctrl -.-> Ex["全局异常处理器"]
Svc -.-> Ex
Mapper -.-> Ex
```

图表来源
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)
- [IYcInquiryCarrierService.java:1-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java#L1-L18)
- [YcInquiryCarrierMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/infrastructure/mapper/YcInquiryCarrierMapper.java#L1-L13)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)

## 组件详解

### 命名规范
- 类命名
  - Entity：使用驼峰命名，如 YcInquiryCarrier。
  - Controller：使用“领域名词 + Controller”结尾，如 YcInquiryCarrierController。
  - Service接口：使用“I + 领域 + Service”形式，如 IYcInquiryCarrierService；实现类使用“...ServiceImpl”。
  - Mapper：使用“...Mapper”结尾，如 YcInquiryCarrierMapper。
- 方法命名
  - Service方法：使用动词短语表达业务动作，如 pageList、save、removeById。
  - Controller方法：使用RESTful风格路径与动词，如 GET /list、POST /create、POST /update、DELETE /delete/{id}。
- 包结构
  - 按模块分层组织：modules/<module>/web/controller、application/service、domain/entity、infrastructure/mapper。

章节来源
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)
- [IYcInquiryCarrierService.java:1-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java#L1-L18)
- [YcInquiryCarrier.java:1-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L1-L97)
- [YcInquiryCarrierMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/infrastructure/mapper/YcInquiryCarrierMapper.java#L1-L13)

### 注释标准
- 类注释：类顶部使用Javadoc，简述职责与用途。
- 字段注释：使用 @ApiModelProperty 或对应注解说明字段含义与约束。
- 方法注释：对公共方法补充简要说明；Controller方法使用 @ApiOperation 描述接口行为。
- 注解：使用 @Api、@ApiOperation、@ApiModel 等完善接口文档元信息。

章节来源
- [YcInquiryCarrier.java:1-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L1-L97)
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)

### 分层职责
- Web层（Controller）
  - 处理HTTP请求、参数绑定与校验、权限控制（@SaCheckPermission）、调用Service并返回R<T>。
  - 示例：YcInquiryCarrierController 提供列表、详情、新增、编辑、删除等REST接口。
- 应用层（Service）
  - 封装业务规则与流程；继承IService扩展分页查询等能力。
  - 示例：IYcInquiryCarrierService 定义分页查询方法。
- 领域层（Entity）
  - 定义数据模型与字段约束，配合MyBatis-Plus注解映射数据库。
  - 示例：YcInquiryCarrier 定义字段与注解。
- 基础设施（Mapper）
  - 继承BaseMapper，提供基础CRUD能力。
  - 示例：YcInquiryCarrierMapper 继承BaseMapper。
- 配置与通用能力
  - 全局异常、JSON序列化、MyBatis-Plus自动填充、安全工具、操作日志注解。

章节来源
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)
- [IYcInquiryCarrierService.java:1-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java#L1-L18)
- [YcInquiryCarrier.java:1-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L1-L97)
- [YcInquiryCarrierMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/infrastructure/mapper/YcInquiryCarrierMapper.java#L1-L13)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)
- [JacksonConfig.java:1-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L1-L43)
- [MybatisPlusConfig.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L1-L63)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [OperationLog.java:1-36](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/annotation/OperationLog.java#L1-L36)

### API接口命名与参数传递规范
- 路径与动词
  - 列表：GET /v1/{module}/{resource}/list
  - 详情：GET /v1/{module}/{resource}/detail/{id}
  - 新增：POST /v1/{module}/{resource}/create
  - 更新：POST /v1/{module}/{resource}/update
  - 删除：POST /v1/{module}/{resource}/delete/{id}
- 参数传递
  - 分页参数：current、size（默认值参考现有实现）
  - 查询条件：keyword、carrierType、cooperationStatus、rating 等按需传入
  - 路径参数：@PathVariable Long id
  - 请求体：@RequestBody 实体对象
- 返回值格式
  - 统一使用 R<T>，成功时设置 success=true，失败时设置 success=false 并携带错误码与消息。

章节来源
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)

### 异常与日志
- 业务异常 BizException：抛出时由全局异常处理器捕获并返回 R.fail(code, message)。
- 全局异常处理器：处理未登录、无权限、业务异常、运行时异常与兜底异常，统一返回 R<T>。
- 操作日志注解 OperationLog：标注在Controller方法上，自动记录日志到系统表，支持开关记录参数与响应。

章节来源
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)
- [OperationLog.java:1-36](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/annotation/OperationLog.java#L1-L36)

### 数据模型与自动填充
- 字段映射：@TableName、@TableId、@ApiModelProperty 等注解定义表结构与字段说明。
- 自动填充：MyBatis-Plus MetaObjectHandler 在插入/更新时自动填充 createTime、updateTime、createUser、updateUser、status、isDeleted 等字段。

章节来源
- [YcInquiryCarrier.java:1-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L1-L97)
- [MybatisPlusConfig.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L1-L63)

### 安全与上下文
- 安全工具 SecurityUtil：从会话中获取当前用户ID、租户ID、用户名、真实姓名、关联承运商ID等。
- 权限控制：Controller方法使用 @SaCheckPermission 进行权限校验。

章节来源
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)

### 统一响应体与序列化
- 统一响应体 R<T>：提供 ok(data)、ok()、fail(code, message)、fail(message) 等静态方法。
- JSON序列化：Long/BigInteger序列化为字符串、时间格式 yyyy-MM-dd HH:mm:ss、忽略未知字段、禁用时间戳输出。

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [JacksonConfig.java:1-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L1-L43)

### 控制器调用链时序
```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "YcInquiryCarrierController"
participant Svc as "IYcInquiryCarrierService"
participant Mapper as "YcInquiryCarrierMapper"
participant DB as "数据库"
Client->>Ctrl : "GET /v1/base/carrier/detail/{id}"
Ctrl->>Svc : "getById(id)"
Svc->>Mapper : "selectById(id)"
Mapper->>DB : "查询"
DB-->>Mapper : "返回记录"
Mapper-->>Svc : "返回实体"
Svc-->>Ctrl : "返回实体"
Ctrl-->>Client : "R<T>.ok(result)"
```

图表来源
- [YcInquiryCarrierController.java:52-74](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L52-L74)
- [IYcInquiryCarrierService.java:1-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java#L1-L18)
- [YcInquiryCarrierMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/infrastructure/mapper/YcInquiryCarrierMapper.java#L1-L13)

## 依赖关系分析
- 启动类与扫描：InquirySystemApplication 使用 @MapperScan 扫描各模块mapper包。
- 配置类：GlobalExceptionHandler、JacksonConfig、MybatisPlusConfig、Sa-Token配置等。
- 依赖管理：pom.xml中引入Spring Boot、MyBatis-Plus、Sa-Token、Knife4j、Hutool、Druid、动态数据源等。

```mermaid
graph LR
App["InquirySystemApplication"] --> MP["MyBatis-Plus 配置"]
App --> GH["全局异常处理器"]
App --> JC["Jackson 配置"]
App --> ST["Sa-Token 配置"]
App --> CFG["其他配置"]
```

图表来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)
- [JacksonConfig.java:1-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L1-L43)
- [MybatisPlusConfig.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L1-L63)
- [pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)

章节来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)

## 性能与可维护性
- 性能特性
  - Undertow线程池与缓冲配置、Gzip压缩、MyBatis-Plus分页插件、Druid连接池参数。
  - JSON序列化策略避免精度丢失与时间戳输出。
- 可维护性
  - 统一响应体与异常处理降低重复代码。
  - 自动填充减少样板代码，保证数据一致性。
  - RESTful命名与权限注解提升接口可读性与安全性。

章节来源
- [application.yml:5-117](file://inquiry-system-api/src/main/resources/application.yml#L5-L117)
- [JacksonConfig.java:1-43](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/JacksonConfig.java#L1-L43)
- [MybatisPlusConfig.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/MybatisPlusConfig.java#L1-L63)
- [GlobalExceptionHandler.java:1-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/GlobalExceptionHandler.java#L1-L67)

## 故障排查指南
- 启动与端口
  - 确认端口未被占用；开发环境可通过Docker Compose启动基础设施与服务。
- 数据库连接
  - 检查容器状态与端口映射；核对application.yml中的数据源配置。
- Maven构建
  - 使用Docker中的maven容器进行构建与测试，避免本地环境差异。
- 前端联调
  - 通过Nginx代理访问前后端联调，注意跨域与路由配置。

章节来源
- [DEVELOPMENT.md:1-182](file://DEVELOPMENT.md#L1-L182)
- [application.yml:30-64](file://inquiry-system-api/src/main/resources/application.yml#L30-L64)

## 结论
本规范总结了项目现有的命名、分层、接口、异常与响应、序列化、自动填充、安全与日志等最佳实践，建议在新功能开发与重构中严格遵循，以保持代码风格一致、提升可维护性与协作效率。

## 附录

### 代码格式化与工具链
- 代码格式化：建议采用Google Java Style风格，结合IDE自动格式化与提交前检查。
- Git提交信息：建议采用“类型(scope): 描述”的格式，如 feat(controller): 新增承运商管理接口。
- 代码审查：建议在PR中至少包含“命名规范、分层职责、异常处理、返回值格式、注释完整性”等维度的审查要点。

### 关键流程图：删除接口校验与返回
```mermaid
flowchart TD
Start(["进入删除接口"]) --> CheckQuote["查询是否存在报价记录"]
CheckQuote --> HasQuote{"存在报价记录？"}
HasQuote --> |是| ThrowBiz["抛出业务异常 BizException"]
HasQuote --> |否| Remove["调用Service删除"]
ThrowBiz --> FailResp["返回 R.fail(...)"]
Remove --> OkResp["返回 R.ok()"]
FailResp --> End(["结束"])
OkResp --> End
```

图表来源
- [YcInquiryCarrierController.java:92-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L92-L104)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)