<script setup lang="ts">
import { ref } from "vue";
import { get, put } from "@/utils/http";
import useUserStore from "@/stores/useUserStore";
import { showError } from '@/utils/toast';

const userStore = useUserStore();
const loading = ref(false);
const taskId = ref("");

const formData = ref({
  title: "",
  description: "",
  pickupAddress: "",
  deliveryAddress: "",
  pickupLatitude: "",
  pickupLongitude: "",
  deliveryLatitude: "",
  deliveryLongitude: "",
  rewardAmountYuan: "",
  acceptTimeoutMinutes: "",
  expectFinishAt: "",
});

async function loadTask() {
  try {
    const data = await get(`/api/v1/tasks/${taskId.value}`);
    formData.value.title = data.title || "";
    formData.value.description = data.description || "";
    formData.value.pickupAddress = data.pickupAddress || "";
    formData.value.deliveryAddress = data.deliveryAddress || "";
    formData.value.pickupLatitude = data.pickupLatitude != null ? String(data.pickupLatitude) : "";
    formData.value.pickupLongitude = data.pickupLongitude != null ? String(data.pickupLongitude) : "";
    formData.value.deliveryLatitude = data.deliveryLatitude != null ? String(data.deliveryLatitude) : "";
    formData.value.deliveryLongitude = data.deliveryLongitude != null ? String(data.deliveryLongitude) : "";
    formData.value.rewardAmountYuan = data.rewardAmountFen ? String(data.rewardAmountFen / 100) : "";
    formData.value.acceptTimeoutMinutes = data.acceptTimeoutMinutes != null ? String(data.acceptTimeoutMinutes) : "30";
    formData.value.expectFinishAt = data.expectFinishAt || "";
  } catch (err) {
    uni.showToast({ title: "加载任务失败", icon: "error" });
    setTimeout(() => uni.navigateBack(), 1000);
  }
}

async function submit() {
  const t = formData.value.title.trim();
  const pa = formData.value.pickupAddress.trim();
  const da = formData.value.deliveryAddress.trim();
  if (!t) { uni.showToast({ title: "请输入任务标题", icon: "error" }); return; }
  if (!pa) { uni.showToast({ title: "请输入取货地点", icon: "error" }); return; }
  if (!da) { uni.showToast({ title: "请输入送达地点", icon: "error" }); return; }

  const pickupLat = Number(formData.value.pickupLatitude);
  const pickupLon = Number(formData.value.pickupLongitude);
  const deliveryLat = Number(formData.value.deliveryLatitude);
  const deliveryLon = Number(formData.value.deliveryLongitude);
  if (!isFinite(pickupLat) || pickupLat < -90 || pickupLat > 90) { uni.showToast({ title: "取货纬度不合法", icon: "error" }); return; }
  if (!isFinite(pickupLon) || pickupLon < -180 || pickupLon > 180) { uni.showToast({ title: "取货经度不合法", icon: "error" }); return; }
  if (!isFinite(deliveryLat) || deliveryLat < -90 || deliveryLat > 90) { uni.showToast({ title: "送达纬度不合法", icon: "error" }); return; }
  if (!isFinite(deliveryLon) || deliveryLon < -180 || deliveryLon > 180) { uni.showToast({ title: "送达经度不合法", icon: "error" }); return; }

  const rewardYuan = Number(formData.value.rewardAmountYuan);
  if (!isFinite(rewardYuan) || rewardYuan <= 0) { uni.showToast({ title: "奖励金额不合法", icon: "error" }); return; }
  const rewardAmountFen = Math.round(rewardYuan * 100);

  const acceptTimeout = parseInt(formData.value.acceptTimeoutMinutes, 10);
  if (!Number.isInteger(acceptTimeout) || acceptTimeout <= 0) { uni.showToast({ title: "接单超时分钟数不合法", icon: "error" }); return; }

  const expectFinishAt = formData.value.expectFinishAt.trim();
  if (!expectFinishAt || isNaN(new Date(expectFinishAt).getTime())) { uni.showToast({ title: "期望完成时间格式不合法，请使用 ISO 格式，例如 2026-04-28T18:30:00", icon: "error" }); return; }

  loading.value = true;
  try {
    await put(`/api/v1/tasks/${taskId.value}`, {
      title: t,
      description: formData.value.description || undefined,
      pickupAddress: pa,
      deliveryAddress: da,
      pickupLatitude: pickupLat,
      pickupLongitude: pickupLon,
      deliveryLatitude: deliveryLat,
      deliveryLongitude: deliveryLon,
      rewardAmountFen,
      acceptTimeoutMinutes: acceptTimeout,
      expectFinishAt,
    });
    uni.showToast({ title: "修改成功", icon: "success" });
    setTimeout(() => uni.navigateBack(), 800);
  } catch (err) {
    showError((err as string) || '修改失败');
  } finally {
    loading.value = false;
  }
}

onLoad((options: any) => {
  taskId.value = String(options?.taskId || "");
  loadTask();
});
</script>

<template>
  <view class="min-h-screen bg-gray-50 px-4 py-3">
    <view class="mb-3 rounded-xl bg-white px-4 py-3 shadow-sm">
      <view class="text-lg font-bold text-gray-900">编辑任务</view>
      <view class="mt-1 text-xs text-gray-500">修改后保存即可更新任务信息。</view>
    </view>

    <view class="space-y-3">
      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">任务标题</view>
        <t-input v-model:value="formData.title" placeholder="任务标题" borderless />
      </view>

      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">任务描述</view>
        <textarea v-model="formData.description" placeholder="补充说明（可选）" :auto-height="true"
          class="w-full text-sm text-gray-900" style="min-height: 80px;" />
      </view>

      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">取货地点</view>
        <t-input v-model:value="formData.pickupAddress" placeholder="取货地点" borderless />
      </view>

      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">送达地点</view>
        <t-input v-model:value="formData.deliveryAddress" placeholder="送达地点" borderless />
      </view>

      <view class="grid grid-cols-2 gap-3">
        <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
          <view class="text-sm text-gray-500 mb-1">取货纬度</view>
          <t-input v-model:value="formData.pickupLatitude" placeholder="31.23" borderless />
        </view>
        <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
          <view class="text-sm text-gray-500 mb-1">取货经度</view>
          <t-input v-model:value="formData.pickupLongitude" placeholder="121.47" borderless />
        </view>
      </view>

      <view class="grid grid-cols-2 gap-3">
        <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
          <view class="text-sm text-gray-500 mb-1">送达纬度</view>
          <t-input v-model:value="formData.deliveryLatitude" placeholder="31.22" borderless />
        </view>
        <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
          <view class="text-sm text-gray-500 mb-1">送达经度</view>
          <t-input v-model:value="formData.deliveryLongitude" placeholder="121.45" borderless />
        </view>
      </view>

      <view class="grid grid-cols-2 gap-3">
        <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
          <view class="text-sm text-gray-500 mb-1">奖励金额（元）</view>
          <t-input v-model:value="formData.rewardAmountYuan" placeholder="5.00" borderless />
        </view>
        <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
          <view class="text-sm text-gray-500 mb-1">接单超时（分钟）</view>
          <t-input v-model:value="formData.acceptTimeoutMinutes" placeholder="30" borderless />
        </view>
      </view>

      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">期望完成时间</view>
        <t-input v-model:value="formData.expectFinishAt" placeholder="2026-05-03T18:00:00" borderless />
        <view class="mt-2 text-xs text-gray-500">格式示例：2026-05-03T18:00:00</view>
      </view>

      <view class="pt-3">
        <t-button block theme="primary" shape="round" :loading="loading" @click="submit">保存修改</t-button>
      </view>
    </view>
  </view>
</template>
