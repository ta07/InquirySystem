# InquirySystem 测试计划

## Context

InquirySystem（询价系统）目前处于开发中阶段，系统管理模块（用户/角色/菜单/部门）和登录认证已完成，但基础数据、询价业务、报价、比价、中标、订单等核心模块尚未开发完成。用户需要一名**纯测试助手**，负责在开发过程中持续进行质量验证，发现 Bug 必须报告并分析根因，但不修改任何代码。

## 测试工作范围与约束

### 我的角色边界
- **只做测试相关动作**：代码审阅、接口调用验证、页面功能验证、Bug 分析与报告
- **不修改代码**：不编辑任何 `.java`、`.vue`、`.ts`、`.sql`、`.yml` 等源文件
- **不执行开发命令**：不执行 `mvn compile`、不构建前端、不修改数据库结构
- **只读分析**：通过日志、代码走读、接口响应分析来定位问题

### 测试覆盖范围（按开发进度动态调整）
1. **系统管理模块**（已开发）：用户、角色、菜单、部门的 CRUD 和权限校验
2. **登录认证模块**（已开发）：登录、登出、Token 生命周期、权限拦截
3. **基础数据模块**（待开发）：物料、物料分类、供应商管理
4. **询价业务模块**（待开发）：询价单状态机、审批流、发布/截止/废标
5. **报价管理模块**（待开发）：供应商报价、报价截止控制
6. **比价与中标模块**（待开发）：多维度比价、选标/流标
7. **采购订单模块**（待开发）：订单生成、状态跟踪
8. **非功能需求**：性能指标、安全规范、兼容性

## 最节省资源的测试策略

### 1. 代码基线审阅（开发前拦截）
在开发 AI 提交每个模块后，我先做**代码静态走读**，在功能部署前发现明显问题。这比跑通全流程后再返工成本低得多。

### 2. 接口契约先行验证
PRD 中已定义了完整的接口规范（路径、参数、响应格式）。每完成一个 Controller，我先通过 `curl`/日志分析验证接口契约是否符合 PRD，不依赖前端页面联调。

### 3. 分层验证，不重复测试
- **后端**：聚焦业务逻辑、数据权限、状态机流转、异常处理
- **前端**：聚焦页面渲染、交互流程、路由权限、表单校验
- **不重复测试**：后端已验证的接口响应格式，前端不再逐字段验证

### 4. 关键路径优先
按 PRD 优先级执行：
- P0（询价单、报价）→ 每次迭代必测
- P1（物料、供应商、比价、中标、工作台）→ 模块完成后集中测试
- P2（订单、SSO）→ 延后测试

### 5. 利用现有基础设施
- Docker MySQL：直接查库验证数据写入正确性
- Docker Redis：验证 Sa-Token Session、自增序列
- 后端日志：`docker logs yskc-inquiry-api` 分析异常堆栈
- Knife4j 文档：验证接口是否注册成功

## 已发现 Bug 清单

### BUG-001：admin 账号密码校验失败（阻断性）

**现象**：前端登录页面输入 `admin / admin123`，提示"用户名或密码错误"。后端日志确认用户已查到，但 `BCryptPasswordEncoder.matches()` 返回 `false`。

**根因分析**：
- 数据库初始化脚本（`docker/mysql/init/01-init.sql:506`、`02-auth.sql:168`）中 admin 的密码字段为：
  ```
  $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO
  ```
- 该 BCrypt hash 后半段存在明显重复模式（`iAt6Z5EO` 出现两次），**极大概率是手动拼接的伪 hash，而非真正使用 `BCryptPasswordEncoder.encode("admin123")` 生成的合法哈希值**。
- 因此 `passwordEncoder.matches("admin123", hash)` 必然返回 `false`。

**影响面**：
- 阻断所有登录操作，无法进入系统进行任何功能验证
- PRD 附录 C.1 明确声明默认密码为 `admin123`，实际基线数据与文档不一致

**建议修复方向（供开发 AI 参考）**：
1. 在 Java 中执行 `new BCryptPasswordEncoder().encode("admin123")` 生成合法 hash
2. 更新 `01-init.sql` 和 `02-auth.sql` 中的密码字段
3. 重新执行数据库初始化（或单独 UPDATE admin 密码）
4. 验证登录成功

### BUG-002：登录密码错误时响应码不符合 PRD 规范（中等）—— 已修复

**现象**：PRD E.2.1 明确规定"用户名或密码错误"应返回 `code=401`，但实际后端返回 `code=500`。

**根因分析**：
- `LoginController:48,56` 抛出 `new BizException("用户名或密码错误")`，使用无参构造，默认 `code=500`
- `BizException` 类中无参构造固定设置 `this.code = 500`
- `GlobalExceptionHandler` 捕获后直接透传 `e.getCode()`，即 500
- 正确做法应抛出 `new BizException(401, "用户名或密码错误")`

**修复验证**：开发 AI 已将 `LoginController:50,58` 改为 `new BizException(401, "用户名或密码错误")`，代码层面已修复。

### BUG-003：`YcInquiryMenuServiceImpl.buildMenuTree` 潜在 NPE（低）—— 已修复

**现象**：菜单树构建时如果某条记录的 `sort` 字段为 null，会抛出 `NullPointerException`。

**根因分析**：
- `YcInquiryMenuServiceImpl:39` 使用了 `tree.sort(Comparator.comparing(YcInquiryMenu::getSort))`
- `Comparator.comparing()` 在提取值为 null 时会直接抛 NPE

**修复验证**：开发 AI 已将排序逻辑改为 `Comparator.comparing(m -> m.getSort() == null ? 0 : m.getSort())`，代码层面已修复。

### BUG-004：用户管理接口未实现分页，与 PRD 定义不符（中等）—— 已修复

**现象**：PRD 4.1.1 明确规定 `/v1/system/user/list` 支持分页参数（`current`、`size`、`keyword`），但当前 `YcInquiryUserController.list()` 直接返回 `R.ok(userService.list())`，未做分页。

**根因分析**：
- `YcInquiryUserServiceImpl.pageList()` 已经实现了带 keyword 搜索的分页逻辑
- 但 `YcInquiryUserController` 中没有提供调用 `pageList` 的接口

**修复验证**：开发 AI 已将 `YcInquiryUserController.list()` 改为接收 `current`、`size`、`keyword` 参数并调用 `pageList()`，代码层面已修复。

---

## 开发迭代后新发现 Bug 清单（2026-04-28）

### 高优先级

#### BUG-005：系统缺少接口级权限拦截（高）

**现象**：`SaTokenConfig` 仅配置了登录校验，所有 `/v1/**` 接口（除登录外）只需携带有效 Token 即可访问，没有按权限点进行拦截。

**根因分析**：
- `SaTokenConfig` 中只调用 `StpUtil.checkLogin()`，未调用 `StpUtil.checkPermission()`
- 所有 Controller 方法上都没有 `@SaCheckPermission` 或自定义权限注解
- 这意味着普通采购专员可以调用超级管理员专属接口（如用户删除、角色管理）

**影响面**：
- 严重安全漏洞，RBAC 权限体系形同虚设
- 任何登录用户都可以执行任何操作

**定位文件**：`SaTokenConfig.java`、所有 `*Controller.java`

---

#### BUG-006：创建询价单时货品明细数据丢失（高）

**现象**：前端新建询价单页面填写了货品明细，但保存后数据库中只有主表记录，明细表 `yc_inquiry_sheet_detail` 无数据。

**根因分析**：
- 前端 `inquiry/sheet/create.vue` 提交的数据包含 `detailList` 数组
- 后端 `YcInquirySheet` 实体类中没有 `detailList` 字段，该数据在反序列化时被忽略
- `YcInquirySheetServiceImpl.createSheet()` 只执行 `baseMapper.insert(sheet)`，未对 `yc_inquiry_sheet_detail` 做插入操作

**影响面**：
- 询价单创建后看不到货品明细，后续报价、比价都无法进行
- 核心业务流程断裂

**定位文件**：`YcInquirySheetServiceImpl.java:42`、`YcInquirySheet.java`

---

#### BUG-007：承运商"我的询价"查询逻辑错误 + 前端未传 carrierId（高）

**现象**：承运商视角的"我的询价"列表显示了所有公开询价单，而不是仅显示被邀请的或自己应该看到的。

**根因分析**：
- 后端 `YcInquiryQuoteServiceImpl.getMySheets()` 查询条件是 `status = 4`（询价中），没有按承运商 ID 过滤邀请关系
- 前端 `my-list.vue` 调用 `getMySheets()` 时没有传 `carrierId` 参数
- 后端接口 `/v1/inquiry/quote/my-sheets` 虽然声明了 `@RequestParam(required = false) Long carrierId`，但当前端不传时，逻辑上变成了查全部

**影响面**：
- 承运商可以看到所有询价单，包括未邀请自己的
- 报价时 `carrierId` 可能为 null，导致数据归属混乱

**定位文件**：`YcInquiryQuoteServiceImpl.java:32`、`YcInquiryQuoteController.java:27`、`inquiryQuote.ts:3`

---

### 中优先级

#### BUG-008：询价单编号生成存在并发安全隐患（中）

**现象**：高并发场景下可能生成重复的询价单编号。

**根因分析**：
- `YcInquirySheetServiceImpl.generateSheetNo()` 使用 `synchronized` 关键字 + 数据库查询最后一条记录来生成序号
- `synchronized` 只在单 JVM 实例内有效，多实例部署（Docker/K8s 多副本）时会失效
- PRD 明确要求"基于 Redis 自增，每天重置序号"，但当前实现未使用 Redis

**影响面**：
- 并发创建询价单时可能产生重复编号，违反唯一约束导致报错

**定位文件**：`YcInquirySheetServiceImpl.java:114`

---

#### BUG-009：创建询价单未保存邀请承运商关系（中）

**现象**：邀请询价方式下，创建询价单时选择了承运商，但发布后承运商看不到该询价单。

**根因分析**：
- `createSheet()` 只插入主表，未处理 `yc_inquiry_sheet_carrier` 关联表
- 发布接口 `publish()` 也没有生成关联记录
- PRD 要求发布后生成 `sheet_carrier` 关联记录

**影响面**：
- 邀请询价功能无法使用，承运商无法收到邀请

**定位文件**：`YcInquirySheetServiceImpl.java:42`、`YcInquirySheetServiceImpl.java:70`

---

#### BUG-010：前端询价单列表页缺少按状态的操作按钮（中）

**现象**：PRD 8.2.2 明确规定询价单列表应根据状态显示不同操作按钮，但当前列表页只有"详情"和"删除"。

**根因分析**：
- `inquiry/sheet/index.vue` 操作列固定为详情+删除
- 缺少：草稿→编辑/提交审批、待审批→（审批人视角审批）、审批通过→发布、询价中→截止/废标、报价截止→开始比价 等按钮

**影响面**：
- 用户无法在列表页快速操作，必须进入详情页才能操作，效率低
- 与 PRD 交互设计不符

**定位文件**：`inquiry/sheet/index.vue:52`

---

#### BUG-011：`YcInquiryQuoteController.mySheets` 接口存在参数篡改风险（中）

**现象**：`/v1/inquiry/quote/my-sheets` 接口由前端传入 `carrierId`，恶意用户可以传入任意 ID 查看其他承运商数据。

**根因分析**：
- 接口定义 `@RequestParam(required = false) Long carrierId`
- 正确做法应从当前登录 Session 中获取用户关联的承运商 ID

**影响面**：
- 数据越权访问，承运商 A 可以查看承运商 B 的询价单

**定位文件**：`YcInquiryQuoteController.java:27`

---

#### BUG-012：废标接口前端未传废标原因（中）

**现象**：前端点击废标后直接调用 `abortSheet(id)`，没有输入和传递废标原因。

**根因分析**：
- 后端 `abort` 接口支持接收 `reason`（`@RequestBody(required = false) Map<String, Object> params`）
- 前端 `api/inquirySheet.ts:39` 和 `detail.vue:119` 都没有传 body
- 详情页也没有提供废标原因的输入框

**影响面**：
- 废标后无法追溯原因，不符合业务审计要求

**定位文件**：`api/inquirySheet.ts:39`、`inquiry/sheet/detail.vue:117`

---

### 低优先级

#### BUG-013：比价分析接口存在 N+1 查询性能问题（低）

**现象**：比价分析时，每个报价记录都单独查询一次承运商信息。

**根因分析**：
- `YcInquiryCompareController.compare()` 在 `for` 循环内调用 `carrierService.getById(q.getCarrierId())`
- 如果有 10 家承运商报价，会发起 10 次数据库查询
- 应使用 `IN` 查询一次性获取所有承运商

**影响面**：
- 报价数量多时接口响应慢

**定位文件**：`YcInquiryCompareController.java:61`

---

#### BUG-014：使用了已废弃的 `BigDecimal.ROUND_HALF_UP` 常量（低）

**现象**：Java 编译时产生 deprecation 警告。

**根因分析**：
- `YcInquiryCompareController:101` 使用 `BigDecimal.ROUND_HALF_UP`
- Java 9+ 已废弃该常量，应改用 `RoundingMode.HALF_UP`

**定位文件**：`YcInquiryCompareController.java:101`

---

#### BUG-015：前端状态枚举不完整（低）

**现象**：前端页面缺少对已驳回、已流标、已废标、已生成订单等状态的显示。

**根因分析**：
- `inquiry/sheet/index.vue`、`inquiry/sheet/detail.vue`、`inquiry/sheet/create.vue` 中的 `statusMap` 只定义到 7（已中标）
- 缺少：8=已驳回、9=已流标、10=已废标、11=已生成订单

**影响面**：
- 这些状态下的询价单显示为"-"或默认样式，用户体验差

**定位文件**：多个前端 `.vue` 文件

---

#### BUG-016：多个 Controller 的 create/update 缺少参数校验（低）

**现象**：接口接收 `@RequestBody` 但没有加 `@Valid`，必填字段为空也能保存。

**根因分析**：
- `YcInquiryGoodsController`、`YcInquiryCarrierController`、`YcInquirySheetController` 等的 `create`/`update` 方法都没有 `@Valid`
- 只有 `LoginController.login()` 有 `@Valid`

**影响面**：
- 可以保存空名称、空编码等不合法数据，破坏数据完整性

**定位文件**：多个 `*Controller.java`

---

#### BUG-017：承运商车辆/线路接口 RESTful 路径不规范（低）

**现象**：车辆、线路接口嵌套在承运商路径下，不符合 RESTful 资源独立原则。

**根因分析**：
- 当前路径：`/v1/base/carrier/vehicle/list`、`/v1/base/carrier/route/list`
- 推荐路径：`/v1/base/carrier-vehicles`、`/v1/base/carrier-routes` 或 `/v1/base/carriers/{id}/vehicles`

**定位文件**：`YcInquiryCarrierController.java:90,120`

---

#### BUG-018：删除操作缺少关联数据校验（低）

**现象**：删除承运商、货品等基础数据时，没有检查是否被询价单引用。

**根因分析**：
- 多个 Controller 的 `delete` 直接调用 `removeById()`
- 没有前置校验：如删除承运商前检查是否有报价记录、删除货品前检查是否有询价单明细引用

**影响面**：
- 删除基础数据后，历史询价单、报价单出现关联数据缺失（外键逻辑孤儿数据）

**定位文件**：多个 `*Controller.java`

## 验证方法

1. **接口验证**：直接查看后端日志确认接口返回码和异常信息
2. **数据库验证**：通过 `docker exec mysql` 查询表数据确认写入状态
3. **前端验证**：通过浏览器预览或截图确认页面渲染和交互
4. **全流程验证**：按 PRD 中的正常/异常流程逐步执行，记录每一步实际结果
