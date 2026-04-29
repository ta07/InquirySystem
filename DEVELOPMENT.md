# 云山科技 Docker 开发环境使用指南

## 环境概述

本项目采用 Docker 化开发环境，所有依赖服务（MySQL、Redis、RabbitMQ）和开发工具（Java 8 + Maven、Node.js 20）全部运行在 Docker 容器中。

## 已部署服务

| 服务 | 容器名 | 镜像 | 宿主机端口 | 状态 |
|------|--------|------|-----------|------|
| MySQL 5.7 | yskc-mysql | mysql:5.7 | 3306 | 运行中 |
| Redis 7 | yskc-redis | redis:7-alpine | 6379 | 运行中 |
| RabbitMQ | yskc-rabbitmq | rabbitmq:3.12-management | 5672 / 15672 | 运行中 |

## 宿主机已安装工具

| 工具 | 版本 | 路径 |
|------|------|------|
| Node.js | 20.20.2 | C:\Program Files\nodejs |
| Maven | 3.9.6 | C:\tools\maven |
| Docker | 29.4.0 | Docker Desktop |
| Git | 2.53.0 | 系统自带 |

## 常用命令

### 启动/停止基础设施

```bash
# 启动所有基础设施（MySQL + Redis + RabbitMQ）
docker compose up -d mysql redis rabbitmq

# 停止所有基础设施
docker compose down

# 查看容器状态
docker compose ps

# 查看日志
docker compose logs -f mysql
docker compose logs -f redis
```

### 后端开发（Java + Maven）

```bash
# 在 Docker 中运行 Maven 构建（推荐）
docker compose run --rm maven mvn clean package

# 在 Docker 中运行单元测试
docker compose run --rm maven mvn test

# 在 Docker 中启动 Spring Boot（需先在项目目录执行）
docker compose run --rm -p 8003:8003 maven mvn spring-boot:run
```

Maven 私有仓库已配置在 `docker/maven/settings.xml` 中，包含：
- 阿里云镜像加速
- 云山私有仓库 `http://124.71.29.81:8803/`

### 前端开发（Node.js + pnpm）

```bash
# 在 Docker 中安装依赖
docker compose run --rm node pnpm install

# 在 Docker 中启动开发服务器
docker compose run --rm -p 5173:5173 node pnpm dev

# 在 Docker 中构建
docker compose run --rm node pnpm build
```

### 宿主机直接开发

也可以在宿主机直接使用已安装的工具：

```bash
# Node.js 20（宿主机）
node -v    # v20.20.2
npm -v     # 10.8.2

# Maven（需手动将 C:\tools\maven\bin 加入系统 PATH）
C:\tools\maven\bin\mvn.cmd -v
```

## 数据库连接

### MySQL
```
Host:     localhost
Port:     3306
Database: manus_uat
Username: manusai
Password: manus@2024!!
Root:     root / root123
```

### Redis
```
Host: localhost
Port: 6379
Password: (空)
Database: 0-15
```

### RabbitMQ
```
AMQP:     amqp://admin:admin123@localhost:5672
管理面板: http://localhost:15672
```

## 配置文件说明

```
docker/
├── mysql/
│   ├── init/01-init.sql      # 数据库初始化脚本（含必备字段规范）
│   └── conf/my.cnf           # MySQL 配置文件（utf8mb4 + 时区）
├── redis/
│   └── redis.conf            # Redis 配置文件
├── nginx/
│   ├── nginx.conf            # Nginx 主配置
│   └── conf.d/default.conf   # 本地代理配置
└── maven/
    └── settings.xml          # Maven 配置（私有仓库 + 阿里云镜像）
```

## 开发工作流建议

### 1. 后端开发流程

```bash
# 1. 启动基础设施
docker compose up -d mysql redis

# 2. 在宿主机用 IDEA 打开后端项目，编写代码

# 3. 在 Docker 中编译运行
docker compose run --rm maven mvn clean package
docker compose run --rm -p 8003:8003 maven mvn spring-boot:run

# 4. 数据库连接使用 localhost:3306
```

### 2. 前端开发流程

```bash
# 1. 在宿主机用 VS Code 打开前端项目，编写代码

# 2. 在 Docker 中安装依赖和启动
docker compose run --rm node pnpm install
docker compose run --rm -p 5173:5173 node pnpm dev

# 3. 浏览器访问 http://localhost:5173
```

### 3. Nginx 代理（模拟生产）

```bash
# 启动 Nginx 代理
docker compose --profile proxy up -d nginx

# 访问 http://localhost，请求会自动代理到前端(5173)和后端(8003)
```

## 注意事项

1. **数据持久化**：MySQL 和 Redis 数据通过 Docker Volume 持久化，容器删除后数据不会丢失
2. **Maven 缓存**：`maven_repo` Volume 缓存下载的依赖，加速后续构建
3. **Node 缓存**：`npm_cache` 和 `pnpm_store` Volume 缓存前端依赖
4. **端口冲突**：确保宿主机 3306、6379、5672、15672、80、443 端口未被占用

## 故障排查

| 问题 | 解决 |
|------|------|
| MySQL 连接失败 | 检查容器状态 `docker compose ps`，确认 3306 端口未被占用 |
| Redis 连接失败 | 检查容器状态，确认 6379 端口未被占用 |
| Maven 构建慢 | 已配置阿里云镜像和私有仓库，首次下载会较慢 |
| 前端构建内存不足 | Docker Compose 中已配置 `--max-old-space-size=4096` |
| Nginx 80 端口被占用 | Windows IIS 可能占用 80 端口，停止 IIS 或修改映射端口 |
