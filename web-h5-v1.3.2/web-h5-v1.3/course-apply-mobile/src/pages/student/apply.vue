<script setup lang="ts">
import { post } from "@/utils/http";
import useUserStore from "@/stores/useUserStore";
import { showError } from '@/utils/toast';

const userStore = useUserStore();
const loading = ref(false);

const isLoggedIn = computed(() => !!userStore.userId);
const canApply = computed(() => userStore.role === "STUDENT");

onMounted(() => {
  if (!isLoggedIn.value) {
    uni.showToast({ title: "请先登录", icon: "none" });
    setTimeout(() => {
      uni.reLaunch({ url: "/pages/auth/login" });
    }, 1500);
    return;
  }

  if (!canApply.value) {
    uni.showToast({ title: "仅学生账号可提交申请", icon: "none" });
    setTimeout(() => {
      uni.switchTab({ url: "/pages/mine/mine" });
    }, 1500);
  }
});

const applyReason = ref("");

async function submit() {
  if (!canApply.value) {
    uni.showToast({ title: "仅学生账号可申请", icon: "none" });
    return;
  }

  const reason = applyReason.value.trim();
  if (!reason) {
    uni.showToast({ title: "请输入申请理由", icon: "error" });
    return;
  }

  loading.value = true;
  try {
    const result = await post("/api/v1/runners/apply", { applyReason: reason });
    if (result?.id) {
      uni.setStorageSync("runnerApplicationId", result.id);
    }
    uni.showToast({ title: "申请已提交", icon: "success" });
    setTimeout(() => {
      uni.switchTab({ url: "/pages/mine/mine" });
    }, 1000);
  } catch (err) {
    showError((err as string) || '申请失败');
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <view class="min-h-screen bg-gray-50 px-4 py-3">
    <view class="mb-3 rounded-xl bg-white px-4 py-3 shadow-sm">
      <view class="text-lg font-bold text-gray-900">跑手申请</view>
      <view class="mt-1 text-xs text-gray-500">提交申请后需要管理员审核，通过后才能抢单。</view>
    </view>

    <view class="rounded-xl bg-white px-4 py-3 shadow-sm mb-5">
      <view class="text-sm text-gray-500 mb-1">申请理由</view>
      <textarea
        v-model="applyReason"
        placeholder="说明你想成为跑手的原因"
        :auto-height="true"
        class="w-full text-sm text-gray-900"
        style="min-height: 100px;"
      />
    </view>

    <t-button block theme="primary" shape="round" :loading="loading" @click="submit">提交申请</t-button>
  </view>
</template>
