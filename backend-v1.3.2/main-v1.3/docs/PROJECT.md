# 校园跑腿系统 项目说明

**最后更新**：2026-05-07  
**版本**：1.3.2  
**项目状态**：全部 25 个 API 端点已实现，Druid 连接池已集成，.env 自动加载，前端配置精简优化

---

## 1. 项目定位

本项目是一个校园跑腿任务派发系统，为学生（发布者）与跑手（接单者）建立高效的任务匹配与执行平台。

**核心价值**：
- 学生发布跑腿任务并支付酬劳
- 跑手浏览、申请、抢单、完成任务获得报酬
- 管理员对平台账号、任务、用户实施治理与监控

---

## 2. 技术栈

| 组件 | 版本 | 用途 |
|---|---|---|
| Java | 8+ | 编程语言 |
| Spring Boot | 2.7.18 | Web 框架 |
| MyBatis-Plus | 3.5.1 | ORM 框架 |
| Druid | 1.2.23 | 数据库连接池 |
| MySQL | 5.7+ | 数据库 |
| Redis | 6.0+ | 缓存与 token 存储 |
| Redisson | 3.15.6 | 分布式锁（抢单并发控制） |
| RabbitMQ | 3.8+ | 消息队列（超时重派） |
| SpringDoc OpenAPI | 1.7.0 | API 文档生成 |
| dotenv-java | 5.2.2 | .env 文件自动加载 |

---

## 3. 已实现功能清单

### 3.1 账号域（M1 已完成）

✅ 真实用户注册与登录  
✅ 密码强度校验与哈希存储  
✅ Bearer Token 签发与校验  
✅ 请求上下文传递（userid、role、terminal）  

### 3.2 任务域（核心功能）

✅ 学生发布任务（含位置、奖励、截止时间）  
✅ 跑手大厅浏览可抢任务（按匹配分排序）  
✅ 任务详情查询  
✅ 抢单操作（并发控制、分布式锁）  
✅ 任务完成与状态流转  
✅ 自动超时重派（RabbitMQ 延时消息）  

### 3.3 跑手申请与审批（M2 已完成）

✅ 跑手申请（附理由）  
✅ 管理员审批通过/拒绝  
✅ 审批门禁：仅通过审批的跑手可抢单  

### 3.4 管理员治理（M3 已完成）

✅ Super-admin 创建普通 admin  
✅ Super-admin 停用 admin 账号  
✅ 管理操作审计日志落库  
✅ 权限分级：SUPER_ADMIN > ADMIN > RUNNER/STUDENT  

### 3.5 运营查询（M4 已完成）

✅ Admin 全量订单查询（支持分页、筛选）  
✅ Admin 非管理员用户查询（自动排除管理员）  
✅ 账号字段脱敏（如 s****1）  

### 3.6 治理强化（M5 已完成）

✅ 配置脱敏与环境变量占位  
✅ 登录与关键写接口限流（42901/HTTP 429）  
✅ 幂等键防重复提交  
✅ 统一错误码与语义化 HTTP 响应  
✅ 验收脚本与回归测试归档  

---

## 4. 当前能力边界

### 4.1 已实现接口

总计 **26 个接口**：

| 分类 | 接口数 | 说明 |
|---|---|---|
| 认证 | 5 | register / login / refresh / logout / change-password |
| 任务 | 8 | create / list / detail / edit / grab / complete / cancel / my-orders |
| 跑手 | 4 | apply / getLatest / getStatus / updateProfile |
| 审批 | 3 | listPending / approve / reject |
| 管理治理 | 2 | createAdmin / disableAdmin |
| 运营查询 | 2 | queryOrders / queryUsers |
| 账户管理 | 2 | demoteRunner / deleteUser |

详见 **docs/API.md**

### 4.2 未提供能力

❌ 审计日志检索  
❌ 细粒度权限矩阵查询  
❌ 任务高级搜索与复杂筛选  

---

## 5. 数据模型

### 5.1 核心表

| 表 | 关键字段 | 用途 |
|---|---|---|
| sys_user | id, account, password_hash, role, status | 统一账号主体（学生/跑手/管理员） |
| errand_task | task_id, publisher_id, assigned_runner_id, status, reward_amount_fen, ... | 任务主表 |
| runner_application | id, user_id, apply_status, reviewer_id, review_time, apply_reason, review_reason | 跑手申请与审批 |
| sys_admin_relation | id, super_admin_id, admin_id, status | Super-admin 与 admin 关系映射 |
| sys_audit_log | id, actor_id, action, target_type, target_id, detail | 管理操作审计 |
| errand_grab_record | record_id, task_id, runner_id, grab_at, status | 抢单记录 |
| errand_runner_profile | id, runner_id, last_latitude, last_longitude, reputation_score, ... | 跑手画像（位置、声誉分、完成统计） |

---

## 6. API 基础信息

### 6.1 接口地址

```
http://localhost:9046/api/v1
```

### 6.2 认证方式

```
Authorization: Bearer <token>
```

### 6.3 公共头

| 头 | 说明 | 必需 |
|---|---|---|
| Idempotency-Key | 幂等键（UUID） | POST 写接口 |
| X-Request-Id | 请求追踪 ID | 可选 |

### 6.4 统一返回结构

```json
{
  "code": 0,
  "message": "OK",
  "data": {},
  "requestId": "uuid",
  "timestamp": "2026-04-15T10:00:00+08:00"
}
```

详细错误码见 **docs/API.md 第 2 章**

---

## 7. 快速启动

### 7.1 前置条件

- JDK 8+
- Maven 3.6+
- MySQL 5.7+
- Redis 6.0+
- RabbitMQ 3.8+

### 7.2 数据库初始化

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE nblg_apply;"

mysql -u root -p nblg_apply < sql/schema.sql
mysql -u root -p nblg_apply < sql/seed.sql
```

### 7.3 启动应用

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### 7.4 验证

```bash
# 注册用户
curl -X POST http://localhost:9046/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "account": "student001",
    "password": "Password1",
    "role": "STUDENT",
    "terminal": "H5"
  }'

# 响应示例
{
  "code": 0,
  "message": "OK",
  "data": {
    "token": "...",
    "tokenType": "Bearer",
    "userId": 10001,
    "role": "STUDENT"
  }
}
```

---

## 8. 配置说明

### 8.1 配置文件

| 文件 | 用途 |
|---|---|
| application-dev.yml | 开发环境入口（仅导入其他配置） |
| unified-config.yml | 统一配置（所有参数支持 `${ENV_VAR:default}` 语法，Druid 连接池配置在 `spring.datasource.druid.*`） |
| .env | 环境变量配置（推荐方式，应用启动时自动加载） |
| .env.example | 环境变量模板（标注必填项） |

### 8.2 关键配置项

所有参数均可通过 `.env` 文件或系统环境变量覆盖。以 `unified-config.yml` 为例：

```yaml
server:
  port: ${SERVER_PORT:9046}

spring:
  datasource:
    password: ${ERRAND_DB_PASSWORD:}   # 必填
    druid:
      max-active: 4
      filters: stat,wall               # SQL 监控 + 防注入
  redis:
    host: ${ERRAND_REDIS_HOST:localhost}
    port: ${ERRAND_REDIS_PORT:6379}
    database: ${ERRAND_REDIS_DATABASE:0}
  rabbitmq:
    host: ${ERRAND_RABBITMQ_HOST:localhost}

wechat:
  miniapp:
    appid: ${ERRAND_WECHAT_APPID:}     # 微信登录必填
    secret: ${ERRAND_WECHAT_SECRET:}   # 微信登录必填

errand:
  token:
    ttl-hours: ${ERRAND_TOKEN_TTL:12}
  auth:
    password-policy:
      bcrypt-strength: ${ERRAND_BCRYPT_STRENGTH:10}
  rate-limit:
    login-max-requests: ${ERRAND_RATE_LOGIN_MAX:10}
  security:
    mask-account-enabled: ${ERRAND_MASK_ACCOUNT:true}
```

完整环境变量清单见 `.env.example`。

### 8.3 配置方式

**推荐：使用 `.env` 文件**（启动时由 `App.java` 自动加载）

```bash
cp .env.example .env
# 编辑 .env，填入数据库密码等实际值
mvn spring-boot:run
```

**备选：系统环境变量 / IDE Run Configuration**

```bash
export ERRAND_DB_PASSWORD=your_db_password
export ERRAND_REDIS_HOST=your_redis_host
export ERRAND_RABBITMQ_HOST=your_rabbitmq_host
mvn spring-boot:run
```

---

## 9. 限流与安全

### 9.1 限流策略

- **登录/注册**：60 秒内最多 10 次（同 IP）
- **关键写接口**超过限流阈值返回 HTTP 429，业务码 42901

### 9.2 鉴权与幂等

- **Bearer Token**：Redis 存储，token 有效期 12 小时
- **幂等键**：POST 写接口必须提供 `Idempotency-Key`，相同键 1 小时内只执行一次

### 9.3 账号脱敏

- 运营查询中账号字段默认脱敏（如 s****1、r****2）
- 可通过配置项 `errand.security.mask-account-enabled` 开关（仅推荐于开发环境关闭）

---

## 10. 测试与验证

### 10.1 验收脚本

所有已实现接口均通过以下脚本验证：

| 脚本 | 位置 | 覆盖 |
|---|---|---|
| preflight-init.ps1 | src/main/resources/qa/ | 依赖检查与数据库初始化 |
| acceptance.ps1 | src/main/resources/qa/ | 核心主链路（注册→发布→申请→审批→抢单→完成） |
| auth-enhance-test.ps1 | src/main/resources/qa/ | Token 刷新与登出测试 |
| api-full-test.ps1 | src/main/resources/qa/ | 全 25 个接口端到端测试 |
| concurrency-grab.ps1 | src/main/resources/qa/ | 并发抢单冲突处理与验证 |
| repo-maintenance-check.ps1 | src/main/resources/qa/ | 仓库合规检查 |

### 10.2 运行验收

```powershell
# 进入 qa 目录
cd src/main/resources/qa

# 执行预检查与数据库初始化
.\preflight-init.ps1

# 执行核心主链路验收
.\acceptance.ps1  # 预期输出：Task Status: COMPLETED

# 执行全 API 验收
.\api-full-test.ps1  # 预期输出：All tests passed

# 执行并发验收
.\concurrency-grab.ps1  # 预期输出：Grab concurrency test passed
```

---

## 11. 前端联调指南

### 11.1 联调流程

1. **认证**：调用 `/auth/register` 或 `/auth/login` 获取 token
2. **角色切换**：使用不同角色的 token 进行相应操作
3. **学生流程**：发布任务 → 查看申请 → 待跑手完成
4. **跑手流程**：申请开通 → 等待审批 → 浏览大厅 → 抢抢单 → 完成任务
5. **管理员流程**：审批申请 → 查询订单与用户 → 管理 admin

### 11.2 常见问题

| 问题 | 原因 | 解决 |
|---|---|---|
| 40303：跑手未审批 | 跑手申请未审批通过 | 先用 ADMIN token 审批 |
| 40911：任务已被抢 | 并发环境下被其他跑手抢走 | 重新刷新列表选择其他任务 |
| 40913：锁获取失败 | 分布式锁竞争失败 | 等待 100ms 后短重试（最多 3 次） |
| 42901：限流 | 请求过于频繁 | 暂停 1 分钟后重试 |
| 40912：重复请求 | 幂等冲突 | 检查是否提供了相同的 Idempotency-Key |

### 11.3 调试建议

- 使用 Postman 或 curl 测试单个接口，确保请求/响应符合预期
- 参考 `docs/API.md` 了解每个接口的完整语义
- 查看后端日志（日志级别调整到 DEBUG）诊断问题
- 使用 验收脚本 作为集成测试基线

---

## 12. 架构与扩展

### 12.1 当前架构

```
Controller 层（鉴权、幂等、限流拦截）
   ↓
Service 层（业务逻辑、分布式锁）
   ↓
Repository 层（数据持久化）
   ↓
Database（MySQL）

缓存层（Redis）← 用于 token、幂等键、分布式锁
消息队列（RabbitMQ）← 用于超时重派
```

### 12.2 后续扩展建议

1. **权限矩阵细化**：引入 RBAC，支持更细粒度的权限检查
2. **审计检索**：提供审计日志查询接口
3. **任务搜索**：加入 Elasticsearch 支持复杂搜索与聚合
4. **通知系统**：增加推送、短信通知能力
5. **支付集成**：接入支付网关处理佣金提现
6. **分布式追踪**：集成 SkyWalking 或 Jaeger

---

## 13. 运维与监控

### 13.1 日志

- 日志级别：配置在 `application-dev.yml`
- 日志格式：JSON 结构（便于ELK 采集）
- 业务关键路径已输出关键日志

### 13.2 监控指标

建议监控项：
- API 响应时间（P95/P99）
- 错误率（按错误码分布）
- 并发抢单冲突率（40911 频率）
- 分布式锁超时频率（40913）
- RabbitMQ 消息延迟

---

## 14. 文档导航

| 文档 | 用途 |
|---|---|
| **DEPLOYMENT.md** | 部署手册（环境配置、构建命令、部署场景、故障排查） |
| **README.md** | 后端快速参考（技术栈、API 清单、配置启动） |
| **API.md** | 前端 API 调用手册（详细请求/响应/测试用例） |
| **PROJECT.md** | 本文件（项目说明、架构、配置、启动指南） |
| **README.md** | 全局项目定位与快速参考 |

---

## 15. 阶段性总结

### 15.1 v1.3.2（2026-05-07）

#### 后端改进

| 类别 | 改进项 | 涉及文件 |
|------|--------|---------|
| 连接池 | 集成 Druid 连接池（SQL 监控 + 防注入），修复缺失依赖导致配置不生效问题 | `pom.xml`, `unified-config.yml` |
| 配置 | 集成 dotenv-java，启动时自动加载 `.env` 文件，无需手动 export 环境变量 | `pom.xml`, `App.java` |
| 配置 | Druid filter 移除不存在的 `log4j`，保留 `stat,wall` | `unified-config.yml` |

#### 前端改进

| 类别 | 改进项 | 涉及文件 |
|------|--------|---------|
| 配置精简 | 删除 `.env`、`.env.staging`，从 5 个 env 文件精简到 3 个（后续新增 `.env.remote` + `.env.lan` 恢复为 4 个模式文件） | `.env`, `.env.staging` |
| 构建 | `.env.production` 改为绝对 URL，解决小程序构建时 API 地址为空导致 timeout | `.env.production` |
| 错误处理 | `http.js` fail 回调保留原始 errMsg，小程序空 URL 时输出警告 | `http.js` |
| 文档 | DEPLOYMENT.md 更新构建命令、场景示例，反映新的配置结构 | `DEPLOYMENT.md` |

### 15.2 v1.3.1（2026-05-05）

#### 本轮完成工作

#### 文档与代码一致性修复

| 类别 | 修复项 | 涉及文件 |
|------|--------|---------|
| 严重Bug | 9 个前端页面 API 前缀 `/v1/` → `/api/v1/` | `detail.vue`, `edit.vue`, `publish.vue`, `my-orders.vue`, `change-password.vue`, `runner-application.vue`, `apply.vue`, `runner-applications.vue`, `user-management.vue` |
| 严重Bug | http.js 硬编码 IP → `VITE_API_URL` 环境变量 | `http.js` |
| 文档 | README 控制器数 6→7，API 数 24→25 | `README.md` |
| 文档 | PROJECT.md 版本1.1→1.3，页面数12→13，SQL脚本5个→2个 | `PROJECT.md` |

#### 跨平台兼容性修复

| 类别 | 修复项 | 涉及文件 |
|------|--------|---------|
| 配置 | manifest.json 新增 `h5` 配置段 | `manifest.json` |
| 条件编译 | `H5` → `H5 \|\| APP-PLUS` (safe-area, cursor, transition, SVG) | `design-system.scss`, `uni.scss`, `App.vue`, `login.vue` |
| 导航竞态 | 5 处 `reLaunch`+`setTimeout` → 直接 `reLaunch` | `mine.vue`, `change-password.vue`, `apply.vue` |
| 终端检测 | `resolveTerminal()` 替代硬编码 `'H5'` | `useUserStore.ts` |

#### 配置灵活化改造

| 类别 | 修复项 | 涉及文件 |
|------|--------|---------|
| 安全 | 移除硬编码微信 secret/appid，改为必填环境变量 | `unified-config.yml` |
| 安全 | 移除硬编码 DB 密码，preflight-init.ps1 泄漏密码清理 | `unified-config.yml`, `preflight-init.ps1` |
| 可配置 | 服务器端口、Redis端口/数据库/连接池全部改为从配置读取 | `RedisConfig.java`, `unified-config.yml` |
| 可配置 | 17 项业务参数增加环境变量覆盖 | `unified-config.yml` |
| 多环境 | 新建 `.env.example` / `.env.development` / `.env.staging` / `.env.production`（v1.3.2 精简，后续新增 `.env.remote` + `.env.lan`，当前 4 个模式文件） | 4个新文件 |
| 构建 | 统一构建脚本 `scripts/build.js` + 版本同步 `scripts/sync-version.js` | 2个新文件 |
| 集中化 | 错误码/角色/路由常量 → `src/constants.ts`，配置读取 → `src/config/index.ts` | 2个新文件 |

### 15.3 项目当前状态

| 维度 | 状态 |
|------|------|
| **后端 API** | 26 个端点，全部实现并验收通过 |
| **前端页面** | 13 个页面，H5/微信小程序/Android 三平台兼容 |
| **数据模型** | 7 张核心表，含种子数据（16用户/15任务/9抢单记录） |
| **安全性** | 密钥已移除硬编码，BCrypt 哈希，幂等键，限流，账号脱敏 |
| **可配置性** | 后端 30+ 环境变量 + .env 自动加载 + Druid 连接池，前端 4 个模式 env 文件（development/lan/remote/production） |
| **测试覆盖** | 6 个 PowerShell 验收脚本 + 4 个 JUnit 测试 |
| **文档** | 8 份文档（DEPLOYMENT.md, Linux-Deployment-Guide.md, README×2, API.md, PROJECT.md, STYLE-GUIDE.md, qa/README.md） |

### 15.4 待实施优化

- 审计日志检索接口
- RBAC 细粒度权限矩阵
- Elasticsearch 任务高级搜索
- 推送通知系统
- 支付集成
- CI/CD 流水线
- 分布式追踪（SkyWalking / Jaeger）