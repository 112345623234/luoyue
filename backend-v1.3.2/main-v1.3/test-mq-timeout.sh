#!/bin/bash
# ============================================================
# RabbitMQ 超时回退功能测试
#
# 用法:
#   bash test-mq-timeout.sh                   # 本地开发 (localhost:9046)
#   bash test-mq-timeout.sh http://117.72.32.28  # 服务器
#
# 测试流程:
#   学生发布任务(超时1分钟) → 跑手抢单 → 等超时 → 验证任务变回 OPEN
# ============================================================
set -e

BASE="${1:-http://localhost:9046}"
API="$BASE/api/v1"
NOW=$(date -u +%Y-%m-%dT%H:%M:%S)

GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

pass() { echo -e "${GREEN}PASS${NC} $*"; }
fail() { echo -e "${RED}FAIL${NC} $*"; exit 1; }

echo "============================================"
echo " RabbitMQ Timeout Republish Test"
echo " Target: $BASE"
echo "============================================"
echo ""

# ---- 1. 学生登录 ----
echo "[1/6] Student login (student01) ..."
STUDENT=$(curl -s -X POST "$API/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"account":"student01","password":"Password1","terminal":"H5"}')
STUDENT_TOKEN=$(echo "$STUDENT" | grep -o '"token":"[^"]*"' | head -1 | cut -d'"' -f4)
if [ -z "$STUDENT_TOKEN" ]; then
  fail "Login failed: $(echo "$STUDENT" | head -c 200)"
fi
pass "student01 logged in"

# ---- 2. 发布任务（超时 1 分钟） ----
echo "[2/6] Publish task (acceptTimeoutMinutes=1) ..."
TASK=$(curl -s -X POST "$API/tasks" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -H "Idempotency-Key: mq-test-$(date +%s)" \
  -d "{\"title\":\"MQ Timeout Test\",\"description\":\"Auto timeout republish test\",\"pickupAddress\":\"Pickup\",\"deliveryAddress\":\"Delivery\",\"pickupLatitude\":22.543,\"pickupLongitude\":114.057,\"deliveryLatitude\":22.545,\"deliveryLongitude\":114.059,\"rewardAmountFen\":100,\"acceptTimeoutMinutes\":1,\"expectFinishAt\":\"$NOW\"}")
TASK_ID=$(echo "$TASK" | grep -o '"taskId":"[^"]*"' | head -1 | grep -o '[0-9]*' | tail -1)
TASK_STATUS=$(echo "$TASK" | grep -o '"status":"[^"]*"' | head -1 | cut -d'"' -f4)
if [ -z "$TASK_ID" ]; then
  fail "Publish failed: $(echo "$TASK" | head -c 200)"
fi
pass "Task $TASK_ID created, status=$TASK_STATUS"

# ---- 3. 跑手登录 ----
echo "[3/6] Runner login (runner01) ..."
RUNNER=$(curl -s -X POST "$API/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"account":"runner01","password":"Password1","terminal":"H5"}')
RUNNER_TOKEN=$(echo "$RUNNER" | grep -o '"token":"[^"]*"' | head -1 | cut -d'"' -f4)
if [ -z "$RUNNER_TOKEN" ]; then
  fail "Runner login failed"
fi
pass "runner01 logged in"

# ---- 4. 抢单 ----
echo "[4/6] Grab task $TASK_ID (triggers MQ delay message) ..."
GRAB=$(curl -s -X POST "$API/tasks/$TASK_ID/grab" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $RUNNER_TOKEN" \
  -H "Idempotency-Key: mq-grab-$(date +%s)")
GRAB_STATUS=$(echo "$GRAB" | grep -o '"status":"[^"]*"' | head -1 | cut -d'"' -f4)
if [ "$GRAB_STATUS" != "GRABBED" ]; then
  fail "Grab failed: $(echo "$GRAB" | head -c 200)"
fi
pass "Task $TASK_ID grabbed, MQ delay message sent"

# ---- 5. 等待超时 ----
echo "[5/6] Waiting 70 seconds for timeout (TTL=60s + buffer) ..."
for i in $(seq 70 -1 1); do
  printf "\r    %2d seconds remaining..." "$i"
  sleep 1
done
echo ""

# ---- 6. 验证 ----
echo "[6/6] Verify task status ..."
FINAL=$(curl -s "$API/tasks/$TASK_ID")
FINAL_STATUS=$(echo "$FINAL" | grep -o '"status":"[^"]*"' | head -1 | cut -d'"' -f4)
REPUB=$(echo "$FINAL" | grep -o '"republishCount":[0-9]*' | head -1 | grep -o '[0-9]*')

if [ "$FINAL_STATUS" = "OPEN" ] || [ "$FINAL_STATUS" = "REPUBLISHED" ]; then
  pass "Status=$FINAL_STATUS, republishCount=$REPUB"
  echo ""
  echo "============================================"
  echo " RabbitMQ timeout republish: PASSED"
  echo "============================================"
else
  fail "Expected OPEN/REPUBLISHED, got $FINAL_STATUS"
fi
