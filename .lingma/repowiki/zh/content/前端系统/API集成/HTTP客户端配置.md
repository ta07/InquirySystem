# HTTP客户端配置

<cite>
**本文档引用的文件**
- [request.ts](file://inquiry-system-web/src/utils/request.ts)
- [user.ts](file://inquiry-system-web/src/stores/user.ts)
- [auth.ts](file://inquiry-system-web/src/api/auth.ts)
- [vite.config.ts](file://inquiry-system-web/vite.config.ts)
- [index.ts](file://inquiry-system-web/src/router/index.ts)
- [package.json](file://inquiry-system-web/package.json)
- [prod.conf](file://docker/nginx/conf.d/prod.conf)
- [index.ts](file://inquiry-system-web/src/types/index.ts)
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
本文件系统性阐述前端HTTP客户端的配置与最佳实践，围绕以下主题展开：
- Axios实例的创建流程、基础URL与超时配置
- 请求头统一配置、内容类型设置与跨域处理
- 环境变量的使用与开发/生产差异化配置
- 客户端实例扩展、自定义拦截器注册与全局配置
- 网络请求的性能优化、并发控制与请求合并策略

## 项目结构
前端采用Vue 3 + Vite + TypeScript + Element Plus + Pinia + Vue Router技术栈。HTTP客户端位于工具模块中，通过Axios封装统一请求与响应处理，并在API模块中按功能拆分调用。

```mermaid
graph TB
subgraph "前端应用"
A["utils/request.ts<br/>Axios实例与拦截器"]
B["api/*.ts<br/>业务API封装"]
C["stores/user.ts<br/>用户状态与鉴权"]
D["router/index.ts<br/>路由守卫与权限"]
E["vite.config.ts<br/>开发代理与构建配置"]
F["types/index.ts<br/>统一响应类型定义"]
end
subgraph "后端服务"
G["Nginx prod.conf<br/>反向代理与跨域头"]
H["Spring Boot 应用<br/>/api 上下文路径"]
end
A --> B
B --> A
A --> C
C --> D
E --> G
G --> H
A --> F
```

**图表来源**
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [user.ts:1-70](file://inquiry-system-web/src/stores/user.ts#L1-L70)
- [auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)
- [prod.conf:1-19](file://docker/nginx/conf.d/prod.conf#L1-L19)
- [index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)

**章节来源**
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)

## 核心组件
- Axios实例与拦截器：集中配置baseURL、timeout、默认请求头；统一注入Authorization头；统一封装响应校验与错误处理。
- 用户状态与鉴权：从本地存储读取token，写入请求头；在401时触发登出与重定向。
- API模块：按领域拆分，统一通过request.ts发起请求。
- 路由守卫：在访问受保护路由前确保用户已登录并加载用户信息。
- 构建与代理：开发环境通过Vite代理到后端；生产环境通过Nginx反向代理与跨域头设置。

**章节来源**
- [request.ts:6-12](file://inquiry-system-web/src/utils/request.ts#L6-L12)
- [user.ts:8-23](file://inquiry-system-web/src/stores/user.ts#L8-L23)
- [auth.ts:9-11](file://inquiry-system-web/src/api/auth.ts#L9-L11)
- [index.ts:134-163](file://inquiry-system-web/src/router/index.ts#L134-L163)

## 架构总览
HTTP客户端整体工作流如下：

```mermaid
sequenceDiagram
participant UI as "页面组件"
participant API as "API模块"
participant Req as "request.ts(Axios实例)"
participant Store as "Pinia用户状态"
participant Router as "Vue Router"
participant Nginx as "Nginx代理"
participant Backend as "后端服务"
UI->>API : 调用业务API函数
API->>Req : request.post/get(...)
Req->>Store : 读取token并注入Authorization头
Req->>Nginx : 发送请求(/api前缀)
Nginx->>Backend : 转发到后端服务
Backend-->>Nginx : 返回JSON响应
Nginx-->>Req : 透传响应
Req->>Req : 响应拦截器校验code
alt code==200
Req-->>API : 返回data.data
API-->>UI : 渲染结果
else code!=200或异常
Req->>Store : 401时触发logout
Req->>Router : 跳转至登录页
Req-->>API : 抛出错误
API-->>UI : 显示错误消息
end
```

**图表来源**
- [request.ts:14-54](file://inquiry-system-web/src/utils/request.ts#L14-L54)
- [user.ts:39-50](file://inquiry-system-web/src/stores/user.ts#L39-L50)
- [index.ts:134-163](file://inquiry-system-web/src/router/index.ts#L134-L163)
- [vite.config.ts:15-20](file://inquiry-system-web/vite.config.ts#L15-L20)
- [prod.conf:12-18](file://docker/nginx/conf.d/prod.conf#L12-L18)

## 详细组件分析

### Axios实例创建与配置
- 实例创建：通过axios.create初始化，设置baseURL、timeout与默认Content-Type。
- 基础URL：优先使用VITE_API_BASE_URL环境变量，否则回退为'/api'。
- 超时设置：统一30秒超时，避免长时间阻塞。
- 默认请求头：统一设置为application/json;charset=utf-8。

```mermaid
flowchart TD
Start(["创建Axios实例"]) --> BaseURL["解析环境变量VITE_API_BASE_URL<br/>若为空则使用'/api'"]
BaseURL --> Timeout["设置超时时间为30000ms"]
Timeout --> Headers["设置默认Content-Type为application/json;charset=utf-8"]
Headers --> Done(["实例就绪"])
```

**图表来源**
- [request.ts:6-12](file://inquiry-system-web/src/utils/request.ts#L6-L12)

**章节来源**
- [request.ts:6-12](file://inquiry-system-web/src/utils/request.ts#L6-L12)

### 请求拦截器：统一注入Authorization头
- 在请求发送前读取用户token并注入到Authorization头。
- 若无token则不添加，避免无效请求头污染。

```mermaid
flowchart TD
ReqStart(["请求拦截开始"]) --> ReadToken["从Pinia用户状态读取token"]
ReadToken --> HasToken{"是否存在token?"}
HasToken --> |是| AddHeader["在headers中设置Authorization"]
HasToken --> |否| Skip["不修改headers"]
AddHeader --> Next["继续请求"]
Skip --> Next
Next --> ReqEnd(["返回config"])
```

**图表来源**
- [request.ts:15-26](file://inquiry-system-web/src/utils/request.ts#L15-L26)
- [user.ts](file://inquiry-system-web/src/stores/user.ts#L8)

**章节来源**
- [request.ts:15-26](file://inquiry-system-web/src/utils/request.ts#L15-L26)
- [user.ts:8-23](file://inquiry-system-web/src/stores/user.ts#L8-L23)

### 响应拦截器：统一错误处理与401登出
- 成功条件：当响应体中的code为200时视为成功，返回data.data。
- 错误处理：非200时弹出错误消息；若为401则触发登出并跳转登录页。
- 网络异常：从响应体、错误消息或默认值中提取错误信息进行提示。

```mermaid
flowchart TD
RespStart(["响应拦截开始"]) --> ParseRes["读取响应data"]
ParseRes --> CheckCode{"code是否等于200?"}
CheckCode --> |是| ReturnData["返回data.data"]
CheckCode --> |否| ShowMsg["弹出错误消息"]
ShowMsg --> Is401{"是否为401错误?"}
Is401 --> |是| Logout["调用用户store登出"]
Logout --> ToLogin["跳转到登录页"]
Is401 --> |否| Reject["抛出错误"]
ReturnData --> RespEnd(["结束"])
ToLogin --> Reject
Reject --> RespEnd
```

**图表来源**
- [request.ts:29-54](file://inquiry-system-web/src/utils/request.ts#L29-L54)
- [user.ts:39-50](file://inquiry-system-web/src/stores/user.ts#L39-L50)
- [index.ts:134-163](file://inquiry-system-web/src/router/index.ts#L134-L163)

**章节来源**
- [request.ts:29-54](file://inquiry-system-web/src/utils/request.ts#L29-L54)
- [user.ts:39-50](file://inquiry-system-web/src/stores/user.ts#L39-L50)
- [index.ts:134-163](file://inquiry-system-web/src/router/index.ts#L134-L163)

### API模块与调用约定
- API函数统一通过request.ts发起请求，遵循REST风格路径。
- 类型安全：统一使用R<T>作为响应包装类型，便于前端消费。

```mermaid
sequenceDiagram
participant Page as "页面组件"
participant API as "auth.ts"
participant Req as "request.ts"
Page->>API : 调用login(params)
API->>Req : request.post('/v1/auth/login', data)
Req-->>API : 返回R<LoginVO>
API-->>Page : 解析LoginVO并更新用户状态
```

**图表来源**
- [auth.ts:9-11](file://inquiry-system-web/src/api/auth.ts#L9-L11)
- [request.ts:1-57](file://inquiry-system-web/src/utils/request.ts#L1-L57)
- [index.ts:4-9](file://inquiry-system-web/src/types/index.ts#L4-L9)

**章节来源**
- [auth.ts:1-24](file://inquiry-system-web/src/api/auth.ts#L1-L24)
- [index.ts:1-55](file://inquiry-system-web/src/types/index.ts#L1-L55)

### 跨域与代理配置
- 开发环境：Vite服务器配置代理，将/api前缀转发到后端地址，支持changeOrigin。
- 生产环境：Nginx配置反向代理，将/api路径转发至后端服务，并设置必要的上游头。

```mermaid
graph LR
Dev["开发浏览器"] -- "/api*" --> ViteProxy["Vite代理<br/>target=http://localhost:8003"]
Prod["生产浏览器"] -- "/api*" --> Nginx["Nginx反向代理"]
ViteProxy --> Backend["后端服务(8003)"]
Nginx --> Backend
```

**图表来源**
- [vite.config.ts:15-20](file://inquiry-system-web/vite.config.ts#L15-L20)
- [prod.conf:12-18](file://docker/nginx/conf.d/prod.conf#L12-L18)

**章节来源**
- [vite.config.ts:13-21](file://inquiry-system-web/vite.config.ts#L13-L21)
- [prod.conf:12-18](file://docker/nginx/conf.d/prod.conf#L12-L18)

### 环境变量与差异化配置
- 基础URL：通过VITE_API_BASE_URL控制，开发可指向后端域名或代理，生产可指向Nginx入口。
- 依赖声明：项目使用axios与vite，版本在package.json中定义。

**章节来源**
- [request.ts](file://inquiry-system-web/src/utils/request.ts#L7)
- [package.json:13-29](file://inquiry-system-web/package.json#L13-L29)

## 依赖关系分析
- request.ts对axios、Element Plus、Pinia与Vue Router存在直接依赖。
- API模块依赖request.ts与类型定义。
- 用户状态store依赖API模块用于登录/登出/获取信息。
- 路由守卫依赖用户store与Element Plus消息提示。
- 构建配置影响运行时代理行为，生产配置影响跨域头与代理路径。

```mermaid
graph TB
Request["request.ts"] --> Axios["axios"]
Request --> El["element-plus"]
Request --> Store["stores/user.ts"]
Request --> Router["router/index.ts"]
APIAuth["api/auth.ts"] --> Request
APIUser["api/user.ts"] --> Request
APIQuote["api/inquiryQuote.ts"] --> Request
APISheet["api/inquirySheet.ts"] --> Request
Store --> APIAuth
Router --> Store
```

**图表来源**
- [request.ts:1-5](file://inquiry-system-web/src/utils/request.ts#L1-L5)
- [user.ts:1-3](file://inquiry-system-web/src/stores/user.ts#L1-L3)
- [auth.ts](file://inquiry-system-web/src/api/auth.ts#L1)
- [index.ts:1-3](file://inquiry-system-web/src/router/index.ts#L1-L3)

**章节来源**
- [request.ts:1-5](file://inquiry-system-web/src/utils/request.ts#L1-L5)
- [user.ts:1-3](file://inquiry-system-web/src/stores/user.ts#L1-L3)
- [auth.ts](file://inquiry-system-web/src/api/auth.ts#L1)
- [index.ts:1-3](file://inquiry-system-web/src/router/index.ts#L1-L3)

## 性能考虑
- 超时控制：统一30秒超时，避免长时间挂起；可根据接口特性在具体API处覆盖。
- 并发控制：建议在业务层限制同时进行的请求数量，避免资源争用。
- 请求合并：对高频且粒度过细的请求进行合并，减少HTTP往返次数。
- 缓存策略：对静态或低频变更的数据启用缓存，结合ETag或Last-Modified。
- 传输优化：保持默认JSON格式，避免大对象序列化；必要时启用gzip压缩（由后端或Nginx配置）。
- 代理与跨域：开发使用Vite代理，生产使用Nginx反代，减少CORS复杂度与额外头部开销。

[本节为通用指导，无需特定文件引用]

## 故障排查指南
- 401未授权
  - 现象：弹出错误消息并跳转登录页。
  - 排查：确认用户store中token是否存在；检查后端Authorization头名与有效期。
- 网络错误
  - 现象：提示“网络错误”。
  - 排查：检查VITE_API_BASE_URL与代理/Nginx配置；确认后端服务可达与上下文路径正确。
- CORS问题
  - 现象：浏览器控制台出现跨域错误。
  - 排查：开发环境确认Vite代理；生产环境确认Nginx代理与上游头设置。
- 响应非200
  - 现象：弹出后端返回的消息。
  - 排查：根据后端返回的code定位业务逻辑；检查参数与权限。

**章节来源**
- [request.ts:32-52](file://inquiry-system-web/src/utils/request.ts#L32-L52)
- [user.ts:39-50](file://inquiry-system-web/src/stores/user.ts#L39-L50)
- [prod.conf:12-18](file://docker/nginx/conf.d/prod.conf#L12-L18)

## 结论
该HTTP客户端通过Axios实例与拦截器实现了统一的基础URL、超时、请求头与错误处理机制。配合Vite代理与Nginx反向代理，满足开发与生产的差异化需求。建议在实际业务中按需扩展拦截器能力、引入并发控制与请求合并策略，并完善缓存与错误上报机制，以进一步提升稳定性与性能。

[本节为总结性内容，无需特定文件引用]

## 附录

### 环境变量与配置清单
- VITE_API_BASE_URL：基础URL，开发/生产可分别配置
- 开发代理：/api -> http://localhost:8003
- 生产代理：/api -> 后端服务地址，设置Host/X-Real-IP/X-Forwarded-*等头

**章节来源**
- [request.ts](file://inquiry-system-web/src/utils/request.ts#L7)
- [vite.config.ts:15-20](file://inquiry-system-web/vite.config.ts#L15-L20)
- [prod.conf:12-18](file://docker/nginx/conf.d/prod.conf#L12-L18)

### 最佳实践清单
- 自定义拦截器：在现有基础上增加重试、埋点与日志拦截器
- 并发控制：使用信号量或队列限制同时请求数
- 请求合并：对短时间窗口内的相似请求进行合并
- 错误分级：区分网络错误、业务错误与鉴权错误，分别处理
- 类型安全：统一使用R<T>包装响应，增强IDE提示与契约约束

[本节为通用指导，无需特定文件引用]