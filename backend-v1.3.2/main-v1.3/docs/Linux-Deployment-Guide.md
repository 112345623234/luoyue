# 校园跑腿系统 — Linux 服务器全 Docker 部署指南

本指南从一台全新 Linux 服务器开始，所有服务（MySQL、Redis、RabbitMQ、后端应用、Nginx）均以 Docker 容器运行，主机仅需安装 Docker，确保环境干净且便于管理。

---

## 目录

- [校园跑腿系统 — Linux 服务器全 Docker 部署指南](#校园跑腿系统--linux-服务器全-docker-部署指南)
  - [目录](#目录)
  - [1. 服务器初始化](#1-服务器初始化)
    - [1.1 SSH 安装与安全配置](#11-ssh-安装与安全配置)
    - [1.2 创建管理员用户](#12-创建管理员用户)
    - [1.3 换源加速](#13-换源加速)
      - [APT 源（Ubuntu/Debian）](#apt-源ubuntudebian)
      - [CentOS/Rocky Linux](#centosrocky-linux)
  - [2. 安装 Docker 环境](#2-安装-docker-环境)
    - [2.1 安装 Docker Engine](#21-安装-docker-engine)
    - [2.2 安装 Docker Compose](#22-安装-docker-compose)
    - [2.3 配置 Docker 镜像加速](#23-配置-docker-镜像加速)
  - [3. 上传项目并配置](#3-上传项目并配置)
    - [3.1 项目文件说明](#31-项目文件说明)
    - [3.2 打包上传](#32-打包上传)
    - [3.3 环境变量配置](#33-环境变量配置)
  - [4. Docker 全栈部署](#4-docker-全栈部署)
    - [4.1 容器网络拓扑](#41-容器网络拓扑)
    - [4.2 启动服务栈](#42-启动服务栈)
    - [4.3 查看状态与日志](#43-查看状态与日志)
    - [4.4 彻底清除（出问题时从头再来）](#44-彻底清除出问题时从头再来)
    - [4.5 验证服务状态](#45-验证服务状态)
  - [5. Nginx 反向代理与 HTTPS](#5-nginx-反向代理与-https)
    - [5.1 HTTP 模式验证](#51-http-模式验证)
    - [5.2 配置域名](#52-配置域名)
    - [5.3 启用 HTTPS（Let's Encrypt）](#53-启用-httpslets-encrypt)
      - [第一步：获取证书](#第一步获取证书)
      - [第二步：启用 HTTPS 站点](#第二步启用-https-站点)
      - [第三步：配置证书自动续期](#第三步配置证书自动续期)
  - [6. 验证部署](#6-验证部署)
    - [6.1 基础功能测试](#61-基础功能测试)
    - [6.2 RabbitMQ 自检](#62-rabbitmq-自检)
  - [7. 日常运维](#7-日常运维)
    - [7.1 服务管理](#71-服务管理)
    - [7.2 彻底清除（出问题时从头再来）](#72-彻底清除出问题时从头再来)
    - [7.3 日志查看](#73-日志查看)
    - [7.4 数据备份](#74-数据备份)
    - [7.5 更新部署](#75-更新部署)
  - [8. 故障排查](#8-故障排查)
    - [Q1: 容器 `app` 启动后立即退出](#q1-容器-app-启动后立即退出)
    - [Q2: 数据库表未自动创建](#q2-数据库表未自动创建)
    - [Q3: Nginx 返回 502 Bad Gateway](#q3-nginx-返回-502-bad-gateway)
    - [Q4: Docker 构建时 Maven 下载很慢](#q4-docker-构建时-maven-下载很慢)
    - [Q5: 端口被占用](#q5-端口被占用)
    - [Q6: SSL 证书续期失败](#q6-ssl-证书续期失败)
  - [附录 A：快速部署清单](#附录-a快速部署清单)
  - [附录 B：关键文件路径](#附录-b关键文件路径)

---

## 1. 服务器初始化

> 适用系统：**Ubuntu 22.04 LTS**（其他发行版会标注差异）。

### 1.1 SSH 安装与安全配置

使用云厂商控制台 VNC 或以 root 密码登录服务器，执行以下操作：

```bash
# 确认 SSH 服务是否已安装
dpkg -l | grep openssh-server

# 如未安装
sudo apt update && sudo apt install -y openssh-server

# 启动并设置开机自启
sudo systemctl enable ssh && sudo systemctl start ssh
```

**加固 SSH**（编辑 `/etc/ssh/sshd_config`）：

```bash
sudo cp /etc/ssh/sshd_config /etc/ssh/sshd_config.bak
sudo vim /etc/ssh/sshd_config
```

```ini
# 禁止 root 远程登录（创建好管理员用户后再改）
PermitRootLogin no

# 仅允许密钥登录（先配置好密钥再改）
PasswordAuthentication no

# 更改默认端口（可选）
Port 26943

# 允许登录的用户
AllowUsers radmin87jct2
```

```bash
sudo systemctl restart ssh
```

> **重要**：修改后保留当前终端，另开一个终端测试能否登录，确认没问题再关闭原终端。

**在本地开发机生成 SSH 密钥并上传**：

```bash
# 生成密钥（如已有可跳过）
ssh-keygen -t ed25519 -C "your-email@example.com"

# 上传公钥到服务器
ssh-copy-id -i ~/.ssh/id_ed25519.pub radmin87jct2@<服务器IP>
```

### 1.2 创建管理员用户

> 如果你已有管理员用户（如 `radmin87jct2`），可跳过本节。

```bash
# 创建用户
sudo adduser radmin87jct2
# 按提示设置密码（建议 16 位以上）

# 加入 sudo 组
sudo usermod -aG sudo radmin87jct2

# 配置 SSH 目录
sudo mkdir -p /home/radmin87jct2/.ssh
sudo cp /root/.ssh/authorized_keys /home/radmin87jct2/.ssh/authorized_keys
sudo chmod 700 /home/radmin87jct2/.ssh
sudo chmod 600 /home/radmin87jct2/.ssh/authorized_keys
sudo chown -R radmin87jct2:radmin87jct2 /home/radmin87jct2/.ssh
```

**验证新用户**：另开终端，确认能用 `ssh radmin87jct2@<IP>` 登录且 `sudo whoami` 输出 `root`，然后将 `/etc/ssh/sshd_config` 中 `PermitRootLogin` 改为 `no` 并 `sudo systemctl restart ssh`。

### 1.3 换源加速

#### APT 源（Ubuntu/Debian）

```bash
sudo cp /etc/apt/sources.list /etc/apt/sources.list.bak

# 替换为阿里云镜像
sudo sed -i 's|http://archive.ubuntu.com|https://mirrors.aliyun.com|g' /etc/apt/sources.list
sudo sed -i 's|http://security.ubuntu.com|https://mirrors.aliyun.com|g' /etc/apt/sources.list

sudo apt update
```

#### CentOS/Rocky Linux

```bash
sudo sed -e 's|^mirrorlist=|#mirrorlist=|g' \
         -e 's|^#baseurl=http://mirror.centos.org|baseurl=https://mirrors.aliyun.com|g' \
         -i.bak /etc/yum.repos.d/CentOS-*.repo
sudo dnf makecache
```

---

## 2. 安装 Docker 环境

> **主机只需安装 Docker**，MySQL / Redis / RabbitMQ / Nginx / JDK 全部容器化，不污染主机环境。

### 2.1 安装 Docker Engine

```bash
# 官方脚本一键安装
curl -fsSL https://get.docker.com | sudo bash

# 将当前用户加入 docker 组（免 sudo 运行）
sudo usermod -aG docker $USER

# 启动并设置开机自启
sudo systemctl enable docker
sudo systemctl start docker

# 验证
docker --version
```

> 执行 `usermod -aG docker` 后需**退出 SSH 重新登录**才能免 sudo。

### 2.2 安装 Docker Compose

```bash
# Ubuntu 22.04+ 直接从 apt 安装插件
sudo apt install -y docker-compose-plugin

# 或者手动下载二进制（通用方式）
# sudo curl -SL "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" \
#      -o /usr/local/bin/docker-compose
# sudo chmod +x /usr/local/bin/docker-compose

# 验证
docker compose version
```

### 2.3 配置 Docker 镜像加速

```bash
sudo mkdir -p /etc/docker
sudo tee /etc/docker/daemon.json <<-'EOF'
{
  "registry-mirrors": [
    "https://registry.cn-hangzhou.aliyuncs.com"
  ],
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  }
}
EOF

sudo systemctl daemon-reload
sudo systemctl restart docker
```

---

## 3. 上传项目并配置

### 3.1 项目文件说明

需要上传到服务器的文件（已在项目中创建完毕）：

```text
项目根目录/
├── Dockerfile              # 后端镜像构建文件（多阶段：Maven 编译 + JRE 运行）
├── docker-compose.yml       # 编排 5 个容器：mysql, redis, rabbitmq, app, nginx
├── .env.docker             # 环境变量模板
├── .dockerignore           # Docker 构建排除规则
├── .m2/settings.xml        # Maven 阿里云镜像（加速国内构建）
├── pom.xml                 # Maven 依赖定义
├── src/                    # 后端源码 + SQL 脚本
│   └── main/
│       └── resources/
│           └── sql/
│               ├── schema.sql   # 建库建表（容器首次启动自动执行）
│               └── seed.sql     # 测试种子数据
└── nginx/
    └── conf.d/
        └── errand-api.conf     # Nginx 反向代理站点配置
```

### 3.2 打包上传

**在 Windows 开发机上打包**：

> 根据你使用的终端选择对应的命令——PowerShell 用反引号换行，Git Bash 用反斜杠。

**Git Bash / Linux**：

```bash
cd /f/Campus_errand_system_v1.3/backend-v1.3.2/main-v1.3

tar -czf errand-backend.tar.gz \
  --exclude=target \
  --exclude=logs \
  --exclude=.git \
  --exclude=.idea \
  --exclude=.env \
  --exclude=.env.docker.local \
  Dockerfile docker-compose.yml .env.docker .dockerignore .m2 pom.xml src/ nginx/
```

**PowerShell**：

```powershell
cd F:\Campus_errand_system_v1.3\backend-v1.3.2\main-v1.3

tar -czf errand-backend.tar.gz `
  --exclude=target `
  --exclude=logs `
  --exclude=.git `
  --exclude=.idea `
  --exclude=.env `
  --exclude=.env.docker.local `
  Dockerfile docker-compose.yml .env.docker .dockerignore .m2 pom.xml src/ nginx/
```

**上传并解压到服务器**：

> 如果已在 `~/.ssh/config` 配置了主机别名（如 `JD云服务器`），可直接用别名替代 IP 和端口。

```bash
# 上传（指定端口，scp 用大写 -P）
scp -P 26943 errand-backend.tar.gz radmin87jct2@<服务器IP>:/home/radmin87jct2/

# 或使用 SSH config 别名（端口自动读取）
# scp errand-backend.tar.gz JD云服务器:/home/radmin87jct2/

# SSH 登录服务器
ssh -p 26943 radmin87jct2@<服务器IP>

# 解压到项目目录
mkdir -p /home/radmin87jct2/errand
cd /home/radmin87jct2/errand
tar -xzf ../errand-backend.tar.gz
ls -la
# 确认看到: Dockerfile  docker-compose.yml  .env.docker  .m2/  pom.xml  src/  nginx/
```

### 3.3 环境变量配置

```bash
cd /home/radmin87jct2/errand

# 基于模板创建本地配置
cp .env.docker .env.docker.local

# 编辑配置（推荐 nano，简单直观）
nano .env.docker.local
```

> 如果 `nano` 未安装：`sudo apt install -y nano`
> 熟悉 vim 的用户也可用 `vim .env.docker.local`

`.env.docker.local` 需要修改的内容（其余行不动）：

```ini
# ========== MySQL root 密码（必改，Docker 会用此密码初始化 MySQL）==========
ERRAND_DB_PASSWORD=你的强密码

# ========== RabbitMQ 账号密码（必改，Docker 会用此密码初始化 RabbitMQ）==========
ERRAND_RABBITMQ_USERNAME=errand_mq
ERRAND_RABBITMQ_PASSWORD=你的强密码
ERRAND_RABBITMQ_VHOST=/

# ========== 微信小程序（留空即可，不影响测试）==========
ERRAND_WECHAT_APPID=
ERRAND_WECHAT_SECRET=
```

> nano 操作提示：方向键移动光标 → 改密码 → `Ctrl+O` 回车保存 → `Ctrl+X` 退出。
> 改完后用 `cat .env.docker.local` 确认内容正确。

> **安全提醒**：`.env.docker.local` 包含敏感信息，已通过 `.dockerignore` 和 `.gitignore` 排除，不会被打包或提交到 Git。

---

## 4. Docker 全栈部署

### 4.1 容器网络拓扑

```
┌─────────────────────────────────────────────────────────┐
│                    Docker Bridge Network                │
│                    (errand-net)                         │
│                                                         │
│  ┌──────────┐  ┌──────────┐  ┌──────────────────┐     │
│  │  mysql   │  │  redis   │  │    rabbitmq      │     │
│  │  :3306   │  │  :6379   │  │  :5672 / :15672  │     │
│  └────┬─────┘  └────┬─────┘  └────────┬─────────┘     │
│       │              │                 │                │
│       └──────────────┼─────────────────┘                │
│                      │                                  │
│              ┌───────┴──────┐                           │
│              │     app      │                           │
│              │  (Java JRE)  │                           │
│              │   :9046      │                           │
│              └───────┬──────┘                           │
│                      │                                  │
│              ┌───────┴──────┐                           │
│              │    nginx     │                           │
│              │  :80 / :443  │                           │
│              └───────┬──────┘                           │
│                      │                                  │
└──────────────────────┼──────────────────────────────────┘
                       │
                  ┌────┴────┐
                  │  宿主机  │   仅暴露 80 / 443
                  │  网卡    │
                  └─────────┘
                       │
                  外部请求
```

**核心通信规则**：

| 通信路径 | 访问方式 | 说明 |
| -------- | -------- | ---- |
| app → mysql | `mysql:3306` | Docker 内置 DNS 将服务名解析为容器 IP |
| app → redis | `redis:6379` | 同上 |
| app → rabbitmq | `rabbitmq:5672` | 同上 |
| nginx → app | `app:9046` | 在同一 `errand-net` 内反代 |
| 外部 → nginx | `<服务器IP>:80` | 唯一对外端口 |
| 宿主机 → 数据库 | `127.0.0.1:3306` | 仅本地调试用 |

MySQL / Redis / RabbitMQ 的宿主机端口绑定在 `127.0.0.1`，不会暴露到公网，只有 Nginx 的 80/443 端口对外。

### 4.2 启动服务栈

`up -d` 会自动完成：拉取基础镜像 → 构建后端镜像 → 按序启动所有容器。首次执行约 5-15 分钟（取决于网络），后续重启秒级。

```bash
cd /home/radmin87jct2/errand
docker compose -f docker-compose.yml --env-file .env.docker.local up -d
```

启动顺序（由 `depends_on` + `healthcheck` 保证）：

```
1. 拉取 mysql / redis / rabbitmq / nginx 镜像（首次）
2. 构建 app 镜像（首次，Maven 编译约 5-10 分钟）
3. mysql      容器启动 → 等待 healthy（约 40s，首次建库建表）
4. redis      容器启动 → 等待 healthy（约 5s）
5. rabbitmq   容器启动 → 等待 healthy（约 30s）
     ↓  三者全部 healthy 后
6. app        容器启动 → Spring Boot 初始化（约 15s）
     ↓
7. nginx      容器启动（几乎瞬间）
```

> 如果只想单独重新构建 app（代码更新后）：`docker compose build app && docker compose up -d app`

### 4.3 查看状态与日志

```bash
# 查看全部容器运行状态（5 个都应为 Up / healthy）
docker compose ps

# 查看后端启动日志
docker compose logs app --tail=20

# 实时跟踪所有日志
docker compose logs -f
```

看到以下日志表示后端启动成功：

```
[errand-app] Started App in 12.345 seconds (JVM running for 13.678)
```

**查看内存使用情况**：

```bash
# 查看各容器实时内存占用
docker stats --format "table {{.Name}}\t{{.MemUsage}}\t{{.MemPerc}}"
```

2核4G 服务器上预期输出（含内存限制 docker-compose.yml 已预设）：

```
NAME               MEM USAGE / LIMIT     MEM %
errand-mysql       300MiB / 512MiB       58%
errand-redis       80MiB / 192MiB        41%
errand-rabbitmq    250MiB / 512MiB       48%
errand-app         400MiB / 768MiB       52%
errand-nginx       15MiB / 64MiB         23%
```

---

### 4.4 彻底清除（出问题时从头再来）

```bash
cd /home/radmin87jct2/errand

# 停止并删除所有容器 + 网络
docker compose -f docker-compose.yml --env-file .env.docker.local down

# 如果要彻底删除所有数据（数据库、Redis、RabbitMQ 数据全部清除），追加 -v 删除数据卷：
docker compose -f docker-compose.yml --env-file .env.docker.local down -v

# 确认已全部清除
docker compose ps          # 应无任何输出
docker volume ls | grep errand   # 删除卷后应无输出

# 查看残留镜像（可选删除）
docker images | grep -E 'campus-errand|mysql|redis|rabbitmq|nginx'

# 彻底清理所有项目镜像和构建缓存
docker compose down -v --rmi all
docker builder prune -a -f
```

> **注意**：`down -v` 会删除数据库所有数据，只在确定要重来时使用。日常重启用 `docker compose restart` 即可。

### 4.5 验证服务状态

```bash
# 查看所有容器（5 个都应 Up 或 healthy）
docker compose ps
```

期望输出：

```
NAME               STATUS                    PORTS
errand-mysql       Up (healthy)             127.0.0.1:3306->3306/tcp
errand-redis       Up (healthy)             127.0.0.1:6379->6379/tcp
errand-rabbitmq    Up (healthy)             127.0.0.1:5672->5672/tcp, 127.0.0.1:15672->15672/tcp
errand-app         Up (healthy)             9046/tcp
errand-nginx       Up                       0.0.0.0:80->80/tcp, 0.0.0.0:443->443/tcp
```

**快速验证各组件**：

```bash
# MySQL（从宿主机）
docker exec errand-mysql mysql -u root -p -e "SHOW TABLES FROM nblg_apply;"
# 应列出 7 张表

# Redis
docker exec errand-redis redis-cli ping
# 应返回 PONG

# RabbitMQ 管理界面
curl -u errand_mq:<密码> http://127.0.0.1:15672/api/overview
# 应返回 JSON 概览信息

# 后端 API（通过 Nginx）
curl http://localhost/api/v1/tasks/open
# 应返回 JSON（可能空数组）
```

> **云服务器安全组**：从外部浏览器访问必须放行 80 端口。登录云厂商控制台 → 安全组 → 添加入方向规则：**TCP 80，源 0.0.0.0/0**。放行后浏览器打开 `http://<服务器IP>/swagger-ui/index.html` 应显示 Swagger 文档页。

---

## 5. Nginx 反向代理与 HTTPS

Nginx 已运行在 Docker 中，配置文件位于 `nginx/conf.d/errand-api.conf`，通过 volume 挂载到容器。

### 5.1 HTTP 模式验证

初始配置使用 HTTP 模式（80 端口直接代理到后端），先验证可用：

```bash
# 通过 Nginx 访问 API
curl http://<服务器IP>/api/v1/tasks/open

# 访问 Swagger 文档
# 浏览器打开: http://<服务器IP>/swagger-ui/index.html
```

### 5.2 配置域名

编辑 Nginx 配置文件，将 `server_name` 改为你的域名：

```bash
cd /home/radmin87jct2/errand
vim nginx/conf.d/errand-api.conf
```

```nginx
# 找到 server_name 行，修改为你的域名
server_name api.your-domain.com;
```

重载 Nginx：

```bash
docker compose exec nginx nginx -s reload
```

确认域名 DNS 已解析到服务器 IP，然后浏览器访问 `http://api.your-domain.com/swagger-ui/index.html`。

### 5.3 启用 HTTPS（Let's Encrypt）

#### 第一步：获取证书

先确保 `server_name` 已配置为正确域名，并且域名 DNS 已指向服务器。

```bash
# 修改 nginx config，确保 HTTP 的 80 端口保留 certbot 验证路径
# （初始配置已包含 /.well-known/acme-challenge/ 的 location 块，无需改动）

# 运行 certbot 获取证书
docker compose run --rm certbot certonly \
  --webroot \
  --webroot-path=/var/www/certbot \
  -d api.your-domain.com \
  --email your-email@example.com \
  --agree-tos \
  --no-eff-email

# 证书保存在 ./nginx/ssl/live/api.your-domain.com/
```

#### 第二步：启用 HTTPS 站点

编辑 `nginx/conf.d/errand-api.conf`，做以下修改：

1. 注释掉 HTTP server 块中的 `proxy_pass`（保留 certbot 验证路径）。
2. 取消 HTTPS server 块的注释。
3. 将 `your-domain.com` 替换为实际域名。

```bash
vim nginx/conf.d/errand-api.conf
```

修改后的关键结构：

```nginx
# HTTP server — 仅保留重定向和 certbot 验证
server {
    listen 80;
    server_name api.your-domain.com;

    location /.well-known/acme-challenge/ {
        root /var/www/certbot;
    }

    location / {
        return 301 https://$host$request_uri;   # 强制 HTTPS
    }
}

# HTTPS server — 取消注释并修改域名
server {
    listen 443 ssl http2;
    server_name api.your-domain.com;

    ssl_certificate     /etc/nginx/ssl/live/api.your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/nginx/ssl/live/api.your-domain.com/privkey.pem;
    # ... 其余保持不变
}
```

重载 Nginx：

```bash
docker compose exec nginx nginx -t           # 检查语法
docker compose exec nginx nginx -s reload    # 重载
```

#### 第三步：配置证书自动续期

```bash
# 添加 crontab 定时任务（每月 1 号凌晨 3 点续期）
crontab -e
```

```crontab
0 3 1 * * cd /home/radmin87jct2/errand && docker compose run --rm certbot renew && docker compose exec nginx nginx -s reload >> /var/log/certbot-renew.log 2>&1
```

---

## 6. 验证部署

### 6.1 基础功能测试

```bash
# 1. 注册用户
curl -X POST http://<服务器IP>/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "account": "testuser01",
    "password": "Test@1234",
    "role": "STUDENT"
  }'

# 2. 登录获取 Token
curl -X POST http://<服务器IP>/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "account": "testuser01",
    "password": "Test@1234"
  }'

# 返回示例:
# {
#   "code": 200,
#   "message": "success",
#   "data": {
#     "accessToken": "eyJ...",
#     "refreshToken": "eyJ...",
#     "role": "STUDENT"
#   }
# }

# 3. 使用 Token 查询开放任务
curl http://<服务器IP>/api/v1/tasks/open \
  -H "Authorization: Bearer <accessToken>"

# 4. Swagger 文档
# 浏览器打开: http://<服务器IP>/swagger-ui/index.html
```

### 6.2 RabbitMQ 自检

```bash
# 确认应用自动创建了 Exchange 和 Queue
docker exec errand-rabbitmq rabbitmqctl list_exchanges | grep errand
# 应看到: errand.event.exchange  direct

docker exec errand-rabbitmq rabbitmqctl list_queues | grep errand
# 应看到: errand.task.timeout.delay.queue
#         errand.task.timeout.exec.queue
```

---

## 7. 日常运维

> 以下命令如未特殊说明，均在 `/home/radmin87jct2/errand` 目录下执行。

### 7.1 服务管理

```bash
cd /home/radmin87jct2/errand

# ---- 启动 ----
docker compose -f docker-compose.yml --env-file .env.docker.local up -d    # 启动全部（-d 后台运行）

# ---- 停止 ----
docker compose stop                                                         # 停止全部（保留容器，下次 start 可恢复）
docker compose down                                                         # 停止并删除容器（保留数据卷）
docker compose down -v                                                      # 彻底清除容器+网络+数据卷（数据库数据全部删除！）

# ---- 重启 ----
docker compose restart app                                                  # 仅重启后端
docker compose restart nginx                                                # 仅重载 Nginx
docker compose restart mysql                                                # 仅重启数据库

# ---- 查看状态 ----
docker compose ps                                                           # 所有容器运行状态（healthy / Up）
docker stats --format "table {{.Name}}\t{{.MemUsage}}\t{{.MemPerc}}"       # 实时内存占用
```

### 7.2 彻底清除（出问题时从头再来）

```bash
cd /home/radmin87jct2/errand

# 停止所有容器
docker compose -f docker-compose.yml --env-file .env.docker.local down

# 删除所有数据卷（数据库、Redis、RabbitMQ 数据全部清除）
docker compose -f docker-compose.yml --env-file .env.docker.local down -v

# 确认清除完毕（以下命令均无输出即为干净）
docker compose ps                    # 应无容器运行
docker volume ls | grep errand       # 应无项目相关数据卷
docker network ls | grep errand      # 应无项目网络

# 彻底删除镜像和构建缓存（确保下次从头构建）
docker compose down -v --rmi all
docker builder prune -a -f

# 验证主机 Docker 资源占用
docker system df
```

> 日常重启用 `restart`，出问题才 `down -v`。数据卷一旦删除，数据库所有记录都会丢失。

### 7.3 日志查看

```bash
# 所有服务实时日志
docker compose logs -f

# 只看后端
docker compose logs -f app --tail=100

# 只看 Nginx
docker compose logs -f nginx

# 查看错误日志
docker compose logs app | grep -i error

# Nginx 访问日志（持久化在 nginx-logs 卷中）
docker run --rm -v errand_nginx-logs:/logs alpine cat /logs/access.log
```

### 7.4 数据备份

```bash
# MySQL 备份
docker exec errand-mysql mysqldump -u root -p nblg_apply \
  > backup-$(date +%Y%m%d-%H%M).sql

# Redis 备份（AOF 已开启，直接备份数据卷）
docker run --rm -v errand_redis-data:/data -v $(pwd):/backup alpine \
  cp /data/appendonly.aof /backup/redis-backup-$(date +%Y%m%d).aof

# 定时备份（添加到 crontab）
crontab -e
# 每天凌晨 2 点备份数据库
# 0 2 * * * docker exec errand-mysql mysqldump -u root -p'密码' nblg_apply > /home/radmin87jct2/backups/errand-$(date +\%Y\%m\%d).sql

# 只保留最近 7 天的备份
# 0 2 * * * find /home/radmin87jct2/backups/ -name 'errand-*.sql' -mtime +7 -delete
```

### 7.5 更新部署

代码更新后重新部署后端：

```bash
# 1. 在开发机打包新代码并上传
# （同 3.2 节步骤）

# 2. SSH 登录服务器，解压覆盖
cd /home/radmin87jct2/errand
tar -xzf ../errand-backend.tar.gz

# 3. 重新构建并启动（nginx 会短暂断开）
docker compose build app
docker compose up -d app

# 4. 查看启动日志确认无报错
docker compose logs -f app --tail=50

# 5. 如果仅修改 Nginx 配置
vim nginx/conf.d/errand-api.conf
docker compose exec nginx nginx -t && docker compose exec nginx nginx -s reload
```

---

## 8. 故障排查

### Q1: 容器 `app` 启动后立即退出

```bash
docker compose logs app --tail=100
```

常见原因：

| 日志关键词 | 原因 | 解决 |
| ---------- | ---- | ---- |
| `CommunicationsException` | MySQL 未就绪或密码错误 | 等 MySQL healthy 后再试；检查 `ERRAND_DB_PASSWORD` |
| `Unable to connect to Redis` | Redis 未就绪 | `docker compose ps redis` 确认状态 |
| `Connection refused: rabbitmq` | RabbitMQ 未就绪 | 等 RabbitMQ healthy 后再试 |
| `Access denied for user` | 数据库密码不匹配 | 检查 `.env.docker.local` 与 docker-compose 中密码一致 |

### Q2: 数据库表未自动创建

MySQL 容器的 `docker-entrypoint-initdb.d` 脚本仅在**数据目录首次初始化**时执行。如果之前已启动过 MySQL 容器：

```bash
# 手动导入
docker exec -i errand-mysql mysql -u root -p nblg_apply < src/main/resources/sql/schema.sql

# 或彻底重置数据库（会丢失所有数据）
docker compose down
docker volume rm errand_mysql-data
docker compose up -d mysql
```

### Q3: Nginx 返回 502 Bad Gateway

```bash
# 确认 app 容器在运行
docker compose ps app

# 确认 Nginx 能连通 app（从 nginx 容器内测试）
docker exec errand-nginx wget -qO- http://app:9046/api/v1/tasks/open

# 检查 Nginx 配置中 upstream 地址是否正确
# 应为 http://app:9046（Docker 服务名，非 IP）
```

### Q4: Docker 构建时 Maven 下载很慢

确认 `.m2/settings.xml` 存在且 Dockerfile 中有对应 COPY 指令：

```bash
ls -la .m2/settings.xml     # 应存在
grep settings.xml Dockerfile  # 应有 COPY .m2/settings.xml 行
```

如果仍然慢，可能是首次下载，耐心等待即可。后续构建会使用 Docker 缓存。

### Q5: 端口被占用

```bash
# 查看占用端口的进程
sudo ss -tlnp | grep -E '80|443|3306|6379|5672|9046'

# 如果是宿主机自带的服务，停止它
# 例如宿主机自带的 MySQL：
sudo systemctl stop mysql && sudo systemctl disable mysql

# 如果必须修改端口，编辑 docker-compose.yml 的 ports 映射
# 例如将 "80:80" 改为 "8080:80"
```

### Q6: SSL 证书续期失败

```bash
# 手动测试续期
docker compose run --rm certbot renew --dry-run

# 常见原因：域名 DNS 变更、80 端口无法访问
# 确保证书获取时使用的域名仍解析到当前服务器
# 确认 nginx 容器在运行且 80 端口可访问
```

---

## 附录 A：快速部署清单

| 步骤 | 预计耗时 | 关键命令 |
| ---- | -------- | -------- |
| SSH 安装与加固 | 3 min | `apt install openssh-server` |
| 创建管理员用户 | 2 min | `adduser radmin87jct2` |
| 换源 | 1 min | `sed` 替换 sources.list |
| 安装 Docker | 3 min | `curl get.docker.com \| bash` |
| 上传项目 | 2 min | `scp` + `tar -xzf` |
| 配置环境变量 | 1 min | `vim .env.docker.local` |
| 构建镜像 | 5-10 min | `docker compose build app` |
| 启动服务 | 2 min | `docker compose up -d` |
| 配置 HTTPS | 5 min | certbot + nginx reload |
| **总计** | **约 25-35 分钟** | |

## 附录 B：关键文件路径

| 服务器路径 | 说明 |
| ---------- | ---- |
| `/home/radmin87jct2/errand/` | 项目根目录 |
| `/home/radmin87jct2/errand/.env.docker.local` | 环境变量（敏感，勿提交） |
| `/home/radmin87jct2/errand/nginx/conf.d/errand-api.conf` | Nginx 站点配置 |
| `/home/radmin87jct2/errand/nginx/ssl/` | SSL 证书（certbot 自动生成） |
| `/home/radmin87jct2/backups/` | 数据库备份目录（需手动创建） |
| `/var/lib/docker/volumes/errand_mysql-data/` | MySQL 数据卷 |
| `/var/lib/docker/volumes/errand_redis-data/` | Redis AOF 持久化文件 |
