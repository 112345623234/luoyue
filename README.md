# 校园跑腿系统

校园内的"滴滴跑腿"——学生发布代取快递、代买物品等跑腿任务，跑手抢单执行并赚取酬劳。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 8 + Spring Boot 2.7 + MyBatis-Plus 3.5 |
| 数据库 | MySQL 8.0 + Druid 连接池 |
| 缓存 | Redis 7.0（Token 存储 / 幂等键 / 分布式锁） |
| 消息队列 | RabbitMQ 3.12（死信队列延时消息，超时重派） |
| 前端 | uni-app 3.0 + Vue 3 + TypeScript + Pinia |
| UI | TDesign + Tailwind CSS |
| 部署 | Docker Compose（6 容器）+ Nginx |

## 快速启动

### 前置依赖

JDK 8+ | Maven 3.6+ | MySQL 8.0 | Redis 7.0 | RabbitMQ 3.12 | Node 18+ | pnpm

### 后端

```bash
cd backend-v1.3.2/main-v1.3
cp .env.example .env        # 编辑 .env 填入数据库密码
mysql -u root -p < src/main/resources/sql/schema.sql
mysql -u root -p nblg_apply < src/main/resources/sql/seed.sql
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

API 地址：`http://localhost:9046/api/v1/`  
Swagger 文档：`http://localhost:9046/swagger-ui/index.html`

### 前端

```bash
cd web-h5-v1.3.2/web-h5-v1.3/course-apply-mobile
pnpm install
pnpm dev:h5
```

H5 地址：`http://localhost:8800`

### Docker 部署

```bash
cd backend-v1.3.2/main-v1.3
cp .env.docker .env.docker.local  # 编辑填入密码
docker compose --env-file .env.docker.local up -d
```

## 项目结构

```
├── backend-v1.3.2/           # Spring Boot 后端
│   └── main-v1.3/
│       ├── src/main/java/    # Java 源码（26 个 API）
│       ├── src/main/resources/sql/  # 建表 + 种子数据
│       └── docs/             # API 文档 / 架构说明
└── web-h5-v1.3.2/            # uni-app 前端
    └── web-h5-v1.3/course-apply-mobile/
        └── src/pages/        # 13 个页面
```

## 测试账号

| 账号 | 密码 | 角色 |
|------|------|------|
| superadmin | Password1 | 超级管理员 |
| admin01 | Password1 | 管理员 |
| student01 | Password1 | 学生 |
| runner01 | Password1 | 跑手 |
