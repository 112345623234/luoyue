<script setup lang="ts">
import { ref } from "vue";
import { get, post } from "@/utils/http";
import useUserStore from "@/stores/useUserStore";

interface RecordItem {
  id: number;
  userId: number;
  applyStatus: string;
  applyReason: string;
  reviewerId?: number;
  reviewTime?: string;
  reviewReason?: string;
}

const loading = ref(true);
const refreshing = ref(false);
const record = ref<RecordItem | null>(null);
const userStore = useUserStore();

const statusMap: Record<string, string> = {
  PENDING: "待审核",
  APPROVED: "已通过",
  REJECTED: "已拒绝",
};

const needRefresh = computed(() => {
  return record.value?.applyStatus === "APPROVED" && userStore.role === "STUDENT";
});

function goApply() {
  uni.navigateTo({ url: '/pages/student/apply' });
}

async function handleRefreshRole() {
  refreshing.value = true;
  try {
    const refreshToken = uni.getStorageSync("refreshToken");
    if (!refreshToken) {
      uni.showToast({ title: "请重新登录以生效跑手权限", icon: "none" });
      return;
    }
    const data = await post("/api/v1/auth/refresh", {}, {
      headers: { "X-Refresh-Token": refreshToken },
      disableIdempotency: true,
    });
    userStore.setUserInfo(
      { token: data.token, userId: data.userId, role: data.role, terminal: data.terminal },
      { loginName: userStore.loginName, userName: userStore.userName },
    );
    uni.setStorageSync("refreshToken", data.refreshToken);
    uni.showToast({ title: "跑手权限已生效", icon: "success" });
  } catch (err) {
    uni.showToast({ title: "刷新失败，请重新登录", icon: "none" });
  } finally {
    refreshing.value = false;
  }
}

async function fetchRecord() {
  loading.value = true;
  try {
    record.value = await get("/api/v1/runners/apply/latest");
    if (record.value?.id) {
      uni.setStorageSync("runnerApplicationId", record.value.id);
    }
  } catch (err) {
    record.value = null;
  } finally {
    loading.value = false;
  }
}

onShow(fetchRecord);
</script>

<template>
  <view class="min-h-screen bg-gray-50 px-4 py-3">
    <view v-if="loading" class="space-y-3">
      <view
        v-for="i in 3"
        :key="i"
        class="bg-white rounded-xl p-4 animate-pulse"
      >
        <view class="h-5 w-3/5 bg-gray-200 rounded mb-3" />
        <view class="h-4 w-4/5 bg-gray-100 rounded mb-2" />
        <view class="h-4 w-2/5 bg-gray-100 rounded" />
      </view>
    </view>

    <view v-else-if="!record" class="pt-24 space-y-4">
      <t-empty description="暂无跑手申请记录" />
      <view class="px-8">
        <t-button block theme="primary" shape="round" @click="goApply">去申请跑手</t-button>
      </view>
    </view>

    <view v-else class="space-y-3">
      <view class="bg-white rounded-xl shadow-sm px-4 py-4 space-y-2">
        <view class="flex items-center justify-between">
          <text class="text-base font-semibold text-gray-800">我的跑手申请</text>
          <t-tag :theme="record.applyStatus === 'APPROVED' ? 'success' : 'primary'" variant="light">
            {{ statusMap[record.applyStatus] || record.applyStatus }}
          </t-tag>
        </view>
        <view class="text-sm text-gray-500">申请理由：{{ record.applyReason }}</view>
        <view v-if="record.reviewTime" class="text-xs text-gray-400">审核时间：{{ record.reviewTime }}</view>
        <view v-if="record.reviewReason" class="text-xs text-gray-400">审核说明：{{ record.reviewReason }}</view>
      </view>

      <view v-if="needRefresh" class="bg-warning-lightest rounded-xl border border-warning-light px-4 py-4">
        <view class="text-sm font-medium text-gray-800 mb-2">申请已通过审核</view>
        <view class="text-xs text-gray-500 mb-3">刷新权限后即可开始接单，无需重新登录。</view>
        <t-button block theme="primary" shape="round" size="small" :loading="refreshing" @click="handleRefreshRole">
          刷新跑手权限
        </t-button>
      </view>
    </view>
  </view>
</template>
