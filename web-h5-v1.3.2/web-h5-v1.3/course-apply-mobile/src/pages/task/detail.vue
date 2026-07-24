<template>
  <view class="min-h-screen bg-gray-50 px-xl py-lg">
    <!-- 加载骨架屏 -->
    <view v-if="loading && !detail" class="animate-pulse">
      <view class="card mb-lg">
        <view class="h-6 w-3/5 bg-gray-200 rounded mb-lg" />
        <view class="h-4 w-full bg-gray-100 rounded mb-md" />
        <view class="h-4 w-5/6 bg-gray-100 rounded" />
      </view>
    </view>

    <!-- 任务详情 -->
    <view v-else-if="detail" class="space-y-lg">
      <!-- 标题卡片 -->
      <view class="card">
        <view class="flex items-start justify-between gap-lg mb-lg">
          <view class="flex-1">
            <view class="text-h3 font-bold text-gray-900">{{ detail.title }}</view>
          </view>
          <t-tag 
            size="small"
            variant="light" 
            :theme="statusTheme(detail.status)"
          >
            {{ statusLabelMap[detail.status] || detail.status }}
          </t-tag>
        </view>
        <view class="text-body-sm text-gray-600">{{ detail.description }}</view>
      </view>

      <!-- 基本信息卡片 -->
      <view class="card">
        <view class="text-h4 font-bold text-gray-900 mb-lg">基本信息</view>
        <view class="space-y-lg">
          <!-- 取货地址 -->
          <view class="flex items-start gap-lg">
            <view class="text-caption text-gray-500 shrink-0 w-20">取货地址</view>
            <view class="text-body-sm text-gray-600 flex-1">{{ detail.pickupAddress }}</view>
          </view>
          
          <!-- 送达地址 -->
          <view class="flex items-start gap-lg">
            <view class="text-caption text-gray-500 shrink-0 w-20">送达地址</view>
            <view class="text-body-sm text-gray-600 flex-1">{{ detail.deliveryAddress }}</view>
          </view>
          
          <!-- 分割线 -->
          <view class="border-t border-gray-200" />
          
          <!-- 金额、匹配分、距离 -->
          <view class="grid grid-cols-3 gap-lg">
            <view class="text-center">
              <view class="text-caption text-gray-500 mb-sm">奖励金额</view>
              <view class="text-h4 font-bold text-error">
                ¥{{ formatPrice(detail.rewardAmountFen || 0) }}
              </view>
            </view>
            <view class="text-center">
              <view class="text-caption text-gray-500 mb-sm">匹配分</view>
              <view class="text-h4 font-bold text-primary">{{ detail.matchScore ?? 0 }}</view>
            </view>
            <view class="text-center">
              <view class="text-caption text-gray-500 mb-sm">距离</view>
              <view class="text-h4 font-bold text-gray-900">{{ detail.distanceKm ?? 0 }} km</view>
            </view>
          </view>
        </view>
      </view>

      <!-- 学生提示卡片（仅非自己的任务） -->
      <view v-if="userStore.role === 'STUDENT' && !isOwner" class="card bg-warning-lightest border border-warning-light">
        <view class="text-h4 font-bold text-gray-900 mb-lg">提示信息</view>
        <view class="space-y-md">
          <view class="flex items-center gap-md">
            <view class="text-warning">•</view>
            <view class="text-body-sm text-gray-700">当前账号为学生端，仅可查看任务详情。</view>
          </view>
          <view class="flex items-center gap-md">
            <view class="text-warning">•</view>
            <view class="text-body-sm text-gray-700">如需接单，请先完成跑手申请并通过审核。</view>
          </view>
        </view>
      </view>

      <!-- 管理员提示卡片 -->
      <view v-if="isAdmin" class="card bg-info-lightest border border-info-light">
        <view class="text-h4 font-bold text-gray-900 mb-lg">管理员操作</view>
        <view class="space-y-md">
          <view class="flex items-center gap-md">
            <view class="text-info">•</view>
            <view class="text-body-sm text-gray-700">当前账号为管理员，可编辑或下架任务。</view>
          </view>
          <view class="flex items-center gap-md">
            <view class="text-info">•</view>
            <view class="text-body-sm text-gray-700">如需发布或接单，请使用学生或跑手账号。</view>
          </view>
        </view>
      </view>

      <!-- 跑手操作按钮 -->
      <view v-if="isRunner" class="grid grid-cols-2 gap-lg">
        <t-button 
          theme="primary" 
          block 
          :loading="loading" 
          :disabled="!canGrab"
          @click="grabTask"
        >
          抢单
        </t-button>
        <t-button 
          theme="success" 
          block 
          :loading="loading" 
          :disabled="!canComplete"
          @click="completeTask"
        >
          完成
        </t-button>
      </view>

      <!-- 编辑 / 取消 / 返回按钮 -->
      <view class="pt-md flex gap-md">
        <t-button
          v-if="canEdit"
          theme="warning"
          @click="goEdit"
        >
          编辑
        </t-button>
        <t-button
          v-if="canCancel"
          theme="danger"
          :loading="loading"
          @click="cancelTask"
        >
          取消订单
        </t-button>
        <t-button
          class="flex-1"
          variant="outline"
          @click="backToHome"
        >
          返回任务大厅
        </t-button>
      </view>
    </view>

    <!-- 空状态 -->
    <view v-else class="pt-3xl">
      <t-empty description="未找到任务详情" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { get, post } from "@/utils/http";
import useUserStore from "@/stores/useUserStore";
import { showError } from '@/utils/toast';

interface TaskDetail {
  taskId: string;
  title: string;
  description: string;
  pickupAddress: string;
  deliveryAddress: string;
  rewardAmountFen: number;
  status: string;
  publisherId?: string;
  assignedRunnerId?: string;
  createdAt?: string;
  expectFinishAt?: string;
  acceptTimeoutAt?: string;
  republishCount?: number;
  matchScore?: number;
  distanceKm?: number;
}

const taskId = ref("");
const loading = ref(false);
const detail = ref<TaskDetail | null>(null);
const userStore = useUserStore();

const isRunner = computed(() => userStore.role === "RUNNER");
const isAdmin = computed(() => userStore.role === "ADMIN" || userStore.role === "SUPER_ADMIN");
const isOwner = computed(() => detail.value?.publisherId === String(userStore.userId));
const canGrab = computed(() => isRunner.value && detail.value?.status === "OPEN");
const canComplete = computed(() => isRunner.value && detail.value?.status === "GRABBED");
const canEdit = computed(() => {
  if (!detail.value) return false;
  return detail.value.status === "OPEN" && (isOwner.value || isAdmin.value);
});

const canCancel = computed(() => {
  if (!detail.value) return false;
  const cancellable = detail.value.status === "OPEN" || detail.value.status === "GRABBED";
  return cancellable && (isOwner.value || isAdmin.value);
});

const statusLabelMap: Record<string, string> = {
  OPEN: "可抢",
  GRABBED: "已抢",
  COMPLETED: "已完成",
  TIMEOUT: "已超时",
  CANCELLED: "已取消",
};

const statusThemeMap: Record<string, string> = {
  OPEN: "success",
  GRABBED: "warning",
  COMPLETED: "default",
  TIMEOUT: "default",
  CANCELLED: "default",
};

function statusTheme(status: string): string {
  return statusThemeMap[status] || "default";
}

function formatPrice(fen: number) {
  return (fen / 100).toFixed(2);
}

async function loadDetail(id: string) {
  if (!id) return;
  loading.value = true;
  try {
    detail.value = await get(`/api/v1/tasks/${id}`);
  } catch (err) {
    showError((err as string) || '获取任务详情失败');
  } finally {
    loading.value = false;
  }
}

function goEdit() {
  uni.navigateTo({ url: `/pages/task/edit?taskId=${taskId.value}` });
}

function backToHome() {
  uni.switchTab({ url: "/pages/home/home" });
}

async function cancelTask() {
  if (!taskId.value) return;
  uni.showModal({
    title: "确认取消",
    content: "取消后订单将不再显示在任务大厅，确定继续？",
    success: async (res) => {
      if (!res.confirm) return;
      loading.value = true;
      try {
        await post(`/api/v1/tasks/${taskId.value}/cancel`, {});
        uni.showToast({ title: "订单已取消", icon: "success" });
        await loadDetail(taskId.value);
      } catch (err) {
        showError((err as string) || '取消失败');
      } finally {
        loading.value = false;
      }
    },
  });
}

async function grabTask() {
  if (!taskId.value) return;
  loading.value = true;
  try {
    await post(`/api/v1/tasks/${taskId.value}/grab`, {});
    uni.showToast({ title: "抢单成功", icon: "success" });
    await loadDetail(taskId.value);
  } catch (err) {
    showError((err as string) || '抢单失败');
  } finally {
    loading.value = false;
  }
}

async function completeTask() {
  if (!taskId.value) return;
  loading.value = true;
  try {
    await post(`/api/v1/tasks/${taskId.value}/complete`, {});
    uni.showToast({ title: "任务已完成", icon: "success" });
    await loadDetail(taskId.value);
  } catch (err) {
    showError((err as string) || '完成失败');
  } finally {
    loading.value = false;
  }
}

onLoad((options) => {
  taskId.value = String(options?.taskId || "");
  loadDetail(taskId.value);
});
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
</style>