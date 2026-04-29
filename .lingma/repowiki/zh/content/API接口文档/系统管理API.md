# 系统管理API

<cite>
**本文引用的文件**
- [YcInquiryUserController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java)
- [YcInquiryRoleController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java)
- [YcInquiryMenuController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryMenuController.java)
- [YcInquiryDeptController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryDeptController.java)
- [YcSysLogController.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcSysLogController.java)
- [R.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java)
- [YcInquiryUser.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryUser.java)
- [YcInquiryRole.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryRole.java)
- [YcInquiryMenu.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryMenu.java)
- [YcInquiryDept.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryDept.java)
- [IYcInquiryUserService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryUserService.java)
- [IYcInquiryRoleService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryRoleService.java)
- [IYcInquiryMenuService.java](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryMenuService.java)
- [user.ts](file://inquiry-system-web/src/api/user.ts)
- [request.ts](file://inquiry-system-web/src/utils/request.ts)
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
本文件为系统管理模块的API接口文档，覆盖用户管理、角色管理、菜单管理、部门管理和系统日志五大核心功能。文档提供每个接口的HTTP方法、URL路径、请求参数、响应格式与权限要求，并结合统一响应体与权限注解说明，帮助前后端开发者准确理解与使用接口。

## 项目结构
系统采用后端Spring Boot + 前端Vue的分层架构，系统管理相关接口集中在后端的system模块中，通过REST控制器对外提供服务；前端通过Axios封装的请求工具与后端交互。

```mermaid
graph TB
subgraph "前端"
FE_API["前端API模块<br/>user.ts 等"]
FE_REQ["请求封装<br/>request.ts"]
end
subgraph "后端"
CTRL_USER["用户控制器<br/>YcInquiryUserController"]
CTRL_ROLE["角色控制器<br/>YcInquiryRoleController"]
CTRL_MENU["菜单控制器<br/>YcInquiryMenuController"]
CTRL_DEPT["部门控制器<br/>YcInquiryDeptController"]
CTRL_LOG["日志控制器<br/>YcSysLogController"]
SVC_USER["用户服务接口<br/>IYcInquiryUserService"]
SVC_ROLE["角色服务接口<br/>IYcInquiryRoleService"]
SVC_MENU["菜单服务接口<br/>IYcInquiryMenuService"]
end
FE_API --> FE_REQ
FE_REQ --> CTRL_USER
FE_REQ --> CTRL_ROLE
FE_REQ --> CTRL_MENU
FE_REQ --> CTRL_DEPT
FE_REQ --> CTRL_LOG
CTRL_USER --> SVC_USER
CTRL_ROLE --> SVC_ROLE
CTRL_MENU --> SVC_MENU
```

图表来源
- [YcInquiryUserController.java:1-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L1-L77)
- [YcInquiryRoleController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java#L1-L63)
- [YcInquiryMenuController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryMenuController.java#L1-L63)
- [YcInquiryDeptController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryDeptController.java#L1-L63)
- [YcSysLogController.java:1-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcSysLogController.java#L1-L59)
- [IYcInquiryUserService.java:1-40](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryUserService.java#L1-L40)
- [IYcInquiryRoleService.java:1-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryRoleService.java#L1-L11)
- [IYcInquiryMenuService.java:1-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryMenuService.java#L1-L23)
- [user.ts:1-22](file://inquiry-system-web/src/api/user.ts#L1-L22)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)

章节来源
- [YcInquiryUserController.java:1-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L1-L77)
- [YcInquiryRoleController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java#L1-L63)
- [YcInquiryMenuController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryMenuController.java#L1-L63)
- [YcInquiryDeptController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryDeptController.java#L1-L63)
- [YcSysLogController.java:1-59](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcSysLogController.java#L1-L59)
- [user.ts:1-22](file://inquiry-system-web/src/api/user.ts#L1-L22)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)

## 核心组件
- 统一响应体 R：所有接口返回统一结构，包含code、message、data、success字段，便于前端统一处理。
- 权限控制：基于注解进行权限校验，如 system:user:list、system:role:create 等。
- 分页查询：用户列表、日志列表支持分页参数 current、size 以及可选过滤条件。
- 密码加密：用户新增/更新时对密码进行BCrypt加密处理。

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [YcInquiryUserController.java:28-76](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L76)

## 架构总览
系统管理API遵循“控制器-服务-数据访问”的分层设计，控制器负责接收请求、校验权限与参数，服务层负责业务逻辑，数据模型映射数据库表结构。

```mermaid
sequenceDiagram
participant FE as "前端"
participant AX as "Axios封装<br/>request.ts"
participant CTRL as "控制器<br/>YcInquiryUserController"
participant SVC as "服务接口<br/>IYcInquiryUserService"
participant RSP as "统一响应体<br/>R"
FE->>AX : 发送HTTP请求
AX->>CTRL : 转发请求携带Token
CTRL->>CTRL : 权限校验Sa-Token注解
CTRL->>SVC : 调用业务方法
SVC-->>CTRL : 返回业务结果
CTRL->>RSP : 包装统一响应
RSP-->>AX : 返回统一响应体
AX-->>FE : 前端解析并展示
```

图表来源
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [YcInquiryUserController.java:1-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L1-L77)
- [IYcInquiryUserService.java:1-40](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryUserService.java#L1-L40)
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)

## 详细组件分析

### 用户管理接口
- 接口前缀：/v1/system/user
- 支持功能：分页列表、详情查询、新增、编辑、删除
- 权限要求：system:user:list、system:user:create、system:user:update、system:user:delete
- 请求参数与响应格式：见下表

接口一览
- GET /v1/system/user/list
  - 权限：system:user:list
  - 查询参数：current（默认1）、size（默认10）、keyword（可选）
  - 响应：分页用户列表
- GET /v1/system/user/detail/{id}
  - 权限：system:user:list
  - 路径参数：id（Long）
  - 响应：用户详情
- POST /v1/system/user/create
  - 权限：system:user:create
  - 请求体：用户对象（密码将被自动加密）
  - 响应：成功/失败
- POST /v1/system/user/update
  - 权限：system:user:update
  - 请求体：用户对象（若提供新密码则加密更新）
  - 响应：成功/失败
- POST /v1/system/user/delete/{id}
  - 权限：system:user:delete
  - 路径参数：id（Long）
  - 响应：成功/失败

请求体字段（用户）
- 字段：username、realName、phone、email、avatar、deptId、carrierId、portalUid、status、isDeleted 等
- 关键说明：密码在新增/更新时由后端加密处理

章节来源
- [YcInquiryUserController.java:28-76](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L28-L76)
- [YcInquiryUser.java:1-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryUser.java#L1-L78)
- [IYcInquiryUserService.java:1-40](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryUserService.java#L1-L40)

### 角色管理接口
- 接口前缀：/v1/system/role
- 支持功能：列表、详情、新增、编辑、删除
- 权限要求：system:role:list、system:role:create、system:role:update、system:role:delete

接口一览
- GET /v1/system/role/list
  - 权限：system:role:list
  - 响应：角色列表
- GET /v1/system/role/detail/{id}
  - 权限：system:role:list
  - 路径参数：id（Long）
  - 响应：角色详情
- POST /v1/system/role/create
  - 权限：system:role:create
  - 请求体：角色对象
  - 响应：成功/失败
- POST /v1/system/role/update
  - 权限：system:role:update
  - 请求体：角色对象
  - 响应：成功/失败
- POST /v1/system/role/delete/{id}
  - 权限：system:role:delete
  - 路径参数：id（Long）
  - 响应：成功/失败

请求体字段（角色）
- 字段：roleName、roleCode、roleDesc、roleSort、dataScope、status、isDeleted 等

章节来源
- [YcInquiryRoleController.java:25-61](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java#L25-L61)
- [YcInquiryRole.java:1-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryRole.java#L1-L66)
- [IYcInquiryRoleService.java:1-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryRoleService.java#L1-L11)

### 菜单管理接口
- 接口前缀：/v1/system/menu
- 支持功能：列表、详情、新增、编辑、删除
- 权限要求：system:menu:list、system:menu:create、system:menu:update、system:menu:delete

接口一览
- GET /v1/system/menu/list
  - 权限：system:menu:list
  - 响应：菜单列表（含children字段，用于构建树形结构）
- GET /v1/system/menu/detail/{id}
  - 权限：system:menu:list
  - 路径参数：id（Long）
  - 响应：菜单详情
- POST /v1/system/menu/create
  - 权限：system:menu:create
  - 请求体：菜单对象（含parentId、menuType、path、component、sort、hidden、keepAlive等）
  - 响应：成功/失败
- POST /v1/system/menu/update
  - 权限：system:menu:update
  - 请求体：菜单对象
  - 响应：成功/失败
- POST /v1/system/menu/delete/{id}
  - 权限：system:menu:delete
  - 路径参数：id（Long）
  - 响应：成功/失败

请求体字段（菜单）
- 字段：parentId、menuName、menuCode、menuType、icon、path、component、sort、hidden、keepAlive、status、isDeleted 等
- 特殊：children 为树形结构的子节点集合（服务端构建）

章节来源
- [YcInquiryMenuController.java:25-61](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryMenuController.java#L25-L61)
- [YcInquiryMenu.java:1-87](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryMenu.java#L1-L87)
- [IYcInquiryMenuService.java:1-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryMenuService.java#L1-L23)

### 部门管理接口
- 接口前缀：/v1/system/dept
- 支持功能：列表、详情、新增、编辑、删除
- 权限要求：system:dept:list、system:dept:create、system:dept:update、system:dept:delete

接口一览
- GET /v1/system/dept/list
  - 权限：system:dept:list
  - 响应：部门列表
- GET /v1/system/dept/detail/{id}
  - 权限：system:dept:list
  - 路径参数：id（Long）
  - 响应：部门详情
- POST /v1/system/dept/create
  - 权限：system:dept:create
  - 请求体：部门对象（含parentId、deptName、deptCode、sort等）
  - 响应：成功/失败
- POST /v1/system/dept/update
  - 权限：system:dept:update
  - 请求体：部门对象
  - 响应：成功/失败
- POST /v1/system/dept/delete/{id}
  - 权限：system:dept:delete
  - 路径参数：id（Long）
  - 响应：成功/失败

请求体字段（部门）
- 字段：parentId、deptName、deptCode、sort、status、isDeleted 等

章节来源
- [YcInquiryDeptController.java:25-61](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryDeptController.java#L25-L61)
- [YcInquiryDept.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryDept.java#L1-L63)

### 系统日志接口
- 接口前缀：/v1/system/log
- 支持功能：列表、详情、删除、清空
- 权限要求：system:log:list、system:log:delete、system:log:clear

接口一览
- GET /v1/system/log/list
  - 权限：system:log:list
  - 查询参数：current（默认1）、size（默认10）、logType（可选）、title（可选）、startTime（可选）、endTime（可选）
  - 响应：分页日志列表
- GET /v1/system/log/detail/{id}
  - 权限：system:log:list
  - 路径参数：id（Long）
  - 响应：日志详情
- POST /v1/system/log/delete/{id}
  - 权限：system:log:delete
  - 路径参数：id（Long）
  - 响应：成功/失败
- POST /v1/system/log/clear
  - 权限：system:log:clear
  - 响应：成功/失败

章节来源
- [YcSysLogController.java:24-57](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcSysLogController.java#L24-L57)

### 统一响应格式与错误处理
- 统一响应体字段
  - code：状态码（成功为200）
  - message：提示信息
  - data：实际数据
  - success：是否成功
- 错误处理
  - 前端Axios拦截器：当code不为200或网络异常时弹出错误提示，并在401时跳转登录
  - 后端统一返回：通过R类构造成功/失败响应

章节来源
- [R.java:1-45](file://inquiry-system-api/src/main/java/top/yskc/inquiry/common/R.java#L1-L45)
- [request.ts:28-54](file://inquiry-system-web/src/utils/request.ts#L28-L54)

### 权限与安全
- 权限注解：控制器方法上使用权限注解（如 system:user:list），未授权将被拒绝
- Token传递：前端请求拦截器自动在请求头添加Authorization字段
- 密码处理：用户密码在新增/更新时由后端BCrypt加密

章节来源
- [YcInquiryUserController.java:30-71](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L30-L71)
- [request.ts:14-26](file://inquiry-system-web/src/utils/request.ts#L14-L26)

### 数据模型与树形结构
- 用户/角色/部门/菜单/日志均对应独立的数据实体类，包含基础字段（租户ID、创建人、创建时间、修改人、修改时间、状态、删除标记）与业务字段
- 菜单支持children字段，用于前端渲染树形菜单

章节来源
- [YcInquiryUser.java:1-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryUser.java#L1-L78)
- [YcInquiryRole.java:1-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryRole.java#L1-L66)
- [YcInquiryDept.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryDept.java#L1-L63)
- [YcInquiryMenu.java:1-87](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryMenu.java#L1-L87)

## 依赖分析
- 控制器到服务接口：各控制器依赖对应的服务接口，实现业务逻辑解耦
- 服务接口到实体：服务接口面向实体类进行CRUD操作
- 前端到后端：前端通过API模块与请求封装与后端交互

```mermaid
graph LR
CTRL_USER["YcInquiryUserController"] --> SVC_USER["IYcInquiryUserService"]
CTRL_ROLE["YcInquiryRoleController"] --> SVC_ROLE["IYcInquiryRoleService"]
CTRL_MENU["YcInquiryMenuController"] --> SVC_MENU["IYcInquiryMenuService"]
SVC_USER --> ENT_USER["YcInquiryUser"]
SVC_ROLE --> ENT_ROLE["YcInquiryRole"]
SVC_MENU --> ENT_MENU["YcInquiryMenu"]
```

图表来源
- [YcInquiryUserController.java:1-77](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryUserController.java#L1-L77)
- [YcInquiryRoleController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryRoleController.java#L1-L63)
- [YcInquiryMenuController.java:1-63](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/web/controller/YcInquiryMenuController.java#L1-L63)
- [IYcInquiryUserService.java:1-40](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryUserService.java#L1-L40)
- [IYcInquiryRoleService.java:1-11](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryRoleService.java#L1-L11)
- [IYcInquiryMenuService.java:1-23](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/application/service/IYcInquiryMenuService.java#L1-L23)
- [YcInquiryUser.java:1-78](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryUser.java#L1-L78)
- [YcInquiryRole.java:1-66](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryRole.java#L1-L66)
- [YcInquiryMenu.java:1-87](file://inquiry-system-api/src/main/java/top/yskc/inquiry/modules/system/domain/entity/YcInquiryMenu.java#L1-L87)

## 性能考虑
- 分页查询：用户列表与日志列表均支持分页，建议前端传入合理size以避免一次性加载过多数据
- 密码加密：新增/更新用户时进行BCrypt加密，注意在高并发场景下的CPU开销
- 权限注解：控制器方法上的权限校验在请求进入业务逻辑前执行，减少无效调用

## 故障排查指南
- 401未登录：前端拦截器检测到响应code为401时会清除本地token并跳转登录页
- 请求失败：响应code非200时，前端弹出错误提示；网络异常时也会统一提示
- 参数校验：前端传参需符合接口定义，如分页参数current、size与可选过滤参数

章节来源
- [request.ts:28-54](file://inquiry-system-web/src/utils/request.ts#L28-L54)

## 结论
系统管理API提供了完善的用户、角色、菜单、部门与日志管理能力，统一的响应格式与权限控制保证了接口的一致性与安全性。建议前后端在联调时严格遵循接口规范与权限要求，确保系统稳定运行。

## 附录
- 前端调用示例（参考）
  - 用户列表：GET /v1/system/user/list（携带current、size、keyword）
  - 用户详情：GET /v1/system/user/detail/{id}
  - 新增用户：POST /v1/system/user/create（请求体为用户对象）
  - 更新用户：POST /v1/system/user/update（请求体为用户对象）
  - 删除用户：POST /v1/system/user/delete/{id}

章节来源
- [user.ts:1-22](file://inquiry-system-web/src/api/user.ts#L1-L22)