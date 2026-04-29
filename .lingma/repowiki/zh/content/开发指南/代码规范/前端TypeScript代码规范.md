# 前端TypeScript代码规范

<cite>
**本文引用的文件**
- [package.json](file://inquiry-system-web/package.json)
- [tsconfig.json](file://inquiry-system-web/tsconfig.json)
- [vite.config.ts](file://inquiry-system-web/vite.config.ts)
- [main.ts](file://inquiry-system-web/src/main.ts)
- [App.vue](file://inquiry-system-web/src/App.vue)
- [router/index.ts](file://inquiry-system-web/src/router/index.ts)
- [stores/user.ts](file://inquiry-system-web/src/stores/user.ts)
- [utils/request.ts](file://inquiry-system-web/src/utils/request.ts)
- [types/index.ts](file://inquiry-system-web/src/types/index.ts)
- [api/auth.ts](file://inquiry-system-web/src/api/auth.ts)
- [api/user.ts](file://inquiry-system-web/src/api/user.ts)
- [layouts/default.vue](file://inquiry-system-web/src/layouts/default.vue)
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
本规范面向 Vue 3 + TypeScript 的前端工程，旨在统一代码风格与最佳实践，覆盖组件命名、接口定义、状态管理、API 调用、路由配置、页面组织、代码格式化、文件命名以及 Git 提交与代码审查标准。本文以仓库现有实现为依据，提炼出可执行的规范条目与流程图示。

## 项目结构
前端工程位于 inquiry-system-web 目录，采用 Vite + Vue 3 + TypeScript + Pinia + Element Plus 技术栈。核心目录与职责如下：
- src/api：按业务模块划分的 API 层，封装对后端接口的调用
- src/components：通用组件（当前仓库未提供具体组件文件）
- src/layouts：布局组件，包含默认布局与侧边栏、面包屑等子组件
- src/pages：页面级组件，按业务模块组织
- src/router：路由定义与全局前置守卫
- src/stores：Pinia 状态管理
- src/utils：通用工具，如请求封装
- src/types：全局类型定义
- src/assets：静态资源
- 根目录配置：package.json、tsconfig.json、vite.config.ts 等

```mermaid
graph TB
subgraph "应用入口"
MAIN["main.ts"]
APP["App.vue"]
end
subgraph "路由与布局"
ROUTER["router/index.ts"]
LAYOUT["layouts/default.vue"]
end
subgraph "状态管理"
STORE_USER["stores/user.ts"]
end
subgraph "HTTP与类型"
UTILS_REQ["utils/request.ts"]
TYPES_IDX["types/index.ts"]
end
subgraph "API层"
API_AUTH["api/auth.ts"]
API_USER["api/user.ts"]
end
MAIN --> APP
APP --> ROUTER
ROUTER --> LAYOUT
ROUTER --> STORE_USER
LAYOUT --> STORE_USER
STORE_USER --> API_AUTH
API_AUTH --> UTILS_REQ
API_USER --> UTILS_REQ
UTILS_REQ --> TYPES_IDX
```

**图表来源**
- [main.ts:1-22](file://inquiry-system-web/src/main.ts#L1-L22)
- [App.vue:1-17](file://inquiry-system-web/src/App.vue#L1-L17)
- [router/index.ts:1-166](file://inquiry-system-web/src/router/index.ts#L1-L166)
- [layouts/default.vue:1-213](file://inquiry-system-web/src/layouts/default.vue#L1-L213)
- [stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [types/index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)
- [api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [api/user.ts:1-22](file://inquiry-system-web/src/api/user.ts#L1-L22)

**章节来源**
- [package.json:1-31](file://inquiry-system-web/package.json#L1-L31)
- [tsconfig.json:1-26](file://inquiry-system-web/tsconfig.json#L1-L26)
- [vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)

## 核心组件
- 应用入口与插件注册：在入口文件中完成 Pinia、路由、UI 组件库的安装与挂载
- 路由系统：集中定义路由表与全局前置守卫，实现登录态校验与权限控制
- 状态管理：使用 Pinia 定义用户 Store，集中管理 token、用户信息、菜单与权限
- 请求封装：基于 Axios 封装统一请求实例，内置请求/响应拦截器与错误处理
- 类型体系：统一响应体与业务实体类型，确保前后端契约一致

**章节来源**
- [main.ts:1-22](file://inquiry-system-web/src/main.ts#L1-L22)
- [router/index.ts:1-166](file://inquiry-system-web/src/router/index.ts#L1-L166)
- [stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [types/index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)

## 架构总览
下图展示从前端到后端的整体调用链路与关键节点：

```mermaid
sequenceDiagram
participant Browser as "浏览器"
participant Router as "路由守卫"
participant Store as "用户Store"
participant API as "API模块"
participant HTTP as "请求封装"
participant Server as "后端服务"
Browser->>Router : "导航到受保护路由"
Router->>Store : "检查登录态/加载用户信息"
Store->>API : "调用登录/菜单/用户信息接口"
API->>HTTP : "发起HTTP请求"
HTTP->>Server : "携带Authorization头"
Server-->>HTTP : "返回统一响应体"
HTTP-->>API : "解析成功数据/处理错误"
API-->>Store : "更新token/用户信息/权限"
Store-->>Router : "通过守卫"
Router-->>Browser : "渲染目标页面"
```

**图表来源**
- [router/index.ts:134-163](file://inquiry-system-web/src/router/index.ts#L134-L163)
- [stores/user.ts:16-37](file://inquiry-system-web/src/stores/user.ts#L16-L37)
- [api/auth.ts:9-23](file://inquiry-system-web/src/api/auth.ts#L9-L23)
- [utils/request.ts:6-54](file://inquiry-system-web/src/utils/request.ts#L6-L54)

## 详细组件分析

### 组件命名规范
- 页面组件：采用 PascalCase（如 Dashboard、SystemUser），路径层级对应业务域
- 工具组件：采用小驼峰命名（如 sidebarItem、breadcrumb），用于布局或复用片段
- 布局组件：采用语义化名称（如 default.vue），作为容器组件承载页面

建议补充：
- 页面组件文件夹名使用 kebab-case（如 base/goods），组件文件名使用 PascalCase（index.vue）
- 复用性高的基础组件放入 src/components，避免与页面组件混杂

**章节来源**
- [layouts/default.vue:1-213](file://inquiry-system-web/src/layouts/default.vue#L1-L213)
- [router/index.ts:7-131](file://inquiry-system-web/src/router/index.ts#L7-L131)

### 接口定义规范（TypeScript）
- 接口与类型：使用 PascalCase（如 R、LoginVO、UserInfo、MenuVO）
- 属性：使用 camelCase（如 realName、menuCode、keepAlive）
- 统一响应体：R<T> 包含 code、message、data、success 字段，便于拦截器统一处理
- 参数类型：API 方法参数使用明确的接口类型，避免 any

**章节来源**
- [types/index.ts:4-54](file://inquiry-system-web/src/types/index.ts#L4-L54)
- [api/auth.ts:4-23](file://inquiry-system-web/src/api/auth.ts#L4-L23)
- [api/user.ts:3-21](file://inquiry-system-web/src/api/user.ts#L3-L21)

### 状态管理规范（Pinia）
- Store 命名：使用 useXxxPattern（如 useUserStore），导出为函数式 Store
- 状态定义：明确 ref/state、computed/getters、async actions 的职责边界
- 数据持久化：token 存储于 localStorage，随登录成功写入
- 权限判断：hasPermission 支持通配符 '*'，简化权限控制

```mermaid
flowchart TD
Start(["进入用户Store"]) --> DefineState["定义状态<br/>token/userInfo/menus/permissions"]
DefineState --> Getters["计算属性<br/>isLoggedIn"]
Getters --> Actions["异步Action<br/>login/loadUserInfo/loadMenus/logout/hasPermission"]
Actions --> Persist["本地存储/清理"]
Persist --> End(["完成"])
```

**图表来源**
- [stores/user.ts:6-68](file://inquiry-system-web/src/stores/user.ts#L6-L68)

**章节来源**
- [stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)

### API 调用规范
- 请求封装：Axios 实例，支持 baseURL、超时、Content-Type 设置
- 请求拦截器：自动注入 Authorization 头（token 存在时）
- 响应拦截器：统一校验 code=200，错误时弹窗提示；401 时清空状态并跳转登录
- API 模块：按业务拆分（auth.ts、user.ts），方法返回泛型化的数据

```mermaid
sequenceDiagram
participant Page as "页面组件"
participant API as "API模块"
participant Req as "请求封装"
participant Srv as "后端服务"
Page->>API : "调用登录/列表/详情等接口"
API->>Req : "post/get(...)"
Req->>Req : "请求拦截器注入Authorization"
Req->>Srv : "发送HTTP请求"
Srv-->>Req : "返回统一响应体"
Req->>Req : "响应拦截器校验code/处理401"
Req-->>API : "返回data或抛错"
API-->>Page : "返回业务数据"
```

**图表来源**
- [utils/request.ts:6-54](file://inquiry-system-web/src/utils/request.ts#L6-L54)
- [api/auth.ts:9-23](file://inquiry-system-web/src/api/auth.ts#L9-L23)
- [api/user.ts:3-21](file://inquiry-system-web/src/api/user.ts#L3-L21)

**章节来源**
- [utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [api/user.ts:1-22](file://inquiry-system-web/src/api/user.ts#L1-L22)

### 路由配置规范
- 路由命名：使用语义化 name（如 SystemUser、InquirySheet），与 meta.title 对齐
- 路由守卫：全局 beforeEach 实现登录态校验、用户信息与菜单加载、401 处理
- 权限控制：meta.permission 与 Store.hasPermission 协作，实现细粒度访问控制
- 动态导入：页面组件懒加载，提升首屏性能

```mermaid
flowchart TD
Enter(["导航开始"]) --> NoAuth{"是否免登录?"}
NoAuth --> |是| Allow["直接放行"]
NoAuth --> |否| CheckLogin{"是否已登录?"}
CheckLogin --> |否| ToLogin["重定向至登录页"]
CheckLogin --> |是| LoadInfo{"是否已加载用户信息?"}
LoadInfo --> |否| Fetch["加载用户信息/菜单"]
Fetch --> FetchOK{"加载成功?"}
FetchOK --> |否| Expire["标记过期/清空状态/跳登录"]
FetchOK --> |是| Next["继续导航"]
LoadInfo --> |是| Next
Allow --> End(["结束"])
ToLogin --> End
Expire --> End
Next --> End
```

**图表来源**
- [router/index.ts:134-163](file://inquiry-system-web/src/router/index.ts#L134-L163)

**章节来源**
- [router/index.ts:1-166](file://inquiry-system-web/src/router/index.ts#L1-L166)

### 页面组件组织
- 页面结构：布局组件承载菜单、面包屑、主内容区；页面组件通过 router-view 嵌套
- 组件复用：SidebarItem、Breadcrumb 等子组件在 default.vue 中复用
- Props 定义：页面内使用 Composition API 的 ref/computed，对外 props 通过类型约束

**章节来源**
- [layouts/default.vue:1-213](file://inquiry-system-web/src/layouts/default.vue#L1-L213)

### 代码格式化与类型检查
- ESLint：脚本提供 lint 能力，建议结合编辑器自动修复
- TypeScript：脚本提供 typecheck，确保类型安全
- 编译选项：严格模式、路径别名、模块解析策略等已在 tsconfig.json 中配置

**章节来源**
- [package.json:6-11](file://inquiry-system-web/package.json#L6-L11)
- [tsconfig.json:2-25](file://inquiry-system-web/tsconfig.json#L2-L25)

### 文件命名规范
- .vue 文件：页面组件使用 PascalCase 文件名（如 index.vue），目录使用 kebab-case（如 base/goods）
- 类型定义：统一放置于 src/types/index.ts，接口名 PascalCase，属性 camelCase
- 路由与页面：路由 path 使用 kebab-case，name 使用 PascalCase

**章节来源**
- [router/index.ts:7-131](file://inquiry-system-web/src/router/index.ts#L7-L131)
- [types/index.ts:4-54](file://inquiry-system-web/src/types/index.ts#L4-L54)

### Git 提交信息规范与代码审查标准
- 提交信息规范（建议）：type(scope): subject，如 feat(auth): 新增登录接口；fix(router): 修复权限判断逻辑
- 代码审查标准（建议）：
  - 必须通过 typecheck 与 lint
  - 新增/修改接口需同步更新 types/index.ts
  - 路由新增页面需补充 meta.title 与权限标识
  - API 新增字段需在拦截器层面兼容

[本节为通用实践建议，不直接分析具体文件，故无“章节来源”]

## 依赖分析
- 运行时依赖：vue、vue-router、pinia、axios、element-plus 及其图标
- 开发依赖：typescript、vite、@vitejs/plugin-vue、sass、unocss、vue-tsc
- 构建配置：Vite 别名 @ 指向 src，开发服务器代理 /api 到后端服务

```mermaid
graph LR
Pkg["package.json 依赖声明"] --> Vue["vue"]
Pkg --> Router["vue-router"]
Pkg --> Pinia["pinia"]
Pkg --> Axios["axios"]
Pkg --> EP["element-plus"]
TS["tsconfig.json 编译选项"] --> Alias["@ 路径别名"]
ViteCfg["vite.config.ts"] --> Proxy["/api 代理"]
Vue --> AppMain["main.ts 应用入口"]
Router --> AppMain
Pinia --> AppMain
EP --> AppMain
```

**图表来源**
- [package.json:13-29](file://inquiry-system-web/package.json#L13-L29)
- [tsconfig.json:18-21](file://inquiry-system-web/tsconfig.json#L18-L21)
- [vite.config.ts:8-21](file://inquiry-system-web/vite.config.ts#L8-L21)
- [main.ts:10-19](file://inquiry-system-web/src/main.ts#L10-L19)

**章节来源**
- [package.json:1-31](file://inquiry-system-web/package.json#L1-L31)
- [tsconfig.json:1-26](file://inquiry-system-web/tsconfig.json#L1-L26)
- [vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)

## 性能考虑
- 路由懒加载：页面组件动态导入，减少初始包体积
- 本地存储：token 与侧边栏状态本地持久化，避免重复请求与状态丢失
- 图标注册：一次性注册 Element Plus 图标，避免重复注册开销
- 请求缓存：建议在 Store 或页面层增加简单缓存策略，避免重复请求相同数据

[本节提供通用指导，不直接分析具体文件，故无“章节来源”]

## 故障排查指南
- 登录态异常：检查 Store 中 token 是否存在，拦截器是否正确注入 Authorization
- 401 未登录：响应拦截器会触发登出并跳转登录，确认后端返回 code 与消息
- 路由无法访问：确认路由守卫中 hasPermission 逻辑与 meta.permission 是否匹配
- 类型报错：运行 typecheck，核对 types/index.ts 与 API 返回结构一致性

**章节来源**
- [utils/request.ts:30-53](file://inquiry-system-web/src/utils/request.ts#L30-L53)
- [router/index.ts:134-163](file://inquiry-system-web/src/router/index.ts#L134-L163)
- [stores/user.ts:52-55](file://inquiry-system-web/src/stores/user.ts#L52-L55)
- [types/index.ts:4-54](file://inquiry-system-web/src/types/index.ts#L4-L54)

## 结论
本规范以现有工程为基础，总结了组件命名、接口定义、状态管理、API 调用、路由与页面组织、格式化与类型检查、文件命名及 Git 与审查建议。建议在团队内推广并持续演进，确保代码一致性与可维护性。

## 附录
- 关键实现参考路径：
  - 应用入口与插件注册：[main.ts:1-22](file://inquiry-system-web/src/main.ts#L1-L22)
  - 路由与守卫：[router/index.ts:1-166](file://inquiry-system-web/src/router/index.ts#L1-L166)
  - 用户 Store：[stores/user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
  - 请求封装：[utils/request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
  - 类型定义：[types/index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)
  - API 示例：[api/auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)、[api/user.ts:1-22](file://inquiry-system-web/src/api/user.ts#L1-L22)
  - 默认布局：[layouts/default.vue:1-213](file://inquiry-system-web/src/layouts/default.vue#L1-L213)