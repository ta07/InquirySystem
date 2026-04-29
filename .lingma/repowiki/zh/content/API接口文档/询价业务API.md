# 询价业务API

<cite>
**本文档引用的文件**
- [InquirySystemApplication.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java)
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [BizException.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java)
- [application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [YcInquirySheetController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java)
- [YcInquiryQuoteController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java)
- [YcInquiryCompareController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java)
- [YcInquiryBidResultController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java)
- [YcInquiryTransportOrderController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java)
- [YcInquiryCarrierController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java)
- [YcInquiryGoodsController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java)
- [YcInquirySheet.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/domain/entity/YcInquirySheet.java)
- [YcInquiryQuote.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/domain/entity/YcInquiryQuote.java)
- [YcInquiryBidResult.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryBidResult.java)
- [YcInquiryCarrier.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java)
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
本文件为“询价业务API”技术文档，覆盖询价单管理、报价管理与比价分析等核心业务的完整接口清单与流程说明。内容包括：
- 询价单生命周期：创建、编辑、审批、发布、截止、废标等
- 报价提交、修改、撤回与报价审核流程
- 比价分析算法、价格对比、运力校验与智能分析
- 完整业务流程示例、数据流转说明与异常处理机制
- 接口权限控制、统一响应体与异常体系

## 项目结构
后端采用Spring Boot工程，按业务域分层组织：
- 基础域（base）：承运商、货品等主数据管理
- 询价域（inquiry）：询价单、报价、比价分析
- 订单域（order）：中标管理、运输订单
- 公共模块：统一响应体、业务异常、安全工具、全局异常处理等

```mermaid
graph TB
subgraph "公共模块"
R["统一响应体<br/>R.java"]
Biz["业务异常<br/>BizException.java"]
App["应用启动类<br/>InquirySystemApplication.java"]
Cfg["应用配置<br/>application.yml"]
end
subgraph "基础域(base)"
CarrierCtl["承运商控制器<br/>YcInquiryCarrierController.java"]
GoodsCtl["货品控制器<br/>YcInquiryGoodsController.java"]
end
subgraph "询价域(inquiry)"
SheetCtl["询价单控制器<br/>YcInquirySheetController.java"]
QuoteCtl["报价控制器<br/>YcInquiryQuoteController.java"]
CompareCtl["比价分析控制器<br/>YcInquiryCompareController.java"]
end
subgraph "订单域(order)"
BidCtl["中标管理控制器<br/>YcInquiryBidResultController.java"]
OrderCtl["运输订单控制器<br/>YcInquiryTransportOrderController.java"]
end
App --> CarrierCtl
App --> GoodsCtl
App --> SheetCtl
App --> QuoteCtl
App --> CompareCtl
App --> BidCtl
App --> OrderCtl
R --> CarrierCtl
R --> GoodsCtl
R --> SheetCtl
R --> QuoteCtl
R --> CompareCtl
R --> BidCtl
R --> OrderCtl
Biz --> CarrierCtl
Biz --> GoodsCtl
```

图表来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)
- [YcInquiryGoodsController.java:1-80](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L1-L80)
- [YcInquirySheetController.java:1-117](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L1-L117)
- [YcInquiryQuoteController.java:1-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L1-L59)
- [YcInquiryCompareController.java:1-117](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java#L1-L117)
- [YcInquiryBidResultController.java:1-39](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L1-L39)
- [YcInquiryTransportOrderController.java:1-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L1-L65)

章节来源
- [InquirySystemApplication.java:1-19](file://inquiry-system-api/src/main/java/top/yskc/inquiry/InquirySystemApplication.java#L1-L19)
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 核心组件
- 统一响应体：所有接口返回统一格式，包含code、message、data、success字段，便于前端统一处理与错误提示。
- 业务异常：自定义BizException用于抛出业务错误码与消息，配合全局异常处理进行标准化响应。
- 权限控制：基于Sa-Token注解进行权限校验，如“inquiry:sheet:list”、“inquiry:quote:submit”等。
- 分页与查询：广泛使用Page分页对象与LambdaQueryWrapper条件构造器，支持多字段过滤与排序。

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [application.yml:93-101](file://inquiry-system-api/src/main/resources/application.yml#L93-L101)

## 架构总览
下图展示各控制器与其所依赖的服务与实体之间的交互关系，体现“控制器-服务-持久层”的典型分层架构。

```mermaid
classDiagram
class YcInquirySheetController {
+list(current,size,keyword,status)
+detail(id)
+create(sheet)
+update(sheet)
+delete(id)
+submit(id)
+approve(params)
+publish(id)
+close(id)
+abort(id,reason)
}
class YcInquiryQuoteController {
+mySheets()
+submit(quote)
+update(quote)
+withdraw(id)
}
class YcInquiryCompareController {
+compare(sheetId)
}
class YcInquiryBidResultController {
+detail(sheetId)
+select(bidResult)
}
class YcInquiryTransportOrderController {
+list(current,size,keyword,status)
+detail(id)
+create(order)
+update(order)
+delete(id)
}
class YcInquiryCarrierController {
+list(current,size,keyword,carrierType,cooperationStatus,rating)
+detail(id)
+create(carrier)
+update(carrier)
+delete(id)
}
class YcInquiryGoodsController {
+list(current,size,keyword,categoryId,isFragile,isLiquid)
+detail(id)
+create(goods)
+update(goods)
+delete(id)
}
class YcInquirySheet
class YcInquiryQuote
class YcInquiryBidResult
class YcInquiryCarrier
YcInquirySheetController --> YcInquirySheet : "使用"
YcInquiryQuoteController --> YcInquiryQuote : "使用"
YcInquiryCompareController --> YcInquirySheet : "读取"
YcInquiryCompareController --> YcInquiryQuote : "读取"
YcInquiryBidResultController --> YcInquiryBidResult : "使用"
YcInquiryCarrierController --> YcInquiryCarrier : "使用"
```

图表来源
- [YcInquirySheetController.java:1-117](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L1-L117)
- [YcInquiryQuoteController.java:1-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L1-L59)
- [YcInquiryCompareController.java:1-117](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java#L1-L117)
- [YcInquiryBidResultController.java:1-39](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L1-L39)
- [YcInquiryTransportOrderController.java:1-65](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L1-L65)
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)
- [YcInquiryGoodsController.java:1-80](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L1-L80)
- [YcInquirySheet.java:1-119](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/domain/entity/YcInquirySheet.java#L1-L119)
- [YcInquiryQuote.java:1-88](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/domain/entity/YcInquiryQuote.java#L1-L88)
- [YcInquiryBidResult.java:1-52](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryBidResult.java#L1-L52)
- [YcInquiryCarrier.java:1-97](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L1-L97)

## 详细组件分析

### 询价单管理接口
- 接口前缀：/v1/inquiry/sheet
- 权限：按功能点细分，如“inquiry:sheet:list”、“inquiry:sheet:create”等
- 支持分页列表、详情查询、创建、更新、删除、提交审批、审批、发布、截止、废标等

接口清单
- GET /v1/inquiry/sheet/list
  - 功能：分页查询询价单列表
  - 参数：current、size、keyword、status
  - 返回：分页数据
- GET /v1/inquiry/sheet/detail/{id}
  - 功能：查询询价单详情
  - 返回：询价单实体
- POST /v1/inquiry/sheet/create
  - 功能：创建询价单
  - 请求体：YcInquirySheet
  - 返回：创建后的询价单
- POST /v1/inquiry/sheet/update
  - 功能：编辑询价单
  - 请求体：YcInquirySheet
  - 返回：成功
- POST /v1/inquiry/sheet/delete/{id}
  - 功能：删除询价单
  - 返回：成功
- POST /v1/inquiry/sheet/submit/{id}
  - 功能：提交审批（仅草稿态允许）
  - 返回：成功或失败提示
- POST /v1/inquiry/sheet/approve
  - 功能：审批通过/驳回
  - 请求体：sheetId、approveStatus、remark
  - 返回：成功
- POST /v1/inquiry/sheet/publish/{id}
  - 功能：发布询价（仅审批通过态允许）
  - 返回：成功
- POST /v1/inquiry/sheet/close/{id}
  - 功能：截止报价（仅发布态允许）
  - 返回：成功
- POST /v1/inquiry/sheet/abort/{id}
  - 功能：废标（可带reason）
  - 返回：成功

业务流程示例（提交审批）
```mermaid
sequenceDiagram
participant U as "用户"
participant C as "YcInquirySheetController"
participant S as "SheetService"
U->>C : "POST /v1/inquiry/sheet/submit/{id}"
C->>S : "根据id查询询价单"
S-->>C : "返回询价单"
C->>C : "校验状态是否为草稿(1)"
alt "状态允许"
C->>S : "更新状态为待审批(2)"
S-->>C : "保存成功"
C-->>U : "返回成功"
else "状态不允许"
C-->>U : "返回失败提示"
end
```

图表来源
- [YcInquirySheetController.java:68-79](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L68-L79)

章节来源
- [YcInquirySheetController.java:27-116](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L27-L116)
- [YcInquirySheet.java:87-109](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/domain/entity/YcInquirySheet.java#L87-L109)

### 报价管理接口
- 接口前缀：/v1/inquiry/quote
- 权限：inquiry:quote:my-sheets、inquiry:quote:submit、inquiry:quote:update、inquiry:quote:withdraw

接口清单
- GET /v1/inquiry/quote/my-sheets
  - 功能：承运商视角查看可报价的询价单列表
  - 返回：询价单列表（含状态、起止地等）
- POST /v1/inquiry/quote/submit
  - 功能：提交报价
  - 请求体：YcInquiryQuote
  - 返回：成功
- POST /v1/inquiry/quote/update
  - 功能：修改报价（复用提交逻辑）
  - 请求体：YcInquiryQuote
  - 返回：成功
- POST /v1/inquiry/quote/withdraw/{id}
  - 功能：撤回报价（仅未中标且在有效期内）
  - 返回：成功

章节来源
- [YcInquiryQuoteController.java:27-58](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryQuoteController.java#L27-L58)
- [YcInquiryQuote.java:76-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/domain/entity/YcInquiryQuote.java#L76-L77)

### 比价分析接口
- 接口前缀：/v1/inquiry/compare
- 权限：inquiry:compare:view

接口清单
- GET /v1/inquiry/compare/{sheetId}
  - 功能：获取指定询价单的报价比价数据
  - 返回：包含报价列表（按总价升序）、汇总统计（最低/最高/平均/数量）与询价单基本信息
  - 处理逻辑要点：
    - 仅筛选状态为“已提交”的报价
    - 批量查询承运商信息以避免N+1
    - 计算最低价、最高价、均价与报价数量

```mermaid
flowchart TD
Start(["请求进入 compare 接口"]) --> LoadSheet["加载询价单"]
LoadSheet --> Exists{"询价单是否存在？"}
Exists --> |否| Fail["返回失败"]
Exists --> |是| FetchQuotes["查询状态=已提交的报价并按总价升序"]
FetchQuotes --> BatchLoadCarriers["批量查询承运商信息"]
BatchLoadCarriers --> BuildList["构建报价列表并计算最低/最高/合计"]
BuildList --> CalcAvg["计算平均价"]
CalcAvg --> ReturnOK["返回成功与汇总数据"]
Fail --> End(["结束"])
ReturnOK --> End
```

图表来源
- [YcInquiryCompareController.java:43-116](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java#L43-L116)

章节来源
- [YcInquiryCompareController.java:43-116](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquiryCompareController.java#L43-L116)

### 中标管理接口
- 接口前缀：/v1/inquiry/bid
- 权限：inquiry:bid:detail、inquiry:bid:select

接口清单
- GET /v1/inquiry/bid/detail/{sheetId}
  - 功能：查询中标详情
  - 返回：中标结果实体
- POST /v1/inquiry/bid/select
  - 功能：选标（保存中标结果）
  - 请求体：YcInquiryBidResult
  - 返回：成功

章节来源
- [YcInquiryBidResultController.java:23-38](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryBidResultController.java#L23-L38)
- [YcInquiryBidResult.java:31-44](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/domain/entity/YcInquiryBidResult.java#L31-L44)

### 运输订单管理接口
- 接口前缀：/v1/order/manage
- 权限：order:manage:list、order:manage:create、order:manage:update、order:manage:delete

接口清单
- GET /v1/order/manage/list
  - 功能：分页查询运输订单
  - 参数：current、size、keyword、status
  - 返回：分页数据
- GET /v1/order/manage/detail/{id}
  - 功能：查询订单详情
  - 返回：订单实体
- POST /v1/order/manage/create
  - 功能：创建订单
  - 请求体：YcInquiryTransportOrder
  - 返回：成功
- POST /v1/order/manage/update
  - 功能：编辑订单
  - 请求体：YcInquiryTransportOrder
  - 返回：成功
- POST /v1/order/manage/delete/{id}
  - 功能：删除订单
  - 返回：成功

章节来源
- [YcInquiryTransportOrderController.java:24-64](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/order/web/controller/YcInquiryTransportOrderController.java#L24-L64)

### 承运商管理接口
- 接口前缀：/v1/base/carrier
- 权限：base:carrier:list、base:carrier:create、base:carrier:update、base:carrier:delete

接口清单
- GET /v1/base/carrier/list
  - 功能：分页查询承运商
  - 参数：current、size、keyword、carrierType、cooperationStatus、rating
  - 返回：分页数据
- GET /v1/base/carrier/detail/{id}
  - 功能：查询承运商详情（含车辆与线路）
  - 返回：承运商、车辆列表、线路列表
- POST /v1/base/carrier/create
  - 功能：新增承运商
  - 请求体：YcInquiryCarrier
  - 返回：成功
- POST /v1/base/carrier/update
  - 功能：编辑承运商
  - 请求体：YcInquiryCarrier
  - 返回：成功
- POST /v1/base/carrier/delete/{id}
  - 功能：删除承运商（若存在报价记录则禁止删除）
  - 返回：成功或业务异常

章节来源
- [YcInquiryCarrierController.java:40-105](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L105)
- [YcInquiryCarrier.java:40-64](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L40-L64)

### 货品管理接口
- 接口前缀：/v1/base/goods
- 权限：base:goods:list、base:goods:create、base:goods:update、base:goods:delete

接口清单
- GET /v1/base/goods/list
  - 功能：分页查询货品
  - 参数：current、size、keyword、categoryId、isFragile、isLiquid
  - 返回：分页数据
- GET /v1/base/goods/detail/{id}
  - 功能：查询货品详情
  - 返回：货品实体
- POST /v1/base/goods/create
  - 功能：新增货品
  - 请求体：YcInquiryGoods
  - 返回：成功
- POST /v1/base/goods/update
  - 功能：编辑货品
  - 请求体：YcInquiryGoods
  - 返回：成功
- POST /v1/base/goods/delete/{id}
  - 功能：删除货品（若被询价单引用则禁止删除）
  - 返回：成功或业务异常

章节来源
- [YcInquiryGoodsController.java:31-79](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L31-L79)

## 依赖分析
- 控制器依赖统一响应体R与权限注解，保证接口风格一致与安全控制
- 业务异常BizException用于抛出业务错误，便于前端识别与提示
- 应用配置启用Knife4j文档、Sa-Token鉴权、MyBatis-Plus映射规则与Redis连接参数
- 控制器间通过服务层解耦，避免直接依赖持久层

```mermaid
graph LR
Ctl["控制器层"] --> Resp["统一响应体 R"]
Ctl --> Perm["权限注解 Sa-Token"]
Ctl --> BizEx["业务异常 BizException"]
Cfg["应用配置 application.yml"] --> Doc["Knife4j 文档"]
Cfg --> Auth["Sa-Token 鉴权"]
Cfg --> Mapper["MyBatis-Plus 映射"]
Cfg --> Redis["Redis 连接"]
```

图表来源
- [application.yml:85-101](file://inquiry-system-api/src/main/resources/application.yml#L85-L101)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)

章节来源
- [application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 性能考虑
- 分页查询：广泛使用Page分页，避免一次性加载大量数据
- N+1优化：比价分析中对承运商信息进行批量查询，减少数据库往返
- 缓存策略：建议对热点字典（如承运商类型、合作状态、评级）引入Redis缓存
- 数据库连接池：配置合理的最大连接数与超时时间，结合监控指标调优
- 接口幂等：对提交报价、撤回报价等写操作建议增加幂等键，防止重复提交

## 故障排查指南
常见异常与处理
- 业务异常（BizException）
  - 触发场景：删除承运商存在报价记录、删除货品被询价单引用
  - 处理建议：先清理关联数据再执行删除
- 权限不足
  - 触发场景：缺少对应权限注解（如inquiry:sheet:create）
  - 处理建议：检查用户角色与权限配置
- 状态不合法
  - 触发场景：提交审批时询价单不在草稿态；发布时不在审批通过态
  - 处理建议：先完成前置流程（审批、创建等）

章节来源
- [BizException.java:1-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/BizException.java#L1-L24)
- [YcInquiryCarrierController.java:95-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L95-L104)
- [YcInquiryGoodsController.java:66-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L66-L78)
- [YcInquirySheetController.java:72-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/inquiry/web/controller/YcInquirySheetController.java#L72-L78)

## 结论
本API文档覆盖了从询价单创建到报价提交、比价分析、中标管理与订单生成的完整业务闭环。通过统一响应体、权限控制与业务异常机制，保障了系统的稳定性与一致性。建议在生产环境中结合缓存、连接池与监控体系进一步提升性能与可观测性。

## 附录
- 统一响应体字段说明
  - code：HTTP状态码或业务码
  - message：提示信息
  - data：返回数据
  - success：是否成功
- 业务状态对照
  - 询价单状态：草稿、待审批、审批通过、询价中、报价截止、比价中、已中标、已驳回、已流标、已废标、已生成订单
  - 报价状态：草稿、已提交、已撤回、已中标
- 权限命名规范
  - 基于“模块:资源:动作”，如“inquiry:sheet:list”、“inquiry:quote:submit”