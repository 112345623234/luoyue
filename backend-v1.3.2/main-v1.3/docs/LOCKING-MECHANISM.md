# 抢单封锁机制

> 分布式锁 + 乐观锁 + 超时重派 三层协同并发控制

---

## 涉及文件

| 文件 | 职责 |
|------|------|
| [ErrandTaskServiceImpl.java](../src/main/java/org/example/errand/service/impl/ErrandTaskServiceImpl.java) | 抢单分布式锁 + CAS 更新 + 超时回退 |
| [ErrandTimeoutProducer.java](../src/main/java/org/example/errand/mq/ErrandTimeoutProducer.java) | 延时消息发送 |
| [ErrandTimeoutConsumer.java](../src/main/java/org/example/errand/mq/ErrandTimeoutConsumer.java) | 超时消息消费 |
| [RabbitMQConfig.java](../src/main/java/org/example/errand/config/RabbitMQConfig.java) | 手动确认 + 重试策略 |
| [ErrandProperties.java](../src/main/java/org/example/errand/config/ErrandProperties.java) | 锁/MQ 参数配置类 |
| [unified-config.yml](../src/main/resources/unified-config.yml) | 锁参数 + MQ 路由键值 |

---

## 整体流程

```
多个跑手同时抢单
       │
       ▼
┌──────────────────────────┐
│  第一层：Redis 分布式锁    │  ← 同一 taskId 只允许一个线程进入
│  key: errand:lock:grab:{taskId}  │
│  wait=1s  lease=5s       │
└──────────┬───────────────┘
           │ 获取锁成功
           ▼
┌──────────────────────────┐
│  第二层：MySQL CAS 更新    │  ← WHERE status IN (NEW, REPUBLISHED)
│  乐观锁兜底，防止并发写    │     DB 行锁保证最终一致性
└──────────┬───────────────┘
           │ updated > 0
           ▼
┌──────────────────────────┐
│  第三层：RabbitMQ 延时消息 │  ← 消息 TTL = acceptTimeoutMinutes
│  写入 grab_record         │     到期后死信路由到消费端
└──────────┬───────────────┘
           │
           ▼
     抢单成功，跑手执行任务
           │
           ▼
   ┌─── 按时完成? ───┐
   │                 │
  是                 否(超时)
   │                 │
   ▼                 ▼
COMPLETED      ┌──────────────────────┐
               │ Consumer 消费超时消息  │
               │ handleTaskTimeout()   │
               │ 状态: ASSIGNED → REPUBLISHED │
               │ assignedRunnerId → null │
               └──────────────────────┘
```

---

## 第一层：Redisson 分布式锁

**代码位置**：[ErrandTaskServiceImpl.java:153-164](../src/main/java/org/example/errand/service/impl/ErrandTaskServiceImpl.java#L153-L164)

```java
RLock lock = redissonClient.getLock(errandProperties.getLock().getGrabKeyPrefix() + taskId);
boolean locked = lock.tryLock(
        errandProperties.getLock().getWaitSeconds(),   // 1s
        errandProperties.getLock().getLeaseSeconds(),   // 5s
        TimeUnit.SECONDS
);
if (!locked) {
    throw new BizException(ErrorCode.LOCK_FAILED, "TASK_GRAB_LOCK_FAILED");
}
```

**配置**：[unified-config.yml:108-111](../src/main/resources/unified-config.yml#L108-L111)

```yaml
errand:
  lock:
    grab-key-prefix: "errand:lock:grab:"
    wait-seconds: 1      # 拿不到锁最多等 1 秒
    lease-seconds: 5     # 持有锁最长 5 秒自动释放（防死锁）
```

| 参数 | 值 | 说明 |
|------|-----|------|
| 锁 key | `errand:lock:grab:{taskId}` | 粒度精确到单个任务 |
| waitSeconds | 1 | 拿不到锁等 1 秒就抛异常，避免请求堆积 |
| leaseSeconds | 5 | 看门狗超时，业务正常几十毫秒即释放 |

**安全释放**：[ErrandTaskServiceImpl.java:209-213](../src/main/java/org/example/errand/service/impl/ErrandTaskServiceImpl.java#L209-L213)

```java
finally {
    if (lock.isHeldByCurrentThread()) {
        lock.unlock();
    }
}
```

只有当前线程持有锁才释放，避免误释放已过期的锁。

---

## 第二层：MySQL CAS 乐观锁

**代码位置**：[ErrandTaskServiceImpl.java:177-187](../src/main/java/org/example/errand/service/impl/ErrandTaskServiceImpl.java#L177-L187)

```java
LambdaUpdateWrapper<ErrandTaskEntity> updateWrapper = new LambdaUpdateWrapper<>();
updateWrapper.eq(ErrandTaskEntity::getTaskId, taskId)
        .in(ErrandTaskEntity::getStatus, TaskStatus.NEW, TaskStatus.REPUBLISHED)
        .set(ErrandTaskEntity::getAssignedRunnerId, runnerId)
        .set(ErrandTaskEntity::getStatus, TaskStatus.ASSIGNED)
        .set(ErrandTaskEntity::getGrabbedAt, LocalDateTime.now());

int updated = errandTaskMapper.update(null, updateWrapper);
if (updated == 0) {
    throw new BizException(ErrorCode.TASK_ALREADY_GRABBED, "TASK_ALREADY_GRABBED");
}
```

- 不是 `updateById`，而是带 WHERE 条件的 **CAS（Compare And Swap）**
- `status IN (NEW, REPUBLISHED)` 保证只有可抢状态的任务才能被更新
- 同时原子设置 `assignedRunnerId` + `status=ASSIGNED`
- `updated == 0` 表示被其他跑手抢先，或任务状态已变更

**为什么需要这层？** Redis 锁在网络分区场景下可能被两个客户端同时获取（Redis 主从切换期间）。MySQL 行锁是最终防线。

---

## 第三层：RabbitMQ 延时消息 + 超时重派

### 3.1 消息路由架构

```
Producer (ErrandTimeoutProducer)
  │
  ▼
errand.event.exchange (direct)
  │ routing: errand.task.timeout.delay
  ▼
errand.task.timeout.delay.queue
  │ 无消费者，仅靠 TTL 过期
  │ x-dead-letter-exchange: errand.event.exchange
  │ x-dead-letter-routing-key: errand.task.timeout.exec
  ▼ (消息 TTL 到期)
errand.task.timeout.exec.queue
  │
  ▼
Consumer (ErrandTimeoutConsumer)
```

**MQ 路由配置**：[unified-config.yml:112-117](../src/main/resources/unified-config.yml#L112-L117)

```yaml
errand:
  mq:
    exchange: errand.event.exchange
    routing-timeout-delay: errand.task.timeout.delay
    routing-timeout-exec: errand.task.timeout.exec
    queue-timeout-delay: errand.task.timeout.delay.queue
    queue-timeout-exec: errand.task.timeout.exec.queue
```

### 3.2 发送延时消息

**代码位置**：[ErrandTimeoutProducer.java:19-31](../src/main/java/org/example/errand/mq/ErrandTimeoutProducer.java#L19-L31)

```java
public void sendTimeoutEvent(TaskTimeoutPayload payload, Integer delayMinutes) {
    long delayMs = delayMinutes.longValue() * 60L * 1000L;
    rabbitTemplate.convertAndSend(
            errandProperties.getMq().getExchange(),
            errandProperties.getMq().getRoutingTimeoutDelay(),
            payload,
            message -> {
                // 每条消息独立 TTL，单位毫秒
                message.getMessageProperties().setExpiration(String.valueOf(delayMs));
                // 持久化到磁盘，RabbitMQ 重启不丢
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                return message;
            }
    );
}
```

**调用时机**：[ErrandTaskServiceImpl.java:197-200](../src/main/java/org/example/errand/service/impl/ErrandTaskServiceImpl.java#L197-L200)

```java
TaskTimeoutPayload payload = new TaskTimeoutPayload();
payload.setTaskId(taskId);
payload.setGrabRecordId(record.getRecordId());
errandTimeoutProducer.sendTimeoutEvent(payload, task.getAcceptTimeoutMinutes());
```

抢单成功后立即发送，TTL = 任务发布时设定的接单超时分钟数。

### 3.3 消费超时消息

**代码位置**：[ErrandTimeoutConsumer.java:17-27](../src/main/java/org/example/errand/mq/ErrandTimeoutConsumer.java#L17-L27)

```java
@RabbitListener(queues = "#{@errandProperties.mq.queueTimeoutExec}")
public void consume(TaskTimeoutPayload payload, Message message, Channel channel) throws Exception {
    long tag = message.getMessageProperties().getDeliveryTag();
    try {
        errandTaskService.handleTaskTimeout(payload.getTaskId(), payload.getGrabRecordId());
        channel.basicAck(tag, false);   // 处理成功 → ACK
    } catch (Exception ex) {
        channel.basicNack(tag, false, false);  // 失败 → NACK，不重入队
        throw ex;
    }
}
```

### 3.4 超时回退处理

**代码位置**：[ErrandTaskServiceImpl.java:356-385](../src/main/java/org/example/errand/service/impl/ErrandTaskServiceImpl.java#L356-L385)

```
handleTaskTimeout(taskId, grabRecordId):
  1. 查 grab_record → 不存在/不匹配/status≠ASSIGNED → 直接返回（幂等）
  2. 查 task → 不存在/status≠ASSIGNED → 直接返回
  3. 更新 task:
     status:  ASSIGNED → REPUBLISHED
     assignedRunnerId → null
     republishCount += 1
  4. 更新 grab_record:
     status: ASSIGNED → TIMEOUT
     failReason = "AUTO_REPUBLISH"
```

任务回到 `REPUBLISHED`（对外 API 展示为 `OPEN`），重新出现在任务大厅。

### 3.5 Consumer 可靠性配置

**代码位置**：[RabbitMQConfig.java:42-55](../src/main/java/org/example/errand/config/RabbitMQConfig.java#L42-L55)

| 配置 | 值 | 作用 |
|------|-----|------|
| `AcknowledgeMode.MANUAL` | 手动确认 | 处理成功才 ACK，失败 NACK |
| `prefetchCount` | 1 | 每次只取 1 条，避免堆积 |
| `concurrentConsumers` | 3 | 常驻 3 个消费者线程 |
| `maxConcurrentConsumers` | 10 | 繁忙时最多扩容到 10 个 |
| `defaultRequeueRejected` | false | 失败不重入队（避免死循环） |

重试策略：[unified-config.yml:23-29](../src/main/resources/unified-config.yml#L23-L29)

| 参数 | 值 | 说明 |
|------|-----|------|
| `max-attempts` | 3 | 最多重试 3 次 |
| `initial-interval` | 2000ms | 首次重试间隔 2 秒 |
| `multiplier` | 2.0 | 间隔倍增：2s → 4s → 8s |
| `max-interval` | 10000ms | 单次间隔上限 10 秒 |

---

## 完整抢单时序

```
跑手A                     Redis                    MySQL                RabbitMQ
  │                         │                        │                     │
  │── tryLock(grab:123) ──→│                        │                     │
  │←──── locked=true ──────│                        │                     │
  │                         │                        │                     │
  │── SELECT task WHERE id=123 ───────────────────→│                     │
  │←── status=NEW ─────────────────────────────────│                     │
  │                         │                        │                     │
  │── UPDATE SET runner=A, status=ASSIGNED ───────→│                     │
  │     WHERE id=123 AND status IN (NEW,REPUB)      │                     │
  │←── updated=1 ──────────────────────────────────│                     │
  │                         │                        │                     │
  │── INSERT grab_record ─────────────────────────→│                     │
  │                         │                        │                     │
  │── sendTimeoutEvent(123, delay=30min) ──────────────────────────────→│
  │                         │                        │                     │
  │── unlock() ──────────→│                        │                     │
  │                         │                        │                     │
  │  返回: 抢单成功          │                        │                     │
  │                         │                        │                     │
  │  ... 30 分钟后 ...       │                        │                     │
  │                         │                        │                     │
  │  (跑手未完成)             │          消息 TTL 到期 → delay.queue        │
  │                         │          死信路由 → exec.queue              │
  │                         │                        │                     │
  │                         │    Consumer 消费 ←────────────────────────│
  │                         │                        │                     │
  │                         │    UPDATE SET status=REPUBLISHED ─────────→│
  │                         │    UPDATE record SET status=TIMEOUT ──────→│
  │                         │                        │                     │
  │  跑手B: tryLock(grab:123) → 成功                  │                     │
  │  跑手B: 抢到同一任务                               │                     │
```

---

## 错误码对照

| 错误码 | HTTP | 触发条件 | 说明 |
|--------|------|---------|------|
| 40911 | 409 | CAS updated=0 | 任务已被其他跑手抢走 |
| 40913 | 409 | tryLock 返回 false | 分布式锁竞争失败 |
| 40303 | 403 | 跑手未审批通过 | 抢单前置校验 |
| 40301 | 403 | 跑手抢自己的任务 | 不允许自抢 |
| 40910 | 409 | status 非 NEW/REPUBLISHED | 任务已不可抢 |

---

## 配置调优

生产部署时可通过环境变量调整这些参数：

```bash
# 锁等待时间（网络较慢时可适当增大）
ERRAND_LOCK_WAIT=1

# 锁租约时间（业务逻辑耗时较长时增大）
ERRAND_LOCK_LEASE=5
```

当前默认值适用于内网低延迟环境。跨机房部署建议 `wait=2, lease=10`。
