# InquirySystem（询价系统）产品设计文档

> **文档类型**：产品设计文档（PRD）
> **文档版本**：v1.0
> **编制日期**：2026-04-27
> **编制人**：需求大师
> **适用对象**：开发AI
> **关联文档**：`需求大师.md`（需求总纲）、`CLAUDE.md`（项目规范）

---

## 文档变更记录

| 版本 | 日期 | 编制人 | 变更内容 |
|------|------|--------|----------|
| v1.0 | 2026-04-27 | 需求大师 | 初始版本，基于现有代码基线整理完整产品设计 |

---

## 一、产品概述

### 1.1 产品定位

InquirySystem（询价系统）是云山科技采购业务的核心支撑系统，覆盖「询价发起 → 供应商报价 → 比价分析 → 确定中标 → 生成采购订单」全链路，替代原有的邮件/Excel线下询价模式。

### 1.2 产品目标

| 目标维度 | 具体目标 |
|----------|----------|
| 流程线上化 | 询价全流程线上化，状态可追溯，审批有记录 |
| 供应商集中管理 | 统一供应商档案、资质、评级、黑名单管理 |
| 比价智能化 | 多维度报价对比，历史价格参考，可视化分析 |
| 权限精细化 | 基于RBAC的页面级+按钮级权限控制，数据权限隔离 |
| 门户集成 | 预留SSO单点登录能力，对接云山门户 |

### 1.3 使用对象（用户画像）

| 角色 | 画像描述 | 核心诉求 |
|------|----------|----------|
| 系统管理员 | IT运维人员，负责系统配置和账号管理 | 用户/角色/菜单/部门的灵活配置 |
| 采购经理 | 采购部门负责人，管理团队询价业务 | 审批询价单、查看团队数据、比价决策 |
| 采购专员 | 一线采购人员，执行具体询价工作 | 快速创建询价单、跟踪报价进度、生成订单 |
| 供应商 | 外部合作供应商，接收询价并报价 | 及时收到询价通知、便捷提交报价、查看中标结果 |

### 1.4 技术基线（已确定，不可变更）

| 层级 | 技术选型 | 版本 | 说明 |
|------|----------|------|------|
| 后端 | Java + Spring Boot | 1.8 / 2.7.18 | 必须使用Java 8 |
| 后端 | MyBatis-Plus | 3.5.5 | 雪花算法主键 |
| 后端 | Sa-Token | 1.37.0 | Token认证 |
| 后端 | Knife4j | 4.3.0 | API文档 |
| 前端 | Vue + TypeScript + Vite | 3.4 / 5.2 | 组合式API |
| 前端 | Element Plus | 2.7 | UI组件库 |
| 前端 | Pinia | 2.1 | 状态管理 |
| 数据库 | MySQL | 5.7 | utf8mb4，共库manus_uat |
| 缓存 | Redis | 7 | database 7 |
| 部署 | Docker + Docker Compose | - | 容器化 |

---

## 二、产品架构

### 2.1 系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        用户层                                │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │ 系统管理员 │  │ 采购经理  │  │ 采购专员  │  │ 供应商   │   │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘   │
└────────────────────────┬────────────────────────────────────┘
                         │ HTTPS
┌────────────────────────▼────────────────────────────────────┐
│                      前端层 (Vue 3)                          │
│  ┌──────────────┐ ┌──────────────┐ ┌─────────────────────┐  │
│  │   登录/SSO   │ │   业务页面    │ │   系统管理页面       │  │
│  └──────────────┘ └──────────────┘ └─────────────────────┘  │
└────────────────────────┬────────────────────────────────────┘
                         │ /api
┌────────────────────────▼────────────────────────────────────┐
│                      后端层 (Spring Boot)                    │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────┐   │
│  │ 认证模块  │ │ 系统管理  │ │ 询价业务  │ │   SSO模块    │   │
│  │ /v1/auth │ │ /v1/sys  │ │ /v1/inq  │ │  /v1/sso     │   │
│  └──────────┘ └──────────┘ └──────────┘ └──────────────┘   │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐                    │
│  │ Sa-Token │ │ MyBatis  │ │ 全局异常  │                    │
│  │  认证    │ │  Plus    │ │  处理     │                    │
│  └──────────┘ └──────────┘ └──────────┘                    │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                      数据层                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  MySQL 5.7   │  │  Redis 7     │  │  云山门户SSO     │  │
│  │  manus_uat   │  │  database 7  │  │  (预留对接)      │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 功能模块全景

```
InquirySystem
├── ⚙️ 系统管理（已完成）
│   ├── 用户管理
│   ├── 角色管理
│   ├── 菜单管理
│   └── 部门管理
├── 📦 基础数据（待开发）
│   ├── 物料管理
│   ├── 物料分类
│   └── 供应商管理
├── 📝 询价管理（待开发）
│   ├── 询价单管理（创建/审批/发布/截止）
│   ├── 报价管理（供应商报价/采购方查看）
│   ├── 比价分析（多维度对比/图表）
│   └── 中标管理（选标/审批/通知）
├── 📋 采购订单（待开发）
│   └── 订单管理（生成/审批/跟踪）
└── 🔐 系统安全（已完成）
    ├── 登录认证（Sa-Token）
    ├── RBAC权限控制
    └── SSO对接（预留）
```

---

## 三、核心业务流程

### 3.1 询价主流程

```
┌──────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐
│ 采购需求  │───►│ 创建询价单 │───►│ 提交审批  │───►│ 审批通过  │
└──────────┘    └──────────┘    └──────────┘    └─────┬────┘
                                                       │
┌──────────┐    ┌──────────┐    ┌──────────┐         │
│ 生成订单  │◄───│ 确定中标  │◄───│ 比价分析  │◄────────┘
└──────────┘    └──────────┘    └──────────┘
     ▲                                    ▲
     │                                    │
└────┴────┐    ┌──────────┐    ┌────────┴────┐
│ 报价截止 │◄───│ 供应商报价 │◄───│ 发布给供应商 │
└──────────┘    └──────────┘    └─────────────┘
```

### 3.2 询价单状态机（核心）

```
                    ┌─────────────┐
                    │    草稿     │
                    │  (draft)    │
                    └──────┬──────┘
                           │ 提交审批
                           ▼
              ┌────────────────────────┐
              │       待审批           │
              │   (pending_approve)    │
              └───────────┬────────────┘
          审批驳回 │       │ 审批通过
                  ▼       ▼
            ┌─────────┐ ┌─────────────┐
            │  已驳回  │ │  审批通过    │
            │(rejected)│ │(approved)   │
            └─────────┘ └──────┬──────┘
                               │ 发布询价
                               ▼
                        ┌─────────────┐
                        │   询价中    │
                        │ (inquiring) │
                        └──────┬──────┘
                               │ 手动/自动截止
                               ▼
                        ┌─────────────┐
                        │  报价截止   │
                        │  (closed)   │
                        └──────┬──────┘
                               │ 开始比价
                               ▼
                        ┌─────────────┐
                        │   比价中    │
                        │ (comparing) │
                        └──────┬──────┘
              流标 │       │ 确认中标
                  ▼       ▼
            ┌─────────┐ ┌─────────────┐
            │  已流标  │ │   已中标    │
            │ (failed) │ │  (awarded)  │
            └─────────┘ └──────┬──────┘
                               │ 生成订单
                               ▼
                        ┌─────────────┐
                        │ 已生成订单  │
                        │(ordered)    │
                        └─────────────┘

特殊转换：
- 任何非终态 → 废标（abort）
- 已驳回 → 可编辑后重新提交审批
- 已流标 → 可重新发起询价
```

### 3.3 权限控制流程

```
用户请求 ──► Sa-Token拦截器 ──► 检查登录状态 ──► 未登录返回401
                                    │
                                    ▼
                              已登录，获取Token
                                    │
                                    ▼
                         从Session获取用户ID和权限
                                    │
                                    ▼
                         对比请求接口所需权限
                                    │
                          ┌─────────┴─────────┐
                          ▼                   ▼
                      有权限              无权限
                          │                   │
                          ▼                   ▼
                      放行执行            返回403
```

---

## 四、功能需求（已开发模块基线）

> 以下模块代码已存在于代码库中，开发AI接手后应**先理解再扩展**，不可随意破坏现有结构。

### 4.1 系统管理（已开发）

#### 4.1.1 用户管理

**功能描述**：
- 用户的增删改查，分页列表展示
- 用户状态管理（有效/无效）
- 用户与角色绑定（通过 `yc_inquiry_user_role` 关联表）
- 密码采用 BCrypt 加密
- 预留 `portal_uid` 字段用于SSO对接

**数据实体**：`YcInquiryUser`（表 `yc_inquiry_user`）

**已有接口**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 列表 | GET | /v1/system/user/list | system:user:list |
| 详情 | GET | /v1/system/user/detail/{id} | system:user:list |
| 新增 | POST | /v1/system/user/create | system:user:create |
| 编辑 | POST | /v1/system/user/update | system:user:update |
| 删除 | POST | /v1/system/user/delete/{id} | system:user:delete |

**已有前端页面**：`pages/system/user/index.vue`

#### 4.1.2 角色管理

**功能描述**：
- 角色的增删改查
- 角色与菜单权限绑定（通过 `yc_inquiry_role_menu` 关联表）
- 数据权限范围配置：全部数据 / 本部门 / 本部门及子部门 / 仅本人 / 自定义

**预设角色**：

| 角色编码 | 角色名称 | 数据权限 |
|----------|----------|----------|
| super_admin | 超级管理员 | 全部数据 |
| purchase_manager | 采购经理 | 本部门及子部门 |
| purchase_specialist | 采购专员 | 仅本人数据 |
| supplier | 供应商 | 仅本人数据 |

**数据实体**：`YcInquiryRole`（表 `yc_inquiry_role`）

**已有接口**：`/v1/system/role/**`

**已有前端页面**：`pages/system/role/index.vue`

#### 4.1.3 菜单管理

**功能描述**：
- 菜单的增删改查
- 菜单树形结构维护
- 菜单类型：目录(1) / 菜单(2) / 按钮(3)
- 权限标识 `menu_code` 与前端路由权限绑定

**数据实体**：`YcInquiryMenu`（表 `yc_inquiry_menu`）

**已有接口**：`/v1/system/menu/**`

**已有前端页面**：`pages/system/menu/index.vue`

#### 4.1.4 部门管理

**功能描述**：
- 部门的增删改查
- 部门树形结构维护
- 用户按部门归属

**数据实体**：`YcInquiryDept`（表 `yc_inquiry_dept`）

**已有接口**：`/v1/system/dept/**`

**已有前端页面**：`pages/system/dept/index.vue`

#### 4.1.5 认证模块

**功能描述**：
- 账号密码登录（BCrypt校验）
- 登录成功后 Sa-Token 生成 Token
- Session 存储用户基本信息（tenantId, username, realName, permissions）
- 登出清除 Token
- 获取当前登录用户信息和菜单树

**已有接口**：

| 接口 | 方法 | 路径 | 认证 |
|------|------|------|------|
| 登录 | POST | /v1/auth/login | 否 |
| 登出 | POST | /v1/auth/logout | 是 |
| 用户信息 | GET | /v1/auth/info | 是 |
| 用户菜单 | GET | /v1/auth/menus | 是 |

**已有前端页面**：`pages/login/index.vue`

---

## 五、功能需求（待开发模块）

### 5.1 物料管理（P1）

#### 5.1.1 物料档案

**用例**：UC-MAT-001 物料维护

**前置条件**：用户已登录且具有 `base:material:list` 权限

**正常流程**：
1. 用户进入物料管理页面
2. 系统展示物料列表（支持按名称/编码搜索、按分类筛选）
3. 用户点击「新增」，填写物料信息并保存
4. 系统校验编码唯一性后保存物料

**异常流程**：
- E1：物料编码已存在 → 系统提示「物料编码已存在」
- E2：必填字段为空 → 系统提示「请填写必填项」

**数据字段**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键，雪花算法 |
| material_code | varchar(50) | 是 | 物料编码，唯一 |
| material_name | varchar(100) | 是 | 物料名称 |
| category_id | bigint | 是 | 所属分类ID |
| spec | varchar(255) | 否 | 规格型号 |
| unit | varchar(20) | 是 | 计量单位 |
| reference_price | decimal(18,4) | 否 | 参考单价 |
| description | text | 否 | 物料描述 |
| image_url | varchar(500) | 否 | 物料图片 |
| status | tinyint | 是 | 1有效 0无效 |

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 列表 | GET | /v1/base/material/list | base:material:list |
| 详情 | GET | /v1/base/material/detail/{id} | base:material:list |
| 新增 | POST | /v1/base/material/create | base:material:create |
| 编辑 | POST | /v1/base/material/update | base:material:update |
| 删除 | POST | /v1/base/material/delete/{id} | base:material:delete |

**前端页面**：`pages/base/material/index.vue`

#### 5.1.2 物料分类

**用例**：UC-MAT-002 分类维护

**功能描述**：
- 多级分类树维护（最多3级）
- 分类编码唯一
- 分类下有物料时禁止删除

**数据字段**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| parent_id | bigint | 是 | 父分类ID，0为顶级 |
| category_code | varchar(50) | 是 | 分类编码，唯一 |
| category_name | varchar(50) | 是 | 分类名称 |
| sort | int | 是 | 排序 |

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 树形列表 | GET | /v1/base/material-category/tree |
| 新增 | POST | /v1/base/material-category/create |
| 编辑 | POST | /v1/base/material-category/update |
| 删除 | POST | /v1/base/material-category/delete/{id} |

**前端页面**：`pages/base/material-category/index.vue`

### 5.2 供应商管理（P1）

#### 5.2.1 供应商档案

**用例**：UC-SUP-001 供应商维护

**前置条件**：用户已登录且具有 `base:supplier:list` 权限

**正常流程**：
1. 用户进入供应商管理页面
2. 系统展示供应商列表（支持按名称/状态搜索）
3. 用户新增供应商，填写基本信息和资质信息
4. 系统保存供应商，初始化合作状态为「潜在」

**供应商状态流转**：

```
潜在 ──► 合作中 ──► 暂停
  │        │
  └────────┴──► 黑名单
```

**数据字段**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| supplier_code | varchar(50) | 是 | 供应商编码，唯一 |
| supplier_name | varchar(100) | 是 | 供应商名称 |
| credit_code | varchar(50) | 否 | 统一社会信用代码 |
| contact_name | varchar(50) | 否 | 联系人 |
| contact_phone | varchar(20) | 否 | 联系人电话 |
| address | varchar(255) | 否 | 地址 |
| bank_name | varchar(100) | 否 | 开户行 |
| bank_account | varchar(50) | 否 | 银行账号 |
| qualification_url | varchar(500) | 否 | 资质附件URL |
| cooperation_status | tinyint | 是 | 1潜在 2合作中 3暂停 4黑名单 |
| rating | varchar(10) | 否 | A/B/C/D |

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 列表 | GET | /v1/base/supplier/list | base:supplier:list |
| 详情 | GET | /v1/base/supplier/detail/{id} | base:supplier:list |
| 新增 | POST | /v1/base/supplier/create | base:supplier:create |
| 编辑 | POST | /v1/base/supplier/update | base:supplier:update |
| 删除 | POST | /v1/base/supplier/delete/{id} | base:supplier:delete |

**前端页面**：`pages/base/supplier/index.vue`

#### 5.2.2 供应商供应品类

**功能描述**：
- 维护供应商可供应的物料分类
- 询价时可按品类筛选供应商

**数据表**：`yc_inquiry_supplier_material`（供应商-物料分类关联表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| supplier_id | bigint | 供应商ID |
| category_id | bigint | 物料分类ID |

### 5.3 询价单管理（P0 - 核心业务）

#### 5.3.1 询价单创建

**用例**：UC-INQ-001 创建询价单

**前置条件**：用户已登录且具有 `inquiry:sheet:create` 权限

**正常流程**：
1. 用户点击「新建询价单」
2. 系统展示询价单表单：
   - 基本信息：询价单标题、询价方式、报价截止时间
   - 物料明细：从物料库选择物料，填写数量、期望交期
   - 邀请供应商：从供应商库选择（可多选），或选择「公开询价」
   - 附件：上传图纸/技术规范（可选）
3. 用户点击「保存草稿」或「提交审批」
4. 系统保存询价单，状态为「草稿」或「待审批」

**询价方式**：

| 方式 | 说明 | 适用场景 |
|------|------|----------|
| 邀请询价 | 指定供应商邀请报价 | 已有合作供应商，定向询价 |
| 公开询价 | 所有符合条件的供应商可见 | 新物料，广泛征集报价 |
| 竞价 | 多轮报价，实时可见排名（预留） | 标准化物料，价格敏感 |

**数据表**：`yc_inquiry_sheet`（主表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_no | varchar(50) | 是 | 询价单编号，唯一，规则：XQ+年月日+4位序号 |
| title | varchar(200) | 是 | 询价标题 |
| inquiry_type | tinyint | 是 | 1邀请询价 2公开询价 3竞价 |
| quote_deadline | datetime | 是 | 报价截止时间 |
| status | tinyint | 是 | 状态码，见3.2状态机 |
| remark | text | 否 | 备注 |
| create_user | bigint | 是 | 创建人 |
| create_dept | bigint | 是 | 创建部门 |

**数据表**：`yc_inquiry_sheet_detail`（明细表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| material_id | bigint | 是 | 物料ID |
| quantity | decimal(18,4) | 是 | 数量 |
| unit | varchar(20) | 是 | 单位 |
| expected_delivery | date | 否 | 期望交期 |
| remark | varchar(500) | 否 | 行备注 |

**数据表**：`yc_inquiry_sheet_supplier`（邀请供应商关联表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| supplier_id | bigint | 是 | 供应商ID |
| invite_status | tinyint | 是 | 1待确认 2已确认 3已拒绝 |

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 列表 | GET | /v1/inquiry/sheet/list | inquiry:sheet:list |
| 详情 | GET | /v1/inquiry/sheet/detail/{id} | inquiry:sheet:list |
| 新增 | POST | /v1/inquiry/sheet/create | inquiry:sheet:create |
| 编辑 | POST | /v1/inquiry/sheet/update | inquiry:sheet:update |
| 提交审批 | POST | /v1/inquiry/sheet/submit/{id} | inquiry:sheet:update |
| 审批通过 | POST | /v1/inquiry/sheet/approve | inquiry:sheet:approve |
| 审批驳回 | POST | /v1/inquiry/sheet/reject | inquiry:sheet:approve |
| 发布 | POST | /v1/inquiry/sheet/publish/{id} | inquiry:sheet:publish |
| 截止 | POST | /v1/inquiry/sheet/close/{id} | inquiry:sheet:close |
| 废标 | POST | /v1/inquiry/sheet/abort/{id} | inquiry:sheet:abort |

**前端页面**：
- `pages/inquiry/sheet/index.vue`（列表）
- `pages/inquiry/sheet/create.vue`（创建/编辑）
- `pages/inquiry/sheet/detail.vue`（详情，含审批操作）

#### 5.3.2 数据权限规则

| 角色 | 可见范围 |
|------|----------|
| 超级管理员 | 全部询价单 |
| 采购经理 | 本部门及子部门创建的询价单 |
| 采购专员 | 仅自己创建的询价单 |
| 供应商 | 仅被邀请的询价单 |

### 5.4 报价管理（P0）

#### 5.4.1 供应商报价

**用例**：UC-QUO-001 提交报价

**前置条件**：供应商已登录，且被邀请参与某询价单

**正常流程**：
1. 供应商进入「我的询价」列表
2. 系统展示该供应商被邀请且状态为「询价中」的询价单
3. 供应商点击「去报价」，查看询价单明细
4. 供应商按物料行填写：
   - 报价单价（含税/不含税）
   - 数量
   - 总价（自动计算）
   - 税率
   - 交货日期
   - 备注
5. 供应商可「保存草稿」或「提交报价」
6. 系统保存报价记录，状态为「已报价」

**异常流程**：
- E1：超过报价截止时间 → 系统提示「报价已截止，无法提交」
- E2：未填写完整报价 → 系统提示「请完成所有物料的报价」

**数据表**：`yc_inquiry_quote`（报价主表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| supplier_id | bigint | 是 | 供应商ID |
| total_amount | decimal(18,4) | 是 | 报价总金额 |
| tax_rate | decimal(5,2) | 否 | 税率 |
| delivery_days | int | 否 | 交货天数 |
| remark | text | 否 | 报价备注 |
| status | tinyint | 是 | 1草稿 2已提交 3已撤回 4已中标 |
| quote_time | datetime | 是 | 报价时间 |

**数据表**：`yc_inquiry_quote_detail`（报价明细表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| quote_id | bigint | 是 | 报价主表ID |
| sheet_detail_id | bigint | 是 | 询价单明细ID |
| unit_price | decimal(18,4) | 是 | 单价 |
| quantity | decimal(18,4) | 是 | 数量 |
| total_price | decimal(18,4) | 是 | 行总价 |
| delivery_date | date | 否 | 交货日期 |
| remark | varchar(500) | 否 | 行备注 |

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 我的询价列表 | GET | /v1/inquiry/quote/my-sheets | inquiry:quote:list |
| 提交报价 | POST | /v1/inquiry/quote/submit | inquiry:quote:submit |
| 修改报价 | POST | /v1/inquiry/quote/update | inquiry:quote:submit |
| 撤回报价 | POST | /v1/inquiry/quote/withdraw/{id} | inquiry:quote:submit |
| 查看报价列表（采购方） | GET | /v1/inquiry/quote/list-by-sheet | inquiry:quote:list |

**前端页面**：
- `pages/inquiry/quote/my-list.vue`（供应商视角）
- `pages/inquiry/quote/edit.vue`（供应商填写报价）

### 5.5 比价分析（P1）

#### 5.5.1 报价对比

**用例**：UC-CMP-001 比价分析

**前置条件**：询价单状态为「报价截止」或「比价中」

**功能描述**：
1. 系统展示该询价单的所有供应商报价
2. 按物料行横向对比：
   - 各供应商单价、总价、交期
   - 与参考单价/历史均价的差异（红绿标注）
3. 支持排序：按总价升序/降序、按交期升序
4. 综合评分（预留）：价格分 + 交期分 + 质量分

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 获取比价数据 | GET | /v1/inquiry/compare/{sheetId} |
| 获取历史价格 | GET | /v1/inquiry/compare/history-price |

**前端页面**：`pages/inquiry/compare/index.vue`

**图表需求**：
- 柱状图：各供应商分项报价对比（使用 ECharts）
- 折线图：物料历史采购价格趋势

### 5.6 中标管理（P1）

#### 5.6.1 选标

**用例**：UC-BID-001 确认中标

**前置条件**：询价单状态为「比价中」

**选标方式**：

| 方式 | 说明 |
|------|------|
| 整单中标 | 选择一家供应商中标全部物料 |
| 分物料中标 | 不同物料选择不同供应商中标 |

**数据表**：`yc_inquiry_bid_result`（中标结果表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| quote_id | bigint | 是 | 中标报价ID |
| sheet_detail_id | bigint | 否 | 分物料中标时的明细ID |
| bid_amount | decimal(18,4) | 是 | 中标金额 |
| bid_reason | varchar(500) | 否 | 中标原因 |
| bid_time | datetime | 是 | 中标时间 |

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 确认中标 | POST | /v1/inquiry/bid/confirm |
| 中标详情 | GET | /v1/inquiry/bid/detail/{sheetId} |
| 流标 | POST | /v1/inquiry/bid/fail/{sheetId} |

**前端页面**：`pages/inquiry/bid/index.vue`

### 5.7 采购订单（P2）

#### 5.7.1 订单生成

**用例**：UC-ORD-001 生成采购订单

**前置条件**：询价单状态为「已中标」

**正常流程**：
1. 用户在询价单详情页点击「生成采购订单」
2. 系统自动生成采购订单，带入中标信息：
   - 供应商信息
   - 物料明细、数量、单价、总价
   - 交货日期
3. 订单状态为「待审批」
4. 提交审批后发送给供应商确认

**数据表**：`yc_inquiry_purchase_order`（订单主表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| order_no | varchar(50) | 是 | 订单编号，CG+年月日+4位序号 |
| sheet_id | bigint | 是 | 来源询价单ID |
| supplier_id | bigint | 是 | 供应商ID |
| total_amount | decimal(18,4) | 是 | 订单总金额 |
| status | tinyint | 是 | 1待确认 2已确认 3生产中 4已发货 5已收货 6已关闭 |
| remark | text | 否 | 备注 |

**数据表**：`yc_inquiry_purchase_order_detail`（订单明细表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| order_id | bigint | 是 | 订单ID |
| material_id | bigint | 是 | 物料ID |
| quantity | decimal(18,4) | 是 | 数量 |
| unit_price | decimal(18,4) | 是 | 单价 |
| total_price | decimal(18,4) | 是 | 行总价 |

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 列表 | GET | /v1/order/manage/list |
| 详情 | GET | /v1/order/manage/detail/{id} |
| 从询价单生成 | POST | /v1/order/manage/generate |
| 供应商确认 | POST | /v1/order/manage/confirm/{id} |
| 更新发货 | POST | /v1/order/manage/ship/{id} |
| 确认收货 | POST | /v1/order/manage/receive/{id} |

**前端页面**：`pages/order/manage/index.vue`

---

## 六、数据模型详细设计

### 6.1 已建表（系统管理模块）

表结构详见 `docker/mysql/init/02-auth.sql`，此处不再重复。

### 6.2 待建表DDL（供开发AI直接使用）

#### 6.2.1 物料模块

```sql
-- 物料分类表
CREATE TABLE `yc_inquiry_material_category` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `parent_id` bigint(64) DEFAULT '0' COMMENT '父分类ID',
  `category_code` varchar(50) NOT NULL COMMENT '分类编码',
  `category_name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_material_category_code` (`category_code`),
  KEY `idx_yc_inquiry_material_category_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料分类表';

-- 物料主数据表
CREATE TABLE `yc_inquiry_material` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `material_code` varchar(50) NOT NULL COMMENT '物料编码',
  `material_name` varchar(100) NOT NULL COMMENT '物料名称',
  `category_id` bigint(64) NOT NULL COMMENT '分类ID',
  `spec` varchar(255) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) NOT NULL COMMENT '计量单位',
  `reference_price` decimal(18,4) DEFAULT NULL COMMENT '参考单价',
  `description` text COMMENT '物料描述',
  `image_url` varchar(500) DEFAULT NULL COMMENT '物料图片',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_material_code` (`material_code`),
  KEY `idx_yc_inquiry_material_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料主数据表';
```

#### 6.2.2 供应商模块

```sql
-- 供应商主数据表
CREATE TABLE `yc_inquiry_supplier` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `supplier_code` varchar(50) NOT NULL COMMENT '供应商编码',
  `supplier_name` varchar(100) NOT NULL COMMENT '供应商名称',
  `credit_code` varchar(50) DEFAULT NULL COMMENT '统一社会信用代码',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系人电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `qualification_url` varchar(500) DEFAULT NULL COMMENT '资质附件URL',
  `cooperation_status` tinyint(1) DEFAULT '1' COMMENT '合作状态：1潜在 2合作中 3暂停 4黑名单',
  `rating` varchar(10) DEFAULT NULL COMMENT '评级 A/B/C/D',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_supplier_code` (`supplier_code`),
  KEY `idx_yc_inquiry_supplier_cooperation_status` (`cooperation_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商主数据表';

-- 供应商供应品类关联表
CREATE TABLE `yc_inquiry_supplier_material` (
  `id` bigint(64) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `supplier_id` bigint(64) NOT NULL COMMENT '供应商ID',
  `category_id` bigint(64) NOT NULL COMMENT '物料分类ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_supplier_material` (`supplier_id`, `category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商供应品类关联表';
```

#### 6.2.3 询价单模块

```sql
-- 询价单主表
CREATE TABLE `yc_inquiry_sheet` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_no` varchar(50) NOT NULL COMMENT '询价单编号',
  `title` varchar(200) NOT NULL COMMENT '询价标题',
  `inquiry_type` tinyint(1) DEFAULT '1' COMMENT '询价方式：1邀请询价 2公开询价 3竞价',
  `quote_deadline` datetime NOT NULL COMMENT '报价截止时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1草稿 2待审批 3审批通过 4询价中 5报价截止 6比价中 7已中标 8已驳回 9已流标 10已废标 11已生成订单',
  `remark` text COMMENT '备注',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_sheet_no` (`sheet_no`),
  KEY `idx_yc_inquiry_sheet_status` (`status`),
  KEY `idx_yc_inquiry_sheet_create_user` (`create_user`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='询价单主表';

-- 询价单明细表
CREATE TABLE `yc_inquiry_sheet_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `material_id` bigint(64) NOT NULL COMMENT '物料ID',
  `quantity` decimal(18,4) NOT NULL COMMENT '数量',
  `unit` varchar(20) NOT NULL COMMENT '单位',
  `expected_delivery` date DEFAULT NULL COMMENT '期望交期',
  `remark` varchar(500) DEFAULT NULL COMMENT '行备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_sheet_detail_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='询价单明细表';

-- 询价单邀请供应商关联表
CREATE TABLE `yc_inquiry_sheet_supplier` (
  `id` bigint(64) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `supplier_id` bigint(64) NOT NULL COMMENT '供应商ID',
  `invite_status` tinyint(1) DEFAULT '1' COMMENT '邀请状态：1待确认 2已确认 3已拒绝',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_sheet_supplier` (`sheet_id`, `supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='询价单邀请供应商关联表';
```

#### 6.2.4 报价模块

```sql
-- 供应商报价主表
CREATE TABLE `yc_inquiry_quote` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `supplier_id` bigint(64) NOT NULL COMMENT '供应商ID',
  `total_amount` decimal(18,4) NOT NULL COMMENT '报价总金额',
  `tax_rate` decimal(5,2) DEFAULT NULL COMMENT '税率',
  `delivery_days` int(11) DEFAULT NULL COMMENT '交货天数',
  `remark` text COMMENT '报价备注',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1草稿 2已提交 3已撤回',
  `quote_time` datetime DEFAULT NULL COMMENT '报价时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_quote_sheet_supplier` (`sheet_id`, `supplier_id`),
  KEY `idx_yc_inquiry_quote_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商报价主表';

-- 供应商报价明细表
CREATE TABLE `yc_inquiry_quote_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `quote_id` bigint(64) NOT NULL COMMENT '报价主表ID',
  `sheet_detail_id` bigint(64) NOT NULL COMMENT '询价单明细ID',
  `unit_price` decimal(18,4) NOT NULL COMMENT '单价',
  `quantity` decimal(18,4) NOT NULL COMMENT '数量',
  `total_price` decimal(18,4) NOT NULL COMMENT '行总价',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期',
  `remark` varchar(500) DEFAULT NULL COMMENT '行备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_quote_detail_quote_id` (`quote_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商报价明细表';
```

#### 6.2.5 中标与订单模块

```sql
-- 中标结果表
CREATE TABLE `yc_inquiry_bid_result` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `quote_id` bigint(64) NOT NULL COMMENT '中标报价ID',
  `sheet_detail_id` bigint(64) DEFAULT NULL COMMENT '分物料中标时的明细ID',
  `bid_amount` decimal(18,4) NOT NULL COMMENT '中标金额',
  `bid_reason` varchar(500) DEFAULT NULL COMMENT '中标原因',
  `bid_time` datetime DEFAULT NULL COMMENT '中标时间',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_bid_result_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='中标结果表';

-- 采购订单主表
CREATE TABLE `yc_inquiry_purchase_order` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `sheet_id` bigint(64) NOT NULL COMMENT '来源询价单ID',
  `supplier_id` bigint(64) NOT NULL COMMENT '供应商ID',
  `total_amount` decimal(18,4) NOT NULL COMMENT '订单总金额',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1待确认 2已确认 3生产中 4已发货 5已收货 6已关闭',
  `remark` text COMMENT '备注',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_purchase_order_no` (`order_no`),
  KEY `idx_yc_inquiry_purchase_order_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单主表';

-- 采购订单明细表
CREATE TABLE `yc_inquiry_purchase_order_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `order_id` bigint(64) NOT NULL COMMENT '订单ID',
  `material_id` bigint(64) NOT NULL COMMENT '物料ID',
  `quantity` decimal(18,4) NOT NULL COMMENT '数量',
  `unit_price` decimal(18,4) NOT NULL COMMENT '单价',
  `total_price` decimal(18,4) NOT NULL COMMENT '行总价',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_purchase_order_detail_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';
```

---

## 七、接口设计详细定义

### 7.1 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { ... },
  "success": true
}
```

### 7.2 认证模块接口

#### POST /v1/auth/login

**功能**：账号密码登录

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 是 | 用户名 |
| password | string | 是 | 密码 |

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "satoken-xxxxxx",
    "username": "admin",
    "realName": "系统管理员",
    "avatar": null,
    "roles": ["super_admin"],
    "permissions": ["system:user:list", "system:user:create", ...]
  },
  "success": true
}
```

#### POST /v1/auth/logout

**功能**：退出登录

**请求头**：`Authorization: satoken-xxxxxx`

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": null,
  "success": true
}
```

#### GET /v1/auth/info

**功能**：获取当前登录用户信息

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "realName": "系统管理员",
    "phone": "13800138000",
    "email": "admin@yskc.cn",
    "avatar": null,
    "deptId": 1,
    "roles": ["super_admin"],
    "permissions": ["system:user:list", ...]
  },
  "success": true
}
```

#### GET /v1/auth/menus

**功能**：获取当前用户菜单树

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "parentId": 0,
      "menuName": "系统管理",
      "menuCode": "system",
      "menuType": 1,
      "icon": "Setting",
      "path": "/system",
      "sort": 100,
      "children": [
        {
          "id": 2,
          "parentId": 1,
          "menuName": "用户管理",
          "menuCode": "system:user:list",
          "menuType": 2,
          "icon": "UserFilled",
          "path": "/system/user",
          "component": "system/user/index",
          "sort": 1
        }
      ]
    }
  ],
  "success": true
}
```

### 7.3 系统管理接口（已有，简要定义）

#### GET /v1/system/user/list

**功能**：用户列表分页查询

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页，默认1 |
| size | int | 否 | 每页条数，默认10 |
| keyword | string | 否 | 搜索关键词（用户名/真实姓名/手机号） |

### 7.4 物料管理接口（待开发）

#### GET /v1/base/material/list

**功能**：物料列表分页查询

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页，默认1 |
| size | int | 否 | 每页条数，默认10 |
| keyword | string | 否 | 搜索关键词（编码/名称） |
| categoryId | long | 否 | 分类ID筛选 |

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "materialCode": "MAT-20260001",
        "materialName": "不锈钢板材304",
        "categoryId": 2,
        "spec": "2mm*1220mm*2440mm",
        "unit": "张",
        "referencePrice": 350.00,
        "status": 1
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "success": true
}
```

#### POST /v1/base/material/create

**功能**：新增物料

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| materialCode | string | 是 | 物料编码 |
| materialName | string | 是 | 物料名称 |
| categoryId | long | 是 | 分类ID |
| spec | string | 否 | 规格型号 |
| unit | string | 是 | 计量单位 |
| referencePrice | decimal | 否 | 参考单价 |
| description | string | 否 | 描述 |

### 7.5 询价单接口（待开发）

#### POST /v1/inquiry/sheet/create

**功能**：创建询价单

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 是 | 询价标题 |
| inquiryType | int | 是 | 询价方式：1邀请 2公开 3竞价 |
| quoteDeadline | datetime | 是 | 报价截止时间 |
| remark | string | 否 | 备注 |
| detailList | array | 是 | 物料明细列表 |
| detailList[].materialId | long | 是 | 物料ID |
| detailList[].quantity | decimal | 是 | 数量 |
| detailList[].unit | string | 是 | 单位 |
| detailList[].expectedDelivery | date | 否 | 期望交期 |
| detailList[].remark | string | 否 | 行备注 |
| supplierIds | array | 否 | 邀请供应商ID列表（邀请询价时必填） |

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "sheetNo": "XQ202604270001",
    "title": "Q2季度不锈钢板材询价",
    "status": 1
  },
  "success": true
}
```

#### POST /v1/inquiry/sheet/submit/{id}

**功能**：提交审批

**路径参数**：id - 询价单ID

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": null,
  "success": true
}
```

#### POST /v1/inquiry/sheet/approve

**功能**：审批通过/驳回

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sheetId | long | 是 | 询价单ID |
| approveStatus | int | 是 | 1通过 2驳回 |
| remark | string | 否 | 审批意见 |

### 7.6 报价接口（待开发）

#### GET /v1/inquiry/quote/my-sheets

**功能**：供应商视角 - 获取被邀请的询价单列表

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "sheetId": 1,
      "sheetNo": "XQ202604270001",
      "title": "Q2季度不锈钢板材询价",
      "quoteDeadline": "2026-05-10 17:00:00",
      "status": 4,
      "hasQuoted": false
    }
  ],
  "success": true
}
```

#### POST /v1/inquiry/quote/submit

**功能**：提交报价

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sheetId | long | 是 | 询价单ID |
| taxRate | decimal | 否 | 税率 |
| deliveryDays | int | 否 | 交货天数 |
| remark | string | 否 | 报价备注 |
| detailList | array | 是 | 报价明细 |
| detailList[].sheetDetailId | long | 是 | 询价单明细ID |
| detailList[].unitPrice | decimal | 是 | 单价 |
| detailList[].quantity | decimal | 是 | 数量 |
| detailList[].deliveryDate | date | 否 | 交货日期 |
| detailList[].remark | string | 否 | 行备注 |

---

## 八、页面原型与交互设计

### 8.1 页面结构总览

```
├── 登录页 (/login)
├── 工作台 (/dashboard) - 数据看板 + 快捷入口
├── 系统管理
│   ├── 用户管理 (/system/user)
│   ├── 角色管理 (/system/role)
│   ├── 菜单管理 (/system/menu)
│   └── 部门管理 (/system/dept)
├── 基础数据
│   ├── 物料管理 (/base/material)
│   ├── 物料分类 (/base/material-category)
│   └── 供应商管理 (/base/supplier)
├── 询价管理
│   ├── 询价单列表 (/inquiry/sheet)
│   ├── 新建询价单 (/inquiry/sheet/create)
│   ├── 询价单详情 (/inquiry/sheet/detail/:id)
│   ├── 比价分析 (/inquiry/compare/:sheetId)
│   └── 中标结果 (/inquiry/bid)
├── 报价中心
│   └── 我的询价 (/inquiry/quote/my-list) - 供应商视角
├── 采购订单
│   └── 订单管理 (/order/manage)
└── SSO回调 (/sso/callback) - 预留
```

### 8.2 关键页面交互说明

#### 8.2.1 工作台 (/dashboard)

**布局**：
- 顶部统计卡片：询价单总数、已完成、进行中、供应商数量
- 左侧：系统公告时间轴
- 右侧：快捷入口按钮（新建询价单、用户管理、角色权限）

**交互**：
- 统计卡片数据从后端接口实时获取
- 快捷入口根据用户权限动态显示

#### 8.2.2 询价单列表 (/inquiry/sheet)

**布局**：
- 筛选区：状态筛选、日期范围、关键词搜索
- 操作区：新建询价单按钮
- 表格区：询价单列表（编号、标题、状态、截止时间、操作）
- 分页区

**交互**：
- 状态列使用不同颜色标签：草稿(灰色)、待审批(橙色)、询价中(蓝色)、已中标(绿色)、已流标(红色)
- 操作列根据状态显示不同按钮：
  - 草稿：编辑、提交审批、删除
  - 待审批：查看（审批按钮在审批人视角显示）
  - 审批通过：发布
  - 询价中：截止、废标
  - 报价截止：开始比价
  - 比价中：确认中标、流标

#### 8.2.3 新建询价单 (/inquiry/sheet/create)

**布局**：
- 表单区：
  - 基本信息：标题、询价方式（单选）、报价截止时间（日期时间选择器）、备注
  - 物料明细：可动态增删行的表格（物料选择器、数量、单位、期望交期、备注）
  - 供应商选择：多选下拉框（仅邀请询价时显示）
- 底部操作：保存草稿、提交审批

**交互**：
- 物料选择器：弹窗选择，支持搜索和分类筛选
- 添加行：点击「+添加物料」新增空行
- 删除行：每行末尾有删除按钮
- 询价方式切换：选择「公开询价」时隐藏供应商选择

#### 8.2.4 供应商报价 (/inquiry/quote/edit)

**布局**：
- 顶部：询价单基本信息（只读）
- 表格区：物料明细 + 报价填写列（单价、总价自动计算、交货日期、备注）
- 底部：保存草稿、提交报价

**交互**：
- 输入单价后自动计算行总价（单价 × 数量）
- 自动汇总底部总价
- 提交前校验所有物料都已填写单价

#### 8.2.5 比价分析 (/inquiry/compare/:sheetId)

**布局**：
- 顶部：询价单基本信息
- 中部：柱状图（各供应商分项报价对比）
- 下部：数据表格（物料 × 供应商报价矩阵）
- 操作：按总价排序、确认中标按钮

**交互**：
- 点击柱状图柱子可下钻到具体物料
- 表格中最低价单元格高亮绿色，最高价高亮红色

---

## 九、非功能需求

### 9.1 性能需求

| 指标 | 目标值 | 测试方法 |
|------|--------|----------|
| 页面首屏加载 | <= 2s | Lighthouse |
| API平均响应 | <= 200ms | 压测 |
| API P95响应 | <= 500ms | 压测 |
| 并发用户 | >= 200 | JMeter |
| 系统可用性 | >= 99.5% | 监控 |

### 9.2 安全需求

| 需求项 | 具体要求 |
|--------|----------|
| 认证 | 所有接口（除登录/SSO回调）必须携带有效Token |
| 密码 | BCrypt加密，禁止明文存储/传输 |
| XSS | 富文本输入需过滤，前端渲染需转义 |
| SQL注入 | MyBatis参数化查询，禁止字符串拼接SQL |
| 敏感数据 | 密码、银行账号等不得记录到日志 |
| 文件上传 | 限制类型（jpg/png/pdf）和大小（<=10MB） |
| SSO安全 | auth_code一次性使用，60秒过期 |

### 9.3 兼容性需求

| 维度 | 要求 |
|------|------|
| 浏览器 | Chrome 90+, Edge 90+, Firefox 88+ |
| 分辨率 | 支持 1366×768 及以上 |
| 移动端 | 后台管理不强制适配移动端，但关键页面需支持平板 |
| 后端JDK | 仅支持 Java 8 |

---

## 十、开发任务清单（供开发AI执行）

> 以下任务按优先级和依赖关系排序，开发AI应按顺序逐项完成。

### 任务-0：环境确认与规范阅读（必须先做）

**执行要求**：
1. 读取 `CLAUDE.md` 了解项目专属规范
2. 读取 `../yunshan-claude-standards-master/skills/yunshan-company-standards/SKILL.md`
3. 读取 `../yunshan-claude-standards-master/skills/yskc-dev-standard/SKILL.md`
4. 确认后端代码已编译通过：`docker compose run --rm maven mvn -f inquiry-system-api/pom.xml clean compile -DskipTests`
5. 确认数据库表已创建：`yc_inquiry_user`, `yc_inquiry_role`, `yc_inquiry_menu`, `yc_inquiry_dept`, `yc_inquiry_user_role`, `yc_inquiry_role_menu`

### 任务-1：修复现有Bug（P0）

**1.1 修复菜单查询逻辑**
- **位置**：`LoginController.menus()`
- **问题**：非超级管理员传入空 `roleIds` 导致菜单为空
- **修复**：从 `yc_inquiry_user_role` 表查询当前用户的 `role_id` 列表，传入 `menuService.getMenusByRoleIds(roleIds)`

**1.2 修复菜单树构建**
- **位置**：`YcInquiryMenuServiceImpl.buildMenuTree()`
- **问题**：`findChildren` 递归未正确设置 children
- **修复**：确保递归后正确返回带 children 的节点

**1.3 修复前端图标渲染**
- **位置**：`SidebarItem.vue`
- **问题**：动态 `component :is="menu.icon"` 可能不渲染
- **修复**：在 `main.ts` 中建立图标名称映射，或改用 `<el-icon><component :is="iconMap[menu.icon]" /></el-icon>`

**验收标准**：
- 非超级管理员（如采购经理）登录后，能看到授权菜单
- 菜单树三级嵌套正常展开
- 侧边栏图标正常显示

---

### 任务-2：物料管理模块（P1）

**状态**：待开发
**涉及表**：`yc_inquiry_material`、`yc_inquiry_material_category`

**后端任务**：
1. 创建实体 `YcInquiryMaterial`、`YcInquiryMaterialCategory`
2. 创建 Mapper、Service、Controller（标准CRUD）
3. API 路径前缀：`/v1/base/material`、`/v1/base/material-category`
4. 物料支持按分类筛选、按名称/编码模糊搜索
5. 分类支持树形结构查询

**前端任务**：
1. 创建页面 `pages/base/material/index.vue`（列表+搜索+分页）
2. 创建页面 `pages/base/material-category/index.vue`（分类树）
3. 添加路由：`/base/material`、`/base/material-category`

**验收标准**：
- 管理员可增删改查物料和分类
- 分类支持多级树（最多3级）
- 列表页支持搜索和分页

---

### 任务-3：供应商管理模块（P1）

**状态**：待开发
**涉及表**：`yc_inquiry_supplier`、`yc_inquiry_supplier_material`

**后端任务**：
1. 创建实体 `YcInquirySupplier`、`YcInquirySupplierMaterial`
2. 创建 Mapper、Service、Controller（标准CRUD）
3. API 路径前缀：`/v1/base/supplier`
4. 供应商支持按合作状态筛选、按名称模糊搜索
5. 支持上传资质附件（预留OSS接口，可先存本地路径）

**前端任务**：
1. 创建页面 `pages/base/supplier/index.vue`
2. 添加路由：`/base/supplier`

**验收标准**：
- 管理员可增删改查供应商
- 支持供应商状态变更（合作中/暂停/黑名单）
- 黑名单供应商在询价时不可选

---

### 任务-4：询价单管理模块（P0 - 核心业务）

**状态**：待开发
**涉及表**：`yc_inquiry_sheet`、`yc_inquiry_sheet_detail`、`yc_inquiry_sheet_supplier`

**后端任务**：
1. 建表（DDL）并写入 `docker/mysql/init/05-inquiry.sql`
2. 创建实体、Mapper、Service、Controller
3. 实现状态机流转（草稿 → 待审批 → 审批通过 → 询价中 → 报价截止 → 比价中 → 已中标）
4. 实现审批接口：提交审批、审批通过、驳回
5. 实现发布接口：发布后生成 `sheet_supplier` 关联记录，供应商可见
6. 实现截止/废标接口
7. 数据权限：采购经理看本部门及子部门，采购专员看自己，超管看全部，供应商看被邀请的
8. API 路径前缀：`/v1/inquiry/sheet`

**前端任务**：
1. 创建页面 `pages/inquiry/sheet/index.vue`（询价单列表）
2. 创建页面 `pages/inquiry/sheet/create.vue`（创建/编辑询价单）
3. 创建页面 `pages/inquiry/sheet/detail.vue`（询价单详情，含审批/发布/截止/废标按钮）
4. 添加路由
5. 列表页按状态筛选、分页

**验收标准**：
- 采购专员可创建询价单
- 提交后进入待审批状态
- 审批通过后发布给供应商
- 可手动截止和废标
- 状态变更有记录可追溯

---

### 任务-5：报价管理模块（P0 - 核心业务）

**状态**：待开发
**涉及表**：`yc_inquiry_quote`、`yc_inquiry_quote_detail`

**后端任务**：
1. 建表（DDL）并写入 `docker/mysql/init/06-quote.sql`
2. 创建实体、Mapper、Service、Controller
3. 供应商只能查看自己被邀请且状态为「询价中」的询价单
4. 供应商可提交/修改报价（截止前）
5. 报价截止后不允许修改
6. 采购方可查看所有报价（截止后）
7. API 路径前缀：`/v1/inquiry/quote`

**前端任务**：
1. 供应商视角：`pages/inquiry/quote/my-list.vue`（我的询价列表）
2. 供应商视角：`pages/inquiry/quote/edit.vue`（填写/修改报价）
3. 采购方视角：在询价单详情页展示报价列表（截止后可见）
4. 添加路由

**验收标准**：
- 供应商能看到被邀请的询价单
- 截止前可提交和修改报价
- 截止后采购方可见所有报价
- 报价提交后自动汇总总价

---

### 任务-6：比价分析模块（P1）

**状态**：待开发

**后端任务**：
1. 接口：获取某个询价单的所有报价对比数据
2. 接口：获取物料历史价格趋势
3. API 路径前缀：`/v1/inquiry/compare`

**前端任务**：
1. 创建页面 `pages/inquiry/compare/index.vue`
2. 使用 ECharts 展示：柱状图（供应商报价对比）、折线图（历史价格）
3. 表格展示：物料 × 供应商报价矩阵，最低价高亮绿色，最高价高亮红色
4. 添加路由

**验收标准**：
- 采购方可直观对比各供应商报价
- 支持按总价、单价、交期排序
- 图表可下钻到具体物料

---

### 任务-7：中标管理模块（P1）

**状态**：待开发
**涉及表**：`yc_inquiry_bid_result`

**后端任务**：
1. 建表（DDL）并写入 `docker/mysql/init/07-bid.sql`
2. 实现选标接口：按物料行或整单选择中标供应商
3. 实现中标审批接口（预留）
4. 实现中标通知（先站内信，预留邮件/短信）
5. 实现流标/废标记录
6. API 路径前缀：`/v1/inquiry/bid`

**前端任务**：
1. 在询价单详情页增加「开始比价」和「确认中标」按钮
2. 创建页面 `pages/inquiry/bid/index.vue`（中标结果列表）
3. 添加路由

**验收标准**：
- 采购方可选择中标供应商（整单中标或分物料中标）
- 中标后询价单状态变为「已中标」
- 流标/废标有记录可追溯

---

### 任务-8：采购订单模块（P2）

**状态**：待开发
**涉及表**：`yc_inquiry_purchase_order`、`yc_inquiry_purchase_order_detail`

**后端任务**：
1. 建表（DDL）并写入 `docker/mysql/init/08-order.sql`
2. 实现从询价单一键生成采购订单
3. 订单CRUD、状态流转（待确认 → 已确认 → 生产中 → 已发货 → 已收货 → 已关闭）
4. API 路径前缀：`/v1/order/manage`

**前端任务**：
1. 创建页面 `pages/order/manage/index.vue`
2. 添加路由

**验收标准**：
- 可从已中标的询价单生成订单
- 订单支持查看和状态跟踪
- 供应商可确认订单、更新发货状态

---

### 任务-9：工作台看板（P1）

**状态**：待开发

**后端任务**：
1. 统计接口：`/v1/dashboard/statistics`
   - 询价单总数、进行中、已完成、已流标
   - 待审批数量
   - 供应商总数
   - 本月/本季度采购金额汇总
2. 快捷待办接口：`/v1/dashboard/todo`
   - 待审批的询价单列表
   - 待报价的询价单列表（供应商视角）

**前端任务**：
1. 完善 `pages/index.vue`（工作台首页）
2. 顶部统计卡片展示
3. 左侧公告/待办时间轴
4. 右侧快捷入口（根据权限动态显示）

**验收标准**：
- 首页数据实时加载
- 不同角色看到不同的统计和待办

---

### 任务-10：操作日志与审计（P1）

**状态**：待开发
**涉及表**：`yc_inquiry_operation_log`

**后端任务**：
1. 创建 `@AuditLog` 注解 + AOP 切面
2. 拦截所有增删改操作，记录操作人、IP、请求参数、执行时长
3. 提供日志查询接口：`/v1/system/log/list`

**前端任务**：
1. 创建页面 `pages/system/log/index.vue`
2. 添加路由

**验收标准**：
- 所有写操作都有日志记录
- 管理员可按时间/用户/模块查询日志

---

### 任务-11：SSO单点登录对接（P2 - 需真实配置）

**状态**：预留，待配置真实值后开发

**前置条件**：
- 用户必须提供：门户注册后的 `app_id`、`client_secret`、回调地址
- 门户管理后台已完成子系统注册

**后端任务**：
1. 创建 `SsoCallbackController`、`SsoCallbackService`
2. 实现 `/v1/sso/callback` 接口：接收 `auth_code` → 调用门户 `/api/v1/sso/exchange` → 匹配本地用户 → Sa-Token 登录
3. 用户匹配逻辑：先 `portal_uid` → 再手机号 → 自动创建/拒绝
4. 实现 `/v1/sso/user-sync`（接收门户用户变更推送）
5. 实现 `/v1/sso/logout-notify`（接收门户登出通知）
6. 在 `SaTokenConfig` 中放行 SSO 接口

**前端任务**：
1. 创建页面 `pages/sso/callback.vue`：接收 `auth_code` 和 `app_id` → 调用后端 `/v1/sso/callback` → 存token → 跳转首页
2. 添加路由 `/sso/callback`，设置 `meta.noAuth = true`

**验收标准**：
- 从门户点击子系统图标后，能自动完成单点登录
- 用户名与门户一致
- 登出门户后子系统会话同步失效

---

### 任务-12：前端构建与质量门禁（P0）

**状态**：待验证

**任务内容**：
1. 在 Docker 或宿主机执行 `npm install`（前端使用 `inquiry-system-web` 目录）
2. 执行 `npm run build`，确保构建无报错
3. 解决构建中出现的 TypeScript 类型错误（如有）
4. 补充 `.env.production` 配置文件

**验收标准**：
- `npm run build` 成功输出 `dist/` 目录
- 无 TypeScript 编译错误

---

### 任务-13：数据库脚本管理规范化（P1）

**状态**：待整理

**任务内容**：
1. 将已执行的 `02-auth.sql` 作为基线脚本
2. 后续每个模块的DDL写入独立 `.sql` 文件：
   - `03-material.sql`（物料）
   - `04-supplier.sql`（供应商）
   - `05-inquiry.sql`（询价单）
   - `06-quote.sql`（报价）
   - `07-bid.sql`（中标）
   - `08-order.sql`（采购订单）
   - `09-log.sql`（操作日志）
3. 所有脚本必须包含 `USE manus_uat;`
4. 所有表名使用 `yc_inquiry_*` 前缀
5. 所有表包含必备字段（id, tenant_id, create_user, create_time, update_user, update_time, status, is_deleted）

**验收标准**：
- 每个新模块都有独立的 DDL 脚本
- 脚本可直接在 Docker MySQL 中执行成功

---

## 十一、附录

### 附录A：状态码与枚举值定义

#### A.1 询价单状态（`yc_inquiry_sheet.status`）

| 状态码 | 英文常量 | 中文名称 | 说明 |
|--------|----------|----------|------|
| 1 | DRAFT | 草稿 | 创建后保存，未提交审批 |
| 2 | PENDING_APPROVE | 待审批 | 已提交，等待审批人审批 |
| 3 | APPROVED | 审批通过 | 审批人通过，待发布 |
| 4 | INQUIRING | 询价中 | 已发布给供应商，等待报价 |
| 5 | CLOSED | 报价截止 | 到达截止时间或手动截止 |
| 6 | COMPARING | 比价中 | 正在进行比价分析 |
| 7 | AWARDED | 已中标 | 已确定中标供应商 |
| 8 | REJECTED | 已驳回 | 审批被驳回，可修改后重新提交 |
| 9 | FAILED | 已流标 | 截止时无有效报价 |
| 10 | ABORTED | 已废标 | 询价过程中被作废 |
| 11 | ORDERED | 已生成订单 | 已生成采购订单 |

#### A.2 询价方式（`yc_inquiry_sheet.inquiry_type`）

| 状态码 | 英文常量 | 中文名称 | 说明 |
|--------|----------|----------|------|
| 1 | INVITE | 邀请询价 | 指定供应商邀请报价 |
| 2 | PUBLIC | 公开询价 | 所有符合条件的供应商可见 |
| 3 | BIDDING | 竞价 | 多轮报价，实时可见排名（预留） |

#### A.3 供应商合作状态（`yc_inquiry_supplier.cooperation_status`）

| 状态码 | 中文名称 | 说明 |
|--------|----------|------|
| 1 | 潜在 | 新录入，尚未合作 |
| 2 | 合作中 | 正在合作，可参与询价 |
| 3 | 暂停 | 暂停合作，暂不参与询价 |
| 4 | 黑名单 | 禁止参与任何询价 |

#### A.4 报价状态（`yc_inquiry_quote.status`）

| 状态码 | 中文名称 | 说明 |
|--------|----------|------|
| 1 | 草稿 | 供应商保存但未提交 |
| 2 | 已提交 | 供应商已提交报价 |
| 3 | 已撤回 | 供应商在截止前撤回 |
| 4 | 已中标 | 该报价被选中中标 |

#### A.5 订单状态（`yc_inquiry_purchase_order.status`）

| 状态码 | 中文名称 | 说明 |
|--------|----------|------|
| 1 | 待确认 | 刚生成，等待供应商确认 |
| 2 | 已确认 | 供应商已确认 |
| 3 | 生产中 | 供应商正在生产/备货 |
| 4 | 已发货 | 供应商已发货 |
| 5 | 已收货 | 采购方已收货 |
| 6 | 已关闭 | 订单完成或取消 |

#### A.6 数据权限范围（`yc_inquiry_role.data_scope`）

| 状态码 | 中文名称 | 说明 |
|--------|----------|------|
| 1 | 全部数据 | 超级管理员 |
| 2 | 本部门数据 | 仅看本部门 |
| 3 | 本部门及子部门数据 | 采购经理 |
| 4 | 仅本人数据 | 采购专员、供应商 |
| 5 | 自定义数据 | 按自定义规则 |

---

### 附录B：编码规则

#### B.1 询价单编号

- 规则：`XQ` + `yyyyMMdd` + `4位序号`
- 示例：`XQ202604270001`
- 实现：基于 Redis 自增，每天重置序号

#### B.2 采购订单编号

- 规则：`CG` + `yyyyMMdd` + `4位序号`
- 示例：`CG202604270001`
- 实现：基于 Redis 自增，每天重置序号

#### B.3 物料编码

- 规则：`MAT-` + `yyyy` + `4位序号`
- 示例：`MAT-20260001`

#### B.4 供应商编码

- 规则：`SUP` + `4位序号`
- 示例：`SUP0001`

---

### 附录C：测试账号与数据

#### C.1 默认管理员账号

| 字段 | 值 |
|------|-----|
| 用户名 | admin |
| 密码 | admin123 |
| 角色 | 超级管理员 |

#### C.2 预设角色

| 角色编码 | 角色名称 | 数据权限 |
|----------|----------|----------|
| super_admin | 超级管理员 | 全部数据 |
| purchase_manager | 采购经理 | 本部门及子部门 |
| purchase_specialist | 采购专员 | 仅本人数据 |
| supplier | 供应商 | 仅本人数据 |

#### C.3 预设部门

| 部门名称 | 部门编码 |
|----------|----------|
| 云山科技 | YSKC |
| 研发中心 | RD |
| 采购部 | PURCHASE |
| 财务部 | FINANCE |

---

### 附录D：开发规范速查

#### D.1 技术约束 checklist

- [ ] 表名：`yc_inquiry_{name}`，必备字段齐全
- [ ] 金额字段：`DECIMAL(18,4)`，禁止 FLOAT/DOUBLE
- [ ] 主键：`bigint(64)`，雪花算法 `ASSIGN_ID`
- [ ] 后端包路径：`top.yskc.inquiry.modules.{模块名}`
- [ ] 后端 DDD 分层：domain / application / infrastructure / web
- [ ] 前端页面路径：`src/pages/{模块}/{页面}/index.vue`
- [ ] API 路径：`/api/v1/{模块}/{资源}/{操作}`
- [ ] 响应格式：`R<T>`（code/message/data/success）
- [ ] 敏感配置走环境变量，禁止硬编码

#### D.2 常用命令

```bash
# 启动基础设施
docker compose up -d mysql redis

# 执行数据库脚本
docker compose exec -i mysql mysql -umanusai -pmanus@2024!! manus_uat < docker/mysql/init/xx-xxx.sql

# 后端编译
docker compose run --rm maven mvn -f inquiry-system-api/pom.xml clean compile -DskipTests

# 后端打包
docker compose run --rm maven mvn -f inquiry-system-api/pom.xml clean package -DskipTests

# 前端安装依赖
cd inquiry-system-web && npm install

# 前端开发
cd inquiry-system-web && npm run dev

# 前端构建
cd inquiry-system-web && npm run build
```

---

> 本文档由需求大师（AI）基于云山科技开发规范生成，后续迭代请按业务变更持续更新。
>
> **文档版本**：v1.0 | **更新日期**：2026-04-27 | **状态**：已发布

---

## 附录E：详细接口定义（内部接口全集）

> 本附录补充第七章中未完全展开的内部接口定义，涵盖所有内部模块的完整入参、出参、状态码及业务规则。外部接口（如SSO、短信、邮件、OSS）仅预留设计空间，待后续对接时补充真实配置。

---

### E.1 接口设计原则

1. **RESTful风格**：资源名使用名词，操作通过HTTP方法表达
2. **路径规范**：`/api/v1/{模块}/{资源}/{操作}`，列表查询用 `/list`，详情用 `/detail/{id}`
3. **统一响应**：所有接口返回 `R<T>` 结构
4. **分页规范**：列表接口统一返回 `Page<T>`，参数名 `current`（当前页）、`size`（每页条数）
5. **权限校验**：所有接口（登录除外）需携带 `Authorization: satoken-xxxxxx`
6. **外部接口预留**：所有涉及外部系统的接口（SSO/短信/邮件/OSS）在Controller层预留，Service层实现标记为 `@Todo("待对接外部系统")`

---

### E.2 认证模块（/v1/auth）

#### E.2.1 POST /v1/auth/login

**功能**：账号密码登录

**请求参数（Body）**：

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| username | string | 是 | 用户名 | 长度2-50 |
| password | string | 是 | 密码 | 长度6-100 |

**响应参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| token | string | Sa-Token 令牌 |
| username | string | 用户名 |
| realName | string | 真实姓名 |
| avatar | string | 头像URL |
| roles | array<string> | 角色编码列表 |
| permissions | array<string> | 权限标识列表 |

**状态码**：

| 状态码 | 说明 |
|--------|------|
| 200 | 登录成功 |
| 400 | 参数校验失败 |
| 401 | 用户名或密码错误 |
| 403 | 账号已被禁用 |

---

#### E.2.2 POST /v1/auth/logout

**功能**：退出登录

**请求头**：`Authorization: satoken-xxxxxx`

**响应参数**：无

---

#### E.2.3 GET /v1/auth/info

**功能**：获取当前登录用户信息

**响应参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 用户ID |
| username | string | 用户名 |
| realName | string | 真实姓名 |
| phone | string | 手机号 |
| email | string | 邮箱 |
| avatar | string | 头像 |
| deptId | long | 部门ID |
| roles | array<string> | 角色编码列表 |
| permissions | array<string> | 权限标识列表 |

---

#### E.2.4 GET /v1/auth/menus

**功能**：获取当前用户菜单树

**响应参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 菜单ID |
| parentId | long | 父菜单ID |
| menuName | string | 菜单名称 |
| menuCode | string | 权限标识 |
| menuType | int | 1目录 2菜单 3按钮 |
| icon | string | 图标名称 |
| path | string | 路由路径 |
| component | string | 组件路径 |
| sort | int | 排序 |
| children | array | 子菜单列表 |

---

### E.3 系统管理模块（/v1/system）

#### E.3.1 用户管理（/v1/system/user）

| 序号 | 接口 | 方法 | 路径 | 权限点 | 说明 |
|------|------|------|------|--------|------|
| 1 | 分页列表 | GET | /list | system:user:list | 支持keyword搜索 |
| 2 | 详情 | GET | /detail/{id} | system:user:list | |
| 3 | 新增 | POST | /create | system:user:create | |
| 4 | 编辑 | POST | /update | system:user:update | |
| 5 | 删除 | POST | /delete/{id} | system:user:delete | 逻辑删除 |
| 6 | 重置密码 | POST | /reset-password/{id} | system:user:update | 重置为默认密码 |
| 7 | 修改状态 | POST | /change-status | system:user:update | 启用/禁用 |

**列表请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页，默认1 |
| size | int | 否 | 每页条数，默认10 |
| keyword | string | 否 | 搜索关键词（用户名/真实姓名/手机号） |
| deptId | long | 否 | 部门ID筛选 |
| status | int | 否 | 状态筛选 |

**新增/编辑请求参数**：

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| id | long | 否 | 用户ID，编辑时必填 | |
| username | string | 是 | 用户名 | 2-50字符，唯一 |
| password | string | 是 | 密码（新增必填，编辑可选） | 6-100字符 |
| realName | string | 否 | 真实姓名 | |
| phone | string | 否 | 手机号 | 手机号格式 |
| email | string | 否 | 邮箱 | 邮箱格式 |
| deptId | long | 否 | 部门ID | |
| roleIds | array<long> | 否 | 角色ID列表 | |
| status | int | 是 | 状态 1有效 0无效 | |

---

#### E.3.2 角色管理（/v1/system/role）

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 分页列表 | GET | /list | system:role:list |
| 2 | 详情 | GET | /detail/{id} | system:role:list |
| 3 | 新增 | POST | /create | system:role:create |
| 4 | 编辑 | POST | /update | system:role:update |
| 5 | 删除 | POST | /delete/{id} | system:role:delete |
| 6 | 分配菜单 | POST | /assign-menu | system:role:update | 给角色绑定菜单权限 |

**分配菜单请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| roleId | long | 是 | 角色ID |
| menuIds | array<long> | 是 | 菜单ID列表 |

---

#### E.3.3 菜单管理（/v1/system/menu）

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 树形列表 | GET | /list | system:menu:list |
| 2 | 详情 | GET | /detail/{id} | system:menu:list |
| 3 | 新增 | POST | /create | system:menu:create |
| 4 | 编辑 | POST | /update | system:menu:update |
| 5 | 删除 | POST | /delete/{id} | system:menu:delete |

**菜单实体请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | long | 否 | 菜单ID |
| parentId | long | 是 | 父菜单ID，0为顶级 |
| menuName | string | 是 | 菜单名称 |
| menuCode | string | 否 | 权限标识 |
| menuType | int | 是 | 1目录 2菜单 3按钮 |
| icon | string | 否 | 图标 |
| path | string | 否 | 路由路径 |
| component | string | 否 | 组件路径 |
| sort | int | 是 | 排序 |
| hidden | int | 否 | 0显示 1隐藏 |
| status | int | 是 | 1有效 0无效 |

---

#### E.3.4 部门管理（/v1/system/dept）

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 树形列表 | GET | /list | system:dept:list |
| 2 | 详情 | GET | /detail/{id} | system:dept:list |
| 3 | 新增 | POST | /create | system:dept:create |
| 4 | 编辑 | POST | /update | system:dept:update |
| 5 | 删除 | POST | /delete/{id} | system:dept:delete |

---

### E.4 基础数据模块（/v1/base）

#### E.4.1 物料管理（/v1/base/material）

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 分页列表 | GET | /list | base:material:list |
| 2 | 详情 | GET | /detail/{id} | base:material:list |
| 3 | 新增 | POST | /create | base:material:create |
| 4 | 编辑 | POST | /update | base:material:update |
| 5 | 删除 | POST | /delete/{id} | base:material:delete |
| 6 | 导入 | POST | /import | base:material:create | Excel批量导入 |
| 7 | 导出 | GET | /export | base:material:list | Excel导出 |

**列表请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页，默认1 |
| size | int | 否 | 每页条数，默认10 |
| keyword | string | 否 | 编码/名称模糊搜索 |
| categoryId | long | 否 | 分类ID筛选 |
| status | int | 否 | 状态筛选 |

**新增/编辑请求参数**：

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| id | long | 否 | 物料ID | |
| materialCode | string | 是 | 物料编码 | 唯一，1-50字符 |
| materialName | string | 是 | 物料名称 | 1-100字符 |
| categoryId | long | 是 | 分类ID | |
| spec | string | 否 | 规格型号 | 0-255字符 |
| unit | string | 是 | 计量单位 | 1-20字符 |
| referencePrice | decimal | 否 | 参考单价 | >=0 |
| description | string | 否 | 物料描述 | |
| imageUrl | string | 否 | 物料图片URL | |
| status | int | 是 | 1有效 0无效 | |

**响应字段**：

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 物料ID |
| materialCode | string | 物料编码 |
| materialName | string | 物料名称 |
| categoryId | long | 分类ID |
| categoryName | string | 分类名称（关联查询） |
| spec | string | 规格型号 |
| unit | string | 计量单位 |
| referencePrice | decimal | 参考单价 |
| description | string | 描述 |
| imageUrl | string | 图片URL |
| status | int | 状态 |
| createTime | datetime | 创建时间 |

---

#### E.4.2 物料分类（/v1/base/material-category）

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 树形列表 | GET | /tree | base:material:list |
| 2 | 详情 | GET | /detail/{id} | base:material:list |
| 3 | 新增 | POST | /create | base:material:create |
| 4 | 编辑 | POST | /update | base:material:update |
| 5 | 删除 | POST | /delete/{id} | base:material:delete |

**分类实体请求参数**：

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| id | long | 否 | 分类ID | |
| parentId | long | 是 | 父分类ID，0为顶级 | |
| categoryCode | string | 是 | 分类编码 | 唯一，1-50字符 |
| categoryName | string | 是 | 分类名称 | 1-50字符 |
| sort | int | 是 | 排序 | >=0 |

**业务规则**：
- 最多支持3级分类树
- 有子分类的分类不允许删除
- 分类下有物料时不允许删除

---

#### E.4.3 供应商管理（/v1/base/supplier）

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 分页列表 | GET | /list | base:supplier:list |
| 2 | 详情 | GET | /detail/{id} | base:supplier:list |
| 3 | 新增 | POST | /create | base:supplier:create |
| 4 | 编辑 | POST | /update | base:supplier:update |
| 5 | 删除 | POST | /delete/{id} | base:supplier:delete |
| 6 | 修改状态 | POST | /change-status | base:supplier:update | 合作状态变更 |
| 7 | 分配品类 | POST | /assign-category | base:supplier:update | 绑定供应品类 |

**列表请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页，默认1 |
| size | int | 否 | 每页条数，默认10 |
| keyword | string | 否 | 名称/编码模糊搜索 |
| cooperationStatus | int | 否 | 合作状态筛选 |
| rating | string | 否 | 评级筛选 |

**新增/编辑请求参数**：

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| id | long | 否 | 供应商ID | |
| supplierCode | string | 是 | 供应商编码 | 唯一，1-50字符 |
| supplierName | string | 是 | 供应商名称 | 1-100字符 |
| creditCode | string | 否 | 统一社会信用代码 | 18位 |
| contactName | string | 否 | 联系人 | |
| contactPhone | string | 否 | 联系人电话 | 手机号格式 |
| address | string | 否 | 地址 | |
| bankName | string | 否 | 开户行 | |
| bankAccount | string | 否 | 银行账号 | |
| qualificationUrl | string | 否 | 资质附件URL | 预留OSS，可先存本地路径 |
| cooperationStatus | int | 是 | 1潜在 2合作中 3暂停 4黑名单 | |
| rating | string | 否 | A/B/C/D | |
| categoryIds | array<long> | 否 | 供应品类ID列表 | |
| status | int | 是 | 1有效 0无效 | |

**响应字段**：

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 供应商ID |
| supplierCode | string | 供应商编码 |
| supplierName | string | 供应商名称 |
| creditCode | string | 统一社会信用代码 |
| contactName | string | 联系人 |
| contactPhone | string | 联系人电话 |
| address | string | 地址 |
| bankName | string | 开户行 |
| bankAccount | string | 银行账号 |
| qualificationUrl | string | 资质附件URL |
| cooperationStatus | int | 合作状态 |
| cooperationStatusName | string | 合作状态名称 |
| rating | string | 评级 |
| categoryList | array | 供应品类列表（关联查询） |
| status | int | 状态 |
| createTime | datetime | 创建时间 |

**业务规则**：
- 黑名单供应商禁止参与询价
- 暂停合作的供应商不可被邀请新的询价
- 资质附件上传接口预留，当前可先存储本地文件路径

---

### E.5 询价单模块（/v1/inquiry/sheet）

#### E.5.1 接口清单

| 序号 | 接口 | 方法 | 路径 | 权限点 | 说明 |
|------|------|------|------|--------|------|
| 1 | 分页列表 | GET | /list | inquiry:sheet:list | 数据权限隔离 |
| 2 | 详情 | GET | /detail/{id} | inquiry:sheet:list | 含明细和供应商列表 |
| 3 | 新增 | POST | /create | inquiry:sheet:create | 保存为草稿 |
| 4 | 编辑 | POST | /update | inquiry:sheet:update | 仅草稿/已驳回可编辑 |
| 5 | 删除 | POST | /delete/{id} | inquiry:sheet:delete | 仅草稿可删除 |
| 6 | 提交审批 | POST | /submit/{id} | inquiry:sheet:update | 草稿→待审批 |
| 7 | 审批 | POST | /approve | inquiry:sheet:approve | 通过/驳回 |
| 8 | 发布 | POST | /publish/{id} | inquiry:sheet:publish | 审批通过→询价中 |
| 9 | 截止 | POST | /close/{id} | inquiry:sheet:close | 询价中→报价截止 |
| 10 | 废标 | POST | /abort/{id} | inquiry:sheet:abort | 非终态→已废标 |
| 11 | 开始比价 | POST | /start-compare/{id} | inquiry:sheet:compare | 报价截止→比价中 |

#### E.5.2 列表请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页，默认1 |
| size | int | 否 | 每页条数，默认10 |
| keyword | string | 否 | 标题/编号模糊搜索 |
| status | int | 否 | 状态筛选 |
| inquiryType | int | 否 | 询价方式筛选 |
| startDate | string | 否 | 创建时间起（yyyy-MM-dd） |
| endDate | string | 否 | 创建时间止（yyyy-MM-dd） |

#### E.5.3 新增/编辑请求参数

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| id | long | 否 | 询价单ID，编辑时必填 | |
| title | string | 是 | 询价标题 | 1-200字符 |
| inquiryType | int | 是 | 1邀请 2公开 3竞价 | |
| quoteDeadline | datetime | 是 | 报价截止时间 | 必须大于当前时间 |
| remark | string | 否 | 备注 | |
| detailList | array | 是 | 物料明细 | 至少1条 |
| detailList[].id | long | 否 | 明细ID（编辑时） | |
| detailList[].materialId | long | 是 | 物料ID | |
| detailList[].quantity | decimal | 是 | 数量 | >0 |
| detailList[].unit | string | 是 | 单位 | |
| detailList[].expectedDelivery | date | 否 | 期望交期 | |
| detailList[].remark | string | 否 | 行备注 | |
| supplierIds | array<long> | 否 | 邀请供应商ID列表 | 邀请询价时必填，至少1个 |
| attachmentUrls | array<string> | 否 | 附件URL列表 | 预留OSS |

#### E.5.4 审批请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sheetId | long | 是 | 询价单ID |
| approveStatus | int | 是 | 1通过 2驳回 |
| remark | string | 否 | 审批意见 |

#### E.5.5 详情响应参数

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 询价单ID |
| sheetNo | string | 询价单编号 |
| title | string | 标题 |
| inquiryType | int | 询价方式 |
| inquiryTypeName | string | 询价方式名称 |
| quoteDeadline | datetime | 报价截止时间 |
| status | int | 状态 |
| statusName | string | 状态名称 |
| remark | string | 备注 |
| createUser | long | 创建人ID |
| createUserName | string | 创建人姓名 |
| createDept | long | 创建部门ID |
| createDeptName | string | 创建部门名称 |
| createTime | datetime | 创建时间 |
| detailList | array | 物料明细 |
| detailList[].id | long | 明细ID |
| detailList[].materialId | long | 物料ID |
| detailList[].materialCode | string | 物料编码 |
| detailList[].materialName | string | 物料名称 |
| detailList[].spec | string | 规格型号 |
| detailList[].quantity | decimal | 数量 |
| detailList[].unit | string | 单位 |
| detailList[].expectedDelivery | date | 期望交期 |
| detailList[].remark | string | 行备注 |
| supplierList | array | 邀请供应商列表 |
| supplierList[].supplierId | long | 供应商ID |
| supplierList[].supplierName | string | 供应商名称 |
| supplierList[].inviteStatus | int | 邀请状态 |
| quoteList | array | 报价列表（截止后可见） |

#### E.5.6 状态流转校验规则

| 当前状态 | 允许操作 | 校验规则 |
|----------|----------|----------|
| 草稿 | 编辑、删除、提交审批 | 明细至少1条，邀请询价时供应商至少1个 |
| 待审批 | 审批通过、驳回 | 仅审批人可操作 |
| 审批通过 | 发布 | 仅创建人或审批人可发布 |
| 询价中 | 截止、废标 | 截止前可废标 |
| 报价截止 | 开始比价 | 至少1个供应商已报价 |
| 比价中 | 确认中标、流标 | 比价后可选标 |
| 已中标 | 生成订单 | 仅采购方可生成 |
| 已驳回 | 编辑后重新提交 | 修改后回到草稿状态再提交 |
| 已流标 | 重新发起 | 复制为新的草稿询价单 |

---

### E.6 报价模块（/v1/inquiry/quote）

#### E.6.1 接口清单

| 序号 | 接口 | 方法 | 路径 | 权限点 | 说明 |
|------|------|------|------|--------|------|
| 1 | 我的询价列表 | GET | /my-sheets | inquiry:quote:list | 供应商视角 |
| 2 | 提交报价 | POST | /submit | inquiry:quote:submit | 供应商提交/修改 |
| 3 | 撤回报价 | POST | /withdraw/{id} | inquiry:quote:submit | 截止前可撤回 |
| 4 | 报价列表（采购方） | GET | /list-by-sheet | inquiry:quote:list | 按询价单查看 |
| 5 | 报价详情 | GET | /detail/{id} | inquiry:quote:list | |

#### E.6.2 我的询价列表请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页 |
| size | int | 否 | 每页条数 |
| status | int | 否 | 筛选：1待报价 2已报价 |

#### E.6.3 我的询价列表响应

| 参数 | 类型 | 说明 |
|------|------|------|
| sheetId | long | 询价单ID |
| sheetNo | string | 询价单编号 |
| title | string | 标题 |
| quoteDeadline | datetime | 报价截止时间 |
| status | int | 询价单状态 |
| hasQuoted | boolean | 是否已报价 |
| quoteStatus | int | 报价状态：1草稿 2已提交 3已撤回 |

#### E.6.4 提交报价请求参数

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| sheetId | long | 是 | 询价单ID | |
| taxRate | decimal | 否 | 税率 | 0-100 |
| deliveryDays | int | 否 | 交货天数 | >=0 |
| remark | string | 否 | 报价备注 | |
| detailList | array | 是 | 报价明细 | 与询价单明细数量一致 |
| detailList[].sheetDetailId | long | 是 | 询价单明细ID | |
| detailList[].unitPrice | decimal | 是 | 单价 | >=0 |
| detailList[].quantity | decimal | 是 | 数量 | 与询价单一致 |
| detailList[].deliveryDate | date | 否 | 交货日期 | |
| detailList[].remark | string | 否 | 行备注 | |

**业务规则**：
- 报价截止时间前可多次提交/修改
- 截止后不可提交、修改或撤回
- 提交时必须所有物料都填写单价
- 同一供应商对同一询价单只能有1个有效报价

#### E.6.5 报价列表（采购方）请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sheetId | long | 是 | 询价单ID |

#### E.6.6 报价列表响应

| 参数 | 类型 | 说明 |
|------|------|------|
| quoteId | long | 报价ID |
| supplierId | long | 供应商ID |
| supplierName | string | 供应商名称 |
| totalAmount | decimal | 报价总金额 |
| taxRate | decimal | 税率 |
| deliveryDays | int | 交货天数 |
| remark | string | 备注 |
| status | int | 报价状态 |
| quoteTime | datetime | 报价时间 |
| detailList | array | 报价明细 |
| detailList[].sheetDetailId | long | 询价单明细ID |
| detailList[].materialName | string | 物料名称 |
| detailList[].unitPrice | decimal | 单价 |
| detailList[].quantity | decimal | 数量 |
| detailList[].totalPrice | decimal | 行总价 |
| detailList[].deliveryDate | date | 交货日期 |

**业务规则**：
- 报价截止前，采购方不可查看供应商报价（加密报价预留）
- 截止后，采购方可查看所有报价

---

### E.7 比价分析模块（/v1/inquiry/compare）

#### E.7.1 接口清单

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 获取比价数据 | GET | /{sheetId} | inquiry:compare:list |
| 2 | 获取历史价格 | GET | /history-price | inquiry:compare:list |

#### E.7.2 比价数据响应

| 参数 | 类型 | 说明 |
|------|------|------|
| sheetId | long | 询价单ID |
| sheetNo | string | 编号 |
| title | string | 标题 |
| materialList | array | 物料列表 |
| materialList[].sheetDetailId | long | 明细ID |
| materialList[].materialName | string | 物料名称 |
| materialList[].spec | string | 规格 |
| materialList[].quantity | decimal | 数量 |
| materialList[].unit | string | 单位 |
| materialList[].referencePrice | decimal | 参考单价 |
| supplierQuoteList | array | 供应商报价 |
| supplierQuoteList[].supplierId | long | 供应商ID |
| supplierQuoteList[].supplierName | string | 供应商名称 |
| supplierQuoteList[].totalAmount | decimal | 总价 |
| supplierQuoteList[].deliveryDays | int | 交货天数 |
| supplierQuoteList[].quoteDetailMap | object | 按sheetDetailId映射的报价明细 |
| summary | object | 汇总统计 |
| summary.lowestTotalSupplier | string | 总价最低供应商 |
| summary.highestTotalSupplier | string | 总价最高供应商 |
| summary.avgTotalAmount | decimal | 平均总价 |

---

### E.8 中标管理模块（/v1/inquiry/bid）

#### E.8.1 接口清单

| 序号 | 接口 | 方法 | 路径 | 权限点 | 说明 |
|------|------|------|------|--------|------|
| 1 | 确认中标 | POST | /confirm | inquiry:bid:confirm | 整单或分物料 |
| 2 | 中标详情 | GET | /detail/{sheetId} | inquiry:bid:list | |
| 3 | 流标 | POST | /fail/{sheetId} | inquiry:bid:confirm | |

#### E.8.2 确认中标请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sheetId | long | 是 | 询价单ID |
| bidType | int | 是 | 1整单中标 2分物料中标 |
| bidList | array | 是 | 中标列表 |
| bidList[].quoteId | long | 是 | 报价ID（整单中标时） |
| bidList[].sheetDetailId | long | 否 | 明细ID（分物料中标时） |
| bidList[].quoteId | long | 否 | 对应报价ID（分物料中标时） |
| bidReason | string | 否 | 中标原因 |

**业务规则**：
- 整单中标：选择一家供应商中标全部物料
- 分物料中标：不同物料可选不同供应商中标
- 中标后询价单状态变为「已中标」
- 中标结果自动通知供应商（站内信，预留邮件/短信）

---

### E.9 采购订单模块（/v1/order/manage）

#### E.9.1 接口清单

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 分页列表 | GET | /list | order:manage:list |
| 2 | 详情 | GET | /detail/{id} | order:manage:list |
| 3 | 从询价单生成 | POST | /generate | order:manage:create | 来源已中标询价单 |
| 4 | 供应商确认 | POST | /confirm/{id} | order:manage:update | |
| 5 | 更新发货 | POST | /ship/{id} | order:manage:update | |
| 6 | 确认收货 | POST | /receive/{id} | order:manage:update | |
| 7 | 关闭订单 | POST | /close/{id} | order:manage:update | |

#### E.9.2 生成订单请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sheetId | long | 是 | 来源询价单ID |
| bidResultId | long | 是 | 中标结果ID |
| remark | string | 否 | 订单备注 |

**业务规则**：
- 只能从状态为「已中标」的询价单生成
- 自动带入中标供应商、物料、数量、单价
- 订单状态初始为「待确认」

---

### E.10 工作台模块（/v1/dashboard）

#### E.10.1 接口清单

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 统计数据 | GET | /statistics | 任意登录用户 |
| 2 | 待办事项 | GET | /todo | 任意登录用户 |

#### E.10.2 统计数据响应

| 参数 | 类型 | 说明 |
|------|------|------|
| totalInquiry | int | 询价单总数 |
| inProgressInquiry | int | 进行中询价单 |
| completedInquiry | int | 已完成询价单 |
| failedInquiry | int | 已流标询价单 |
| pendingApprove | int | 待审批数量 |
| totalSupplier | int | 供应商总数 |
| totalMaterial | int | 物料总数 |
| monthAmount | decimal | 本月采购金额 |
| quarterAmount | decimal | 本季度采购金额 |

#### E.10.3 待办事项响应

| 参数 | 类型 | 说明 |
|------|------|------|
| type | string | todo类型：approve/quote/confirm |
| title | string | 待办标题 |
| sheetId | long | 关联询价单ID |
| sheetNo | string | 关联询价单编号 |
| createTime | datetime | 待办生成时间 |

---

### E.11 操作日志模块（/v1/system/log）

#### E.11.1 接口清单

| 序号 | 接口 | 方法 | 路径 | 权限点 |
|------|------|------|------|--------|
| 1 | 分页列表 | GET | /list | system:log:list |

#### E.11.2 列表请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页 |
| size | int | 否 | 每页条数 |
| module | string | 否 | 模块名称 |
| operation | string | 否 | 操作类型 |
| username | string | 否 | 操作人 |
| startDate | string | 否 | 开始日期 |
| endDate | string | 否 | 结束日期 |

#### E.11.3 日志实体响应

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 日志ID |
| module | string | 模块名称 |
| operation | string | 操作类型 |
| username | string | 操作人 |
| ip | string | IP地址 |
| params | string | 请求参数（JSON） |
| duration | long | 执行时长(ms) |
| result | string | 操作结果 |
| createTime | datetime | 操作时间 |

---

### E.12 外部接口预留设计空间

> 以下接口为外部系统对接预留，当前阶段仅定义接口契约，不实现具体逻辑。待真实配置提供后补充实现。

#### E.12.1 SSO单点登录（/v1/sso）

| 序号 | 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|------|
| 1 | SSO回调 | POST | /callback | 接收门户auth_code，换取用户信息 |
| 2 | 用户同步 | POST | /user-sync | 接收门户用户变更推送 |
| 3 | 登出通知 | POST | /logout-notify | 接收门户登出通知 |

**预留配置项**：
- `sso.app-id`：门户注册后的应用ID
- `sso.client-secret`：客户端密钥
- `sso.redirect-uri`：回调地址
- `sso.exchange-url`：门户token交换地址

#### E.12.2 消息通知（预留）

| 序号 | 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|------|
| 1 | 发送站内信 | POST | /notice/send | 系统内消息通知 |
| 2 | 发送邮件 | POST | /notice/email | 预留 |
| 3 | 发送短信 | POST | /notice/sms | 预留 |

#### E.12.3 文件存储（预留）

| 序号 | 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|------|
| 1 | 上传文件 | POST | /file/upload | 预留OSS/MinIO对接 |
| 2 | 获取文件URL | GET | /file/url/{id} | 获取文件访问链接 |

---

## 附录F：详细页面原型与交互说明

> 本附录补充第八章中未完全展开的页面原型细节，包含页面布局、字段说明、交互规则及权限控制。

---

### F.1 页面布局规范

#### F.1.1 列表页统一布局

```
┌─────────────────────────────────────────────┐
│ 面包屑导航                                    │
├─────────────────────────────────────────────┤
│ 筛选区 │ [关键词搜索] [状态筛选] [日期范围] [查询] [重置] │
├─────────────────────────────────────────────┤
│ 操作区 │ [新增] [导入] [导出] [批量删除]              │
├─────────────────────────────────────────────┤
│ 表格区 │ 数据表格（支持排序、分页、行操作）            │
├─────────────────────────────────────────────┤
│ 分页区 │ 底部分页组件                                  │
└─────────────────────────────────────────────┘
```

#### F.1.2 表单页统一布局

```
┌─────────────────────────────────────────────┐
│ 面包屑导航                                    │
├─────────────────────────────────────────────┤
│ 表单区                                        │
│  ├── 基本信息卡片                             │
│  ├── 明细信息卡片（可折叠）                    │
│  └── 附件信息卡片（可折叠）                    │
├─────────────────────────────────────────────┤
│ 底部操作区 │ [保存草稿] [提交] [取消]              │
└─────────────────────────────────────────────┘
```

---

### F.2 系统管理页面

#### F.2.1 用户管理（/system/user）

**列表字段**：

| 字段 | 宽度 | 说明 |
|------|------|------|
| 序号 | 60px | |
| 用户名 | 120px | |
| 真实姓名 | 120px | |
| 手机号 | 140px | |
| 部门 | 150px | 关联yc_inquiry_dept |
| 角色 | 200px | 多个角色以逗号分隔 |
| 状态 | 100px | 标签：有效(绿色)/无效(灰色) |
| 创建时间 | 180px | |
| 操作 | 200px | 编辑/重置密码/删除 |

**表单字段**：
- 用户名（输入框）
- 密码（输入框，编辑时可为空表示不修改）
- 真实姓名（输入框）
- 手机号（输入框）
- 邮箱（输入框）
- 所属部门（树形选择器）
- 角色（多选下拉框）
- 状态（单选：有效/无效）

**交互规则**：
- 删除前确认弹窗
- 重置密码后提示新密码
- 用户名不可重复校验（失焦时异步校验）

---

#### F.2.2 角色管理（/system/role）

**特殊交互**：
- 新增/编辑弹窗包含「权限配置」Tab
- 权限配置使用树形组件展示菜单权限
- 数据权限范围使用单选框组

---

#### F.2.3 菜单管理（/system/menu）

**特殊交互**：
- 树形表格展示，支持拖拽排序
- 菜单类型切换时动态显示/隐藏字段：
  - 目录：显示图标、排序，隐藏组件路径
  - 菜单：显示图标、路径、组件、排序
  - 按钮：隐藏图标、路径、组件，显示权限标识

---

### F.3 基础数据页面

#### F.3.1 物料管理（/base/material）

**列表字段**：

| 字段 | 宽度 | 说明 |
|------|------|------|
| 序号 | 60px | |
| 物料编码 | 150px | |
| 物料名称 | 200px | |
| 分类 | 150px | |
| 规格型号 | 200px | |
| 单位 | 80px | |
| 参考单价 | 120px | 右对齐，千分位 |
| 状态 | 100px | |
| 操作 | 150px | 编辑/删除 |

**表单字段**：
- 物料编码（输入框，唯一校验）
- 物料名称（输入框）
- 物料分类（树形选择器，最多3级）
- 规格型号（输入框）
- 计量单位（输入框/下拉选择）
- 参考单价（数字输入框，保留4位小数）
- 物料描述（文本域）
- 物料图片（上传组件，预留OSS）
- 状态（开关：有效/无效）

**导入/导出**：
- 导入：下载模板 → 填写Excel → 上传 → 解析校验 → 批量保存
- 导出：当前筛选条件下的全部数据

---

#### F.3.2 物料分类（/base/material-category）

**布局**：树形结构 + 右侧详情/编辑区

**交互**：
- 左侧分类树，点击节点右侧显示详情
- 右键菜单：新增子分类/编辑/删除
- 删除前校验：是否有子分类/是否有物料

---

#### F.3.3 供应商管理（/base/supplier）

**列表字段**：

| 字段 | 宽度 | 说明 |
|------|------|------|
| 序号 | 60px | |
| 供应商编码 | 120px | |
| 供应商名称 | 200px | |
| 联系人 | 120px | |
| 联系电话 | 140px | |
| 合作状态 | 100px | 标签色：潜在(蓝)/合作中(绿)/暂停(橙)/黑名单(红) |
| 评级 | 80px | A(绿)/B(蓝)/C(橙)/D(红) |
| 操作 | 180px | 编辑/状态变更/删除 |

**表单字段**：
- 基本信息卡片：编码、名称、信用代码、联系人、电话、地址
- 银行信息卡片：开户行、银行账号
- 资质信息卡片：资质附件上传（预留OSS）
- 供应品类卡片：多选分类树
- 状态信息卡片：合作状态（下拉）、评级（下拉）、账号状态（开关）

**状态变更交互**：
- 点击「状态变更」弹出下拉选择：合作中/暂停/黑名单
- 选择「黑名单」时需填写原因

---

### F.4 询价管理页面

#### F.4.1 询价单列表（/inquiry/sheet）

**列表字段**：

| 字段 | 宽度 | 说明 |
|------|------|------|
| 序号 | 60px | |
| 询价单编号 | 160px | |
| 询价标题 | 250px | 点击可跳转详情 |
| 询价方式 | 100px | 标签 |
| 状态 | 100px | 彩色状态标签 |
| 报价截止 | 160px | 倒计时显示（询价中时） |
| 创建人 | 100px | |
| 创建时间 | 160px | |
| 操作 | 220px | 动态按钮组 |

**状态标签颜色**：

| 状态 | 颜色 |
|------|------|
| 草稿 | info（灰色） |
| 待审批 | warning（橙色） |
| 审批通过 | success（浅绿） |
| 询价中 | primary（蓝色） |
| 报价截止 | danger（红色） |
| 比价中 | warning（橙色） |
| 已中标 | success（绿色） |
| 已驳回 | danger（红色） |
| 已流标 | info（灰色） |
| 已废标 | info（灰色） |

**操作列动态按钮规则**：

| 当前状态 | 显示按钮 |
|----------|----------|
| 草稿 | 编辑、提交审批、删除 |
| 待审批 | 查看（审批按钮仅审批人可见） |
| 审批通过 | 发布 |
| 询价中 | 截止、废标 |
| 报价截止 | 开始比价 |
| 比价中 | 确认中标、流标 |
| 已中标 | 生成订单 |
| 已驳回 | 编辑（重新提交） |
| 已流标 | 重新发起 |

**数据权限影响**：
- 超级管理员：可见全部
- 采购经理：可见本部门及子部门
- 采购专员：仅可见自己创建的
- 供应商：不可见此页面

---

#### F.4.2 新建/编辑询价单（/inquiry/sheet/create 或 /inquiry/sheet/edit/:id）

**页面结构**：

```
┌─────────────────────────────────────────────┐
│ 基本信息卡片                                  │
│  ├── 询价标题（输入框）                        │
│  ├── 询价方式（单选：邀请/公开/竞价）           │
│  ├── 报价截止时间（日期时间选择器）              │
│  └── 备注（文本域）                            │
├─────────────────────────────────────────────┤
│ 物料明细卡片                                  │
│  ├── 操作栏：[+添加物料]                        │
│  └── 表格：物料选择器/数量/单位/期望交期/备注/操作 │
├─────────────────────────────────────────────┤
│ 供应商选择卡片（邀请询价时显示）                │
│  └── 多选下拉框（从供应商库选择）                │
├─────────────────────────────────────────────┤
│ 附件卡片（可折叠）                             │
│  └── 文件上传组件（预留OSS）                    │
├─────────────────────────────────────────────┤
│ 底部操作：[保存草稿] [提交审批] [取消]           │
└─────────────────────────────────────────────┘
```

**物料明细表格列**：

| 列 | 类型 | 说明 |
|----|------|------|
| 序号 | 自动 | 1,2,3... |
| 物料 | 选择器 | 弹窗选择，支持搜索分类 |
| 规格 | 只读 | 选择物料后自动带出 |
| 数量 | 数字输入 | 必填，>0 |
| 单位 | 只读/输入 | 选择物料后自动带出，可修改 |
| 期望交期 | 日期选择 | 可选 |
| 备注 | 输入框 | 可选 |
| 操作 | 按钮 | 删除 |

**物料选择器弹窗**：
- 左侧分类树筛选
- 右侧物料表格（编码/名称/规格/参考单价）
- 支持关键词搜索
- 单选，选中后回填到当前行

**交互规则**：
- 询价方式切换为「公开询价」时，供应商选择卡片隐藏
- 询价方式切换为「邀请询价」时，供应商选择卡片显示，且至少选择1个
- 添加物料行时，默认新增空行
- 提交审批前校验：标题必填、截止时间必填且大于当前时间、至少1条物料明细

---

#### F.4.3 询价单详情（/inquiry/sheet/detail/:id）

**页面结构**：

```
┌─────────────────────────────────────────────┐
│ 操作栏（根据状态显示不同按钮）                  │
├─────────────────────────────────────────────┤
│ 基本信息卡片（只读）                           │
├─────────────────────────────────────────────┤
│ 物料明细卡片（表格，只读）                      │
├─────────────────────────────────────────────┤
│ 供应商邀请卡片（只读）                         │
├─────────────────────────────────────────────┤
│ 审批记录卡片（时间轴）                         │
├─────────────────────────────────────────────┤
│ 报价列表卡片（截止后显示）                      │
├─────────────────────────────────────────────┤
│ 操作日志卡片（可折叠）                         │
└─────────────────────────────────────────────┘
```

**审批时间轴**：
- 提交审批 → 审批通过/驳回 → 发布 → 截止 → 中标/流标
- 每个节点显示：操作人、操作时间、操作意见

---

### F.5 报价中心页面（供应商视角）

#### F.5.1 我的询价列表（/inquiry/quote/my-list）

**列表字段**：

| 字段 | 宽度 | 说明 |
|------|------|------|
| 序号 | 60px | |
| 询价单编号 | 160px | |
| 询价标题 | 300px | |
| 报价截止 | 160px | 剩余时间倒计时 |
| 状态 | 120px | 待报价/已报价/已截止 |
| 操作 | 150px | 去报价/查看详情 |

**交互规则**：
- 仅显示被邀请且状态为「询价中」的询价单
- 已过截止时间的询价单自动移出列表
- 点击「去报价」跳转报价编辑页

---

#### F.5.2 填写报价（/inquiry/quote/edit）

**页面结构**：

```
┌─────────────────────────────────────────────┐
│ 询价单基本信息（只读卡片）                      │
│  ├── 编号、标题、报价截止、备注                 │
├─────────────────────────────────────────────┤
│ 报价信息卡片                                  │
│  ├── 税率（数字输入，%）                       │
│  ├── 交货天数（数字输入）                       │
│  └── 报价备注（文本域）                        │
├─────────────────────────────────────────────┤
│ 物料报价明细卡片                              │
│  └── 表格：物料/规格/数量/单位/单价/总价/交期/备注 │
├─────────────────────────────────────────────┤
│ 底部操作：[保存草稿] [提交报价] [取消]           │
└─────────────────────────────────────────────┘
```

**物料报价表格列**：

| 列 | 类型 | 说明 |
|----|------|------|
| 物料名称 | 只读 | |
| 规格 | 只读 | |
| 数量 | 只读 | 询价方要求的数量 |
| 单位 | 只读 | |
| 单价 | 数字输入 | 必填，>0，含税/不含税需明确 |
| 总价 | 自动计算 | 单价 × 数量 |
| 交货日期 | 日期选择 | 可选 |
| 备注 | 输入框 | 可选 |

**自动计算规则**：
- 行总价 = 单价 × 数量（实时计算，保留4位小数）
- 报价总金额 = Σ行总价（实时汇总显示在表格底部）

**提交校验**：
- 所有物料必须填写单价
- 报价截止时间未到
- 供应商已被邀请

---

### F.6 比价分析页面（/inquiry/compare/:sheetId）

**页面结构**：

```
┌─────────────────────────────────────────────┐
│ 询价单基本信息（只读）                         │
├─────────────────────────────────────────────┤
│ 图表区（选项卡切换）                           │
│  ├── 分项报价对比（柱状图）                     │
│  └── 历史价格趋势（折线图）                     │
├─────────────────────────────────────────────┤
│ 数据表格区                                    │
│  └── 矩阵表格：物料 × 供应商报价                │
├─────────────────────────────────────────────┤
│ 汇总信息区                                    │
│  └── 总价最低/最高/平均、推荐供应商             │
├─────────────────────────────────────────────┤
│ 操作区 │ [按总价排序] [按交期排序] [确认中标]    │
└─────────────────────────────────────────────┘
```

**矩阵表格设计**：
- 行头：物料名称（含规格、数量）
- 列头：供应商名称
- 单元格：单价 + 小计
- 特殊样式：每行最低价单元格绿色背景，最高价红色背景

**图表交互**：
- 柱状图：X轴为物料，Y轴为金额，每组柱子代表不同供应商
- 点击柱子可下钻到该物料的报价详情
- 折线图：X轴为时间，Y轴为价格，每条线代表一个供应商

---

### F.7 中标管理页面（/inquiry/bid）

#### F.7.1 中标确认弹窗

**弹窗结构**：

```
┌─────────────────────────────────────────────┐
│ 标题：确认中标供应商                            │
├─────────────────────────────────────────────┤
│ 中标方式（单选）：                              │
│  ○ 整单中标（选择一家供应商中标全部物料）         │
│  ● 分物料中标（不同物料选择不同供应商）           │
├─────────────────────────────────────────────┤
│ 选择区                                        │
│  整单中标时：下拉选择供应商                      │
│  分物料中标时：每行物料对应一个供应商下拉          │
├─────────────────────────────────────────────┤
│ 中标原因（文本域）                             │
├─────────────────────────────────────────────┤
│ [取消] [确认中标]                              │
└─────────────────────────────────────────────┘
```

**交互规则**：
- 确认前二次确认弹窗
- 中标后跳转询价单详情页，状态变为「已中标」
- 自动触发中标通知（站内信）

---

### F.8 采购订单页面（/order/manage）

#### F.8.1 订单列表

**列表字段**：

| 字段 | 宽度 | 说明 |
|------|------|------|
| 序号 | 60px | |
| 订单编号 | 160px | |
| 来源询价单 | 160px | |
| 供应商 | 200px | |
| 订单金额 | 150px | 右对齐，千分位 |
| 状态 | 120px | 彩色标签 |
| 创建时间 | 160px | |
| 操作 | 200px | 详情/确认收货/关闭 |

#### F.8.2 订单详情

**页面结构**：
- 基本信息卡片（订单号、供应商、金额、状态、备注）
- 物料明细卡片（表格）
- 状态流转时间轴（待确认 → 已确认 → 生产中 → 已发货 → 已收货）
- 操作按钮区（根据状态显示：确认/发货/收货/关闭）

---

### F.9 工作台首页（/dashboard）

**布局**：

```
┌─────────────────────────────────────────────┐
│ 顶部统计卡片行（4-6个）                        │
│  [询价单总数] [进行中] [待审批] [供应商数]      │
├─────────────────────────────────────────────┤
│ 左侧（2/3宽度）        │ 右侧（1/3宽度）        │
│  ── 快捷入口网格        │  ── 个人待办列表       │
│  ── 最近询价单列表      │  ── 系统公告           │
│                        │  ── 快捷操作           │
└─────────────────────────────────────────────┘
```

**统计卡片**：
- 询价单总数：本月累计
- 进行中：状态为询价中/比价中的数量
- 待审批：待当前用户审批的数量
- 供应商总数：合作中+潜在的供应商数
- 本月采购金额：已生成订单的金额汇总
- 待办事项数：待报价/待确认的数量

**快捷入口**：
- 新建询价单
- 物料管理
- 供应商管理
- 订单管理
- 系统设置

**待办列表**：
- 类型图标 + 标题 + 时间
- 点击跳转对应页面

---

> **文档版本**：v1.0 | **更新日期**：2026-04-27 | **状态**：已发布