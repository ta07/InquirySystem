# API模块管理

<cite>
**本文引用的文件**
- [InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [pom.xml](file://inquiry-system-api/pom.xml)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [SecurityUtil.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java)
- [SaTokenConfig.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java)
- [LoginController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java)
- [YcInquiryUserController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java)
- [YcInquiryGoodsController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java)
- [YcInquiryCarrierController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java)
- [YcInquiryQuoteController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java)
- [YcInquiryCompareController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java)
- [YcInquiryTransportOrderController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java)
- [LoginDTO.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/dto/LoginDTO.java)
</cite>

## 目录
1. [引言](#引言)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 引言
本文件面向API模块管理与设计，系统性阐述后端API的模块化组织方式、接口命名规范、认证与权限控制、版本管理策略、兼容性与废弃接口迁移方案，并结合现有代码实现给出接口文档生成、Mock数据维护与接口测试自动化的建议路径。目标是帮助开发者快速理解并高效扩展系统API。

## 项目结构
系统采用标准Spring Boot工程，API模块按领域分层组织：
- modules 下按领域划分：system（系统管理）、base（基础数据）、inquiry（询价报价）、order（订单管理）
- 控制器位于各模块的 web/controller 层，统一使用 v1 版本前缀
- 响应体统一封装，异常集中处理，权限通过 Sa-Token 拦截器全局校验

```mermaid
graph TB
A["应用入口<br/>InquirySystemApplication"] --> B["Web层<br/>modules/*/web/controller"]
B --> C["服务层<br/>modules/*/application/service"]
C --> D["持久层<br/>modules/*/infrastructure/mapper"]
D --> E["数据库"]
A --> F["配置<br/>application.yml"]
A --> G["依赖<br/>pom.xml"]
```

图表来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)
- [pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)

章节来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)
- [pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)

## 核心组件
- 统一响应体与异常
  - 统一响应体封装了状态码、消息、数据与成功标记，便于前端统一处理
  - 业务异常类支持自定义错误码，便于区分不同业务场景
- 安全与权限
  - 使用 Sa-Token 进行会话与权限校验，拦截器对 /v1/** 接口进行登录校验
  - 提供安全工具类用于在业务中获取当前用户、租户、承运商等上下文信息
- 配置与启动
  - 启动类启用异步与 MyBatis Mapper 扫描，配置 Knife4j 文档、Redis、动态数据源等

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [SecurityUtil.java:1-69](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L1-L69)
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)

## 架构总览
系统采用前后端分离，后端以REST风格API为主，版本前缀统一为 /v1，权限通过注解与拦截器双重保障；数据库访问通过 MyBatis-Plus 实现，Knife4j 提供在线接口文档。

```mermaid
graph TB
subgraph "客户端"
FE["前端应用"]
end
subgraph "网关/反向代理"
NGINX["Nginx"]
end
subgraph "后端"
APP["Spring Boot 应用"]
CTRL["控制器层<br/>/v1/*"]
SVC["服务层"]
MAPPER["Mapper 层"]
DB["MySQL + Redis"]
end
FE --> NGINX --> APP
APP --> CTRL --> SVC --> MAPPER --> DB
APP --> DB
```

图表来源
- [application.yml:5-22](file://inquiry-system-api/src/main/resources/application.yml#L5-L22)
- [pom.xml:42-148](file://inquiry-system-api/pom.xml#L42-L148)
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)

## 详细组件分析

### 认证模块（/v1/auth）
- 接口组织
  - /v1/auth/login：账号密码登录，返回令牌与用户基本信息
  - /v1/auth/logout：退出登录
  - /v1/auth/info：获取当前登录用户信息
  - /v1/auth/menus：根据角色构建菜单树
- 权限与安全
  - 登录成功写入 Sa-Token 会话，缓存角色与权限
  - 拦截器对 /v1/** 接口进行登录校验，认证相关接口除外
- DTO
  - LoginDTO：包含用户名与密码字段，参数校验

```mermaid
sequenceDiagram
participant C as "客户端"
participant L as "LoginController"
participant U as "IYcInquiryUserService"
participant S as "Sa-Token"
C->>L : POST /v1/auth/login
L->>U : 根据用户名查询用户
U-->>L : 返回用户信息
L->>L : 校验密码
L->>S : 登录并生成令牌
L-->>C : 返回令牌与用户信息
```

图表来源
- [LoginController.java:42-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L42-L97)
- [SaTokenConfig.java:21-35](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L21-L35)
- [LoginDTO.java:1-22](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/dto/LoginDTO.java#L1-L22)

章节来源
- [LoginController.java:1-182](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/LoginController.java#L1-L182)
- [SaTokenConfig.java:1-48](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L1-L48)
- [LoginDTO.java:1-22](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/dto/LoginDTO.java#L1-L22)

### 用户管理模块（/v1/system/user）
- 接口组织
  - GET /v1/system/user/list：分页查询用户列表
  - GET /v1/system/user/detail/{id}：获取用户详情
  - POST /v1/system/user/create：新增用户（密码加密存储）
  - POST /v1/system/user/update：编辑用户（可选更新密码）
  - POST /v1/system/user/delete/{id}：删除用户
- 权限控制
  - 使用 @SaCheckPermission 注解控制具体操作权限
- 数据模型
  - 基于 YcInquiryUser 实体，分页使用 MyBatis-Plus Page

```mermaid
flowchart TD
Start(["进入 /v1/system/user/create"]) --> Hash["对密码进行BCrypt加密"]
Hash --> Save["调用服务层保存用户"]
Save --> Ok["返回统一响应体"]
Ok --> End(["结束"])
```

图表来源
- [YcInquiryUserController.java:44-52](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L44-L52)

章节来源
- [YcInquiryUserController.java:1-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L1-L77)

### 货品管理模块（/v1/base/goods）
- 接口组织
  - GET /v1/base/goods/list：分页查询货品，支持关键词、分类、易碎/液体筛选
  - GET /v1/base/goods/detail/{id}：货品详情
  - POST /v1/base/goods/create：新增货品
  - POST /v1/base/goods/update：编辑货品
  - POST /v1/base/goods/delete/{id}：删除货品（若被询价单引用则拒绝删除）
- 业务约束
  - 删除前检查是否被询价单明细引用，避免破坏数据完整性

```mermaid
flowchart TD
Enter(["进入 /v1/base/goods/delete/{id}"]) --> Query["查询是否存在引用记录"]
Query --> HasRef{"存在引用？"}
HasRef -- 是 --> Block["抛出业务异常：禁止删除"]
HasRef -- 否 --> Remove["执行删除"]
Block --> End(["结束"])
Remove --> End
```

图表来源
- [YcInquiryGoodsController.java:66-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L66-L78)

章节来源
- [YcInquiryGoodsController.java:1-80](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L1-L80)

### 承运商管理模块（/v1/base/carrier）
- 接口组织
  - GET /v1/base/carrier/list：分页查询承运商，支持类型、合作状态、评分筛选
  - GET /v1/base/carrier/detail/{id}：返回承运商及关联车辆与线路
  - POST /v1/base/carrier/create：新增承运商
  - POST /v1/base/carrier/update：编辑承运商
  - POST /v1/base/carrier/delete/{id}：删除承运商（若有报价记录则拒绝删除）
- 业务约束
  - 删除前检查是否存在报价记录，避免破坏历史数据

章节来源
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)

### 询价报价模块（/v1/inquiry/quote）
- 接口组织
  - GET /v1/inquiry/quote/my-sheets：承运商视角的我的询价单列表
  - POST /v1/inquiry/quote/submit：提交报价
  - POST /v1/inquiry/quote/update：修改报价
  - POST /v1/inquiry/quote/withdraw/{id}：撤回报价
- 上下文
  - 通过 SecurityUtil 获取当前承运商ID，确保报价归属正确

章节来源
- [YcInquiryQuoteController.java:1-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L1-L59)
- [SecurityUtil.java:57-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/SecurityUtil.java#L57-L67)

### 比价分析模块（/v1/inquiry/compare）
- 接口组织
  - GET /v1/inquiry/compare/{sheetId}：返回某询价单下的报价比价数据与统计摘要
- 处理逻辑
  - 查询已确认报价并按总价升序排序
  - 批量加载承运商信息，避免 N+1
  - 计算最低/最高/平均价与报价数量等汇总指标

```mermaid
flowchart TD
Start(["GET /v1/inquiry/compare/{sheetId}"]) --> LoadSheet["加载询价单"]
LoadSheet --> CheckSheet{"询价单存在？"}
CheckSheet -- 否 --> Fail["返回失败响应"]
CheckSheet -- 是 --> LoadQuotes["查询已确认报价并按总价升序"]
LoadQuotes --> BatchLoadCarriers["批量加载承运商信息"]
BatchLoadCarriers --> BuildList["组装报价列表与基础信息"]
BuildList --> CalcStats["计算最低/最高/平均价与数量"]
CalcStats --> Ok["返回结果与统计摘要"]
Fail --> End(["结束"])
Ok --> End
```

图表来源
- [YcInquiryCompareController.java:43-115](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java#L43-L115)

章节来源
- [YcInquiryCompareController.java:1-117](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java#L1-L117)

### 订单管理模块（/v1/order/manage）
- 接口组织
  - GET /v1/order/manage/list：分页查询运输订单，支持关键词与状态筛选
  - GET /v1/order/manage/detail/{id}：订单详情
  - POST /v1/order/manage/create：创建订单
  - POST /v1/order/manage/update：编辑订单
  - POST /v1/order/manage/delete/{id}：删除订单
- 权限控制
  - 使用 @SaCheckPermission 注解控制具体操作权限

章节来源
- [YcInquiryTransportOrderController.java:1-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L1-L65)

## 依赖分析
- 核心依赖
  - Spring Web、Validation、Redis、MyBatis-Plus、动态数据源、Druid
  - Sa-Token（认证与权限）、Knife4j（接口文档）、Hutool（工具库）、BCrypt（密码加密）
- 配置要点
  - Undertow 作为嵌入式服务器，设置IO线程与工作线程
  - MyBatis-Plus 全局配置、驼峰映射、逻辑删除
  - Knife4j 开启中文文档
  - Sa-Token 令牌名称、超时、并发共享等

```mermaid
graph TB
POM["pom.xml 依赖声明"] --> WEB["spring-boot-starter-web"]
POM --> MP["mybatis-plus-boot-starter"]
POM --> DS["dynamic-datasource-spring-boot-starter"]
POM --> DRUID["druid-spring-boot-starter"]
POM --> ST["sa-token-spring-boot-starter"]
POM --> K4J["knife4j-openapi2-spring-boot-starter"]
POM --> HT["hutool-all"]
POM --> BC["spring-security-crypto"]
```

图表来源
- [pom.xml:42-148](file://inquiry-system-api/pom.xml#L42-L148)

章节来源
- [pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)
- [application.yml:24-117](file://inquiry-system-api/src/main/resources/application.yml#L24-L117)

## 性能考虑
- 并发与线程
  - Undertow IO线程与工作线程配置，适合高并发短连接场景
- 数据访问
  - MyBatis-Plus 分页与条件构造器，避免 N+1 的批量加载策略
- 缓存与序列化
  - Redis 作为 Sa-Token 存储，提升会话性能
- 文档与可观测
  - Knife4j 在线文档，便于联调与回归测试

## 故障排查指南
- 统一响应与异常
  - 使用统一响应体便于前端判断；业务异常类支持自定义错误码
- 权限与登录
  - 拦截器对 /v1/** 接口进行登录校验，非认证接口白名单明确
  - 登录成功后会话中缓存用户角色与权限，便于细粒度权限控制
- 常见问题定位
  - 401/403：检查令牌有效性与权限注解
  - 参数校验失败：检查 DTO 字段与注解
  - 业务异常：查看 BizException 抛出的具体提示

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [SaTokenConfig.java:19-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/config/SaTokenConfig.java#L19-L46)

## 结论
本系统以领域驱动的方式组织API模块，统一的版本前缀、响应体与异常处理提升了接口一致性；通过 Sa-Token 实现的认证与权限体系保证了安全性；Knife4j 提供了良好的接口文档能力。建议在后续迭代中完善版本管理策略、废弃接口迁移流程与接口测试自动化，持续提升系统的可维护性与可演进性。

## 附录

### 接口版本管理与兼容性
- 版本策略
  - 采用 /v1 前缀统一管理，新功能以新资源路径或子域扩展，避免破坏既有契约
- 兼容性处理
  - 新增字段采用可选策略，变更字段保持语义不变；对不兼容变更提供过渡期与迁移指引
- 废弃接口迁移
  - 保留旧接口并标注废弃，提供替代方案与迁移时间表；到期后统一清理

### 接口文档自动生成
- 工具与配置
  - Knife4j 已开启，语言设为中文；Swagger 注解用于接口元数据
- 最佳实践
  - 为每个控制器与方法补充接口描述与参数说明；保持注解与实现一致

章节来源
- [application.yml:85-91](file://inquiry-system-api/src/main/resources/application.yml#L85-L91)

### Mock数据与接口测试自动化
- Mock数据
  - 可基于 Knife4j 的在线调试能力进行手动验证；或在测试环境准备基础数据脚本
- 接口测试
  - 建议引入接口测试框架（如 REST Assured 或 Postman/Newman），结合 CI/CD 自动化执行
  - 对关键流程（登录、报价、比价、下单）编写回归用例