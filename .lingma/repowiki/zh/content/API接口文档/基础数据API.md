# 基础数据API

<cite>
**本文档引用的文件**
- [YcInquiryGoodsController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java)
- [YcInquiryGoodsCategoryController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java)
- [YcInquiryCarrierController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java)
- [YcInquiryCarrierRouteController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierRouteController.java)
- [YcInquiryCarrierVehicleController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierVehicleController.java)
- [IYcInquiryGoodsService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsService.java)
- [IYcInquiryGoodsCategoryService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsCategoryService.java)
- [IYcInquiryCarrierService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java)
- [IYcInquiryCarrierRouteService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierRouteService.java)
- [IYcInquiryCarrierVehicleService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierVehicleService.java)
- [YcInquiryGoods.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryGoods.java)
- [YcInquiryGoodsCategory.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryGoodsCategory.java)
- [YcInquiryCarrier.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java)
- [YcInquiryCarrierRoute.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrierRoute.java)
- [YcInquiryCarrierVehicle.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrierVehicle.java)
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
本文件为“基础数据管理”模块的完整API接口文档，覆盖以下业务域：
- 货品管理：货品的增删改查、分页检索与详情查看
- 货品分类：分类树形结构与分类维护
- 承运商管理：承运商主数据、关联车辆与线路的聚合查询
- 承运商路线：按承运商维度的线路维护
- 承运车辆：按承运商维度的车辆档案维护

文档明确每个接口的请求参数、响应格式、业务逻辑、数据校验规则、权限控制与错误处理策略，并提供调用示例与常见问题排查建议。

## 项目结构
基础数据模块采用典型的分层架构：
- 控制器层：暴露REST接口，负责参数接收、鉴权与返回封装
- 应用服务层：定义领域服务接口，承载业务逻辑编排
- 领域实体层：映射数据库表结构，携带字段约束与注释
- Mapper层：MyBatis-Plus映射器（在控制器中直接使用，未单独列出）

```mermaid
graph TB
subgraph "控制器层"
C1["YcInquiryGoodsController"]
C2["YcInquiryGoodsCategoryController"]
C3["YcInquiryCarrierController"]
C4["YcInquiryCarrierRouteController"]
C5["YcInquiryCarrierVehicleController"]
end
subgraph "应用服务层"
S1["IYcInquiryGoodsService"]
S2["IYcInquiryGoodsCategoryService"]
S3["IYcInquiryCarrierService"]
S4["IYcInquiryCarrierRouteService"]
S5["IYcInquiryCarrierVehicleService"]
end
subgraph "领域实体层"
E1["YcInquiryGoods"]
E2["YcInquiryGoodsCategory"]
E3["YcInquiryCarrier"]
E4["YcInquiryCarrierRoute"]
E5["YcInquiryCarrierVehicle"]
end
C1 --> S1
C2 --> S2
C3 --> S3
C4 --> S4
C5 --> S5
S1 --> E1
S2 --> E2
S3 --> E3
S4 --> E4
S5 --> E5
```

图表来源
- [YcInquiryGoodsController.java:22-79](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L22-L79)
- [YcInquiryGoodsCategoryController.java:18-67](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java#L18-L67)
- [YcInquiryCarrierController.java:29-105](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L29-L105)
- [YcInquiryCarrierRouteController.java:19-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierRouteController.java#L19-L59)
- [YcInquiryCarrierVehicleController.java:19-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierVehicleController.java#L19-L59)
- [IYcInquiryGoodsService.java:11-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsService.java#L11-L17)
- [IYcInquiryGoodsCategoryService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsCategoryService.java#L9-L10)
- [IYcInquiryCarrierService.java:11-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java#L11-L17)
- [IYcInquiryCarrierRouteService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierRouteService.java#L9-L10)
- [IYcInquiryCarrierVehicleService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierVehicleService.java#L9-L10)

章节来源
- [YcInquiryGoodsController.java:1-80](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L1-L80)
- [YcInquiryGoodsCategoryController.java:1-68](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java#L1-L68)
- [YcInquiryCarrierController.java:1-106](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L1-L106)
- [YcInquiryCarrierRouteController.java:1-60](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierRouteController.java#L1-L60)
- [YcInquiryCarrierVehicleController.java:1-60](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierVehicleController.java#L1-L60)

## 核心组件
- 货品管理：支持分页查询、详情查询、新增、编辑、删除；删除前校验是否被询价单明细引用
- 货品分类：支持列表查询（按状态与排序）、详情、新增、编辑、删除
- 承运商管理：支持分页查询、详情聚合（含车辆与线路）、新增、编辑、删除；删除前校验是否存在报价记录
- 承运商路线：按承运商维度查询、新增、编辑、删除
- 承运商车辆：按承运商维度查询、新增、编辑、删除

章节来源
- [YcInquiryGoodsController.java:31-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L31-L78)
- [YcInquiryGoodsCategoryController.java:26-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java#L26-L66)
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)
- [YcInquiryCarrierRouteController.java:27-58](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierRouteController.java#L27-L58)
- [YcInquiryCarrierVehicleController.java:27-58](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierVehicleController.java#L27-L58)

## 架构总览
下图展示基础数据模块的典型调用链路：客户端通过控制器发起请求，控制器调用对应服务接口，服务层执行业务逻辑与数据校验，最终返回统一响应体。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "控制器"
participant Svc as "应用服务"
participant Entity as "领域实体"
Client->>Ctrl : "HTTP 请求"
Ctrl->>Svc : "调用业务方法"
Svc->>Entity : "读取/写入数据"
Svc-->>Ctrl : "业务结果"
Ctrl-->>Client : "统一响应体"
```

图表来源
- [YcInquiryGoodsController.java:22-79](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L22-L79)
- [IYcInquiryGoodsService.java:11-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsService.java#L11-L17)
- [YcInquiryGoods.java:15-96](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryGoods.java#L15-L96)

## 详细组件分析

### 货品管理接口
- 接口路径与方法
  - GET /v1/base/goods/list：分页查询货品列表
  - GET /v1/base/goods/detail/{id}：查询货品详情
  - POST /v1/base/goods/create：新增货品
  - POST /v1/base/goods/update：编辑货品
  - POST /v1/base/goods/delete/{id}：删除货品
- 权限控制
  - base:goods:list、base:goods:create、base:goods:update、base:goods:delete
- 请求参数
  - 列表接口：current（页码，默认1）、size（每页条数，默认10）、keyword（关键字）、categoryId（分类ID）、isFragile（是否易碎）、isLiquid（是否液体）
  - 详情接口：id（路径参数）
  - 新增/编辑接口：Body为货品实体对象
  - 删除接口：id（路径参数）
- 响应格式
  - 统一响应体R<T>，成功时返回数据，失败时返回错误信息
- 业务逻辑与校验
  - 新增/编辑：基于实体类字段注解进行非空与格式校验
  - 删除：若货品被询价单明细引用则拒绝删除
- 错误处理
  - 引用校验不通过时抛出业务异常
- 调用示例
  - 获取列表：GET /v1/base/goods/list?current=1&size=10&keyword=示例
  - 新增：POST /v1/base/goods/create {货品JSON}
  - 删除：POST /v1/base/goods/delete/1

章节来源
- [YcInquiryGoodsController.java:31-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L31-L78)
- [IYcInquiryGoodsService.java:11-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsService.java#L11-L17)
- [YcInquiryGoods.java:15-96](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryGoods.java#L15-L96)

#### 货品删除流程
```mermaid
flowchart TD
Start(["开始"]) --> CheckRef["检查是否被询价单明细引用"]
CheckRef --> HasRef{"存在引用？"}
HasRef --> |是| Reject["抛出业务异常并拒绝删除"]
HasRef --> |否| Remove["执行删除"]
Remove --> End(["结束"])
Reject --> End
```

图表来源
- [YcInquiryGoodsController.java:66-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L66-L78)

### 货品分类接口
- 接口路径与方法
  - GET /v1/base/goods-category/list：查询有效分类列表（按sort升序）
  - GET /v1/base/goods-category/detail/{id}：查询分类详情
  - POST /v1/base/goods-category/create：新增分类
  - POST /v1/base/goods-category/update：编辑分类
  - POST /v1/base/goods-category/delete/{id}：删除分类
- 权限控制
  - base:goods-category:list、base:goods-category:create、base:goods-category:update、base:goods-category:delete
- 请求参数
  - 列表接口：无参数
  - 详情接口：id（路径参数）
  - 新增/编辑接口：Body为分类实体对象
  - 删除接口：id（路径参数）
- 响应格式
  - 统一响应体R<T>
- 业务逻辑与校验
  - 列表仅返回有效且未删除的分类，按sort升序排列
- 调用示例
  - 查询列表：GET /v1/base/goods-category/list
  - 新增：POST /v1/base/goods-category/create {分类JSON}

章节来源
- [YcInquiryGoodsCategoryController.java:26-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java#L26-L66)
- [IYcInquiryGoodsCategoryService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsCategoryService.java#L9-L10)
- [YcInquiryGoodsCategory.java:13-62](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryGoodsCategory.java#L13-L62)

### 承运商管理接口
- 接口路径与方法
  - GET /v1/base/carrier/list：分页查询承运商列表
  - GET /v1/base/carrier/detail/{id}：查询承运商详情（聚合车辆与线路）
  - POST /v1/base/carrier/create：新增承运商
  - POST /v1/base/carrier/update：编辑承运商
  - POST /v1/base/carrier/delete/{id}：删除承运商
- 权限控制
  - base:carrier:list、base:carrier:create、base:carrier:update、base:carrier:delete
- 请求参数
  - 列表接口：current、size、keyword、carrierType、cooperationStatus、rating
  - 详情接口：id（路径参数）
  - 新增/编辑接口：Body为承运商实体对象
  - 删除接口：id（路径参数）
- 响应格式
  - 统一响应体R<T>，详情接口返回聚合对象（carrier、vehicleList、routeList）
- 业务逻辑与校验
  - 详情接口：先查询承运商，再查询其车辆与线路集合，组装返回
  - 删除：若承运商存在报价记录则拒绝删除
- 错误处理
  - 不存在承运商或引用校验不通过时抛出异常
- 调用示例
  - 查询列表：GET /v1/base/carrier/list?current=1&size=10
  - 新增：POST /v1/base/carrier/create {承运商JSON}
  - 详情聚合：GET /v1/base/carrier/detail/1

章节来源
- [YcInquiryCarrierController.java:40-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L40-L104)
- [IYcInquiryCarrierService.java:11-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java#L11-L17)
- [YcInquiryCarrier.java:15-96](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L15-L96)

#### 承运商详情聚合流程
```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "YcInquiryCarrierController"
participant CarrierSvc as "IYcInquiryCarrierService"
participant VehicleSvc as "IYcInquiryCarrierVehicleService"
participant RouteSvc as "IYcInquiryCarrierRouteService"
Client->>Ctrl : "GET /detail/{id}"
Ctrl->>CarrierSvc : "getById(id)"
CarrierSvc-->>Ctrl : "carrier"
Ctrl->>VehicleSvc : "list(vehicleWrapper)"
VehicleSvc-->>Ctrl : "vehicleList"
Ctrl->>RouteSvc : "list(routeWrapper)"
RouteSvc-->>Ctrl : "routeList"
Ctrl-->>Client : "聚合结果"
```

图表来源
- [YcInquiryCarrierController.java:52-74](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L52-L74)

### 承运商路线接口
- 接口路径与方法
  - GET /v1/base/carrier-routes/list：按承运商查询线路列表
  - POST /v1/base/carrier-routes/create：新增线路
  - POST /v1/base/carrier-routes/update：编辑线路
  - POST /v1/base/carrier-routes/delete/{id}：删除线路
- 权限控制
  - base:carrier:route:list、base:carrier:route:create、base:carrier:route:update、base:carrier:route:delete
- 请求参数
  - 列表接口：carrierId（查询条件）
  - 新增/编辑接口：Body为线路实体对象
  - 删除接口：id（路径参数）
- 响应格式
  - 统一响应体R<T>
- 调用示例
  - 查询列表：GET /v1/base/carrier-routes/list?carrierId=1
  - 新增：POST /v1/base/carrier-routes/create {线路JSON}

章节来源
- [YcInquiryCarrierRouteController.java:27-58](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierRouteController.java#L27-L58)
- [IYcInquiryCarrierRouteService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierRouteService.java#L9-L10)
- [YcInquiryCarrierRoute.java:14-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrierRoute.java#L14-L63)

### 承运商车辆接口
- 接口路径与方法
  - GET /v1/base/carrier-vehicles/list：按承运商查询车辆列表
  - POST /v1/base/carrier-vehicles/create：新增车辆
  - POST /v1/base/carrier-vehicles/update：编辑车辆
  - POST /v1/base/carrier-vehicles/delete/{id}：删除车辆
- 权限控制
  - base:carrier:vehicle:list、base:carrier:vehicle:create、base:carrier:vehicle:update、base:carrier:vehicle:delete
- 请求参数
  - 列表接口：carrierId（查询条件）
  - 新增/编辑接口：Body为车辆实体对象
  - 删除接口：id（路径参数）
- 响应格式
  - 统一响应体R<T>
- 调用示例
  - 查询列表：GET /v1/base/carrier-vehicles/list?carrierId=1
  - 新增：POST /v1/base/carrier-vehicles/create {车辆JSON}

章节来源
- [YcInquiryCarrierVehicleController.java:27-58](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierVehicleController.java#L27-L58)
- [IYcInquiryCarrierVehicleService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierVehicleService.java#L9-L10)
- [YcInquiryCarrierVehicle.java:14-54](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrierVehicle.java#L14-L54)

## 依赖分析
- 控制器到服务：各控制器均通过构造注入对应服务接口，遵循依赖倒置原则
- 服务到实体：服务接口定义业务契约，实体类承载字段与约束
- 关联查询：承运商详情聚合依赖车辆与线路服务，体现组合而非继承的聚合设计

```mermaid
classDiagram
class YcInquiryGoodsController
class YcInquiryGoodsCategoryController
class YcInquiryCarrierController
class YcInquiryCarrierRouteController
class YcInquiryCarrierVehicleController
class IYcInquiryGoodsService
class IYcInquiryGoodsCategoryService
class IYcInquiryCarrierService
class IYcInquiryCarrierRouteService
class IYcInquiryCarrierVehicleService
class YcInquiryGoods
class YcInquiryGoodsCategory
class YcInquiryCarrier
class YcInquiryCarrierRoute
class YcInquiryCarrierVehicle
YcInquiryGoodsController --> IYcInquiryGoodsService
YcInquiryGoodsCategoryController --> IYcInquiryGoodsCategoryService
YcInquiryCarrierController --> IYcInquiryCarrierService
YcInquiryCarrierRouteController --> IYcInquiryCarrierRouteService
YcInquiryCarrierVehicleController --> IYcInquiryCarrierVehicleService
IYcInquiryGoodsService --> YcInquiryGoods
IYcInquiryGoodsCategoryService --> YcInquiryGoodsCategory
IYcInquiryCarrierService --> YcInquiryCarrier
IYcInquiryCarrierRouteService --> YcInquiryCarrierRoute
IYcInquiryCarrierVehicleService --> YcInquiryCarrierVehicle
```

图表来源
- [YcInquiryGoodsController.java:22-29](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L22-L29)
- [YcInquiryGoodsCategoryController.java:18-24](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsCategoryController.java#L18-L24)
- [YcInquiryCarrierController.java:29-38](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L29-L38)
- [YcInquiryCarrierRouteController.java:19-25](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierRouteController.java#L19-L25)
- [YcInquiryCarrierVehicleController.java:19-25](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierVehicleController.java#L19-L25)
- [IYcInquiryGoodsService.java:11-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsService.java#L11-L17)
- [IYcInquiryGoodsCategoryService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryGoodsCategoryService.java#L9-L10)
- [IYcInquiryCarrierService.java:11-17](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierService.java#L11-L17)
- [IYcInquiryCarrierRouteService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierRouteService.java#L9-L10)
- [IYcInquiryCarrierVehicleService.java:9-10](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/application/service/IYcInquiryCarrierVehicleService.java#L9-L10)

## 性能考虑
- 分页查询：列表接口统一使用分页参数，避免一次性加载大量数据
- 条件过滤：列表接口提供多维过滤参数，便于前端精准筛选
- 聚合查询：承运商详情聚合车辆与线路，建议在调用前确认必要性，避免不必要的跨表查询
- 缓存策略：可对分类列表等静态数据引入缓存，降低数据库压力

## 故障排查指南
- 权限不足
  - 现象：返回权限相关错误
  - 处理：确认用户角色是否具备对应权限标识
- 数据引用冲突
  - 货品删除失败：提示已被询价单明细引用
  - 承运商删除失败：提示已有报价记录
  - 处理：先清理相关引用后再删除
- 参数校验失败
  - 现象：新增/编辑接口返回字段校验错误
  - 处理：根据实体类注解补齐必填字段并满足格式要求
- 业务异常
  - 现象：抛出业务异常
  - 处理：查看异常消息并按提示修正数据状态或引用关系

章节来源
- [YcInquiryGoodsController.java:66-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryGoodsController.java#L66-L78)
- [YcInquiryCarrierController.java:92-104](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/web/controller/YcInquiryCarrierController.java#L92-L104)

## 结论
本模块以清晰的分层架构与统一的响应体设计，提供了基础数据全生命周期的API能力。通过严格的参数校验与业务引用检查，保障了数据的一致性与完整性。建议在生产环境中结合缓存与索引优化进一步提升性能。

## 附录

### 统一响应体说明
- 成功响应：包含状态码与数据体
- 失败响应：包含状态码与错误信息

### 字段约束与示例
- 货品字段约束：见实体类字段注解与说明
- 承运商字段约束：见实体类字段注解与说明
- 分类字段约束：见实体类字段注解与说明
- 路线字段约束：见实体类字段注解与说明
- 车辆字段约束：见实体类字段注解与说明

章节来源
- [YcInquiryGoods.java:15-96](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryGoods.java#L15-L96)
- [YcInquiryCarrier.java:15-96](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrier.java#L15-L96)
- [YcInquiryGoodsCategory.java:13-62](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryGoodsCategory.java#L13-L62)
- [YcInquiryCarrierRoute.java:14-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrierRoute.java#L14-L63)
- [YcInquiryCarrierVehicle.java:14-54](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/base/domain/entity/YcInquiryCarrierVehicle.java#L14-L54)