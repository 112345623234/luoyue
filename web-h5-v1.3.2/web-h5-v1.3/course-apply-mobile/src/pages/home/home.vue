<template>
  <view class="min-h-screen bg-gray-50 px-xl py-lg">
    <!-- 页头区域 -->
    <view class="card mb-lg">
      <view class="text-h3 font-bold text-gray-900">校园跑腿任务大厅</view>
      <view class="mt-md text-caption text-gray-500">这里展示后端 /api/v1/tasks/open 的实时任务列表。</view>
    </view>

    <!-- 搜索栏 -->
    <view class="card mb-lg">
      <view class="flex gap-md items-center">
        <view class="flex-1">
          <t-input
            v-model:value="keyword"
            placeholder="搜索任务标题..."
            clearable
            @confirm="handleSearch"
            @clear="handleClear"
          />
        </view>
        <t-button theme="primary" size="small" @click="handleSearch">搜索</t-button>
      </view>
    </view>

    <!-- 操作按钮区域 -->
    <view class="mb-lg">
      <t-button
        theme="primary"
        block
        :disabled="!canPublish"
        @click="goPublish"
      >
        <template v-if="canPublish">发布任务</template>
        <template v-else-if="userStore.isLoggedIn">管理员不参与订单发布</template>
        <template v-else>请先登录</template>
      </t-button>
    </view>

    <!-- 加载骨架屏 -->
    <view v-if="loading" class="space-y-lg">
      <view
        v-for="i in 3"
        :key="i"
        class="card animate-pulse"
      >
        <view class="h-6 w-3/5 bg-gray-200 rounded mb-lg" />
        <view class="h-4 w-full bg-gray-100 rounded mb-md" />
        <view class="h-4 w-5/6 bg-gray-100 rounded mb-lg" />
        <view class="flex justify-between gap-md">
          <view class="h-8 w-20 bg-gray-100 rounded" />
          <view class="h-8 w-20 bg-primary-lighter rounded" />
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <view v-else-if="tasks.length === 0" class="pt-3xl">
      <t-empty description="暂无可抢任务" />
    </view>

    <!-- 任务列表 -->
    <view v-else class="space-y-lg">
      <view
        v-for="item in tasks"
        :key="item.taskId"
        class="card overflow-hidden hover:shadow-md transition-shadow cursor-pointer"
        @click="goDetail(item)"
      >
        <!-- 顶部：标题 + 状态标签 -->
        <view class="flex items-center justify-between gap-md mb-lg">
          <text class="text-h4 font-bold text-gray-900 flex-1 truncate-1">
            {{ item.title }}
          </text>
          <t-tag
            size="small"
            :theme="statusMap[item.status]?.theme || 'default'"
            variant="light"
          >
            {{ statusMap[item.status]?.label || item.status || '未知' }}
          </t-tag>
        </view>

        <!-- 任务描述 -->
        <view class="mb-lg">
          <text class="text-body-sm text-gray-600 truncate-2">
            {{ item.description }}
          </text>
        </view>

        <!-- 地址信息 -->
        <view class="mb-lg space-y-sm border-t border-gray-200 pt-lg">
          <view class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">取货地点:</text>
            <text class="text-caption text-gray-600 flex-1">
              {{ item.pickupAddress }}
            </text>
          </view>
          <view class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">送达地点:</text>
            <text class="text-caption text-gray-600 flex-1">
              {{ item.deliveryAddress }}
            </text>
          </view>
        </view>

        <!-- 任务指标 -->
        <view class="mb-lg flex gap-2xl items-center text-caption">
          <view class="flex items-center gap-sm">
            <text class="text-gray-500">匹配分:</text>
            <text class="text-primary font-bold">{{ item.matchScore ?? 0 }}</text>
          </view>
          <view class="flex items-center gap-sm">
            <text class="text-gray-500">距离:</text>
            <text class="text-gray-600">{{ item.distanceKm ?? 0 }} km</text>
          </view>
        </view>

        <!-- 底部：价格 + 操作 -->
        <view class="flex items-center justify-between border-t border-gray-200 pt-lg">
          <view class="flex items-baseline gap-sm">
            <text class="text-caption text-gray-500">¥</text>
            <text class="text-h4 font-bold text-error">
              {{ formatPrice(item.rewardAmountFen) }}
            </text>
          </view>
          <t-button
            size="small"
            theme="primary"
            shape="round"
            @click.stop="goDetail(item)"
          >
            查看详情
          </t-button>
        </view>
      </view>
    </view>

    <!-- 分页器 -->
    <view v-if="totalPages > 1" class="card mb-lg">
      <view class="flex items-center justify-between">
        <t-button
          size="small"
          variant="outline"
          :disabled="pageNo <= 1"
          @click="goPage(pageNo - 1)"
        >
          上一页
        </t-button>
        <text class="text-caption text-gray-500">
          第 {{ pageNo }} / {{ totalPages }} 页 (共 {{ total }} 条)
        </text>
        <t-button
          size="small"
          variant="outline"
          :disabled="pageNo >= totalPages"
          @click="goPage(pageNo + 1)"
        >
          下一页
        </t-button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { get } from "@/utils/http";
import { showError } from "@/utils/toast";
import useUserStore from "@/stores/useUserStore";

interface TaskItem {
  taskId: string;
  title: string;
  description: string;
  pickupAddress: string;
  deliveryAddress: string;
  rewardAmountFen: number;
  status: string;
  matchScore?: number;
  distanceKm?: number;
}

const loading = ref(true);
const keyword = ref("");
const tasks = ref<TaskItem[]>([]);
const pageNo = ref(1);
const pageSize = 10;
const total = ref(0);
const userStore = useUserStore();

const canPublish = computed(() => userStore.role === "STUDENT" || userStore.role === "RUNNER");
const totalPages = computed(() => Math.ceil(total.value / pageSize));

const statusMap: Record<string, { label: string; theme: string }> = {
  OPEN: { label: "可抢", theme: "success" },
  GRABBED: { label: "已抢", theme: "warning" },
  COMPLETED: { label: "已完成", theme: "default" },
};

function formatPrice(fen: number) {
  return (fen / 100).toFixed(2);
}

function goPublish() {
  if (!canPublish.value) return;
  uni.navigateTo({ url: '/pages/student/publish' });
}

function handleSearch() {
  pageNo.value = 1;
  fetchTasks();
}

function handleClear() {
  keyword.value = '';
  handleSearch();
}

function goPage(n: number) {
  pageNo.value = n;
  fetchTasks();
  // scroll to top
  uni.pageScrollTo({ scrollTop: 0, duration: 200 });
}

function goDetail(item: TaskItem) {
  uni.navigateTo({ url: `/pages/task/detail?taskId=${item.taskId}` });
}

async function fetchTasks() {
  loading.value = true;
  try {
    const params: any = { pageNo: pageNo.value, pageSize: pageSize };
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim();
    }
    const data = await get("/api/v1/tasks/open", params);
    tasks.value = Array.isArray(data) ? data : (data?.records || []);
    total.value = data?.total || 0;
  } catch (err) {
    showError((err as string) || "获取任务失败");
    tasks.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
}

onShow(fetchTasks);
</script>

<style scoped lang="scss">
@import '../../styles/design-system.scss';

:deep(.t-tag) {
  border-radius: $radius-md;
}

:deep(.t-button) {
  border-radius: $radius-md;
  height: 44px;
}

:deep(.t-link) {
  color: $color-primary;
  
  &:active {
    color: $color-primary-dark;
  }
}

// 卡片悬停效果（H5平台）
/* #ifdef H5 */
.card {
  cursor: pointer;
  
  &:hover {
    box-shadow: $shadow-md;
  }
}
/* #endif */
</style>
