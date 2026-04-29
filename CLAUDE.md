# InquirySystem（询价系统）- 开发规范

> 通用规范遵循云山公司级标准（yunshan-company-standards），本文件仅补充项目专属差异及本次会话配置的上下文。
>
> 公司级规范总入口：`C:\Users\zsf15\Desktop\LanceCode\yunshan-claude-standards-master\skills\yunshan-company-standards\SKILL.md`

## 项目信息

- **项目名称**: InquirySystem（询价系统）
- **项目路径**: `C:\Users\zsf15\Desktop\LanceCode\YunshanCode\InquirySystem`
- **仓库**: 待创建（前后端分离需两个独立 GitLab 工程）
- **GitLab 分组**: `yskc-manus` (Group ID: 20)
- **GitLab 地址**: `http://124.71.29.81:8801/`
- **包路径**: `top.yskc.inquiry.modules.{模块名}`
- **表前缀**: `yc_inquiry_*`

## 强制规范执行顺序

任何开发/部署/排障任务必须按以下顺序读取规范：

1. **本文件**（CLAUDE.md）——项目专属差异
2. **公司级总纲**（`../yunshan-claude-standards-master/skills/yunshan-company-standards/SKILL.md`）
3. **开发规范**（`../yunshan-claude-standards-master/skills/yskc-dev-standard/SKILL.md`）
4. **按任务类型追加**：
   - SSO / 门户 / 登录 → `yunshan-sso-integration`
   - Jenkins / 部署 / Nginx / Harbor → `yunshan-jenkins-deploy`
   - SQL / 改表 / 查库 → `db-exec`
   - 门户主数据共库 → `yunshan-portal-masterdata-readonly`

## 技术栈

### 后端
- Java 8 + Spring Boot 2.x + Maven 3.9+
- MyBatis-Plus + MySQL 5.7 + Druid
- Redis + RabbitMQ/Kafka
- Swagger/Knife4j + XXL-Job + Hutool + Lombok
- Sa-Token（SSO 对接）

### 前端
- Vue 3 + TypeScript + Vite
- Element Plus + UnoCSS + Pinia
- Axios + TanStack Query
- ESLint + Prettier + pnpm

### 移动端（如需）
- Taro + Vue 3 + TypeScript + NutUI + Pinia

## Docker 开发环境（已配置）

本项目采用 Docker 化开发环境，所有基础设施和开发工具全部运行在 Docker 中。

### 基础设施服务

| 服务 | 容器名 | 宿主机端口 | 镜像 |
|------|--------|-----------|------|
| MySQL 5.7 | yskc-mysql | `localhost:3306` | mysql:5.7 |
| Redis 7 | yskc-redis | `localhost:6379` | redis:7-alpine |
| RabbitMQ | yskc-rabbitmq | `localhost:5672` / `localhost:15672` | rabbitmq:3.12-management-alpine |

### 开发容器

| 容器 | 用途 | 镜像 |
|------|------|------|
| maven | 后端构建 | `maven:3.9-eclipse-temurin-8` |
| node | 前端构建 | `node:20-slim` |

### 常用命令

```bash
# 启动基础设施
docker compose up -d mysql redis rabbitmq

# 后端构建（Docker 内 Java 8 + Maven）
docker compose run --rm maven mvn clean package

# 前端开发（Docker 内 Node.js 20）
docker compose run --rm node pnpm install
docker compose run --rm -p 5173:5173 node pnpm dev

# 启动 Nginx 代理（模拟生产）
docker compose --profile proxy up -d nginx
```

## 数据库连接

### 本地 Docker 环境
```
Host:     localhost
Port:     3306
Database: manus_uat
Username: manusai
Password: manus@2024!!
Root:     root / root123
```

### 远程 UAT 环境（需白名单）
```
Host:     110.41.41.47
Port:     39749
Database: manus_uat
Username: manusai
Password: manus@2024!!
MySQL:    5.7.44
字符集:    utf8mb4
```

### Redis 连接
```
Host: localhost
Port: 6379
Password: (空)
Database: 0-15（按项目分配，避免与现有项目冲突）
```

## 本地宿主机已安装工具

| 工具 | 版本 | 路径/说明 |
|------|------|----------|
| Node.js | 20.20.2 | `C:\Program Files\nodejs` |
| npm | 10.8.2 | 随 Node.js 安装 |
| Maven | 3.9.6 | `C:\tools\maven` |
| Docker | 29.4.0 | Docker Desktop |
| Git | 2.53.0 | 系统自带 |

> **注意**：Maven 需要手动将 `C:\tools\maven\bin` 加入系统 PATH 环境变量。

## Maven 私有仓库

```xml
<repository>
    <id>yskc-maven</id>
    <name>YSKC Maven Repository</name>
    <url>http://124.71.29.81:8803/</url>
</repository>
```

Docker 内 Maven 已配置阿里云镜像加速 + 云山私有仓库，配置文件：`docker/maven/settings.xml`

## 数据库规范

### 表名格式
`yc_inquiry_{表名}`，全小写下划线分隔。

### 必备字段
```sql
`id` bigint(64) NOT NULL COMMENT '主键',
`tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
-- 业务字段 --
`create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
`create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
`create_time` datetime DEFAULT NULL COMMENT '创建时间',
`update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
`update_time` datetime DEFAULT NULL COMMENT '修改时间',
`status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
`is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
```

### 数据类型
- 金额: `DECIMAL`（禁止 FLOAT/DOUBLE）
- 日期: `datetime`
- 是/否: `tinyint(1)` (0=否, 1=是)
- 主键: `bigint(64)` 雪花算法 (ASSIGN_ID)

## 前后端仓库拆分（强制）

本项目为前后端分离项目，必须在 GitLab 创建**两个独立工程**：
1. `inquiry-system-api`（后端）
2. `inquiry-system-web`（前端）

- 不允许把前后端长期放在同一个"大目录单仓库"中维护
- Jenkins Job 应按仓库维度建设
- 发布时必须分别提交、分别推送、分别触发构建

## 后端架构

### DDD 分层
```
top.yskc.inquiry.modules.{模块名}
├── interface/
│   ├── controller/
│   ├── dto/
│   └── vo/
├── application/
│   ├── service/
│   └── impl/
├── domain/
│   ├── entity/
│   ├── repository/
│   └── service/
└── infrastructure/
    ├── mapper/
    ├── repository/impl/
    ├── config/
    └── constant/
```

### API 路径
格式: `/api/{版本}/{模块}/{资源}/{操作}`
示例: `/api/v1/inquiry/order/list`

## 配置文件清单

```
InquirySystem/
├── docker-compose.yml          # Docker 编排配置
├── .env                        # 环境变量
├── CLAUDE.md                   # 本文件（项目规范）
├── DEVELOPMENT.md              # Docker 开发环境使用指南
└── docker/
    ├── maven/settings.xml      # Maven 配置（阿里云镜像 + 私有仓库）
    ├── mysql/conf/my.cnf       # MySQL 配置（utf8mb4 + 时区）
    ├── mysql/init/01-init.sql  # 数据库初始化脚本
    ├── nginx/nginx.conf        # Nginx 主配置
    ├── nginx/conf.d/default.conf # 本地代理配置
    └── redis/redis.conf        # Redis 配置
```

## 对 AI 的约束

在本项目中：

1. **必须先读取本文件（CLAUDE.md）**，再读取公司级总纲和子技能
2. **不允许跳过规范直接执行**开发、部署、排障或 SQL 操作
3. **前后端必须拆分为两个独立 GitLab 工程**
4. **数据库表名必须使用 `yc_inquiry_*` 前缀**
5. **所有表必须包含必备字段**（id, tenant_id, create_user, create_time, update_user, update_time, status, is_deleted）
6. **金额字段必须使用 DECIMAL**，禁止使用 FLOAT/DOUBLE
7. **主键必须使用 bigint(64) 雪花算法**
8. **Docker 开发环境优先**：本地开发使用 Docker 容器，而非宿主机直接安装
9. **敏感配置不允许硬编码**：数据库密码、API Key 等通过环境变量或 Jenkins 凭证注入
10. **涉及 SSO 对接时**，`VITE_APP_ID`、系统地址、回调地址等真实值必须由用户提供，不得自行编造
