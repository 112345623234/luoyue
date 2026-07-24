# 校园跑腿系统 - 后端

> 版本：1.3.2 | 最后更新：2026-05-10
> 当前状态：全部 26 个 API 端点已实现，Druid 连接池已集成，Docker 全栈部署已就绪

## 快速部署

**推荐使用 Docker Compose**（MySQL + Redis + RabbitMQ + 后端 + Nginx 一键启动）：

```bash
cp .env.docker .env.docker.local   # 编辑密码
docker compose --env-file .env.docker.local up -d
```

详见 [Linux 服务器全 Docker 部署指南](docs/Linux-Deployment-Guide.md) 和 [项目部署手册](../../DEPLOYMENT.md)。

**传统本地开发**见下方。

---

## 1. 技术栈

| 组件 | 版本 | 用途 |
|------|------|------|
| Java | 8+ | 编程语言 |
| Spring Boot | 2.7.18 | Web 框架 |
| MyBatis-Plus | 3.5.1 | ORM |
| Druid | 1.2.23 | 数据库连接池 |
| MySQL | 5.7+ | 数据库 |
| Redis | 6.0+ | Token / 幂等键 / 缓存 |
| Redisson | 3.15.6 | 抢单分布式锁 |
| RabbitMQ | 3.8+ | 超时重派延时消息 |
| SpringDoc OpenAPI | 1.7.0 | API 文档生成 |
| dotenv-java | 5.2.2 | .env 文件加载 |

## 2. 目录结构

```
src/main/java/org/example/
├── App.java                          # 启动类
├── errand/
│   ├── auth/                         # 认证拦截器、Token 服务、过滤器
│   ├── common/                       # ApiResult、ErrorCode、PageData、BizException
│   ├── config/                       # Spring 配置、属性类
│   ├── controller/                   # REST 控制器（7 个）
│   │   ├── ErrandAuthController      # 认证（register/login/refresh/logout/change-password）
│   │   ├── ErrandTaskController      # 任务（create/list/detail/grab/complete/my-orders）
│   │   ├── ErrandRunnerController    # 跑手（apply/query-application/update-profile）
│   │   ├── AdminRunnerApplicationController  # 审批（list/approve/reject）
│   │   ├── AdminOperationQueryController     # 运营查询（orders/users）
│   │   ├── AdminUserManagementController     # 用户管理（demote/delete）
│   │   └── SuperAdminController      # 超级管理员（create-admin/disable-admin）
│   ├── dto/                          # 请求 DTO
│   ├── entity/                       # 数据库实体
│   ├── mq/                           # RabbitMQ 生产者/消费者
│   ├── service/                      # 业务逻辑
│   │   ├── ErrandTaskService
│   │   └── support/                  # 支撑服务（权限、匹配分、审批、治理等）
│   └── vo/                           # 响应 VO
└── mapper/errand/                    # MyBatis Mapper 接口

src/main/resources/
├── application.yml                   # 激活 dev profile
├── application-dev.yml               # 导入 unified-config
├── unified-config.yml                # 全部运行参数
├── logback-spring.xml
├── sql/                              # 数据库建表与种子脚本
└── qa/                               # PowerShell 验收脚本
```

## 3. API 清单（25 个端点）

### 认证（5 个）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/v1/auth/register | 注册 | 公开 |
| POST | /api/v1/auth/login | 登录 | 公开 |
| POST | /api/v1/auth/refresh | 刷新 token（从 DB 读取最新角色） | 公开 |
| POST | /api/v1/auth/logout | 登出 | 已认证 |
| POST | /api/v1/auth/change-password | 修改密码 | 已认证 |

### 任务（8 个）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/v1/tasks | 发布任务 | 学生/跑手 |
| GET | /api/v1/tasks/open | 任务大厅（关键词搜索、排除自己） | 公开 |
| GET | /api/v1/tasks/{id} | 任务详情 | 公开 |
| PUT | /api/v1/tasks/{id} | 编辑任务 | 发布者/管理员（仅未完成） |
| POST | /api/v1/tasks/{id}/grab | 抢单 | 跑手（已审批） |
| POST | /api/v1/tasks/{id}/complete | 完成任务 | 接单跑手 |
| POST | /api/v1/tasks/{id}/cancel | 取消订单 | 发布者/管理员 |
| GET | /api/v1/tasks/my-orders | 我的订单（支持角色筛选+状态过滤） | 已认证 |

### 跑手（4 个）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/v1/runners/apply | 提交跑手申请 | 学生 |
| GET | /api/v1/runners/apply/latest | 查询最新申请 | 本人 |
| GET | /api/v1/runners/apply/{id} | 按 ID 查询申请 | 本人 |
| POST | /api/v1/runners/profile | 更新跑手画像 | 跑手 |

### 审批（3 个）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/v1/admin/runner-applications | 待审批列表 | 管理员 |
| POST | /api/v1/admin/runner-applications/{id}/approve | 通过（自动提升角色） | 管理员 |
| POST | /api/v1/admin/runner-applications/{id}/reject | 拒绝 | 管理员 |

### 管理员治理（2 个）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/v1/super-admin/admins | 创建管理员 | 超级管理员 |
| POST | /api/v1/super-admin/admins/{id}/disable | 停用管理员 | 超级管理员 |

### 运营查询 + 账户管理（4 个）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/v1/admin/orders | 订单查询 | 管理员 |
| GET | /api/v1/admin/users | 用户查询（搜索） | 管理员 |
| POST | /api/v1/admin/users/{id}/demote | 降级跑手为学生 | 管理员 |
| POST | /api/v1/admin/users/{id}/delete | 删除用户及关联数据 | 管理员 |

## 4. 配置与启动

### 前置条件

JDK 8+ / Maven 3.6+ / MySQL 5.7+ / Redis 6.0+ / RabbitMQ 3.8+

### 环境变量

所有关键配置均支持环境变量覆盖。**推荐方式：复制 `.env.example` 为 `.env` 并填入实际值，应用启动时自动加载。**

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `ERRAND_DB_PASSWORD` | *(必填)* | 数据库密码 |
| `ERRAND_DB_URL` | `jdbc:mysql://localhost:3306/nblg_apply?...` | 数据库连接（含编码/SSL等参数） |
| `ERRAND_DB_USERNAME` | `root` | 数据库用户 |
| `ERRAND_REDIS_HOST` | `localhost` | Redis 主机 |
| `ERRAND_REDIS_PORT` | `6379` | Redis 端口 |
| `ERRAND_REDIS_DATABASE` | `0` | Redis 数据库编号 |
| `ERRAND_REDIS_PASSWORD` | *(空)* | Redis 密码 |
| `ERRAND_RABBITMQ_HOST` | `localhost` | RabbitMQ 主机 |
| `ERRAND_RABBITMQ_PORT` | `5672` | RabbitMQ 端口 |
| `ERRAND_RABBITMQ_USERNAME` | `guest` | RabbitMQ 用户 |
| `ERRAND_RABBITMQ_PASSWORD` | `guest` | RabbitMQ 密码 |
| `ERRAND_WECHAT_APPID` | *(空)* | 微信小程序 AppID |
| `ERRAND_WECHAT_SECRET` | *(空)* | 微信小程序 Secret |
| `SERVER_PORT` | `9046` | 服务端口 |
| `TZ` | `Asia/Shanghai` | 时区 |
| `UPLOAD_MAX_SIZE` | `5MB` | 上传文件大小限制 |
| `ERRAND_TOKEN_TTL` | `12` | Token 有效期（小时） |
| `ERRAND_REFRESH_TOKEN_TTL` | `72` | 刷新 Token 有效期（小时） |
| `ERRAND_BCRYPT_STRENGTH` | `10` | BCrypt 哈希强度 |
| `ERRAND_RATE_LOGIN_MAX` | `10` | 登录限流（次/60s） |
| `ERRAND_MASK_ACCOUNT` | `true` | 账号脱敏开关 |

完整列表见 `unified-config.yml` 及 `.env.example`。

### 数据库初始化

```bash
cd src/main/resources/sql
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
```

### 配置

**方式一（推荐）：使用 `.env` 文件**

```bash
cp .env.example .env
# 编辑 .env，填入数据库密码等实际值
```

应用启动时 `App.java` 自动加载项目根目录的 `.env` 文件到系统属性，Spring Boot 通过 `${变量名:默认值}` 语法读取。

**方式二：系统环境变量 / IDE Run Configuration**

```bash
# 必填
export ERRAND_DB_PASSWORD=your_password

# 可选覆盖
export SERVER_PORT=9046
export ERRAND_REDIS_HOST=localhost
export ERRAND_RABBITMQ_HOST=localhost
```

### 启动

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

默认端口：`9046`

### 验收

```powershell
cd src/main/resources/qa
.\preflight-init.ps1
.\acceptance.ps1
.\auth-enhance-test.ps1
.\api-full-test.ps1
.\concurrency-grab.ps1
.\repo-maintenance-check.ps1
```

## 5. 关键设计

### 认证流

- Bearer Token 存储于 Redis，默认 12h 有效
- refresh_token 一次性使用，72h 有效，刷新时从 DB 读取最新角色
- `/api/v1/tasks/open` 为公开端点，可选认证（有 token 则设置上下文用于排除自己）
- 其他端点强制认证

### 连接池

- 使用 Druid 连接池（`druid-spring-boot-starter`），配置位于 `unified-config.yml` 的 `spring.datasource.druid.*`
- 默认 max-active=4, min-idle=1, 连接验证 test-while-idle=true
- 内置 SQL 监控（stat）和防注入防火墙（wall）

### 并发控制

- 抢单使用 Redisson 分布式锁，锁 key 为 `grab:{taskId}`
- 抢单成功 → 发送 RabbitMQ 延时消息 → 超时自动重派

### 数据一致性

- 删除用户时级联清理：任务（发布者删除 + 接单人释放）、抢单记录、跑手申请、跑手画像
- 审批通过时自动将用户角色从 STUDENT 提升为 RUNNER
- 降级跑手时将角色从 RUNNER 改回 STUDENT

### 安全

- 密码 BCrypt 哈希，强度可配
- 幂等键 1 小时内防重复提交
- 登录/注册限流 60s 内 10 次
- 运营查询账号脱敏（可配置开关）

## 6. 文档导航

| 文档 | 用途 |
|------|------|
| [DEPLOYMENT.md](../../DEPLOYMENT.md) | 部署手册（环境配置、构建命令、部署场景） |
| [docs/API.md](docs/API.md) | 完整 API 文档（请求/响应/错误码/测试用例） |
| [docs/PROJECT.md](docs/PROJECT.md) | 项目架构说明（数据模型、配置、联调指南） |
