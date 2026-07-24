# 校园跑腿系统 API 文档

**最后更新**：2026-05-07  
**版本**：1.3.2  
**调用端**：前端应用（H5/APP/微信小程序）

---

## 1. 基础信息

### 1.1 接口基础

- **Base URL（本地）**：http://localhost:9046/api/v1
- **Base URL（服务器）**：http://117.72.32.28/api/v1
- **认证方式**：Authorization: Bearer **\<token\>**
- **内容类型**：application/json

### 1.2 公共请求头

| 头 | 说明 | 必需 |
|---|---|---|
| `Authorization` | Bearer token，用于身份认证 | POST/GET（除认证接口外） |
| `Idempotency-Key` | 幂等键，防止重复提交（UUID 或任意唯一值） | POST 写接口 |
| `X-Request-Id` | 请求追踪 ID | 可选 |

### 1.3 统一返回结构

所有响应均使用以下格式：

```json
{
  "code": 0,
  "message": "OK",
  "data": {},
  "requestId": "xxxxxxxx",
  "timestamp": "2026-04-15T10:00:00+08:00"
}
```

| 字段 | 类型 | 说明 |
|---|---|---|
| code | int | 业务码（0 表示成功，其他见错误码表） |
| message | string | 人类可读的错误或成功消息 |
| data | object | 业务数据，根据接口不同而不同 |
| requestId | string | 请求追踪 ID，便于查问题 |
| timestamp | string | 服务器当前时间 |

---

## 2. 错误码表

| code | HTTP | 含义 | 原因 |
|---|---|---|---|
| 0 | 200 | 成功 | 请求成功 |
| 40001 | 400 | 参数错误 | 请求参数不符合规范 |
| 40101 | 401 | 未授权 | 缺少或过期 token |
| 40102 | 401 | 凭证错误 | 账号或密码错误 |
| 40103 | 401 | 账号已存在 | 注册时账号重复 |
| 40301 | 403 | 禁止访问 | 权限不足或无权操作该资源 |
| 40302 | 403 | 账号已禁用 | 登录时账号状态为禁用 |
| 40303 | 403 | 跑手未审批通过 | 跑手抢单前未通过审批 |
| 40401 | 404 | 资源不存在 | 查询的资源不存在 |
| 40402 | 404 | 管理员不存在 | super-admin 操作的 admin 不存在 |
| 40910 | 409 | 任务不可操作 | 任务不处于可抢状态（如已完成、已被抢等） |
| 40911 | 409 | 任务已被抢 | 并发下已被其他跑手抢走 |
| 40912 | 409 | 重复请求 | 幂等键冲突，说明最近已有相同请求 |
| 40913 | 409 | 抢单锁获取失败 | 分布式锁竞争失败，建议短重试 |
| 40914 | 409 | 跑手申请待审核 | 跑手申请状态为 PENDING，不可重复提交 |
| 40915 | 409 | 跑手已审批通过 | 跑手已通过审批，无需重复申请 |
| 40916 | 409 | 管理员账号已存在 | super-admin 创建 admin 时账号重复 |
| 42901 | 429 | 请求过于频繁 | 触发限流（默认 60 秒内登录/注册/关键写接口 ≤10 次） |
| 50000 | 500 | 系统异常 | 后端异常，请联系技术支持 |

---

## 3. 认证接口

### 3.1 用户注册

**请求**

```
POST /auth/register
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| account | string | 是 | 账号，长度 4-32 |
| password | string | 是 | 密码，最少 8 字符，含大小写字母 + 数字 |
| role | string | 是 | 角色：STUDENT / RUNNER |
| terminal | string | 是 | 终端：H5 / APP |

**请求示例**

```json
{
  "account": "student001",
  "password": "Password1",
  "role": "STUDENT",
  "terminal": "H5"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresAt": "2026-04-15T22:00:00+08:00",
    "userId": "10001",
    "role": "STUDENT",
    "terminal": "H5"
  }
}
```

**限流**：60 秒内最多 10 次（同 IP）

**测试用例**

```powershell
$body = @{
    account = "teststu_$(Get-Random)"
    password = "Password1"
    role = "STUDENT"
    terminal = "H5"
} | ConvertTo-Json

$resp = Invoke-RestMethod -Uri "http://localhost:9046/api/v1/auth/register" `
    -Method Post -ContentType "application/json" -Body $body
Write-Output "Student register: $($resp.code)"
```

---

### 3.2 用户登录

**请求**

```
POST /auth/login
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| account | string | 是 | 已注册账号 |
| password | string | 是 | 账号密码 |
| terminal | string | 是 | 终端：H5 / APP |

**请求示例**

```json
{
  "account": "student001",
  "password": "Password1",
  "terminal": "H5"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresAt": "2026-04-15T22:00:00+08:00",
    "userId": "10001",
    "role": "STUDENT",
    "terminal": "H5"
  }
}
```

**限流**：60 秒内最多 10 次（同 IP）

**说明**
- /auth/mock-login 已下线

---

### 3.3 Token 刷新

**请求**

```
POST /auth/refresh
X-Refresh-Token: <refresh_token>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| X-Refresh-Token | string（header） | 是 | 刷新令牌，从登录或之前刷新响应中获取 |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "token": "新的token字符串",
    "tokenType": "Bearer",
    "expiresAt": "2026-04-16T10:00:00+08:00",
    "userId": "10001",
    "role": "STUDENT",
    "terminal": "H5",
    "refreshToken": "新的refreshToken字符串"
  }
}
```

**常见失败**

| code | 原因 | 处理 |
|---|---|---|
| 40101 | 刷新令牌无效或已过期 | 重新登录获取新 token |

**说明**
- refresh_token 是一次性使用，使用后自动过期
- 新返回的 token 和 refresh_token 应保存在客户端
- token 有效期为 12 小时，refresh_token 有效期为 72 小时
- refresh_token 过期后需重新登录

**测试用例**

```powershell
$refreshToken = "从login响应中获取的refresh_token"
$headers = @{ "X-Refresh-Token" = $refreshToken }

$resp = Invoke-RestMethod -Uri "http://localhost:9046/api/v1/auth/refresh" `
    -Method Post -Headers $headers -ContentType "application/json"
if ($resp.code -eq 0) { 
    Write-Output "Refresh success: $($resp.data.token.Substring(0, 10))..."
    $newToken = $resp.data.token
    $newRefreshToken = $resp.data.refreshToken
}
```

---

### 3.4 登出

**请求**

```
POST /auth/logout
Authorization: Bearer <token>
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**常见失败**

| code | 原因 | 处理 |
|---|---|---|
| 40101 | 授权令牌无效或已过期 | 重新登录 |
| 40101 | 授权令牌格式错误 | 检查 Authorization 头格式 |

**说明**
- 登出后，当前 token 立即失效，不可再使用
- 登出不影响其他终端的 token
- 同一用户的多个 token 可独立登出

**权限**：所有已认证用户

**幂等性**：是（已登出的 token 再次登出返回 40101，视为幂等无误）

**测试用例**

```powershell
$token = "从login响应中获取的token"
$headers = @{ Authorization = "Bearer $token" }

$resp = Invoke-RestMethod -Uri "http://localhost:9046/api/v1/auth/logout" `
    -Method Post -Headers $headers -ContentType "application/json"
if ($resp.code -eq 0) { Write-Output "Logout success" }

# 登出后再次使用该 token 应失败
$resp2 = Invoke-RestMethod -Uri "http://localhost:9046/api/v1/tasks/open?pageNo=1" `
    -Method Get -Headers $headers -ErrorAction SilentlyContinue
if ($resp2.code -eq 40101) { Write-Output "Token revoked as expected" }
```

---

### 3.5 修改密码

**请求**

```
POST /auth/change-password
Authorization: Bearer <token>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---:|---|---|
| oldPassword | string | 是 | 旧密码 |
| newPassword | string | 是 | 新密码（遵循密码策略） |

**请求示例**

```json
{
  "oldPassword": "Password1",
  "newPassword": "NewPassw0rd"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**常见失败**

| code | 原因 | 处理 |
|---|---|---|
| 40101 | 用户未认证或 token 无效 | 重新登录 |
| 40101 | 旧密码错误 | 提示用户旧密码错误 |
| 40001 | 新密码不符合策略 | 提示密码规则 |

**权限**：所有已认证用户


## 4. 任务接口

### 4.1 发布任务

**请求**

```
POST /tasks
Authorization: Bearer <token>
Idempotency-Key: <uuid>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| title | string | 是 | 任务标题 |
| description | string | 是 | 任务描述 |
| pickupAddress | string | 是 | 上门地址 |
| deliveryAddress | string | 是 | 送达地址 |
| pickupLatitude | number | 是 | 上门纬度 |
| pickupLongitude | number | 是 | 上门经度 |
| deliveryLatitude | number | 是 | 送达纬度 |
| deliveryLongitude | number | 是 | 送达经度 |
| rewardAmountFen | long | 是 | 奖励金额（分，1 元 = 100 分） |
| acceptTimeoutMinutes | int | 是 | 接单超时（分钟） |
| expectFinishAt | string | 是 | 预期完成时间（ISO 8601） |

**请求示例**

```json
{
  "title": "代取图书",
  "description": "图书馆北门取书",
  "pickupAddress": "图书馆北门",
  "deliveryAddress": "宿舍A栋302",
  "pickupLatitude": 22.542,
  "pickupLongitude": 114.057,
  "deliveryLatitude": 22.544,
  "deliveryLongitude": 114.059,
  "rewardAmountFen": 500,
  "acceptTimeoutMinutes": 30,
  "expectFinishAt": "2026-04-15T18:30:00"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "taskId": 100001,
    "title": "代取图书",
    "status": "NEW",
    "publisherId": 10001,
    "createdAt": "2026-04-15T10:00:00+08:00"
  }
}
```

**权限**：STUDENT 或 RUNNER 角色可调用

**幂等性**：是（同 Idempotency-Key 一小时内不重复执行）

**限流**：关键写接口，触发限流返回 42901

**测试用例**

```powershell
$token = "your_student_token"
$headers = @{ Authorization = "Bearer $token"; "Idempotency-Key" = [guid]::NewGuid() }
$body = @{
    title = "test_task"
    description = "test"
    pickupAddress = "loc1"
    deliveryAddress = "loc2"
    pickupLatitude = 22.0
    pickupLongitude = 114.0
    deliveryLatitude = 22.1
    deliveryLongitude = 114.1
    rewardAmountFen = 500
    acceptTimeoutMinutes = 30
    expectFinishAt = (Get-Date).AddHours(1).ToString("O")
} | ConvertTo-Json

$resp = Invoke-RestMethod -Uri "http://localhost:9046/api/v1/tasks" `
    -Method Post -Headers $headers -Body $body -ContentType "application/json"
Write-Output "Task created: $($resp.data.taskId)"
```

---

### 4.2 接单大厅（获取可抢任务列表）

**请求**

```
GET /tasks/open?pageNo=1&pageSize=20&keyword=图书&runnerLatitude=22.5&runnerLongitude=114.0
```

**查询参数**

| 参数 | 类型 | 必需 | 说明 |
|---|---|---|---|
| pageNo | int | 否 | 页码（默认 1） |
| pageSize | int | 否 | 每页条数（默认 20，最大 100） |
| keyword | string | 否 | 按标题模糊搜索 |
| runnerLatitude | number | 否 | 跑手当前纬度（用于匹配分计算） |
| runnerLongitude | number | 否 | 跑手当前经度（用于匹配分计算） |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "total": 50,
    "pageNo": 1,
    "pageSize": 20,
    "items": [
      {
        "taskId": 100001,
        "title": "代取图书",
        "description": "图书馆北门取书",
        "publisherAccount": "s****1",
        "pickupAddress": "图书馆北门",
        "deliveryAddress": "宿舍A栋302",
        "rewardAmountFen": 500,
        "matchScore": 95.5,
        "status": "OPEN"
      }
    ]
  }
}
```

**说明**
- 本端点**公开可访问**，无需认证。提供 token 时自动排除自己发布的任务
- 返回按 matchScore 降序排列（声誉分 + 距离加权）
- distanceKm 字段当前可能为空
- 任务状态对外映射：NEW/REPUBLISHED → OPEN

---

### 4.3 获取任务详情

**请求**

```
GET /tasks/{taskId}
Authorization: Bearer <token>
```

**路径参数**

| 参数 | 类型 | 说明 |
|---|---|---|
| taskId | long | 任务 ID |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "taskId": 100001,
    "title": "代取图书",
    "description": "图书馆北门取书",
    "status": "OPEN",
    "publisherId": 10001,
    "publisherAccount": "s****1",
    "runnerId": null,
    "runnerAccount": null,
    "pickupAddress": "图书馆北门",
    "deliveryAddress": "宿舍A栋302",
    "rewardAmountFen": 500,
    "createdAt": "2026-04-15T10:00:00+08:00",
    "grabTime": null,
    "completeTime": null
  }
}
```

---

### 4.4 抢单

**请求**

```
POST /tasks/{taskId}/grab
Authorization: Bearer <token>
Idempotency-Key: <uuid>
```

**路径参数**

| 参数 | 类型 | 说明 |
|---|---|---|
| taskId | long | 任务 ID |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**常见失败**

| code | 原因 | 处理 |
|---|---|---|
| 40910 | 任务不可抢（状态非 OPEN） | 刷新任务列表重试 |
| 40911 | 任务已被其他跑手抢走 | 继续从其他任务中选择 |
| 40913 | 锁竞争失败 | 等待 100ms 后短重试（最多 3 次） |
| 40303 | 跑手未审批通过 | 先完成跑手申请与审批 |
| 40301 | 发布者不能抢自己的任务 | 选择其他任务 |

**权限**：仅 RUNNER 角色且已审批通过

**幂等性**：是

**限流**：关键写接口，触发限流返回 42901

**并发特性**：多个跑手同时抢单时，仅一个成功，其他返回 40911

**测试用例**

```powershell
$token = "your_runner_token"
$taskId = 100001
$headers = @{ Authorization = "Bearer $token"; "Idempotency-Key" = [guid]::NewGuid() }

$resp = Invoke-RestMethod -Uri "http://localhost:9046/api/v1/tasks/$taskId/grab" `
    -Method Post -Headers $headers -ContentType "application/json"
if ($resp.code -eq 0) { Write-Output "Grab success" }
elseif ($resp.code -eq 40911) { Write-Output "Already grabbed by another runner" }
elseif ($resp.code -eq 40913) { Start-Sleep -Milliseconds 100; Write-Output "Retry..." }
```

---

### 4.5 完成任务

**请求**

```
POST /tasks/{taskId}/complete
Authorization: Bearer <token>
Idempotency-Key: <uuid>
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**权限**：仅当前接单的 RUNNER 可调用

**说明**
- 仅当前接单跑手可完成
- 状态/归属不符时返回 40301，提示"无权限或状态不允许"

---

### 4.6 取消订单

**请求**

```
POST /tasks/{taskId}/cancel
Authorization: Bearer <token>
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "taskId": "1",
    "status": "CANCELLED",
    ...
  }
}
```

**权限**：订单发布者 或 管理员（ADMIN/SUPER_ADMIN）

**说明**
- 状态变为 `CANCELLED`，不再出现在可接单列表
- 非发布者且非管理员调用返回 40301
- 已取消的订单不可重复取消

---

### 4.7 编辑任务

**请求**

```
PUT /tasks/{taskId}
Authorization: Bearer <token>
Idempotency-Key: <uuid>
Content-Type: application/json

{
  "title": "修改后的标题",
  "description": "修改后的描述",
  "rewardAmountFen": 500
}
```

**请求体**

| 字段 | 类型 | 必需 | 说明 |
|------|------|------|------|
| title | string | 否 | 任务标题 |
| description | string | 否 | 任务描述 |
| pickupAddress | string | 否 | 取货地址 |
| deliveryAddress | string | 否 | 送达地址 |
| pickupLatitude | number | 否 | 取货纬度 |
| pickupLongitude | number | 否 | 取货经度 |
| deliveryLatitude | number | 否 | 送达纬度 |
| deliveryLongitude | number | 否 | 送达经度 |
| rewardAmountFen | int | 否 | 奖励金额（分） |
| acceptTimeoutMinutes | int | 否 | 接单超时（分钟） |
| expectFinishAt | string | 否 | 期望完成时间（ISO 格式） |

所有字段可选，仅更新提供的字段。

**权限**：任务发布者本人 或 ADMIN/SUPER_ADMIN，且任务状态必须为 NEW 或 REPUBLISHED。

**常见失败**

| code | 原因 |
|------|------|
| 40301 | 非发布者且非管理员 |
| 40910 | 任务已接单/已完成，不可编辑 |

---

## 5. 跑手接口

### 5.1 提交跑手申请

**请求**

```
POST /runners/apply
Authorization: Bearer <token>
Idempotency-Key: <uuid>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| applyReason | string | 是 | 申请理由（可选，建议 1-200 字） |

**请求示例**

```json
{
  "applyReason": "有空闲时间，可接校园跑腿订单"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "id": 1,
    "userId": 10002,
    "applyStatus": "PENDING",
    "applyReason": "有空闲时间，可接校园跑腿订单",
    "reviewerId": null,
    "reviewTime": null,
    "reviewReason": null
  }
}
```

**权限**：仅 STUDENT 角色（未审批通过的学生提交跑手申请）

**幂等性**：是（同一用户相同申请内容幂等）

**常见失败**

| code | 原因 |
|---|---|
| 40914 | 申请已存在，状态为 PENDING（待审核） |
| 40915 | 申请已审批通过，无需重复申请 |

---

### 5.2 查询最新申请

**请求**

```
GET /runners/apply/latest
Authorization: Bearer <token>
```

**说明**：返回当前登录用户的最新一条跑手申请，无需传入申请 ID。

---

### 5.3 按 ID 查询申请

**请求**

```
GET /runners/apply/{applicationId}
Authorization: Bearer <token>
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "id": 1,
    "userId": 10002,
    "applyStatus": "APPROVED",
    "applyReason": "有空闲时间，可接校园跑腿订单",
    "reviewerId": 20001,
    "reviewTime": "2026-04-15T11:00:00+08:00",
    "reviewReason": "approved by admin"
  }
}
```

**权限**：仅 RUNNER 角色，且仅可查询本人申请

---

### 5.3 更新跑手画像

**请求**

```
POST /runners/profile
Authorization: Bearer <token>
Idempotency-Key: <uuid>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| latitude | number | 是 | 当前纬度 |
| longitude | number | 是 | 当前经度 |
| reputationScore | int | 是 | 声誉分（0-100） |

**请求示例**

```json
{
  "latitude": 22.5431,
  "longitude": 114.0579,
  "reputationScore": 88
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**权限**：仅 RUNNER 角色

**幂等性**：是

---

## 6. 管理员—跑手申请审批

### 6.1 查询待审批申请列表

**请求**

```
GET /admin/runner-applications?limit=50
Authorization: Bearer <token>
```

**查询参数**

| 参数 | 类型 | 默认值 | 最大值 | 说明 |
|---|---|---|---|---|
| limit | int | 50 | 200 | 返回条数 |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": [
    {
      "id": 1,
      "userId": 10002,
      "userAccount": "runner001",
      "applyStatus": "PENDING",
      "applyReason": "有空闲时间，可接校园跑腿订单",
      "reviewerId": null,
      "reviewTime": null,
      "reviewReason": null
    }
  ]
}
```

**权限**：ADMIN / SUPER_ADMIN

---

### 6.2 审批通过申请

**请求**

```
POST /admin/runner-applications/{applicationId}/approve
Authorization: Bearer <token>
Idempotency-Key: <uuid>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| reviewReason | string | 否 | 审核备注 |

**请求示例**

```json
{
  "reviewReason": "符合资格，已审批通过"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**权限**：ADMIN / SUPER_ADMIN

**幂等性**：是

---

### 6.3 审批拒绝申请

**请求**

```
POST /admin/runner-applications/{applicationId}/reject
Authorization: Bearer <token>
Idempotency-Key: <uuid>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| reviewReason | string | 是 | 拒绝原因 |

**请求示例**

```json
{
  "reviewReason": "资料不符合要求"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**权限**：ADMIN / SUPER_ADMIN

**幂等性**：是

---

## 7. 管理员—管理员治理

### 7.1 super-admin 创建 admin

**请求**

```
POST /super-admin/admins
Authorization: Bearer <token>
Idempotency-Key: <uuid>
Content-Type: application/json
```

**参数**

| 字段 | 类型 | 必需 | 说明 |
|---|---|---|---|
| account | string | 是 | 管理员账号 |
| password | string | 是 | 管理员密码（同 register 规则） |

**请求示例**

```json
{
  "account": "admin001",
  "password": "Password1"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "id": 20001,
    "account": "admin001",
    "role": "ADMIN",
    "status": 1
  }
}
```

**权限**：仅 SUPER_ADMIN

**幂等性**：是

**常见失败**

| code | 原因 |
|---|---|
| 40916 | 管理员账号已存在 |
| 40001 | 密码不符合规范 |

---

### 7.2 super-admin 停用 admin

**请求**

```
POST /super-admin/admins/{adminId}/disable
Authorization: Bearer <token>
Idempotency-Key: <uuid>
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**权限**：仅 SUPER_ADMIN

**说明**：仅可停用角色为 ADMIN 的账号，成功后该账号 status=0

**幂等性**：是

---

## 8. 管理员—运营查询

### 8.1 查询订单（任务）

**请求**

```
GET /admin/orders?pageNo=1&pageSize=20&status=NEW&publisherAccount=&runnerAccount=
Authorization: Bearer <token>
```

**查询参数**

| 参数 | 类型 | 默认值 | 说明 |
|---|---|---|---|
| pageNo | int | 1 | 页码 |
| pageSize | int | 20 | 每页条数（最大 100） |
| status | string | 无 | 任务状态：NEW / ASSIGNED / COMPLETED / REPUBLISHED / TIMEOUT |
| publisherAccount | string | 无 | 发布人账号（模糊匹配） |
| runnerAccount | string | 无 | 跑手账号（模糊匹配） |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "total": 100,
    "pageNo": 1,
    "pageSize": 20,
    "items": [
      {
        "taskId": 100001,
        "title": "代取图书",
        "status": "COMPLETED",
        "publisherId": 10001,
        "publisherAccount": "s****1",
        "runnerId": 10002,
        "runnerAccount": "r****2",
        "rewardAmountFen": 500,
        "createdAt": "2026-04-15T10:00:00+08:00",
        "grabTime": "2026-04-15T10:05:00+08:00",
        "completeTime": "2026-04-15T10:45:00+08:00"
      }
    ]
  }
}
```

**权限**：ADMIN / SUPER_ADMIN

**说明**
- 当前"订单"对应 errand_task 表中的任务记录
- 账号字段默认脱敏（如 s****1）

---

### 8.2 查询用户（非管理员）

**请求**

```
GET /admin/users?pageNo=1&pageSize=20&role=STUDENT&status=1&account=
Authorization: Bearer <token>
```

**查询参数**

| 参数 | 类型 | 默认值 | 说明 |
|---|---|---|---|
| pageNo | int | 1 | 页码 |
| pageSize | int | 20 | 每页条数（最大 100） |
| role | string | 无 | 角色：STUDENT / RUNNER（不包含 ADMIN / SUPER_ADMIN） |
| status | int | 无 | 账号状态：1（正常） / 0（禁用） |
| account | string | 无 | 账号（模糊匹配），默认脱敏显示 |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "total": 50,
    "pageNo": 1,
    "pageSize": 20,
    "items": [
      {
        "id": 10001,
        "account": "s****1",
        "role": "STUDENT",
        "status": 1,
        "createdAt": "2026-04-15T09:00:00+08:00"
      }
    ]
  }
}
```

**权限**：ADMIN / SUPER_ADMIN

**说明**：自动排除 ADMIN 与 SUPER_ADMIN 角色

---

## 9. 管理员——账户管理（新增）

### 9.1 降级跑手为学生

**请求**

```
POST /admin/users/{userId}/demote
Authorization: Bearer <token>
Idempotency-Key: <uuid>
```

**路径参数**

| 参数 | 类型 | 说明 |
|------|------|------|
| userId | long | 目标用户 ID |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**权限**：ADMIN / SUPER_ADMIN

**说明**：仅可降级 RUNNER 角色，操作后用户角色变为 STUDENT

---

### 9.2 删除用户

**请求**

```
POST /admin/users/{userId}/delete
Authorization: Bearer <token>
Idempotency-Key: <uuid>
```

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": true
}
```

**权限**：ADMIN / SUPER_ADMIN

**说明**：不可删除 ADMIN / SUPER_ADMIN。删除时级联清理：用户发布的任务（软删除）、作为接单人的任务（释放）、抢单记录（软删除）、跑手申请（软删除）、跑手画像（物理删除）。

---

## 10. 任务——我的订单

### 10.1 查询我的订单

**请求**

```
GET /tasks/my-orders?pageNo=1&pageSize=5&keyword=图书&filter=published
Authorization: Bearer <token>
```

**查询参数**

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNo | int | 1 | 页码 |
| pageSize | int | 5 | 每页条数（最大 100） |
| keyword | string | 无 | 按标题模糊搜索 |
| filter | string | 无 | 筛选条件：`published`(我发布的) / `grabbed`(我接取的) / `OPEN`(可接取) / `COMPLETED`(已完成) / `CANCELLED`(已取消)。不传则返回所有关联订单；管理员不传则返回全部订单 |

**成功响应**

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "total": 10,
    "pageNo": 1,
    "pageSize": 5,
    "records": [
      {
        "taskId": "100001",
        "title": "代取图书",
        "description": "图书馆北门取书",
        "pickupAddress": "图书馆北门",
        "deliveryAddress": "宿舍A栋302",
        "rewardAmountFen": 500,
        "status": "COMPLETED",
        "publisherAccount": "s****1",
        "runnerAccount": "r****2",
        "createdAt": "2026-05-02T10:00:00",
        "grabbedAt": "2026-05-02T10:05:00",
        "expectFinishAt": "2026-05-02T11:00:00"
      }
    ]
  }
}
```

**说明**：根据角色和 filter 参数返回订单——管理员可查看全部订单，学生/跑手默认返回与自己关联的订单（发布或接取），支持按状态筛选。

---

## 11. 前端联调建议

1. **认证流**：先调用 register / login 获取 token，将 token 保存在 localStorage
2. **幂等性**：所有 POST 写接口使用 UUID 或时间戳作为 `Idempotency-Key`，避免重复提交
3. **跑手流程**：先 apply → 等待 admin 审批 → 审批通过后调用 grab
4. **抢单处理**：
   - 40911：任务已被其他跑手抢走，刷新列表重试
   - 40913：锁竞争失败，等待 100-200ms 后短重试（最多 3 次）
5. **字段兼容**：对可空字段做容错处理（如 runnerId、grabTime、completeTime）
6. **限流处理**：触发 42901 时暂停 1 分钟后重试，提示用户"请求过于频繁"

---

## 12. 测试脚本与验证

所有已实现接口均已在以下脚本提供可执行测试代码：

| 脚本 | 位置 | 说明 |
|---|---|---|
| api-full-test.ps1 | src/main/resources/qa/ | 覆盖全部 25 个已实现接口 |
| acceptance.ps1 | src/main/resources/qa/ | 覆盖核心主链路（注册→发布→申请→审批→抢单→完成） |
| concurrency-grab.ps1 | src/main/resources/qa/ | 覆盖并发抢单场景与冲突处理 |
| auth-enhance-test.ps1 | src/main/resources/qa/ | 覆盖 token 刷新和登出接口（M6 新增） |

运行方式：

```powershell
# 在 src/main/resources/qa 目录下
.\acceptance.ps1
.\api-full-test.ps1
.\concurrency-grab.ps1
```

---

## 13. 当前限制与未提供能力

以下接口/能力当前 **未实现**，不可按已上线接口调用：

1. `/audit/logs` - 审计日志查询
2. 细粒度权限矩阵查询
3. 任务搜索与高级筛选（当前仅支持基础的列表和状态筛选）

