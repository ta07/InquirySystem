# InquirySystem（物流询价系统）产品设计文档

> **文档类型**：产品设计文档（PRD）
> **文档版本**：v1.1
> **编制日期**：2026-04-27
> **编制人**：需求大师
> **适用对象**：开发AI
> **关联文档**：`CLAUDE.md`（项目规范）
>
> **变更说明**：本版本基于v1.0进行业务场景适配，从「通用物料采购询价」调整为「电商仓储物流运输询价」，核心目标为「为化妆品货品匹配价格最优的承运供应商」，并纳入运力能力管理。

---

## 文档变更记录

| 版本 | 日期 | 编制人 | 变更内容 |
|------|------|--------|----------|
| v1.0 | 2026-04-27 | 需求大师 | 初始版本，通用采购询价 |
| v1.1 | 2026-04-27 | 需求大师 | 业务场景切换为电商仓储物流运输询价；物料→货品；供应商→承运商；新增运力管理、运输线路、时效等级；核心目标调整为「最低价承运商匹配」 |

---

## 一、产品概述

### 1.1 产品定位

InquirySystem（物流询价系统）是云山科技**电商仓储业务**的物流运输询价核心系统，覆盖「**运输需求发起 → 承运商报价 → 比价分析（最低价优先） → 确定承运商 → 生成运输订单**」全链路，替代原有的微信/电话/Excel线下询价模式。

> **业务背景**：公司主营化妆品电商仓储，每日有大量出库包裹需发往全国各地。目前通过人工联系多家物流公司询价，效率低、价格不透明、历史运价难追溯。系统目标是通过线上化询价，**快速找到价格最低的承运供应商**，降低物流成本。

### 1.2 产品目标

| 目标维度 | 具体目标 |
|----------|----------|
| 运输询价线上化 | 运输需求全流程线上化，状态可追溯，审批有记录 |
| 承运商集中管理 | 统一承运商档案、运力（车辆）、线路覆盖、评级、黑名单管理 |
| 比价智能化 | 同一运输需求多家承运商报价对比，**默认按总价升序排列，最低价高亮**，历史运价参考 |
| 运力可视化 | 承运商运力档案（车型、载重、车牌、线路覆盖）可查，辅助决策 |
| 权限精细化 | 基于RBAC的页面级+按钮级权限控制，数据权限隔离 |
| 门户集成 | 预留SSO单点登录能力，对接云山门户 |

### 1.3 使用对象（用户画像）

| 角色 | 画像描述 | 核心诉求 |
|------|----------|----------|
| 系统管理员 | IT运维人员，负责系统配置和账号管理 | 用户/角色/菜单/部门的灵活配置 |
| 仓储经理 | 仓储部门负责人，管理发货和物流 | 审批运输询价单、查看物流成本、比价决策 |
| 仓储专员 | 一线仓储人员，执行具体发货询价 | 快速创建运输询价单、跟踪报价进度、生成运输订单 |
| 承运商 | 外部物流供应商，接收询价并报价 | 及时收到询价通知、便捷提交运费报价、查看中标结果 |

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
│  │ 系统管理员 │  │ 仓储经理  │  │ 仓储专员  │  │ 承运商   │   │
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
│  │ 认证模块  │ │ 系统管理  │ │ 物流询价  │ │   SSO模块    │   │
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
│   ├── 货品管理（化妆品SKU）
│   ├── 货品分类
│   ├── 承运商管理
│   └── 运力管理（车辆档案）
├── 🚚 线路管理（待开发）
│   ├── 运输线路
│   └── 线路-承运商关联
├── 📝 运输询价管理（P0 - 核心业务）
│   ├── 运输询价单（创建/审批/发布/截止）
│   ├── 运费报价（承运商报价/仓储方查看）
│   ├── 比价分析（最低价优先/运力辅助）
│   └── 中标管理（选承运商/审批/通知）
├── 📋 运输订单（待开发）
│   └── 订单管理（生成/审批/跟踪/签收）
└── 🔐 系统安全（已完成）
    ├── 登录认证（Sa-Token）
    ├── RBAC权限控制
    └── SSO对接（预留）
```

---

## 三、核心业务流程

### 3.1 运输询价主流程

```
┌──────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐
│ 发货需求  │───►│ 创建询价单 │───►│ 提交审批  │───►│ 审批通过  │
└──────────┘    └──────────┘    └──────────┘    └─────┬────┘
                                                       │
┌──────────┐    ┌──────────┐    ┌──────────┐         │
│ 生成运输单│◄───│ 确定承运商│◄───│ 比价分析  │◄────────┘
└──────────┘    └──────────┘    └──────────┘
     ▲                                    ▲
     │                                    │
└────┴────┐    ┌──────────┐    ┌────────┴────┐
│ 报价截止 │◄───│ 承运商报价│◄───│ 发布给承运商 │
└──────────┘    └──────────┘    └─────────────┘
```

### 3.2 运输询价单状态机（核心）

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
              流标 │       │ 确认承运商
                  ▼       ▼
            ┌─────────┐ ┌─────────────┐
            │  已流标  │ │   已中标    │
            │ (failed) │ │  (awarded)  │
            └─────────┘ └──────┬──────┘
                               │ 生成运输单
                               ▼
                        ┌─────────────┐
                        │ 已生成运输单│
                        │(ordered)    │
                        └─────────────┘

特殊转换：
- 任何非终态 → 废标（abort）
- 已驳回 → 可编辑后重新提交审批
- 已流标 → 可重新发起询价
```

### 3.3 比价决策流程（最低价优先 + 运力校验）

```
报价截止
   │
   ▼
获取所有承运商报价
   │
   ▼
按总价升序排列（默认）
   │
   ▼
┌─────────────────────────────────────────┐
│ 辅助决策信息（不强制拦截，仅提示）        │
│  ├── 该承运商是否有覆盖该线路的运力？     │
│  ├── 该承运商车辆载重是否满足需求？       │
│  ├── 该承运商历史准时率如何？             │
│  └── 该承运商当前评级（A/B/C/D）          │
└─────────────────────────────────────────┘
   │
   ▼
用户选择承运商（默认推荐最低价）
   │
   ▼
确认中标
```

> **核心原则**：比价时**默认按总价升序排列**，最低价自动排在首位并高亮显示。运力信息、历史准时率、评级作为**辅助决策信息**展示，不强制拦截选标逻辑。用户可基于价格之外的因素自主选择，但系统默认推荐最低价。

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

**预设角色**：

| 角色编码 | 角色名称 | 数据权限 |
|----------|----------|----------|
| super_admin | 超级管理员 | 全部数据 |
| warehouse_manager | 仓储经理 | 本部门及子部门 |
| warehouse_specialist | 仓储专员 | 仅本人数据 |
| carrier | 承运商 | 仅本人数据 |

**数据实体**：`YcInquiryRole`（表 `yc_inquiry_role`）

**已有接口**：`/v1/system/role/**`

**已有前端页面**：`pages/system/role/index.vue`

#### 4.1.3 菜单管理

**数据实体**：`YcInquiryMenu`（表 `yc_inquiry_menu`）

**已有接口**：`/v1/system/menu/**`

**已有前端页面**：`pages/system/menu/index.vue`

#### 4.1.4 部门管理

**数据实体**：`YcInquiryDept`（表 `yc_inquiry_dept`）

**已有接口**：`/v1/system/dept/**`

**已有前端页面**：`pages/system/dept/index.vue`

#### 4.1.5 认证模块

**已有接口**：

| 接口 | 方法 | 路径 | 认证 |
|------|------|------|------|
| 登录 | POST | /v1/auth/login | 否 |
| 登出 | POST | /v1/auth/logout | 是 |
| 用户信息 | GET | /v1/auth/info | 是 |
| 用户菜单 | GET | /v1/auth/menus | 是 |

**已有前端页面**：`pages/login/index.vue`

---

## 五、功能需求（待开发模块 — 物流场景适配）

### 5.1 货品管理（P1）

> **v1.1变更**：原「物料管理」改为「货品管理」，适配化妆品电商仓储场景。

#### 5.1.1 货品档案

**用例**：UC-GOODS-001 货品维护

**前置条件**：用户已登录且具有 `base:goods:list` 权限

**正常流程**：
1. 用户进入货品管理页面
2. 系统展示货品列表（支持按名称/编码/品牌搜索、按分类筛选）
3. 用户点击「新增」，填写货品信息并保存
4. 系统校验编码唯一性后保存货品

**异常流程**：
- E1：货品编码已存在 → 系统提示「货品编码已存在」
- E2：必填字段为空 → 系统提示「请填写必填项」

**数据字段**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键，雪花算法 |
| goods_code | varchar(50) | 是 | 货品编码，唯一 |
| goods_name | varchar(100) | 是 | 货品名称 |
| category_id | bigint | 是 | 所属分类ID |
| brand | varchar(50) | 否 | 品牌 |
| spec | varchar(255) | 否 | 规格（如：50ml/瓶） |
| unit | varchar(20) | 是 | 计量单位（件/箱/瓶） |
| weight | decimal(10,3) | 否 | 单件重量(kg) |
| volume | decimal(10,4) | 否 | 单件体积(m³) |
| is_fragile | tinyint(1) | 否 | 是否易碎品 1是 0否 |
| is_liquid | tinyint(1) | 否 | 是否液体 1是 0否（化妆品常见） |
| storage_temp | varchar(20) | 否 | 存储温度要求（常温/冷藏/冷冻） |
| reference_price | decimal(18,4) | 否 | 参考单价 |
| description | text | 否 | 货品描述 |
| image_url | varchar(500) | 否 | 货品图片 |
| status | tinyint | 是 | 1有效 0无效 |

> **化妆品特性字段说明**：
> - `is_fragile`：化妆品（如玻璃瓶香水、粉饼）易碎，运输需特殊包装
> - `is_liquid`：化妆品液体（如乳液、精华）在空运/陆运中有限制
> - `storage_temp`：部分化妆品（如面膜、精华）需冷链运输
> - `weight` / `volume`：物流计费核心依据，必填

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 列表 | GET | /v1/base/goods/list | base:goods:list |
| 详情 | GET | /v1/base/goods/detail/{id} | base:goods:list |
| 新增 | POST | /v1/base/goods/create | base:goods:create |
| 编辑 | POST | /v1/base/goods/update | base:goods:update |
| 删除 | POST | /v1/base/goods/delete/{id} | base:goods:delete |

**前端页面**：`pages/base/goods/index.vue`

#### 5.1.2 货品分类

**功能描述**：
- 多级分类树维护（最多3级）
- 分类编码唯一
- 分类下有货品时禁止删除

**示例分类**：
```
化妆品
├── 护肤
│   ├── 面部护理
│   └── 眼部护理
├── 彩妆
│   ├── 底妆
│   └── 唇妆
├── 香水
└── 个护
```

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
| 树形列表 | GET | /v1/base/goods-category/tree |
| 新增 | POST | /v1/base/goods-category/create |
| 编辑 | POST | /v1/base/goods-category/update |
| 删除 | POST | /v1/base/goods-category/delete/{id} |

**前端页面**：`pages/base/goods-category/index.vue`

---

### 5.2 承运商管理（P1）

> **v1.1变更**：原「供应商管理」改为「承运商管理」，并新增运力管理子模块。

#### 5.2.1 承运商档案

**用例**：UC-CAR-001 承运商维护

**前置条件**：用户已登录且具有 `base:carrier:list` 权限

**正常流程**：
1. 用户进入承运商管理页面
2. 系统展示承运商列表（支持按名称/状态搜索）
3. 用户新增承运商，填写基本信息和资质信息
4. 系统保存承运商，初始化合作状态为「潜在」

**承运商状态流转**：

```
潜在 ──► 合作中 ──► 暂停
  │        │
  └────────┴──► 黑名单
```

**数据字段**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| carrier_code | varchar(50) | 是 | 承运商编码，唯一 |
| carrier_name | varchar(100) | 是 | 承运商名称 |
| carrier_type | tinyint | 是 | 类型：1专线物流 2快递 3三方平台 4个体司机 |
| credit_code | varchar(50) | 否 | 统一社会信用代码 |
| contact_name | varchar(50) | 否 | 联系人 |
| contact_phone | varchar(20) | 否 | 联系人电话 |
| address | varchar(255) | 否 | 地址 |
| bank_name | varchar(100) | 否 | 开户行 |
| bank_account | varchar(50) | 否 | 银行账号 |
| qualification_url | varchar(500) | 否 | 资质附件URL（道路运输许可证等） |
| cooperation_status | tinyint | 是 | 1潜在 2合作中 3暂停 4黑名单 |
| rating | varchar(10) | 否 | A/B/C/D |
| ontime_rate | decimal(5,2) | 否 | 历史准时率(%) |
| damage_rate | decimal(5,2) | 否 | 历史货损率(%) |
| status | tinyint | 是 | 1有效 0无效 |

> **承运商类型说明**：
> - 专线物流：固定线路的物流公司，价格通常较低
> - 快递：顺丰/中通/圆通等，覆盖广
> - 三方平台：货拉拉/满帮等撮合平台
> - 个体司机：自有车辆个体承运人

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 列表 | GET | /v1/base/carrier/list | base:carrier:list |
| 详情 | GET | /v1/base/carrier/detail/{id} | base:carrier:list |
| 新增 | POST | /v1/base/carrier/create | base:carrier:create |
| 编辑 | POST | /v1/base/carrier/update | base:carrier:update |
| 删除 | POST | /v1/base/carrier/delete/{id} | base:carrier:delete |
| 修改状态 | POST | /v1/base/carrier/change-status | base:carrier:update |

**前端页面**：`pages/base/carrier/index.vue`

#### 5.2.2 运力管理（车辆档案）

> **v1.1新增**：运力管理作为承运商的子模块，记录承运商的车辆信息，辅助询价时的运力匹配。

**用例**：UC-CAR-002 运力维护

**功能描述**：
- 承运商可维护自有车辆档案
- 车辆信息包括：车牌号、车型、载重、容积、车辆状态
- 询价时可查看承运商可用运力（不作为强制拦截条件，仅辅助决策）

**数据表**：`yc_inquiry_carrier_vehicle`（承运商车辆档案表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| carrier_id | bigint | 是 | 承运商ID |
| plate_number | varchar(20) | 是 | 车牌号 |
| vehicle_type | varchar(50) | 是 | 车型（如：4.2米厢货/6.8米高栏/9.6米厢货） |
| load_capacity | decimal(10,3) | 否 | 载重(kg) |
| volume_capacity | decimal(10,4) | 否 | 容积(m³) |
| vehicle_status | tinyint | 是 | 1可用 2维修中 3已报废 |
| remark | varchar(500) | 否 | 备注 |
| create_time | datetime | 否 | 创建时间 |

> **设计说明**：
> - 运力管理**不破坏核心询价逻辑**，仅作为承运商的附属信息存在
> - 询价时系统展示「该承运商可用车辆数」和「主要车型」，辅助仓储方判断
> - 个体司机承运商至少维护1条车辆记录（即其自有车辆）
> - 快递/三方平台类承运商可不维护车辆（标记为`vehicle_not_required`）

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 车辆列表（按承运商） | GET | /v1/base/carrier/vehicle/list | base:carrier:list |
| 新增车辆 | POST | /v1/base/carrier/vehicle/create | base:carrier:update |
| 编辑车辆 | POST | /v1/base/carrier/vehicle/update | base:carrier:update |
| 删除车辆 | POST | /v1/base/carrier/vehicle/delete/{id} | base:carrier:update |

**前端页面**：在承运商详情页内嵌「车辆档案」Tab页

#### 5.2.3 承运商线路覆盖

**功能描述**：
- 维护承运商可运输的线路（出发地 → 目的地）
- 询价时按线路筛选可邀请的承运商

**数据表**：`yc_inquiry_carrier_route`（承运商线路覆盖表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| carrier_id | bigint | 是 | 承运商ID |
| origin_province | varchar(50) | 是 | 出发省 |
| origin_city | varchar(50) | 是 | 出发市 |
| origin_district | varchar(50) | 否 | 出发区/县 |
| dest_province | varchar(50) | 是 | 目的省 |
| dest_city | varchar(50) | 是 | 目的市 |
| dest_district | varchar(50) | 否 | 目的区/县 |
| transit_time | int | 否 | 时效(小时) |
| base_price | decimal(18,4) | 否 | 线路基准价 |
| is_default | tinyint | 是 | 是否默认线路 1是 0否 |
| create_time | datetime | 否 | 创建时间 |

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 线路列表（按承运商） | GET | /v1/base/carrier/route/list |
| 新增线路 | POST | /v1/base/carrier/route/create |
| 编辑线路 | POST | /v1/base/carrier/route/update |
| 删除线路 | POST | /v1/base/carrier/route/delete/{id} |

---

### 5.3 运输询价单管理（P0 - 核心业务）

> **v1.1变更**：原「询价单管理」全面适配为「运输询价单管理」。核心变化：询价内容从「物料单价」变为「运输费用」，增加重量/体积/时效/线路等物流核心字段。

#### 5.3.1 运输询价单创建

**用例**：UC-TINQ-001 创建运输询价单

**前置条件**：用户已登录且具有 `inquiry:sheet:create` 权限

**正常流程**：
1. 用户点击「新建运输询价单」
2. 系统展示询价单表单：
   - **运输信息**：出发地、目的地、期望提货时间、期望到货时间
   - **货品明细**：从货品库选择化妆品SKU，填写数量、重量、体积
   - **运输要求**：时效等级、温控要求、保价金额、是否易碎、是否送货上门
   - **邀请承运商**：从承运商库选择（可多选），或选择「公开询价」
   - **附件**：上传发货清单/产品图片（可选）
3. 用户点击「保存草稿」或「提交审批」
4. 系统保存询价单，状态为「草稿」或「待审批」

**询价方式**：

| 方式 | 说明 | 适用场景 |
|------|------|----------|
| 邀请询价 | 指定承运商邀请报价 | 已有合作承运商，固定线路 |
| 公开询价 | 所有符合条件的承运商可见 | 新线路，广泛征集报价 |
| 竞价 | 多轮报价，实时可见排名（预留） | 大促期间，价格敏感 |

**时效等级**：

| 等级 | 名称 | 说明 |
|------|------|------|
| 1 | 经济型 | 标准时效，价格最低 |
| 2 | 标准型 | 正常时效 |
| 3 | 特快型 | 加急配送，价格最高 |
| 4 | 冷链型 | 需温控运输（化妆品适用） |

**数据表**：`yc_inquiry_sheet`（主表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_no | varchar(50) | 是 | 询价单编号，唯一，规则：LY+年月日+4位序号 |
| title | varchar(200) | 是 | 询价标题（如：北京→上海 化妆品运输） |
| inquiry_type | tinyint | 是 | 1邀请询价 2公开询价 3竞价 |
| origin_province | varchar(50) | 是 | 出发省 |
| origin_city | varchar(50) | 是 | 出发市 |
| origin_address | varchar(255) | 否 | 出发详细地址 |
| dest_province | varchar(50) | 是 | 目的省 |
| dest_city | varchar(50) | 是 | 目的市 |
| dest_address | varchar(255) | 否 | 目的详细地址 |
| pickup_time | datetime | 否 | 期望提货时间 |
| quote_deadline | datetime | 是 | 报价截止时间 |
| delivery_type | tinyint | 否 | 时效等级 1经济 2标准 3特快 4冷链 |
| is_fragile | tinyint | 否 | 是否易碎 1是 0否 |
| need_delivery | tinyint | 否 | 是否送货上门 1是 0否 |
| insured_amount | decimal(18,4) | 否 | 保价金额 |
| total_weight | decimal(10,3) | 否 | 总重量(kg)，由明细汇总 |
| total_volume | decimal(10,4) | 否 | 总体积(m³)，由明细汇总 |
| status | tinyint | 是 | 状态码，见3.2状态机 |
| remark | text | 否 | 备注 |
| create_user | bigint | 是 | 创建人 |
| create_dept | bigint | 是 | 创建部门 |

**数据表**：`yc_inquiry_sheet_detail`（货品明细表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| goods_id | bigint | 是 | 货品ID |
| quantity | decimal(18,4) | 是 | 数量 |
| unit | varchar(20) | 是 | 单位 |
| weight | decimal(10,3) | 否 | 行重量(kg) |
| volume | decimal(10,4) | 否 | 行体积(m³) |
| remark | varchar(500) | 否 | 行备注 |

**数据表**：`yc_inquiry_sheet_carrier`（邀请承运商关联表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| carrier_id | bigint | 是 | 承运商ID |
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
| 超级管理员 | 全部运输询价单 |
| 仓储经理 | 本部门及子部门创建的询价单 |
| 仓储专员 | 仅自己创建的询价单 |
| 承运商 | 仅被邀请的运输询价单 |

---

### 5.4 运费报价管理（P0）

> **v1.1变更**：原「报价管理」适配为「运费报价管理」。报价内容从「物料单价」变为「运费及附加费」。

#### 5.4.1 承运商报价

**用例**：UC-QUO-001 提交运费报价

**前置条件**：承运商已登录，且被邀请参与某运输询价单

**正常流程**：
1. 承运商进入「我的询价」列表
2. 系统展示该承运商被邀请且状态为「询价中」的运输询价单
3. 承运商点击「去报价」，查看询价单明细（货品、重量、体积、线路）
4. 承运商填写：
   - 基础运费（按重量或体积计费）
   - 附加费用（燃油附加费、保价费、送货上门费、偏远地区费、温控费等）
   - 预计运输时效（小时）
   - 备注
5. 系统自动计算「运费总价 = 基础运费 + Σ附加费」
6. 承运商可「保存草稿」或「提交报价」
7. 系统保存报价记录，状态为「已报价」

**异常流程**：
- E1：超过报价截止时间 → 系统提示「报价已截止，无法提交」
- E2：未填写基础运费 → 系统提示「请填写基础运费」

**报价费用结构**：

```
运费总价
  ├── 基础运费（必填）
  │     ├── 按重量计费：单价(元/kg) × 总重量
  │     └── 按体积计费：单价(元/m³) × 总体积
  ├── 燃油附加费（可选）
  ├── 保价费（可选）= 保价金额 × 费率
  ├── 送货上门费（可选）
  ├── 温控附加费（可选，冷链型）
  ├── 易碎品附加费（可选）
  ├── 偏远地区附加费（可选）
  └── 其他费用（可选，自定义名称+金额）
```

**数据表**：`yc_inquiry_quote`（报价主表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| carrier_id | bigint | 是 | 承运商ID |
| base_freight | decimal(18,4) | 是 | 基础运费 |
| fuel_surcharge | decimal(18,4) | 否 | 燃油附加费 |
| insurance_fee | decimal(18,4) | 否 | 保价费 |
| delivery_fee | decimal(18,4) | 否 | 送货上门费 |
| temp_control_fee | decimal(18,4) | 否 | 温控附加费 |
| fragile_fee | decimal(18,4) | 否 | 易碎品附加费 |
| remote_fee | decimal(18,4) | 否 | 偏远地区附加费 |
| other_fee | decimal(18,4) | 否 | 其他费用 |
| other_fee_name | varchar(50) | 否 | 其他费用名称 |
| total_amount | decimal(18,4) | 是 | 运费总价 |
| tax_rate | decimal(5,2) | 否 | 税率 |
| transit_time | int | 否 | 承诺时效(小时) |
| remark | text | 否 | 报价备注 |
| status | tinyint | 是 | 1草稿 2已提交 3已撤回 4已中标 |
| quote_time | datetime | 是 | 报价时间 |

> **设计说明**：
> - 费用项拆分为独立字段，便于比价时按费用维度横向对比
> - `total_amount` 由后端自动计算并校验，前端可实时预览
> - 承运商可选择「按重量」或「按体积」作为基础运费计费方式

**数据表**：`yc_inquiry_quote_detail`（报价明细表 — 本版本保留结构，用于未来扩展按货品行报价）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| quote_id | bigint | 是 | 报价主表ID |
| sheet_detail_id | bigint | 是 | 询价单明细ID |
| unit_price | decimal(18,4) | 否 | 单价（预留） |
| quantity | decimal(18,4) | 否 | 数量（预留） |
| total_price | decimal(18,4) | 否 | 行总价（预留） |
| remark | varchar(500) | 否 | 行备注 |

**接口规划**：

| 接口 | 方法 | 路径 | 权限点 |
|------|------|------|--------|
| 我的询价列表 | GET | /v1/inquiry/quote/my-sheets | inquiry:quote:list |
| 提交报价 | POST | /v1/inquiry/quote/submit | inquiry:quote:submit |
| 修改报价 | POST | /v1/inquiry/quote/update | inquiry:quote:submit |
| 撤回报价 | POST | /v1/inquiry/quote/withdraw/{id} | inquiry:quote:submit |
| 查看报价列表（仓储方） | GET | /v1/inquiry/quote/list-by-sheet | inquiry:quote:list |

**前端页面**：
- `pages/inquiry/quote/my-list.vue`（承运商视角）
- `pages/inquiry/quote/edit.vue`（承运商填写报价）

---

### 5.5 比价分析（P1）

> **v1.1变更**：核心目标调整为「最低价优先」，比价页面默认按总价升序排列，最低价高亮。运力信息作为辅助决策展示。

#### 5.5.1 运费报价对比

**用例**：UC-CMP-001 比价分析

**前置条件**：运输询价单状态为「报价截止」或「比价中」

**功能描述**：
1. 系统展示该运输询价单的所有承运商报价
2. **默认按运费总价升序排列**，最低价的承运商排在首位
3. **最低价高亮**：总价最低的行使用绿色背景高亮
4. 费用拆解对比：横向展示各承运商的「基础运费/附加费/总价」
5. 辅助决策信息（右侧/悬浮展示）：
   - 承运商评级（A/B/C/D）
   - 历史准时率、货损率
   - 可用车辆数及主要车型
   - 该线路覆盖经验
6. 支持排序切换：按总价/按时效/按评级

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 获取比价数据 | GET | /v1/inquiry/compare/{sheetId} |
| 获取历史运价 | GET | /v1/inquiry/compare/history-price |

**前端页面**：`pages/inquiry/compare/index.vue`

**图表需求**：
- 柱状图：各承运商费用拆解对比（基础运费 + 各附加费堆叠）
- 折线图：该线路历史运价趋势（近6个月）

---

### 5.6 中标管理（P1）

> **v1.1变更**：原「中标」语义保留，但语境变为「确定承运商」。

#### 5.6.1 选标

**用例**：UC-BID-001 确认承运商

**前置条件**：运输询价单状态为「比价中」

**选标方式**：

| 方式 | 说明 |
|------|------|
| 整单承运 | 选择一家承运商承运全部货品（物流场景默认方式） |
| 分批承运（预留） | 不同批次选择不同承运商（大促时分仓发货场景） |

**数据表**：`yc_inquiry_bid_result`（中标结果表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| sheet_id | bigint | 是 | 询价单ID |
| quote_id | bigint | 是 | 中标报价ID |
| bid_amount | decimal(18,4) | 是 | 中标金额（运费总价） |
| bid_reason | varchar(500) | 否 | 选标原因 |
| bid_time | datetime | 是 | 中标时间 |
| create_user | bigint | 否 | 创建人 |
| create_time | datetime | 否 | 创建时间 |

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 确认承运商 | POST | /v1/inquiry/bid/confirm |
| 中标详情 | GET | /v1/inquiry/bid/detail/{sheetId} |
| 流标 | POST | /v1/inquiry/bid/fail/{sheetId} |

**前端页面**：`pages/inquiry/bid/index.vue`

---

### 5.7 运输订单（P2）

> **v1.1变更**：原「采购订单」适配为「运输订单」。

#### 5.7.1 订单生成

**用例**：UC-ORD-001 生成运输订单

**前置条件**：运输询价单状态为「已中标」

**正常流程**：
1. 用户在询价单详情页点击「生成运输订单」
2. 系统自动生成运输订单，带入中标信息：
   - 承运商信息
   - 货品明细、数量、重量、体积
   - 运费金额（基础运费 + 附加费）
   - 提货地址、送货地址
3. 订单状态为「待确认」
4. 提交后发送给承运商确认

**数据表**：`yc_inquiry_transport_order`（运输订单主表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| order_no | varchar(50) | 是 | 订单编号，YS+年月日+4位序号 |
| sheet_id | bigint | 是 | 来源询价单ID |
| carrier_id | bigint | 是 | 承运商ID |
| total_amount | decimal(18,4) | 是 | 订单总运费 |
| status | tinyint | 是 | 1待确认 2已确认 3已提货 4运输中 5已签收 6已关闭 |
| pickup_time | datetime | 否 | 实际提货时间 |
| sign_time | datetime | 否 | 签收时间 |
| tracking_no | varchar(100) | 否 | 物流跟踪号 |
| remark | text | 否 | 备注 |
| create_user | bigint | 否 | 创建人 |
| create_time | datetime | 否 | 创建时间 |

**数据表**：`yc_inquiry_transport_order_detail`（运输订单明细表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 主键 |
| order_id | bigint | 是 | 订单ID |
| goods_id | bigint | 是 | 货品ID |
| quantity | decimal(18,4) | 是 | 数量 |
| weight | decimal(10,3) | 否 | 重量(kg) |
| volume | decimal(10,4) | 否 | 体积(m³) |

**接口规划**：

| 接口 | 方法 | 路径 |
|------|------|------|
| 列表 | GET | /v1/order/manage/list |
| 详情 | GET | /v1/order/manage/detail/{id} |
| 从询价单生成 | POST | /v1/order/manage/generate |
| 承运商确认 | POST | /v1/order/manage/confirm/{id} |
| 更新提货 | POST | /v1/order/manage/pickup/{id} |
| 更新签收 | POST | /v1/order/manage/sign/{id} |
| 关闭订单 | POST | /v1/order/manage/close/{id} |

**前端页面**：`pages/order/manage/index.vue`

---

## 六、数据模型详细设计

### 6.1 已建表（系统管理模块）

表结构详见 `docker/mysql/init/02-auth.sql`，此处不再重复。

### 6.2 待建表DDL（供开发AI直接使用）

#### 6.2.1 货品模块

```sql
-- 货品分类表
CREATE TABLE `yc_inquiry_goods_category` (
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
  UNIQUE KEY `uk_yc_inquiry_goods_category_code` (`category_code`),
  KEY `idx_yc_inquiry_goods_category_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='货品分类表';

-- 货品主数据表（化妆品电商仓储）
CREATE TABLE `yc_inquiry_goods` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `goods_code` varchar(50) NOT NULL COMMENT '货品编码',
  `goods_name` varchar(100) NOT NULL COMMENT '货品名称',
  `category_id` bigint(64) NOT NULL COMMENT '分类ID',
  `brand` varchar(50) DEFAULT NULL COMMENT '品牌',
  `spec` varchar(255) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) NOT NULL COMMENT '计量单位',
  `weight` decimal(10,3) DEFAULT NULL COMMENT '单件重量(kg)',
  `volume` decimal(10,4) DEFAULT NULL COMMENT '单件体积(m³)',
  `is_fragile` tinyint(1) DEFAULT '0' COMMENT '是否易碎品 1是 0否',
  `is_liquid` tinyint(1) DEFAULT '0' COMMENT '是否液体 1是 0否',
  `storage_temp` varchar(20) DEFAULT NULL COMMENT '存储温度要求',
  `reference_price` decimal(18,4) DEFAULT NULL COMMENT '参考单价',
  `description` text COMMENT '货品描述',
  `image_url` varchar(500) DEFAULT NULL COMMENT '货品图片',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_goods_code` (`goods_code`),
  KEY `idx_yc_inquiry_goods_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='货品主数据表';
```

#### 6.2.2 承运商模块（含运力）

```sql
-- 承运商主数据表
CREATE TABLE `yc_inquiry_carrier` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `carrier_code` varchar(50) NOT NULL COMMENT '承运商编码',
  `carrier_name` varchar(100) NOT NULL COMMENT '承运商名称',
  `carrier_type` tinyint(1) DEFAULT '1' COMMENT '类型：1专线物流 2快递 3三方平台 4个体司机',
  `credit_code` varchar(50) DEFAULT NULL COMMENT '统一社会信用代码',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系人电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `qualification_url` varchar(500) DEFAULT NULL COMMENT '资质附件URL',
  `cooperation_status` tinyint(1) DEFAULT '1' COMMENT '合作状态：1潜在 2合作中 3暂停 4黑名单',
  `rating` varchar(10) DEFAULT NULL COMMENT '评级 A/B/C/D',
  `ontime_rate` decimal(5,2) DEFAULT NULL COMMENT '历史准时率(%)',
  `damage_rate` decimal(5,2) DEFAULT NULL COMMENT '历史货损率(%)',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_carrier_code` (`carrier_code`),
  KEY `idx_yc_inquiry_carrier_cooperation_status` (`cooperation_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商主数据表';

-- 承运商车辆档案表（运力管理）
CREATE TABLE `yc_inquiry_carrier_vehicle` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `plate_number` varchar(20) NOT NULL COMMENT '车牌号',
  `vehicle_type` varchar(50) NOT NULL COMMENT '车型',
  `load_capacity` decimal(10,3) DEFAULT NULL COMMENT '载重(kg)',
  `volume_capacity` decimal(10,4) DEFAULT NULL COMMENT '容积(m³)',
  `vehicle_status` tinyint(1) DEFAULT '1' COMMENT '车辆状态：1可用 2维修中 3已报废',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_carrier_vehicle_plate` (`plate_number`),
  KEY `idx_yc_inquiry_carrier_vehicle_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商车辆档案表';

-- 承运商线路覆盖表
CREATE TABLE `yc_inquiry_carrier_route` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `origin_province` varchar(50) NOT NULL COMMENT '出发省',
  `origin_city` varchar(50) NOT NULL COMMENT '出发市',
  `origin_district` varchar(50) DEFAULT NULL COMMENT '出发区/县',
  `dest_province` varchar(50) NOT NULL COMMENT '目的省',
  `dest_city` varchar(50) NOT NULL COMMENT '目的市',
  `dest_district` varchar(50) DEFAULT NULL COMMENT '目的区/县',
  `transit_time` int(11) DEFAULT NULL COMMENT '时效(小时)',
  `base_price` decimal(18,4) DEFAULT NULL COMMENT '线路基准价',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '是否默认线路',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_carrier_route_carrier_id` (`carrier_id`),
  KEY `idx_yc_inquiry_carrier_route_origin` (`origin_province`, `origin_city`),
  KEY `idx_yc_inquiry_carrier_route_dest` (`dest_province`, `dest_city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商线路覆盖表';
```

#### 6.2.3 运输询价单模块

```sql
-- 运输询价单主表
CREATE TABLE `yc_inquiry_sheet` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_no` varchar(50) NOT NULL COMMENT '询价单编号',
  `title` varchar(200) NOT NULL COMMENT '询价标题',
  `inquiry_type` tinyint(1) DEFAULT '1' COMMENT '询价方式：1邀请询价 2公开询价 3竞价',
  `origin_province` varchar(50) NOT NULL COMMENT '出发省',
  `origin_city` varchar(50) NOT NULL COMMENT '出发市',
  `origin_address` varchar(255) DEFAULT NULL COMMENT '出发详细地址',
  `dest_province` varchar(50) NOT NULL COMMENT '目的省',
  `dest_city` varchar(50) NOT NULL COMMENT '目的市',
  `dest_address` varchar(255) DEFAULT NULL COMMENT '目的详细地址',
  `pickup_time` datetime DEFAULT NULL COMMENT '期望提货时间',
  `quote_deadline` datetime NOT NULL COMMENT '报价截止时间',
  `delivery_type` tinyint(1) DEFAULT '2' COMMENT '时效等级：1经济 2标准 3特快 4冷链',
  `is_fragile` tinyint(1) DEFAULT '0' COMMENT '是否易碎',
  `need_delivery` tinyint(1) DEFAULT '0' COMMENT '是否送货上门',
  `insured_amount` decimal(18,4) DEFAULT NULL COMMENT '保价金额',
  `total_weight` decimal(10,3) DEFAULT NULL COMMENT '总重量(kg)',
  `total_volume` decimal(10,4) DEFAULT NULL COMMENT '总体积(m³)',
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运输询价单主表';

-- 运输询价单货品明细表
CREATE TABLE `yc_inquiry_sheet_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `goods_id` bigint(64) NOT NULL COMMENT '货品ID',
  `quantity` decimal(18,4) NOT NULL COMMENT '数量',
  `unit` varchar(20) NOT NULL COMMENT '单位',
  `weight` decimal(10,3) DEFAULT NULL COMMENT '行重量(kg)',
  `volume` decimal(10,4) DEFAULT NULL COMMENT '行体积(m³)',
  `remark` varchar(500) DEFAULT NULL COMMENT '行备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_sheet_detail_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运输询价单货品明细表';

-- 运输询价单邀请承运商关联表
CREATE TABLE `yc_inquiry_sheet_carrier` (
  `id` bigint(64) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `invite_status` tinyint(1) DEFAULT '1' COMMENT '邀请状态：1待确认 2已确认 3已拒绝',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_sheet_carrier` (`sheet_id`, `carrier_id`),
  KEY `idx_yc_inquiry_sheet_carrier_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运输询价单邀请承运商关联表';
```

#### 6.2.4 运费报价模块

```sql
-- 承运商运费报价主表
CREATE TABLE `yc_inquiry_quote` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `base_freight` decimal(18,4) NOT NULL COMMENT '基础运费',
  `fuel_surcharge` decimal(18,4) DEFAULT NULL COMMENT '燃油附加费',
  `insurance_fee` decimal(18,4) DEFAULT NULL COMMENT '保价费',
  `delivery_fee` decimal(18,4) DEFAULT NULL COMMENT '送货上门费',
  `temp_control_fee` decimal(18,4) DEFAULT NULL COMMENT '温控附加费',
  `fragile_fee` decimal(18,4) DEFAULT NULL COMMENT '易碎品附加费',
  `remote_fee` decimal(18,4) DEFAULT NULL COMMENT '偏远地区附加费',
  `other_fee` decimal(18,4) DEFAULT NULL COMMENT '其他费用',
  `other_fee_name` varchar(50) DEFAULT NULL COMMENT '其他费用名称',
  `total_amount` decimal(18,4) NOT NULL COMMENT '运费总价',
  `tax_rate` decimal(5,2) DEFAULT NULL COMMENT '税率',
  `transit_time` int(11) DEFAULT NULL COMMENT '承诺时效(小时)',
  `remark` text COMMENT '报价备注',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1草稿 2已提交 3已撤回 4已中标',
  `quote_time` datetime DEFAULT NULL COMMENT '报价时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_quote_sheet_carrier` (`sheet_id`, `carrier_id`),
  KEY `idx_yc_inquiry_quote_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商运费报价主表';

-- 承运商运费报价明细表（预留扩展）
CREATE TABLE `yc_inquiry_quote_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `quote_id` bigint(64) NOT NULL COMMENT '报价主表ID',
  `sheet_detail_id` bigint(64) NOT NULL COMMENT '询价单明细ID',
  `unit_price` decimal(18,4) DEFAULT NULL COMMENT '单价',
  `quantity` decimal(18,4) DEFAULT NULL COMMENT '数量',
  `total_price` decimal(18,4) DEFAULT NULL COMMENT '行总价',
  `remark` varchar(500) DEFAULT NULL COMMENT '行备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_quote_detail_quote_id` (`quote_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商运费报价明细表';
```

#### 6.2.5 中标与运输订单模块

```sql
-- 中标结果表
CREATE TABLE `yc_inquiry_bid_result` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `quote_id` bigint(64) NOT NULL COMMENT '中标报价ID',
  `bid_amount` decimal(18,4) NOT NULL COMMENT '中标金额',
  `bid_reason` varchar(500) DEFAULT NULL COMMENT '选标原因',
  `bid_time` datetime DEFAULT NULL COMMENT '中标时间',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_bid_result_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='中标结果表';

-- 运输订单主表
CREATE TABLE `yc_inquiry_transport_order` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `sheet_id` bigint(64) NOT NULL COMMENT '来源询价单ID',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `total_amount` decimal(18,4) NOT NULL COMMENT '订单总运费',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1待确认 2已确认 3已提货 4运输中 5已签收 6已关闭',
  `pickup_time` datetime DEFAULT NULL COMMENT '实际提货时间',
  `sign_time` datetime DEFAULT NULL COMMENT '签收时间',
  `tracking_no` varchar(100) DEFAULT NULL COMMENT '物流跟踪号',
  `remark` text COMMENT '备注',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_transport_order_no` (`order_no`),
  KEY `idx_yc_inquiry_transport_order_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运输订单主表';

-- 运输订单明细表
CREATE TABLE `yc_inquiry_transport_order_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `order_id` bigint(64) NOT NULL COMMENT '订单ID',
  `goods_id` bigint(64) NOT NULL COMMENT '货品ID',
  `quantity` decimal(18,4) NOT NULL COMMENT '数量',
  `weight` decimal(10,3) DEFAULT NULL COMMENT '重量(kg)',
  `volume` decimal(10,4) DEFAULT NULL COMMENT '体积(m³)',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_transport_order_detail_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运输订单明细表';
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

同v1.0，详见PRD-v1.0第七章。

### 7.3 货品管理接口（/v1/base/goods）

#### GET /v1/base/goods/list

**功能**：货品列表分页查询

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页，默认1 |
| size | int | 否 | 每页条数，默认10 |
| keyword | string | 否 | 搜索关键词（编码/名称/品牌） |
| categoryId | long | 否 | 分类ID筛选 |
| isFragile | int | 否 | 是否易碎筛选 |
| isLiquid | int | 否 | 是否液体筛选 |

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "goodsCode": "COS-20260001",
        "goodsName": "兰蔻小黑瓶精华液",
        "categoryId": 2,
        "categoryName": "面部护理",
        "brand": "兰蔻",
        "spec": "50ml/瓶",
        "unit": "瓶",
        "weight": 0.350,
        "volume": 0.0005,
        "isFragile": 1,
        "isLiquid": 1,
        "storageTemp": "常温",
        "referencePrice": 1080.00,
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

#### POST /v1/base/goods/create

**功能**：新增货品

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| goodsCode | string | 是 | 货品编码 |
| goodsName | string | 是 | 货品名称 |
| categoryId | long | 是 | 分类ID |
| brand | string | 否 | 品牌 |
| spec | string | 否 | 规格 |
| unit | string | 是 | 计量单位 |
| weight | decimal | 否 | 单件重量(kg) |
| volume | decimal | 否 | 单件体积(m³) |
| isFragile | int | 否 | 是否易碎 |
| isLiquid | int | 否 | 是否液体 |
| storageTemp | string | 否 | 存储温度 |
| referencePrice | decimal | 否 | 参考单价 |
| description | string | 否 | 描述 |

### 7.4 承运商管理接口（/v1/base/carrier）

#### GET /v1/base/carrier/list

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | int | 否 | 当前页 |
| size | int | 否 | 每页条数 |
| keyword | string | 否 | 名称/编码搜索 |
| carrierType | int | 否 | 承运商类型筛选 |
| cooperationStatus | int | 否 | 合作状态筛选 |
| rating | string | 否 | 评级筛选 |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "carrierCode": "CR-0001",
        "carrierName": "顺丰速运",
        "carrierType": 2,
        "carrierTypeName": "快递",
        "contactName": "张经理",
        "contactPhone": "13800138001",
        "cooperationStatus": 2,
        "cooperationStatusName": "合作中",
        "rating": "A",
        "ontimeRate": 98.50,
        "damageRate": 0.20,
        "vehicleCount": 0
      }
    ]
  }
}
```

#### GET /v1/base/carrier/detail/{id}

**响应参数**：包含承运商基本信息 + 车辆列表 + 线路列表

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "carrierCode": "CR-0001",
    "carrierName": "德邦物流",
    "carrierType": 1,
    "contactName": "李经理",
    "contactPhone": "13800138002",
    "cooperationStatus": 2,
    "rating": "A",
    "ontimeRate": 95.00,
    "damageRate": 0.50,
    "vehicleList": [
      {
        "id": 1,
        "plateNumber": "京A12345",
        "vehicleType": "4.2米厢货",
        "loadCapacity": 1500.000,
        "volumeCapacity": 15.0000,
        "vehicleStatus": 1,
        "vehicleStatusName": "可用"
      }
    ],
    "routeList": [
      {
        "id": 1,
        "originProvince": "北京",
        "originCity": "北京市",
        "destProvince": "上海",
        "destCity": "上海市",
        "transitTime": 24,
        "basePrice": 800.00
      }
    ]
  }
}
```

#### POST /v1/base/carrier/vehicle/create

**功能**：新增车辆档案

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| carrierId | long | 是 | 承运商ID |
| plateNumber | string | 是 | 车牌号 |
| vehicleType | string | 是 | 车型 |
| loadCapacity | decimal | 否 | 载重(kg) |
| volumeCapacity | decimal | 否 | 容积(m³) |
| vehicleStatus | int | 是 | 1可用 2维修中 3已报废 |
| remark | string | 否 | 备注 |

### 7.5 运输询价单接口（/v1/inquiry/sheet）

#### POST /v1/inquiry/sheet/create

**功能**：创建运输询价单

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 是 | 询价标题 |
| inquiryType | int | 是 | 1邀请 2公开 3竞价 |
| originProvince | string | 是 | 出发省 |
| originCity | string | 是 | 出发市 |
| originAddress | string | 否 | 出发详细地址 |
| destProvince | string | 是 | 目的省 |
| destCity | string | 是 | 目的市 |
| destAddress | string | 否 | 目的详细地址 |
| pickupTime | datetime | 否 | 期望提货时间 |
| quoteDeadline | datetime | 是 | 报价截止时间 |
| deliveryType | int | 否 | 1经济 2标准 3特快 4冷链 |
| isFragile | int | 否 | 是否易碎 |
| needDelivery | int | 否 | 是否送货上门 |
| insuredAmount | decimal | 否 | 保价金额 |
| remark | string | 否 | 备注 |
| detailList | array | 是 | 货品明细 |
| detailList[].goodsId | long | 是 | 货品ID |
| detailList[].quantity | decimal | 是 | 数量 |
| detailList[].unit | string | 是 | 单位 |
| detailList[].remark | string | 否 | 行备注 |
| carrierIds | array | 否 | 邀请承运商ID列表（邀请询价时必填） |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "sheetNo": "LY202604270001",
    "title": "北京→上海 化妆品运输",
    "status": 1,
    "totalWeight": 105.500,
    "totalVolume": 0.8500
  }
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

### 7.6 运费报价接口（/v1/inquiry/quote）

#### GET /v1/inquiry/quote/my-sheets

**功能**：承运商视角 - 获取被邀请的运输询价单列表

**响应示例**：

```json
{
  "code": 200,
  "data": [
    {
      "sheetId": 1,
      "sheetNo": "LY202604270001",
      "title": "北京→上海 化妆品运输",
      "originCity": "北京市",
      "destCity": "上海市",
      "quoteDeadline": "2026-05-10 17:00:00",
      "status": 4,
      "totalWeight": 105.500,
      "totalVolume": 0.8500,
      "hasQuoted": false
    }
  ]
}
```

#### POST /v1/inquiry/quote/submit

**功能**：提交运费报价

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sheetId | long | 是 | 询价单ID |
| baseFreight | decimal | 是 | 基础运费 |
| fuelSurcharge | decimal | 否 | 燃油附加费 |
| insuranceFee | decimal | 否 | 保价费 |
| deliveryFee | decimal | 否 | 送货上门费 |
| tempControlFee | decimal | 否 | 温控附加费 |
| fragileFee | decimal | 否 | 易碎品附加费 |
| remoteFee | decimal | 否 | 偏远地区附加费 |
| otherFee | decimal | 否 | 其他费用 |
| otherFeeName | string | 否 | 其他费用名称 |
| taxRate | decimal | 否 | 税率 |
| transitTime | int | 否 | 承诺时效(小时) |
| remark | string | 否 | 报价备注 |

**业务规则**：
- `total_amount` 由后端自动计算：baseFreight + fuelSurcharge + insuranceFee + deliveryFee + tempControlFee + fragileFee + remoteFee + otherFee
- 截止前可多次修改报价

### 7.7 比价分析接口（/v1/inquiry/compare）

#### GET /v1/inquiry/compare/{sheetId}

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "sheetId": 1,
    "sheetNo": "LY202604270001",
    "title": "北京→上海 化妆品运输",
    "originCity": "北京市",
    "destCity": "上海市",
    "totalWeight": 105.500,
    "totalVolume": 0.8500,
    "quoteList": [
      {
        "quoteId": 1,
        "carrierId": 2,
        "carrierName": "中通快递",
        "carrierType": "快递",
        "rating": "B",
        "ontimeRate": 92.00,
        "totalAmount": 580.00,
        "baseFreight": 500.00,
        "fuelSurcharge": 30.00,
        "insuranceFee": 20.00,
        "deliveryFee": 30.00,
        "transitTime": 48,
        "isLowest": true,
        "vehicleCount": 0
      },
      {
        "quoteId": 2,
        "carrierId": 1,
        "carrierName": "德邦物流",
        "carrierType": "专线物流",
        "rating": "A",
        "ontimeRate": 95.00,
        "totalAmount": 720.00,
        "baseFreight": 600.00,
        "fuelSurcharge": 50.00,
        "insuranceFee": 20.00,
        "deliveryFee": 50.00,
        "transitTime": 24,
        "isLowest": false,
        "vehicleCount": 3
      }
    ],
    "summary": {
      "lowestAmount": 580.00,
      "highestAmount": 720.00,
      "avgAmount": 650.00,
      "quoteCount": 2
    }
  }
}
```

---

## 八、页面原型与交互设计

### 8.1 页面结构总览

```
├── 登录页 (/login)
├── 工作台 (/dashboard) - 物流数据看板 + 快捷入口
├── 系统管理
│   ├── 用户管理 (/system/user)
│   ├── 角色管理 (/system/role)
│   ├── 菜单管理 (/system/menu)
│   └── 部门管理 (/system/dept)
├── 基础数据
│   ├── 货品管理 (/base/goods)
│   ├── 货品分类 (/base/goods-category)
│   ├── 承运商管理 (/base/carrier)
│   └── 运力管理 (/base/carrier-vehicle) - 车辆档案
├── 线路管理
│   └── 线路覆盖 (/base/carrier-route)
├── 运输询价管理
│   ├── 询价单列表 (/inquiry/sheet)
│   ├── 新建询价单 (/inquiry/sheet/create)
│   ├── 询价单详情 (/inquiry/sheet/detail/:id)
│   ├── 比价分析 (/inquiry/compare/:sheetId)
│   └── 中标结果 (/inquiry/bid)
├── 运费报价中心
│   └── 我的询价 (/inquiry/quote/my-list) - 承运商视角
├── 运输订单
│   └── 订单管理 (/order/manage)
└── SSO回调 (/sso/callback) - 预留
```

### 8.2 关键页面交互说明

#### 8.2.1 工作台 (/dashboard)

**布局**：
- 顶部统计卡片：运输询价单总数、进行中、已完成、承运商数量、本月物流成本
- 左侧：系统公告 + 待审批/待报价待办列表
- 右侧：快捷入口按钮（新建询价单、货品管理、承运商管理）

#### 8.2.2 货品管理 (/base/goods)

**列表字段**：序号、货品编码、货品名称、品牌、分类、规格、重量、体积、是否易碎、状态、操作

**特殊交互**：
- 「是否易碎」「是否液体」列使用图标标识（易碎用破碎图标，液体用水滴图标）
- 新增/编辑表单包含「物流特性」分组：重量、体积、是否易碎、是否液体、存储温度

#### 8.2.3 承运商管理 (/base/carrier)

**列表字段**：序号、承运商编码、名称、类型、联系人、合作状态、评级、准时率、操作

**详情页交互**：
- Tab页切换：基本信息 / 车辆档案 / 线路覆盖 / 历史报价统计
- 车辆档案Tab：表格展示车牌号、车型、载重、容积、状态
- 线路覆盖Tab：表格展示出发地→目的地、时效、基准价

#### 8.2.4 新建运输询价单 (/inquiry/sheet/create)

**页面结构**：

```
┌─────────────────────────────────────────────┐
│ 运输信息卡片                                  │
│  ├── 出发地（省/市/详细地址 级联选择）         │
│  ├── 目的地（省/市/详细地址 级联选择）         │
│  ├── 期望提货时间（日期时间选择器）             │
│  ├── 报价截止时间（日期时间选择器）             │
│  ├── 时效等级（单选：经济/标准/特快/冷链）       │
│  ├── 是否易碎（开关）                          │
│  ├── 是否送货上门（开关）                       │
│  └── 保价金额（数字输入）                       │
├─────────────────────────────────────────────┤
│ 货品明细卡片                                  │
│  └── 表格：货品选择器/数量/单位/重量/体积/备注   │
├─────────────────────────────────────────────┤
│ 承运商选择卡片（邀请询价时显示）                 │
│  └── 多选下拉框（按线路覆盖筛选可邀请承运商）    │
├─────────────────────────────────────────────┤
│ 底部操作：[保存草稿] [提交审批] [取消]           │
└─────────────────────────────────────────────┘
```

**重量/体积自动计算**：
- 选择货品后，自动带出单件重量和体积
- 数量变化时，自动计算行重量 = 单件重量 × 数量
- 表格底部显示合计：总数量、总重量、总体积

#### 8.2.5 承运商填写报价 (/inquiry/quote/edit)

**页面结构**：

```
┌─────────────────────────────────────────────┐
│ 运输需求信息（只读卡片）                        │
│  ├── 线路：北京市 → 上海市                      │
│  ├── 货品：兰蔻小黑瓶 × 100瓶                   │
│  ├── 总重量：105.5 kg                          │
│  ├── 总体积：0.85 m³                           │
│  ├── 时效要求：标准型                           │
│  └── 报价截止：2026-05-10 17:00                │
├─────────────────────────────────────────────┤
│ 费用报价卡片                                  │
│  ├── 基础运费（数字输入）★必填                 │
│  ├── 燃油附加费（数字输入）                     │
│  ├── 保价费（自动计算 = 保价金额 × 费率）        │
│  ├── 送货上门费（数字输入）                     │
│  ├── 温控附加费（冷链时显示）                    │
│  ├── 易碎品附加费（易碎时显示）                  │
│  ├── 偏远地区附加费（数字输入）                  │
│  ├── 其他费用（名称+金额）                       │
│  └── 运费总价（自动汇总，大字号高亮）            │
├─────────────────────────────────────────────┤
│ 其他信息                                      │
│  ├── 承诺时效（小时，数字输入）                  │
│  └── 报价备注（文本域）                         │
├─────────────────────────────────────────────┤
│ 底部操作：[保存草稿] [提交报价] [取消]           │
└─────────────────────────────────────────────┘
```

**自动计算规则**：
- 任何费用项变化时，实时重算运费总价
- 运费总价 = 基础运费 + 燃油附加费 + 保价费 + 送货上门费 + 温控附加费 + 易碎品附加费 + 偏远地区附加费 + 其他费用
- 运费总价显示在卡片底部，大字号高亮

#### 8.2.6 比价分析 (/inquiry/compare/:sheetId)

**页面结构**：

```
┌─────────────────────────────────────────────┐
│ 运输需求信息（只读）                           │
├─────────────────────────────────────────────┤
│ 排序选项：[按总价升序▼] [按时效] [按评级]       │
├─────────────────────────────────────────────┤
│ 报价对比表格                                  │
│  ├── 列：承运商/类型/基础运费/燃油/保价/送货/温控/总价/时效/评级/操作 │
│  ├── 总价最低行：绿色背景高亮                   │
│  └── 操作列：[选为承运商]                       │
├─────────────────────────────────────────────┤
│ 辅助决策信息（悬浮/侧边栏）                     │
│  ├── 承运商历史准时率                           │
│  ├── 承运商历史货损率                           │
│  ├── 承运商可用车辆数                           │
│  └── 承运商该线路覆盖经验                       │
├─────────────────────────────────────────────┤
│ 图表区（选项卡）                               │
│  ├── 费用拆解对比（堆叠柱状图）                  │
│  └── 历史运价趋势（折线图）                     │
├─────────────────────────────────────────────┤
│ 操作区 │ [确认承运商] [流标]                    │
└─────────────────────────────────────────────┘
```

**比价表格交互**：
- 默认按总价升序排列
- 总价最低的承运商行使用绿色背景高亮，并显示「推荐」标签
- 点击「选为承运商」后，该行标记为「已选中」，底部操作区显示「确认承运商」按钮可用
- hover某行时，右侧浮窗展示该承运商的辅助决策信息（准时率、货损率、车辆数）

---

## 九、非功能需求

同v1.0，详见PRD-v1.0第九章。

---

## 十、开发任务清单（物流版）

> 以下任务按优先级和依赖关系排序，开发AI应按顺序逐项完成。

### 任务-0：环境确认与规范阅读（必须先做）

同v1.0任务-0。

### 任务-1：修复现有Bug（P0）

同v1.0任务-1。

### 任务-2：货品管理模块（P1）

**状态**：待开发
**涉及表**：`yc_inquiry_goods`、`yc_inquiry_goods_category`

**后端任务**：
1. 创建实体 `YcInquiryGoods`、`YcInquiryGoodsCategory`
2. 创建 Mapper、Service、Controller（标准CRUD）
3. API 路径前缀：`/v1/base/goods`、`/v1/base/goods-category`
4. 货品支持按分类/是否易碎/是否液体筛选、按名称/编码/品牌模糊搜索
5. 分类支持树形结构查询

**前端任务**：
1. 创建页面 `pages/base/goods/index.vue`
2. 创建页面 `pages/base/goods-category/index.vue`
3. 添加路由

**验收标准**：
- 可增删改查货品和分类
- 货品包含物流特性字段（重量、体积、易碎、液体）

---

### 任务-3：承运商管理模块（P1）

**状态**：待开发
**涉及表**：`yc_inquiry_carrier`、`yc_inquiry_carrier_vehicle`、`yc_inquiry_carrier_route`

**后端任务**：
1. 创建实体、Mapper、Service、Controller
2. API 路径前缀：`/v1/base/carrier`
3. 承运商支持按类型/合作状态/评级筛选
4. 实现车辆档案CRUD：`/v1/base/carrier/vehicle/**`
5. 实现线路覆盖CRUD：`/v1/base/carrier/route/**`

**前端任务**：
1. 创建页面 `pages/base/carrier/index.vue`
2. 承运商详情页使用Tab：基本信息/车辆档案/线路覆盖

**验收标准**：
- 可增删改查承运商
- 可在承运商详情页管理车辆（车牌号、车型、载重）
- 可在承运商详情页管理线路覆盖

---

### 任务-4：运输询价单管理模块（P0 - 核心业务）

**状态**：待开发
**涉及表**：`yc_inquiry_sheet`、`yc_inquiry_sheet_detail`、`yc_inquiry_sheet_carrier`

**后端任务**：
1. 建表（DDL）并写入 `docker/mysql/init/05-inquiry.sql`
2. 创建实体、Mapper、Service、Controller
3. 实现状态机流转
4. 实现出发地/目的地的省市区级联
5. 货品明细自动汇总总重量、总体积
6. 数据权限隔离

**前端任务**：
1. 创建页面 `pages/inquiry/sheet/index.vue`、`create.vue`、`detail.vue`
2. 省市区级联选择器
3. 货品选择器弹窗（按分类筛选）
4. 明细表格自动计算重量/体积

**验收标准**：
- 仓储专员可创建运输询价单
- 自动计算总重量、总体积
- 审批→发布→截止流程完整

---

### 任务-5：运费报价管理模块（P0 - 核心业务）

**状态**：待开发
**涉及表**：`yc_inquiry_quote`、`yc_inquiry_quote_detail`

**后端任务**：
1. 建表（DDL）
2. 实现运费报价提交/修改/撤回
3. 后端自动计算运费总价
4. 报价截止后仓储方可见

**前端任务**：
1. 承运商视角：`pages/inquiry/quote/my-list.vue`、`edit.vue`
2. 费用报价表单，实时计算总价
3. 动态显示/隐藏费用项（如冷链时显示温控费）

**验收标准**：
- 承运商可提交运费报价
- 费用项自动汇总总价
- 截止后仓储方可见所有报价

---

### 任务-6：比价分析模块（P1）

**状态**：待开发

**后端任务**：
1. 接口：获取比价数据，默认按总价升序
2. 接口：获取承运商辅助信息（评级、准时率、车辆数）
3. 接口：获取线路历史运价

**前端任务**：
1. 创建页面 `pages/inquiry/compare/index.vue`
2. 报价表格，最低价行绿色高亮
3. 堆叠柱状图（ECharts）展示费用拆解
4. 悬浮/侧边栏展示辅助决策信息

**验收标准**：
- 默认按总价升序排列
- 最低价高亮显示
- 可查看承运商运力辅助信息

---

### 任务-7：中标管理模块（P1）

**状态**：待开发
**涉及表**：`yc_inquiry_bid_result`

**后端任务**：
1. 实现选标接口
2. 中标后通知承运商（站内信）
3. 流标/废标记录

**前端任务**：
1. 比价页面增加「选为承运商」按钮
2. 创建页面 `pages/inquiry/bid/index.vue`

**验收标准**：
- 仓储方可选择承运商（默认推荐最低价）
- 中标后状态变为「已中标」

---

### 任务-8：运输订单模块（P2）

**状态**：待开发
**涉及表**：`yc_inquiry_transport_order`、`yc_inquiry_transport_order_detail`

**后端任务**：
1. 从已中标询价单一键生成运输订单
2. 订单状态流转：待确认→已确认→已提货→运输中→已签收→已关闭
3. 跟踪号记录

**前端任务**：
1. 创建页面 `pages/order/manage/index.vue`
2. 状态时间轴展示

---

### 任务-9~13

同v1.0：工作台看板、操作日志、SSO对接（预留）、前端构建、数据库脚本管理。

---

## 十一、附录

### 附录A：状态码与枚举值定义

#### A.1 运输询价单状态

同v1.0附录A.1。

#### A.2 询价方式

同v1.0附录A.2。

#### A.3 承运商合作状态

同v1.0附录A.3（供应商→承运商）。

#### A.4 运费报价状态

同v1.0附录A.4。

#### A.5 运输订单状态

| 状态码 | 中文名称 | 说明 |
|--------|----------|------|
| 1 | 待确认 | 刚生成，等待承运商确认 |
| 2 | 已确认 | 承运商已确认承运 |
| 3 | 已提货 | 承运商已提货 |
| 4 | 运输中 | 货物在途 |
| 5 | 已签收 | 收货方已签收 |
| 6 | 已关闭 | 订单完成或取消 |

#### A.6 承运商类型

| 状态码 | 中文名称 | 说明 |
|--------|----------|------|
| 1 | 专线物流 | 固定线路的物流公司 |
| 2 | 快递 | 顺丰/中通/圆通等 |
| 3 | 三方平台 | 货拉拉/满帮等撮合平台 |
| 4 | 个体司机 | 自有车辆个体承运人 |

#### A.7 时效等级

| 状态码 | 中文名称 | 说明 |
|--------|----------|------|
| 1 | 经济型 | 标准时效，价格最低 |
| 2 | 标准型 | 正常时效 |
| 3 | 特快型 | 加急配送 |
| 4 | 冷链型 | 需温控运输 |

#### A.8 车辆状态

| 状态码 | 中文名称 |
|--------|----------|
| 1 | 可用 |
| 2 | 维修中 |
| 3 | 已报废 |

---

### 附录B：编码规则

| 编码类型 | 规则 | 示例 |
|----------|------|------|
| 运输询价单编号 | `LY` + `yyyyMMdd` + `4位序号` | LY202604270001 |
| 运输订单编号 | `YS` + `yyyyMMdd` + `4位序号` | YS202604270001 |
| 货品编码 | `COS-` + `yyyy` + `4位序号` | COS-20260001 |
| 承运商编码 | `CR-` + `4位序号` | CR-0001 |

---

### 附录C：测试账号与数据

同v1.0附录C，角色名称调整为：超级管理员、仓储经理、仓储专员、承运商。

---

### 附录D：开发规范速查

同v1.0附录D。

---

> **文档版本**：v1.1 | **更新日期**：2026-04-27 | **状态**：已发布
>
> **变更摘要**：
> - 业务场景：通用采购询价 → 电商仓储物流运输询价
> - 核心目标：找价格最低的承运供应商
> - 货品类型：化妆品（增加易碎、液体、温控等特性）
> - 新增模块：运力管理（车辆档案）、线路覆盖管理
> - 比价逻辑：默认按总价升序，最低价高亮，运力信息辅助决策
> - 外部接口：仅预留SSO/短信/邮件/OSS空间，当前不实现