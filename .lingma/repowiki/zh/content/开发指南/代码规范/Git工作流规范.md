# Git工作流规范

<cite>
**本文引用的文件**
- [Jenkinsfile](file://Jenkinsfile)
- [DEVELOPMENT.md](file://DEVELOPMENT.md)
- [TEST-REPORT-v1.0.0-20260428.md](file://TEST-REPORT-v1.0.0-20260428.md)
- [docker-compose.yml](file://docker-compose.yml)
- [deploy.bat](file://deploy.bat)
- [inquiry-system-api/pom.xml](file://inquiry-system-api/pom.xml)
- [inquiry-system-web/package.json](file://inquiry-system-web/package.json)
- [inquiry-system-web/vite.config.ts](file://inquiry-system-web/vite.config.ts)
- [inquiry-system-api/src/main/resources/application.yml](file://inquiry-system-api/src/main/resources/application.yml)
- [inquiry-system-api/src/test/resources/application-test.yml](file://inquiry-system-api/src/test/resources/application-test.yml)
- [inquiry-system-api/Dockerfile](file://inquiry-system-api/Dockerfile)
</cite>

## 目录
1. [引言](#引言)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 引言
本规范旨在为InquirySystem项目建立统一、可执行的Git工作流，覆盖分支命名、提交信息、合并策略、分支管理、持续集成、代码审查、版本标签与发布、回滚策略、冲突解决与历史修改限制等，确保团队协作高效、可追溯、可复现。

## 项目结构
项目采用前后端分离与容器化开发模式：
- 前端：Vue3 + Vite，产物输出至dist目录，供Nginx托管
- 后端：Spring Boot（Maven），打包为JAR，配合Dockerfile构建镜像
- 基础设施：MySQL、Redis、RabbitMQ通过docker-compose编排
- CI：Jenkinsfile定义流水线，实现代码检出、前后端构建、Docker镜像构建与本地部署

```mermaid
graph TB
subgraph "本地开发"
FE["前端应用<br/>inquiry-system-web"]
BE["后端应用<br/>inquiry-system-api"]
DC["Docker Compose<br/>docker-compose.yml"]
NGINX["Nginx 反向代理"]
end
subgraph "CI/CD"
JF["Jenkinsfile"]
end
FE --> NGINX
BE --> NGINX
NGINX --> DC
JF --> FE
JF --> BE
JF --> DC
```

图表来源
- [docker-compose.yml:1-173](file://docker-compose.yml#L1-L173)
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)

章节来源
- [docker-compose.yml:1-173](file://docker-compose.yml#L1-L173)
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)

## 核心组件
- 分支与提交规范：统一采用type(scope): description格式；分支命名遵循feature/xxx、bugfix/xxx、release/xxx
- 合并与审查：通过Pull Request流程，强制代码审查与测试通过后合并
- 持续集成：Jenkinsfile定义阶段化流水线，包含检出、后端构建、前端构建、Docker镜像构建与本地部署
- 版本与发布：版本号在后端pom.xml中维护，发布时打Tag并触发CI构建镜像
- 回滚策略：基于镜像版本Tag与docker-compose部署，快速回滚至上一稳定版本
- 冲突解决与历史修改：禁止对已推送的历史进行修改；冲突通过PR评审与三方合并解决

章节来源
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)
- [inquiry-system-api/pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)

## 架构总览
下图展示从开发者提交到本地部署的端到端流程，以及CI流水线的关键步骤。

```mermaid
sequenceDiagram
participant Dev as "开发者"
participant Repo as "Git 仓库"
participant PR as "Pull Request"
participant CI as "Jenkins"
participant FE as "前端构建"
participant BE as "后端构建"
participant IMG as "Docker 镜像"
participant DEP as "本地部署"
Dev->>Repo : 推送分支
Dev->>PR : 创建PR并发起审查
PR->>CI : 触发流水线
CI->>FE : 前端构建
CI->>BE : 后端构建
CI->>IMG : Docker 镜像构建
CI->>DEP : 本地部署
DEP-->>Dev : 验证通过
```

图表来源
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)
- [deploy.bat:1-86](file://deploy.bat#L1-L86)

章节来源
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)
- [deploy.bat:1-86](file://deploy.bat#L1-L86)

## 详细组件分析

### 分支命名规范
- 功能分支：feature/xxx
- 修复分支：bugfix/xxx
- 发布分支：release/xxx
- 热修复分支：hotfix/xxx
- 文档分支：docs/xxx
- 重构分支：refactor/xxx

说明
- 分支名应简洁明确，避免过长或嵌套层级过深
- 建议与Issue/需求关联，便于追踪

章节来源
- [DEVELOPMENT.md:1-182](file://DEVELOPMENT.md#L1-L182)

### 提交信息规范
- 格式：type(scope): description
- 类型（type）示例：feat、fix、docs、style、refactor、perf、test、chore
- scope：影响范围（如模块、组件、文件）
- description：简明描述变更内容，避免冗长

示例
- feat(inquiry): 新增询价单查询接口
- fix(auth): 修复登录鉴权失效问题
- refactor(api): 优化控制器层代码结构

章节来源
- [DEVELOPMENT.md:1-182](file://DEVELOPMENT.md#L1-L182)

### 合并策略与代码审查
- Pull Request流程
  - 从功能分支创建PR至develop或main
  - 至少一名审查者批准
  - 自动化测试必须全部通过
  - 无冲突方可合并
- 合并条件
  - 代码审查通过
  - 单元测试与集成测试通过
  - 无阻断性缺陷
  - 代码风格与规范检查通过
- 合并方式
  - Squash合并：保持提交历史整洁
  - Rebase合并：保留完整历史（视团队约定）

章节来源
- [TEST-REPORT-v1.0.0-20260428.md:1-126](file://TEST-REPORT-v1.0.0-20260428.md#L1-L126)

### 分支管理策略
- 主分支保护
  - develop与main分支开启保护规则
  - 禁止直接推送，必须通过PR
  - 强制CI通过与审查批准
- 功能分支
  - 从develop切出，完成后合并回develop
  - 建议及时同步上游更新，减少冲突
- 发布分支
  - release/xxx用于准备发布，只允许紧急修复
  - 通过后同时合并至develop与main
- 热修复分支
  - hotfix/xxx从main切出，修复后合并回main与develop

章节来源
- [DEVELOPMENT.md:1-182](file://DEVELOPMENT.md#L1-L182)

### 持续集成流程
- Jenkinsfile阶段
  - Checkout：检出代码
  - Build Backend：后端Maven打包（跳过测试）
  - Build Frontend：前端npm安装与构建
  - Docker Build：docker compose构建应用镜像
  - Deploy：本地启动应用容器
  - Post：成功/失败通知
- 本地一键脚本
  - deploy.bat封装后端打包、前端构建、Docker镜像构建流程

```mermaid
flowchart TD
Start(["开始"]) --> Checkout["检出代码"]
Checkout --> BuildBE["后端构建Maven"]
Checkout --> BuildFE["前端构建npm"]
BuildBE --> DockerBuild["Docker 镜像构建"]
BuildFE --> DockerBuild
DockerBuild --> LocalDeploy["本地部署compose up"]
LocalDeploy --> End(["结束"])
```

图表来源
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)
- [deploy.bat:1-86](file://deploy.bat#L1-L86)

章节来源
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)
- [deploy.bat:1-86](file://deploy.bat#L1-L86)

### 代码审查标准
- 审查清单
  - 代码逻辑正确性与边界处理
  - 性能与资源使用（数据库、缓存、线程池）
  - 安全性（SQL注入、XSS、权限校验）
  - 可测试性（是否易于单元测试）
  - 可维护性（命名、注释、复杂度）
  - 兼容性（接口变更、配置迁移）
- 反馈处理
  - 明确标注问题类型（阻断/非阻断）
  - 提供修改建议与参考链接
  - 修改后重新审查直至通过
- 合并条件
  - 无阻断性问题
  - 审查者批准
  - CI通过

章节来源
- [TEST-REPORT-v1.0.0-20260428.md:1-126](file://TEST-REPORT-v1.0.0-20260428.md#L1-L126)

### 版本标签管理与发布流程
- 版本号来源
  - 后端pom.xml中维护版本号
- 打标签
  - 发布前在main分支打vX.Y.Z标签
- 发布流程
  - 推送标签触发CI构建镜像
  - 产出镜像并上传至镜像仓库
  - 更新部署文档与发布说明
- 回滚策略
  - 使用上一稳定Tag对应的镜像版本
  - 通过docker-compose切换镜像版本并重启服务

```mermaid
sequenceDiagram
participant Dev as "开发者"
participant Git as "Git 标签"
participant CI as "CI"
participant Reg as "镜像仓库"
participant Ops as "运维"
Dev->>Git : 打标签 v1.0.0
Git->>CI : 触发流水线
CI->>Reg : 推送镜像
Ops->>Reg : 拉取镜像
Ops->>Ops : 切换版本并重启
```

图表来源
- [inquiry-system-api/pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)

章节来源
- [inquiry-system-api/pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)

### 冲突解决规范与历史修改限制
- 冲突解决
  - 优先通过三方合并（rebase或merge）解决
  - 在PR中清晰说明冲突原因与解决方案
  - 必要时召开短会讨论技术方案
- 历史修改限制
  - 已推送的历史禁止rebase或reset
  - 如确需修正，采用新提交“修正提交”并解释原因
- 日志与审计
  - 保留PR与CI日志，便于追溯

章节来源
- [DEVELOPMENT.md:1-182](file://DEVELOPMENT.md#L1-L182)

### 开发环境与本地部署
- 开发环境
  - 基础设施：MySQL、Redis、RabbitMQ通过docker-compose启动
  - 后端：Maven容器内构建与运行
  - 前端：Node容器内安装依赖与开发
- 本地部署
  - 一键脚本deploy.bat完成后端打包、前端构建与Docker镜像构建
  - 通过docker-compose启动应用容器

```mermaid
flowchart TD
DevStart["启动基础设施"] --> RunBE["后端运行Maven"]
DevStart --> RunFE["前端运行Vite"]
RunBE --> Proxy["Nginx 反向代理"]
RunFE --> Proxy
Proxy --> User["浏览器访问"]
```

图表来源
- [docker-compose.yml:1-173](file://docker-compose.yml#L1-L173)
- [inquiry-system-web/vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)

章节来源
- [docker-compose.yml:1-173](file://docker-compose.yml#L1-L173)
- [deploy.bat:1-86](file://deploy.bat#L1-L86)
- [inquiry-system-web/vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)

## 依赖关系分析
- 前端依赖
  - Vue3、Element Plus、Axios、Pinia、Vue Router
  - 构建工具：Vite、TypeScript、Sass
- 后端依赖
  - Spring Boot、MyBatis-Plus、Sa-Token、Knife4j、Druid、Hutool
  - 数据库驱动与动态数据源
- 配置与运行
  - application.yml定义服务端口、数据库、Redis、MyBatis-Plus、Knife4j、日志级别
  - application-test.yml用于测试环境（H2内存库）
  - Dockerfile定义JRE基础镜像、工作目录、暴露端口与环境变量

```mermaid
graph LR
POM["pom.xml 依赖"] --> BE["后端应用"]
PKG["package.json 依赖"] --> FE["前端应用"]
FE --> VITE["vite.config.ts"]
BE --> APPYML["application.yml"]
BE --> APPTST["application-test.yml"]
BE --> DF["Dockerfile"]
```

图表来源
- [inquiry-system-api/pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)
- [inquiry-system-web/package.json:1-31](file://inquiry-system-web/package.json#L1-L31)
- [inquiry-system-web/vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)
- [inquiry-system-api/src/main/resources/application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)
- [inquiry-system-api/src/test/resources/application-test.yml:1-93](file://inquiry-system-api/src/test/resources/application-test.yml#L1-L93)
- [inquiry-system-api/Dockerfile:1-21](file://inquiry-system-api/Dockerfile#L1-L21)

章节来源
- [inquiry-system-api/pom.xml:1-168](file://inquiry-system-api/pom.xml#L1-L168)
- [inquiry-system-web/package.json:1-31](file://inquiry-system-web/package.json#L1-L31)
- [inquiry-system-web/vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)
- [inquiry-system-api/src/main/resources/application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)
- [inquiry-system-api/src/test/resources/application-test.yml:1-93](file://inquiry-system-api/src/test/resources/application-test.yml#L1-L93)
- [inquiry-system-api/Dockerfile:1-21](file://inquiry-system-api/Dockerfile#L1-L21)

## 性能考虑
- 构建性能
  - Maven与Node依赖缓存（docker卷）提升重复构建速度
  - 前端构建启用TypeScript类型检查与Vite优化
- 运行性能
  - Undertow线程池参数与缓冲区大小已在配置中设定
  - MyBatis-Plus逻辑删除与驼峰映射减少SQL与映射开销
- CI性能
  - 并行执行前后端构建，缩短流水线时长
  - Docker镜像缓存与无缓存构建策略结合

章节来源
- [docker-compose.yml:1-173](file://docker-compose.yml#L1-L173)
- [inquiry-system-web/vite.config.ts:1-27](file://inquiry-system-web/vite.config.ts#L1-L27)
- [inquiry-system-api/src/main/resources/application.yml:1-117](file://inquiry-system-api/src/main/resources/application.yml#L1-L117)

## 故障排查指南
- 常见问题与处理
  - 前端ESLint命令路径问题：以类型检查与构建作为质量门禁
  - 前端图标缺失：替换为可用图标导出
  - 后端测试数据源URL未设置：新增测试配置文件并指定H2内存库
  - 前端mock数据类型不匹配：补全类型字段并使用类型断言
- 本地部署检查
  - 前端dist目录存在、后端JAR产物存在、Docker镜像构建完成、基础设施服务健康
- CI失败定位
  - 查看Jenkins流水线各阶段日志，定位失败节点
  - 确认Maven与Node工具路径、Docker服务状态

章节来源
- [TEST-REPORT-v1.0.0-20260428.md:1-126](file://TEST-REPORT-v1.0.0-20260428.md#L1-L126)
- [Jenkinsfile:1-63](file://Jenkinsfile#L1-L63)
- [deploy.bat:1-86](file://deploy.bat#L1-L86)

## 结论
本规范以现有项目实践为基础，明确了Git工作流的各个环节与最佳实践，建议团队在日常协作中严格执行，确保代码质量、交付效率与可维护性。

## 附录
- 关键文件索引
  - Jenkinsfile：CI流水线定义
  - DEVELOPMENT.md：开发环境与工作流建议
  - TEST-REPORT-v1.0.0-20260428.md：测试报告与部署检查清单
  - docker-compose.yml：基础设施与服务编排
  - deploy.bat：本地一键打包脚本
  - inquiry-system-api/pom.xml：后端依赖与版本
  - inquiry-system-web/package.json：前端依赖与脚本
  - inquiry-system-web/vite.config.ts：前端开发与代理配置
  - inquiry-system-api/src/main/resources/application.yml：后端运行配置
  - inquiry-system-api/src/test/resources/application-test.yml：测试配置
  - inquiry-system-api/Dockerfile：后端镜像构建