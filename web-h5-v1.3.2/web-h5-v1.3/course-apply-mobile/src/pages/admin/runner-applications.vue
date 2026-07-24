<script setup lang="ts">
import { computed, ref } from "vue";
import { get, post } from "@/utils/http";
import useUserStore from "@/stores/useUserStore";
import { showError } from '@/utils/toast';

interface RunnerApplicationItem {
  id: number;
  userId: number;
  userAccount?: string;
  applyStatus: string;
  applyReason: string;
  reviewerId?: number;
  reviewTime?: string;
  reviewReason?: string;
}

const userStore = useUserStore();
const loading = ref(false);
const keyword = ref("");
const items = ref<RunnerApplicationItem[]>([]);
const canAccess = computed(() => userStore.role === "ADMIN" || userStore.role === "SUPER_ADMIN");

const statusMap: Record<string, { label: string; theme: string }> = {
  PENDING: { label: "待审核", theme: "warning" },
  APPROVED: { label: "已通过", theme: "success" },
  REJECTED: { label: "已拒绝", theme: "default" },
};

function normalizeList(payload: any): RunnerApplicationItem[] {
  if (Array.isArray(payload)) return payload;
  if (Array.isArray(payload?.records)) return payload.records;
  if (Array.isArray(payload?.data)) return payload.data;
  return [];
}

async function fetchItems() {
  if (!canAccess.value) {
    items.value = [];
    return;
  }

  loading.value = true;
  try {
    const params: any = { limit: 50 };
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim();
    }
    const res = await get("/api/v1/admin/runner-applications", params);
    items.value = normalizeList(res);
  } catch (err) {
    showError((err as string) || '获取审核列表失败');
    items.value = [];
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  fetchItems();
}

function handleClear() {
  keyword.value = '';
  handleSearch();
}

async function review(applicationId: number, action: "approve" | "reject") {
  const title = action === "approve" ? "确认通过该申请？" : "确认拒绝该申请？";
  const confirmed = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: "跑手审核",
      content: title,
      confirmText: action === "approve" ? "通过" : "拒绝",
      cancelText: "取消",
      success: (res) => resolve(!!res.confirm),
      fail: () => resolve(false),
    });
  });

  if (!confirmed) return;

  loading.value = true;
  try {
    await post(`/api/v1/admin/runner-applications/${applicationId}/${action}`, {
      reviewReason: action === "approve" ? "管理员通过" : "管理员拒绝",
    });
    uni.showToast({ title: action === "approve" ? "已通过" : "已拒绝", icon: "success" });
    await fetchItems();
  } catch (err) {
    showError((err as string) || '审核失败');
  } finally {
    loading.value = false;
  }
}

onShow(async () => {
  if (!canAccess.value) {
    uni.showToast({ title: "仅管理员可访问", icon: "none" });
    setTimeout(() => {
      uni.reLaunch({ url: "/pages/home/home" });
    }, 1200);
    return;
  }

  await fetchItems();
});
</script>

<template>
  <view class="min-h-screen bg-gray-50 px-4 py-3">
    <view class="mb-3 rounded-xl bg-white px-4 py-3 shadow-sm">
      <view class="text-lg font-bold text-gray-900">跑手审核</view>
      <view class="mt-1 text-xs text-gray-500">管理员审核学生提交的跑手申请。</view>
    </view>

    <!-- 搜索栏 -->
    <view class="mb-3 rounded-xl bg-white px-4 py-3 shadow-sm">
      <view class="flex gap-md items-center">
        <view class="flex-1">
          <t-input
            v-model:value="keyword"
            placeholder="搜索申请账号..."
            clearable
            @confirm="handleSearch"
            @clear="handleClear"
          />
        </view>
        <t-button theme="primary" size="small" @click="handleSearch">搜索</t-button>
      </view>
    </view>

    <view v-if="loading" class="space-y-3">
      <view v-for="i in 3" :key="i" class="bg-white rounded-xl p-4 animate-pulse">
        <view class="h-5 w-3/5 bg-gray-200 rounded mb-3" />
        <view class="h-4 w-4/5 bg-gray-100 rounded mb-2" />
        <view class="h-4 w-2/5 bg-gray-100 rounded" />
      </view>
    </view>

    <view v-else-if="items.length === 0" class="pt-24 space-y-4">
      <t-empty :description="keyword ? '未找到匹配的申请' : '暂无待审核的跑手申请'" />
    </view>

    <view v-else class="space-y-3">
      <view v-for="item in items" :key="item.id" class="bg-white rounded-xl shadow-sm px-4 py-4 space-y-3">
        <view class="flex items-center justify-between">
          <view class="text-base font-semibold text-gray-800">
            {{ item.userAccount || '用户' + item.userId }}
          </view>
          <t-tag :theme="statusMap[item.applyStatus]?.theme || 'default'" variant="light">
            {{ statusMap[item.applyStatus]?.label || item.applyStatus }}
          </t-tag>
        </view>

        <view class="text-sm text-gray-500">申请理由：{{ item.applyReason }}</view>
        <view v-if="item.reviewTime" class="text-xs text-gray-400">审核时间：{{ item.reviewTime }}</view>
        <view v-if="item.reviewReason" class="text-xs text-gray-400">审核说明：{{ item.reviewReason }}</view>

        <view v-if="item.applyStatus === 'PENDING'" class="flex gap-3 pt-2">
          <t-button block theme="success" @click="review(item.id, 'approve')">通过</t-button>
          <t-button block theme="danger" variant="outline" @click="review(item.id, 'reject')">拒绝</t-button>
        </view>
      </view>
    </view>
  </view>
</template>
