# 订单管理API

<cite>
**本文引用的文件**
- [YcInquiryTransportOrderController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java)
- [YcInquiryBidResultController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java)
- [IYcInquiryTransportOrderService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryTransportOrderService.java)
- [IYcInquiryBidResultService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryBidResultService.java)
- [YcInquiryTransportOrderServiceImpl.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryTransportOrderServiceImpl.java)
- [YcInquiryBidResultServiceImpl.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryBidResultServiceImpl.java)
- [YcInquiryTransportOrder.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrder.java)
- [YcInquiryBidResult.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryBidResult.java)
- [YcInquiryTransportOrderDetail.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrderDetail.java)
- [YcInquiryTransportOrderMapper.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryTransportOrderMapper.java)
- [YcInquiryBidResultMapper.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryBidResultMapper.java)
- [YcInquiryTransportOrderDetailMapper.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryTransportOrderDetailMapper.java)
- [order.ts](file://inquiry-system-web/src/api/order.ts)
- [05-order.sql](file://docker/mysql/init/05-order.sql)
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
本文件为“订单管理模块”的完整API接口文档，覆盖运输订单管理和中标结果管理两大子域。内容包括：
- 运输订单：创建、编辑、删除、分页列表、详情查询、关键字与状态过滤、分页与排序。
- 中标结果：中标详情（按询价单维度）、选标（确认中标）。
- 订单生命周期与状态转换规则、业务约束、查询过滤与分页排序策略。
- 前后端对接示例与数据库表结构参考。

## 项目结构
订单管理模块位于后端API工程的order包下，采用典型的分层架构：
- 控制器层：暴露REST接口
- 应用服务层：定义业务接口与实现
- 领域模型层：实体类映射数据库表
- 持久层：MyBatis-Plus Mapper接口
- 前端API封装：统一请求方法

```mermaid
graph TB
subgraph "前端"
FE["前端API封装<br/>order.ts"]
end
subgraph "后端API"
C1["YcInquiryTransportOrderController"]
C2["YcInquiryBidResultController"]
S1["IYcInquiryTransportOrderService<br/>YcInquiryTransportOrderServiceImpl"]
S2["IYcInquiryBidResultService<br/>YcInquiryBidResultServiceImpl"]
E1["YcInquiryTransportOrder"]
E2["YcInquiryBidResult"]
E3["YcInquiryTransportOrderDetail"]
M1["YcInquiryTransportOrderMapper"]
M2["YcInquiryBidResultMapper"]
M3["YcInquiryTransportOrderDetailMapper"]
end
FE --> C1
FE --> C2
C1 --> S1
C2 --> S2
S1 --> M1
S2 --> M2
E1 --> M1
E2 --> M2
E3 --> M3
```

图表来源
- [YcInquiryTransportOrderController.java:1-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L1-L65)
- [YcInquiryBidResultController.java:1-39](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L1-L39)
- [IYcInquiryTransportOrderService.java:1-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryTransportOrderService.java#L1-L18)
- [IYcInquiryBidResultService.java:1-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryBidResultService.java#L1-L11)
- [YcInquiryTransportOrderServiceImpl.java:1-32](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryTransportOrderServiceImpl.java#L1-L32)
- [YcInquiryBidResultServiceImpl.java:1-15](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryBidResultServiceImpl.java#L1-L15)
- [YcInquiryTransportOrder.java:1-70](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrder.java#L1-L70)
- [YcInquiryBidResult.java:1-52](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryBidResult.java#L1-L52)
- [YcInquiryTransportOrderDetail.java:1-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrderDetail.java#L1-L46)
- [YcInquiryTransportOrderMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryTransportOrderMapper.java#L1-L13)
- [YcInquiryBidResultMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryBidResultMapper.java#L1-L13)
- [YcInquiryTransportOrderDetailMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryTransportOrderDetailMapper.java#L1-L13)

章节来源
- [YcInquiryTransportOrderController.java:1-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L1-L65)
- [YcInquiryBidResultController.java:1-39](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L1-L39)

## 核心组件
- 运输订单控制器：提供分页列表、详情、创建、更新、删除接口，并进行权限校验。
- 中标结果控制器：提供中标详情查询与选标保存接口。
- 服务接口与实现：封装分页查询、关键字与状态过滤、排序逻辑。
- 实体与Mapper：映射数据库表结构，支持基础增删改查。

章节来源
- [IYcInquiryTransportOrderService.java:1-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryTransportOrderService.java#L1-L18)
- [IYcInquiryBidResultService.java:1-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryBidResultService.java#L1-L11)
- [YcInquiryTransportOrderServiceImpl.java:1-32](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryTransportOrderServiceImpl.java#L1-L32)
- [YcInquiryBidResultServiceImpl.java:1-15](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryBidResultServiceImpl.java#L1-L15)

## 架构总览
后端采用Spring MVC + MyBatis-Plus，控制器负责参数接收与权限控制，服务层组织业务逻辑，Mapper负责SQL执行。前端通过统一的API封装调用后端接口。

```mermaid
sequenceDiagram
participant FE as "前端"
participant CTRL as "控制器"
participant SVC as "服务实现"
participant MAP as "Mapper"
FE->>CTRL : "GET /v1/order/manage/list"
CTRL->>SVC : "pageList(page, keyword, status)"
SVC->>MAP : "selectPage(wrapper)"
MAP-->>SVC : "IPage<TransportOrder>"
SVC-->>CTRL : "IPage<TransportOrder>"
CTRL-->>FE : "R<IPage<TransportOrder>>"
FE->>CTRL : "POST /v1/order/manage/create"
CTRL->>SVC : "save(order)"
SVC->>MAP : "insert"
MAP-->>SVC : "OK"
SVC-->>CTRL : "OK"
CTRL-->>FE : "R.ok()"
```

图表来源
- [YcInquiryTransportOrderController.java:24-47](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L47)
- [YcInquiryTransportOrderServiceImpl.java:19-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryTransportOrderServiceImpl.java#L19-L30)
- [YcInquiryTransportOrderMapper.java:1-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryTransportOrderMapper.java#L1-L13)

## 详细组件分析

### 运输订单管理

#### 接口清单
- GET /v1/order/manage/list
  - 功能：分页查询运输订单列表
  - 权限：order:manage:list
  - 参数：
    - current：页码，默认1
    - size：每页条数，默认10
    - keyword：关键字（模糊匹配订单编号）
    - status：状态过滤
  - 返回：分页结果（按创建时间倒序）

- GET /v1/order/manage/detail/{id}
  - 功能：根据ID查询订单详情
  - 权限：order:manage:list
  - 路径参数：id（Long）

- POST /v1/order/manage/create
  - 功能：创建新订单
  - 权限：order:manage:create
  - 请求体：订单对象（包含租户ID、订单编号、来源询价单ID、承运商ID、总运费、状态、提货/签收时间、物流跟踪号、备注等）

- POST /v1/order/manage/update
  - 功能：更新订单
  - 权限：order:manage:update
  - 请求体：订单对象（包含ID）

- POST /v1/order/manage/delete/{id}
  - 功能：删除订单
  - 权限：order:manage:delete
  - 路径参数：id（Long）

- 前端调用封装
  - 列表：getOrderList(params)
  - 详情：getOrderDetail(id)
  - 创建：createOrder(data)
  - 更新：updateOrder(data)
  - 删除：deleteOrder(id)

章节来源
- [YcInquiryTransportOrderController.java:24-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L63)
- [order.ts:3-21](file://inquiry-system-web/src/api/order.ts#L3-L21)

#### 数据模型与字段说明
- 运输订单主表（yc_inquiry_transport_order）
  - 主键：id
  - 租户ID：tenantId
  - 订单编号：orderNo（唯一）
  - 来源询价单ID：sheetId
  - 承运商ID：carrierId
  - 总运费：totalAmount
  - 状态：status（1待确认 2已确认 3已提货 4运输中 5已签收 6已关闭）
  - 实际提货时间：pickupTime
  - 签收时间：signTime
  - 物流跟踪号：trackingNo
  - 备注：remark
  - 创建/修改人与时间：createUser/updateUser/createTime/updateTime

- 运输订单明细（yc_inquiry_transport_order_detail）
  - 主键：id
  - 订单ID：orderId
  - 货品ID：goodsId
  - 数量：quantity
  - 重量：weight（kg）
  - 体积：volume（m³）
  - 创建时间：createTime

- 中标结果（yc_inquiry_bid_result）
  - 主键：id
  - 租户ID：tenantId
  - 询价单ID：sheetId
  - 中标报价ID：quoteId
  - 中标金额：bidAmount
  - 选标原因：bidReason
  - 中标时间：bidTime
  - 创建人与时间：createUser/createTime

章节来源
- [YcInquiryTransportOrder.java:1-70](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrder.java#L1-L70)
- [YcInquiryTransportOrderDetail.java:1-46](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrderDetail.java#L1-L46)
- [YcInquiryBidResult.java:1-52](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryBidResult.java#L1-L52)
- [05-order.sql:10-61](file://docker/mysql/init/05-order.sql#L10-L61)

#### 查询过滤与分页排序
- 关键字过滤：对订单编号进行模糊匹配
- 状态过滤：精确匹配状态值
- 排序：按创建时间降序
- 分页：基于MyBatis-Plus Page对象

```mermaid
flowchart TD
Start(["进入分页查询"]) --> Build["构建查询条件"]
Build --> HasKeyword{"是否提供关键字?"}
HasKeyword --> |是| Like["对订单编号进行模糊匹配"]
HasKeyword --> |否| Next1["跳过"]
Like --> Next1
Next1 --> HasStatus{"是否提供状态?"}
HasStatus --> |是| Eq["按状态精确过滤"]
HasStatus --> |否| Next2["跳过"]
Eq --> Next2
Next2 --> Order["按创建时间降序"]
Order --> Exec["执行分页查询"]
Exec --> End(["返回IPage结果"])
```

图表来源
- [YcInquiryTransportOrderServiceImpl.java:19-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryTransportOrderServiceImpl.java#L19-L30)

章节来源
- [IYcInquiryTransportOrderService.java:13-16](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryTransportOrderService.java#L13-L16)
- [YcInquiryTransportOrderServiceImpl.java:19-30](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryTransportOrderServiceImpl.java#L19-L30)

#### 生命周期与状态转换
- 状态定义：1待确认 → 2已确认 → 3已提货 → 4运输中 → 5已签收；或在任意阶段可标记为6已关闭
- 业务约束：
  - 订单编号唯一
  - 状态变更需遵循顺序流转
  - 提货与签收时间在对应状态下更新
- 前端建议：仅允许在当前状态允许的范围内进行下一步操作

```mermaid
stateDiagram-v2
[*] --> 待确认 : "创建订单"
待确认 --> 已确认 : "确认订单"
已确认 --> 已提货 : "完成提货"
已提货 --> 运输中 : "开始运输"
运输中 --> 已签收 : "完成签收"
待确认 --> 已关闭 : "强制关闭"
已确认 --> 已关闭 : "强制关闭"
已提货 --> 已关闭 : "强制关闭"
运输中 --> 已关闭 : "强制关闭"
已签收 --> 已签收 : "不可逆"
已关闭 --> 已关闭 : "不可逆"
```

图表来源
- [YcInquiryTransportOrder.java:43-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrder.java#L43-L44)

### 中标结果管理

#### 接口清单
- GET /v1/inquiry/bid/detail/{sheetId}
  - 功能：按询价单ID查询中标详情
  - 权限：inquiry:bid:detail
  - 路径参数：sheetId（Long）

- POST /v1/inquiry/bid/select
  - 功能：选标（保存中标结果）
  - 权限：inquiry:bid:select
  - 请求体：中标结果对象（包含租户ID、询价单ID、中标报价ID、中标金额、选标原因、中标时间等）

章节来源
- [YcInquiryBidResultController.java:23-37](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L23-L37)

#### 业务流程
- 选标流程：从询价报价中选择最优方案，生成中标结果记录，用于驱动后续运输订单创建与执行。
- 前端建议：在中标详情页展示选标原因与中标金额，提交时确保sheetId与quoteId有效。

```mermaid
sequenceDiagram
participant FE as "前端"
participant CTRL as "中标控制器"
participant SVC as "中标服务实现"
participant MAP as "中标Mapper"
FE->>CTRL : "POST /v1/inquiry/bid/select"
CTRL->>SVC : "save(bidResult)"
SVC->>MAP : "insert"
MAP-->>SVC : "OK"
SVC-->>CTRL : "OK"
CTRL-->>FE : "R.ok()"
```

图表来源
- [YcInquiryBidResultController.java:31-37](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L31-L37)
- [YcInquiryBidResultServiceImpl.java:12-14](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryBidResultServiceImpl.java#L12-L14)
- [YcInquiryBidResultMapper.java:10-12](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryBidResultMapper.java#L10-L12)

## 依赖关系分析
- 控制器依赖服务接口，服务实现依赖Mapper与实体。
- 运输订单与中标结果分别独立管理，但都与询价单（sheetId）存在关联。
- 前端通过统一API封装调用后端控制器。

```mermaid
classDiagram
class YcInquiryTransportOrderController
class YcInquiryBidResultController
class IYcInquiryTransportOrderService
class IYcInquiryBidResultService
class YcInquiryTransportOrderServiceImpl
class YcInquiryBidResultServiceImpl
class YcInquiryTransportOrder
class YcInquiryBidResult
class YcInquiryTransportOrderDetail
class YcInquiryTransportOrderMapper
class YcInquiryBidResultMapper
class YcInquiryTransportOrderDetailMapper
YcInquiryTransportOrderController --> IYcInquiryTransportOrderService
YcInquiryBidResultController --> IYcInquiryBidResultService
YcInquiryTransportOrderServiceImpl ..|> IYcInquiryTransportOrderService
YcInquiryBidResultServiceImpl ..|> IYcInquiryBidResultService
YcInquiryTransportOrderServiceImpl --> YcInquiryTransportOrderMapper
YcInquiryBidResultServiceImpl --> YcInquiryBidResultMapper
YcInquiryTransportOrder --> YcInquiryTransportOrderMapper
YcInquiryBidResult --> YcInquiryBidResultMapper
YcInquiryTransportOrderDetail --> YcInquiryTransportOrderDetailMapper
```

图表来源
- [YcInquiryTransportOrderController.java:20-22](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L20-L22)
- [YcInquiryBidResultController.java:21-21](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L21-L21)
- [IYcInquiryTransportOrderService.java:11-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryTransportOrderService.java#L11-L11)
- [IYcInquiryBidResultService.java:9-9](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/service/IYcInquiryBidResultService.java#L9-L9)
- [YcInquiryTransportOrderServiceImpl.java:16-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryTransportOrderServiceImpl.java#L16-L17)
- [YcInquiryBidResultServiceImpl.java:12-13](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/application/impl/YcInquiryBidResultServiceImpl.java#L12-L13)
- [YcInquiryTransportOrder.java:18-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrder.java#L18-L18)
- [YcInquiryBidResult.java:18-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryBidResult.java#L18-L18)
- [YcInquiryTransportOrderDetail.java:18-18](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryTransportOrderDetail.java#L18-L18)
- [YcInquiryTransportOrderMapper.java:10-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryTransportOrderMapper.java#L10-L10)
- [YcInquiryBidResultMapper.java:10-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryBidResultMapper.java#L10-L10)
- [YcInquiryTransportOrderDetailMapper.java:10-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/infrastructure/mapper/YcInquiryTransportOrderDetailMapper.java#L10-L10)

## 性能考虑
- 分页查询：使用MyBatis-Plus Page对象，避免一次性加载全量数据。
- 索引优化：订单表按sheet_id建立索引，便于按来源单据检索；订单编号唯一索引保证幂等插入。
- 过滤条件：仅在提供关键字或状态时添加对应查询条件，减少不必要的全表扫描。
- 排序：按创建时间倒序，利于快速定位最新订单。

## 故障排查指南
- 权限不足：控制器使用权限注解保护接口，若返回权限错误，请检查用户角色与权限配置。
- 关键字/状态无效：关键字为空时不会附加模糊条件；状态为空时不会附加过滤条件。
- 订单编号冲突：唯一索引导致重复订单编号插入失败，需修正编号。
- 状态非法：状态值不在定义范围会导致业务异常，需确保传入合法状态。

章节来源
- [YcInquiryTransportOrderController.java:26-26](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L26-L26)
- [YcInquiryBidResultController.java:25-25](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L25-L25)
- [05-order.sql:43-45](file://docker/mysql/init/05-order.sql#L43-L45)

## 结论
本API文档覆盖了运输订单与中标结果的核心能力，明确了接口规范、数据模型、查询过滤、分页排序与状态转换规则。建议在前端实现中严格遵循状态机与权限控制，在后端实现中保持查询条件与排序的一致性，以确保订单管理的准确性与实时性。

## 附录

### 前端API封装参考
- 列表：getOrderList(params)
- 详情：getOrderDetail(id)
- 创建：createOrder(data)
- 更新：updateOrder(data)
- 删除：deleteOrder(id)

章节来源
- [order.ts:3-21](file://inquiry-system-web/src/api/order.ts#L3-L21)