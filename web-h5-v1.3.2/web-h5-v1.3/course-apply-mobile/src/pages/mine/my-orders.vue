<template>
  <view class="min-h-screen bg-gray-50 px-xl py-lg">
    <!-- 页头 -->
    <view class="card mb-lg">
      <view class="text-h3 font-bold text-gray-900">{{ pageTitle }}</view>
      <view class="mt-md text-caption text-gray-500">{{ pageDesc }}</view>
    </view>

    <!-- 筛选切换 -->
    <view class="card mb-lg">
      <view class="flex gap-sm">
        <t-button
          v-for="btn in filterButtons"
          :key="btn.value"
          size="small"
          :theme="filter === btn.value ? 'primary' : 'default'"
          :variant="filter === btn.value ? 'base' : 'outline'"
          @click="handleFilter(btn.value)"
        >{{ btn.label }}</t-button>
      </view>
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
        <t-button theme="primary" size="small" @click="handleSearch">
          搜索
        </t-button>
      </view>
    </view>

    <!-- 加载骨架屏 -->
    <view v-if="loading" class="space-y-lg">
      <view v-for="i in 3" :key="i" class="card animate-pulse">
        <view class="h-6 w-3/5 bg-gray-200 rounded mb-lg" />
        <view class="h-4 w-full bg-gray-100 rounded mb-md" />
        <view class="h-4 w-5/6 bg-gray-100 rounded" />
      </view>
    </view>

    <!-- 空状态 -->
    <view v-else-if="orders.length === 0" class="pt-3xl">
      <t-empty :description="keyword ? '未找到匹配的订单' : '暂无订单'" />
    </view>

    <!-- 订单列表 -->
    <view v-else class="space-y-lg mb-lg">
      <view
        v-for="item in orders"
        :key="item.taskId"
        class="card cursor-pointer hover:shadow-md transition-shadow"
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
            <text class="text-caption text-gray-600 flex-1">{{ item.pickupAddress }}</text>
          </view>
          <view class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">送达地点:</text>
            <text class="text-caption text-gray-600 flex-1">{{ item.deliveryAddress }}</text>
          </view>
        </view>

        <!-- 角色信息 -->
        <view class="mb-lg space-y-sm border-t border-gray-200 pt-lg">
          <view class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">发布人:</text>
            <text class="text-caption text-gray-600 flex-1">{{ item.publisherAccount || '-' }}</text>
          </view>
          <view class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">接单人:</text>
            <text class="text-caption text-gray-600 flex-1">{{ item.runnerAccount || '-' }}</text>
          </view>
        </view>

        <!-- 时间信息 -->
        <view class="mb-lg space-y-sm border-t border-gray-200 pt-lg">
          <view class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">创建时间:</text>
            <text class="text-caption text-gray-600 flex-1">{{ item.createdAt || '-' }}</text>
          </view>
          <view v-if="item.grabbedAt" class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">接单时间:</text>
            <text class="text-caption text-gray-600 flex-1">{{ item.grabbedAt }}</text>
          </view>
          <view v-if="item.expectFinishAt" class="flex items-start gap-md">
            <text class="text-caption text-gray-500 shrink-0">预期完成:</text>
            <text class="text-caption text-gray-600 flex-1">{{ item.expectFinishAt }}</text>
          </view>
        </view>

        <!-- 底部：金额 -->
        <view class="flex items-center justify-between border-t border-gray-200 pt-lg">
          <view class="flex items-baseline gap-sm">
            <text class="text-caption text-gray-500">¥</text>
            <text class="text-h4 font-bold text-error">
              {{ formatPrice(item.rewardAmountFen) }}
            </text>
          </view>
          <t-button size="small" theme="primary" shape="round" @click.stop="goDetail(item)">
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
import { onLoad } from "@dcloudio/uni-app";

interface OrderItem {
  taskId: string;
  title: string;
  description: string;
  pickupAddress: string;
  deliveryAddress: string;
  rewardAmountFen: number;
  status: string;
  publisherAccount?: string;
  runnerAccount?: string;
  createdAt?: string;
  grabbedAt?: string;
  expectFinishAt?: string;
}

const userStore = useUserStore();
const loading = ref(true);
const keyword = ref("");
const filter = ref("");
const orders = ref<OrderItem[]>([]);
const pageNo = ref(1);
const pageSize = 5;
const total = ref(0);
const mode = ref(""); // "published" | "grabbed" | "admin"

const isAdmin = computed(() => userStore.role === "ADMIN" || userStore.role === "SUPER_ADMIN");
const isRunner = computed(() => userStore.role === "RUNNER");

const pageTitle = computed(() => {
  if (isAdmin.value) return "订单管理";
  if (mode.value === "grabbed") return "接取的订单";
  return "我的订单";
});

const pageDesc = computed(() => {
  if (isAdmin.value) return "查看和管理全部订单。";
  if (mode.value === "grabbed") return "已接取、已完成和已取消的订单。";
  return "查看已发布或已接取的跑腿订单。";
});

const filterButtons = computed(() => {
  if (isAdmin.value) return [
    { label: "全部", value: "" },
    { label: "可接取", value: "OPEN" },
    { label: "已完成", value: "COMPLETED" },
    { label: "已取消", value: "CANCELLED" },
  ];
  if (mode.value === "grabbed") return [
    { label: "已接取", value: "grabbed" },
    { label: "已完成", value: "COMPLETED" },
    { label: "已取消", value: "CANCELLED" },
  ];
  return [
    { label: "全部", value: "" },
    { label: "已发布", value: "published" },
    { label: "已取消", value: "CANCELLED" },
  ];
});

onLoad((options: any) => {
  if (options?.mode) {
    mode.value = options.mode;
    filter.value = options.mode === "admin" || options.mode === "published" ? "" : options.mode;
  }
});

const totalPages = computed(() => Math.ceil(total.value / pageSize));

const statusMap: Record<string, { label: string; theme: string }> = {
  NEW: { label: "待接单", theme: "primary" },
  ASSIGNED: { label: "已接单", theme: "warning" },
  COMPLETED: { label: "已完成", theme: "success" },
  REPUBLISHED: { label: "已重派", theme: "warning" },
  TIMEOUT: { label: "已超时", theme: "default" },
  CANCELLED: { label: "已取消", theme: "default" },
};

function formatPrice(fen: number) {
  return (fen / 100).toFixed(2);
}

function goDetail(item: OrderItem) {
  uni.navigateTo({ url: `/pages/task/detail?taskId=${item.taskId}` });
}

function handleFilter(f: string) {
  filter.value = f;
  keyword.value = "";
  pageNo.value = 1;
  fetchOrders();
}

function handleSearch() {
  pageNo.value = 1;
  fetchOrders();
}

function handleClear() {
  keyword.value = '';
  handleSearch();
}

function goPage(n: number) {
  pageNo.value = n;
  fetchOrders();
}

async function fetchOrders() {
  loading.value = true;
  try {
    const params: any = {
      pageNo: pageNo.value,
      pageSize: pageSize,
    };
    if (keyword.value.trim()) params.keyword = keyword.value.trim();
    if (filter.value) params.filter = filter.value;
    const data = await get("/api/v1/tasks/my-orders", params);
    orders.value = data?.records || [];
    total.value = data?.total || 0;
  } catch (err) {
    showError((err as string) || "获取订单失败");
    orders.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
}

onShow(fetchOrders);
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

:deep(.t-input) {
  border-radius: $radius-md;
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
