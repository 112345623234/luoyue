# 校园跑腿系统 - 前端
> uni-app + Vue 3 跨平台应用 | 版本：**v1.3.2** | 最后更新：2026-05-07

## 1. 技术栈

| 组件 | 版本 | 用途 |
|------|------|------|
| uni-app | 3.0 | 跨平台框架 |
| Vue | 3.4 | UI 框架 |
| Pinia | 2.2 | 状态管理 |
| Vite | 5.2 | 构建工具 |
| TDesign uniapp | 0.8.0 | UI 组件库 |
| Tailwind CSS | 3.4 | 原子化样式 |
| TypeScript | 5.x | 类型系统 |
| pnpm | 10.x | 包管理器 |

## 2. 版本更新记录

### v1.3.2（2026-05-07）
1. **配置精简**：从 5 个 env 文件精简到 3 个（`.env.development` + `.env.production` + `.env.example`），删除 `.env`、`.env.staging`。后续新增 `.env.remote`（公网联调）和 `.env.lan`（内网联调），当前共 4 个模式文件
2. **构建修复**：`.env.production` 改为绝对 URL，解决小程序构建时 API 地址为空导致 timeout
3. **错误诊断增强**：`http.js` 请求失败时保留原始错误信息，小程序空 URL 时 Console 输出警告
4. **文档同步**：DEPLOYMENT.md、README 更新构建命令和配置说明

### v1.3.1（2026-05-05）
1. **API前缀统一**：修复 9 个页面中 `/v1/` → `/api/v1/` 的路径错误，消除 404
2. **硬编码配置消除**：API基地址、Vite端口改为环境变量驱动
3. **跨平台条件编译补全**：`safe-area`、`cursor`/`transition`、SVG样式覆盖 H5 + APP-PLUS
4. **导航竞态修复**：`reLaunch` + `setTimeout` 模式改为直接 `reLaunch`，消除小程序端间歇失败
5. **终端检测增强**：`resolveTerminal()` 替代硬编码 `'H5'` 默认值
6. **多环境配置**：新增 `.env.development` / `.env.staging` / `.env.production`（后续迭代为 4 个模式文件：development/lan/remote/production）
7. **构建脚本**：新增 `scripts/build.js`（统一构建）、`scripts/sync-version.js`（版本同步）
8. **常量集中管理**：新增 `src/constants.ts`（错误码/角色/路由）、`src/config/index.ts`（配置读取）

### v1.3.0
1. 修复**登录接口拦截误判**问题，放行登录请求，解决登录后自动跳转登录页的BUG
2. 修复**首页接口异常弹窗**问题，统一响应格式校验规则，消除无意义报错
3. 完善HTTP请求工具，优化登录过期/权限校验逻辑
4. 适配后端统一响应格式，任务列表数据正常渲染
5. 统一系统账号密码规范，支持多角色登录

## 3. 目录结构

```
src/
├── main.ts                   # 应用入口
├── App.vue                   # 根组件
├── pages.json                # 路由 + TabBar 配置
├── manifest.json             # 多平台配置
├── uni.scss                  # 全局样式
├── theme.json                # 主题配置
├── pages/
│   ├── auth/
│   │   ├── login.vue         # 登录
│   │   └── register.vue      # 注册
│   ├── home/
│   │   └── home.vue          # 任务大厅（搜索 + 分页）
│   ├── task/
│   │   ├── detail.vue        # 任务详情 + 抢单/完成
│   │   └── edit.vue          # 编辑任务
│   ├── student/
│   │   ├── apply.vue         # 跑手申请
│   │   ├── publish.vue       # 发布任务
│   │   └── runner-application.vue  # 申请状态 + 刷新权限
│   ├── mine/
│   │   ├── mine.vue          # 个人中心（功能导航入口）
│   │   ├── my-orders.vue     # 我的订单
│   │   └── change-password.vue
│   └── admin/
│       ├── runner-applications.vue  # 管理员审批跑手申请
│       └── user-management.vue      # 管理员用户管理
├── stores/
│   └── useUserStore.ts       # Pinia 状态（token/user/role）
├── utils/
│   └── http.js               # HTTP 客户端（Bearer注入/幂等键/401处理）
├── config/
│   └── index.ts              # 集中配置（环境变量读取）
├── constants.ts              # 业务常量（错误码/角色/路由）
└── styles/
    ├── design-system.scss    # 设计系统变量
    └── STYLE-GUIDE.md       # 样式规范
```

## 4. 页面清单（13 个）

| 页面 | 路由 | 说明 |
|------|------|------|
| 登录 | pages/auth/login | 含返回按钮，支持多角色登录 |
| 注册 | pages/auth/register | 含返回按钮 |
| 任务大厅 | pages/home/home | 首页Tab，搜索+分页（10条/页），公开可访问 |
| 任务详情 | pages/task/detail | 查看详情、抢单、完成、编辑 |
| 编辑任务 | pages/task/edit | 编辑未完成任务（发布者/管理员） |
| 发布任务 | pages/student/publish | 学生/跑手可发布 |
| 跑手申请 | pages/student/apply | 学生提交申请 |
| 申请状态 | pages/student/runner-application | 查看审批状态，通过后可刷新权限 |
| 个人中心 | pages/mine/mine | 我的Tab，功能导航入口 |
| 我的订单 | pages/mine/my-orders | 按角色动态展示筛选：全部/已发布/已取消/已接取/可接取/已完成 |
| 修改密码 | pages/mine/change-password | 修改登录密码 |
| 跑手审核 | pages/admin/runner-applications | 管理员搜索审核申请 |
| 用户管理 | pages/admin/user-management | 管理员搜索/降级/删除用户 |

## 5. 角色与功能入口

| 角色 | 个人中心（我的）可见功能 |
|------|------------------------|
| 未登录 | 去登录 |
| STUDENT | 跑手申请、我的申请、我的订单、修改密码 |
| RUNNER | 我的申请、我的订单、接取的订单、修改密码 |
| ADMIN | 跑手审核、用户管理、订单管理、修改密码 |

## 6. 系统登录账号（统一密码）
所有账号**密码统一**：`Password1`（区分大小写）
- 超级管理员：`superadmin`
- 管理员：`admin01`/`admin02`
- 普通学生：`student01`~`student09`
- 跑手：`runner01`~`runner04`

## 7. 启动与构建

### 环境配置

| 模式 | --mode 值 | env 文件 | VITE_API_URL |
|------|----------|---------|-------------|
| 本地开发 | `development`（默认） | `.env.development` | `http://localhost:9046` |
| 内网联调 | `lan` | `.env.lan` | `http://<LAN_IP>:9046` |
| 公网联调 | `remote` | `.env.remote` | `http://117.72.32.28` |
| 生产构建 | `production`（默认） | `.env.production` | `http://117.72.32.28` |

> `.env.example` 为模板参考文件。通过 `--mode` 参数选择模式，无需手动删除文件切换。

关键环境变量：
```bash
VITE_API_URL = http://localhost:9046      # API 基地址
VITE_PROXY_TARGET = http://117.72.32.28   # 可选：H5 开发代理目标（后端已配置 CORS，通常不需要）
VITE_BASE = /Campus_errand_system/        # H5 部署路径前缀
VITE_PORT = 8800                          # Vite 开发服务器端口
VITE_MP_APPID = wxb3d842a4a7e3440d       # 微信小程序 AppID
```

### 安装依赖
```bash
pnpm install                     # 自动执行 sync-version + weapp-tw patch
```

### H5 开发模式
```bash
pnpm dev:h5                      # 使用 .env.development（localhost:9046）
```
开发服务器：`http://localhost:8800`

### H5 生产构建
```bash
# 使用 .env.production 中的绝对 URL
pnpm build:h5

# 同源根路径部署（Nginx 反向代理，VITE_API_URL 留空）
VITE_API_URL= pnpm build:h5

# 路径前缀部署（如 /Campus_errand_system/）
# PowerShell: $env:VITE_API_URL=''; $env:VITE_BASE='/Campus_errand_system/'; pnpm build:h5
# Git Bash:   VITE_API_URL= VITE_BASE=/Campus_errand_system/ pnpm build:h5
```
输出目录：`dist/build/h5`

### 小程序开发
```bash
pnpm dev:mp-weixin               # 微信小程序（使用 .env.development）
pnpm dev:mp-alipay               # 支付宝小程序
```

### 小程序生产构建
```bash
pnpm build:mp-weixin             # 使用 .env.production 中的绝对 URL
# Staging 内网联调
VITE_API_URL=http://10.89.64.250:9046 pnpm build:mp-weixin
```

### 统一构建脚本
```bash
node scripts/build.js --target h5 --mode production
node scripts/build.js --target mp-weixin --mode production
pnpm build:all                   # 全平台构建
```

### 版本同步
```bash
node scripts/sync-version.js    # package.json → manifest.json
```

## 8. 接口约定
- 统一基地址：`import.meta.env.VITE_API_URL` + `/api/v1/...`
- Bearer Token 认证：`Authorization: Bearer <token>`
- POST 写接口自动携带 `Idempotency-Key`（UUID v4）
- 统一响应格式：`{ code: 0, message: "OK", data: ..., requestId: "...", timestamp: "..." }`
- 错误码/角色/路由集中管理于 `src/constants.ts`
- `40101` 自动清除token并跳转登录页，登录接口豁免权限校验

## 9. 多平台适配
- 条件编译覆盖 `H5 || APP-PLUS`（safe-area、cursor、transition、SVG）
- 小程序专属 `#ifdef MP-WEIXIN` 背景样式
- Tailwind `hover:` / `cursor-` 由 `weapp-tailwindcss` 插件自动转换
- 无 `localStorage` / `fetch` / `window` 等浏览器专有 API
- 全部使用 `uni.*` API（Storage、Request、Navigation）
- TDesign 组件统一使用 `@tdesign/uniapp` easycom 映射
- 平台检测统一由 `platform.ts` → `resolveTerminal()` 处理

## 10. 新增文件清单（v1.3.1）
| 文件 | 用途 |
|------|------|
| `src/constants.ts` | 集中管理错误码、角色、终端、路由常量 |
| `src/config/index.ts` | 环境变量统一读取入口 |
| `scripts/build.js` | 多平台统一构建脚本 |
| `scripts/sync-version.js` | package.json → manifest.json 版本同步 |
| `.env.example` | 环境变量模板（提交至仓库） |
| `.env.development` | 开发环境配置 |
| `.env.production` | 生产环境配置 |

> 当前版本有 4 个模式 env 文件：`.env.development`（本地）、`.env.lan`（内网）、`.env.remote`（公网）、`.env.production`（生产）。通过 `--mode` 参数选择，无需手动切换文件。