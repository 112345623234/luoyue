<script setup lang="ts">
// using auto-imported globals `ref` and `reactive`
import { post } from "@/utils/http";
import useUserStore from "@/stores/useUserStore";
import { showError } from '@/utils/toast';

const loading = ref(false);
const timePickerVisible = ref(false);
const userStore = useUserStore();
const canPublish = computed(() => userStore.role === "STUDENT" || userStore.role === "RUNNER");

function formatLocalDateTime(date: Date) {
  const pad = (value: number) => String(value).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
}

const pickerStart = formatLocalDateTime(new Date());
const pickerEnd = formatLocalDateTime(new Date(Date.now() + 1000 * 60 * 60 * 24 * 365));

const formData = reactive({
  title: "",
  description: "",
  pickupAddress: "",
  deliveryAddress: "",
  pickupLatitude: "",
  pickupLongitude: "",
  deliveryLatitude: "",
  deliveryLongitude: "",
  rewardAmountYuan: "",
  acceptTimeoutMinutes: "30",
  expectFinishAt: "",
});

function openTimePicker() {
  timePickerVisible.value = true;
}

function closeTimePicker() {
  timePickerVisible.value = false;
}

function confirmExpectFinishAt(e: any) {
  formData.expectFinishAt = String(e?.value || e?.detail?.value || e || "");
  timePickerVisible.value = false;
}

function goHome() {
  uni.switchTab({ url: "/pages/home/home" });
}

function showFieldError(field: string, label: string) {
  const val = (formData as any)[field];
  if (!val || (typeof val === 'string' && !val.trim())) {
    uni.showToast({ title: `请输入${label}`, icon: "error" });
    return true;
  }
  return false;
}

async function submit() {
  if (!canPublish.value) {
    uni.showToast({ title: "仅学生或跑手账号可发布任务", icon: "error" });
    return;
  }

  if (showFieldError("title", "任务标题")) return;
  if (showFieldError("pickupAddress", "取货地点")) return;
  if (showFieldError("deliveryAddress", "送达地点")) return;
  if (showFieldError("pickupLatitude", "取货纬度")) return;
  if (showFieldError("pickupLongitude", "取货经度")) return;
  if (showFieldError("deliveryLatitude", "送达纬度")) return;
  if (showFieldError("deliveryLongitude", "送达经度")) return;
  if (showFieldError("rewardAmountYuan", "奖励金额")) return;
  if (showFieldError("acceptTimeoutMinutes", "接单超时分钟数")) return;
  if (showFieldError("expectFinishAt", "期望完成时间")) return;

  // basic client-side validation and conversions
  const title = (formData.title || "").trim();
  const pickupAddress = (formData.pickupAddress || "").trim();
  const deliveryAddress = (formData.deliveryAddress || "").trim();

  const pickupLat = Number(formData.pickupLatitude);
  const pickupLon = Number(formData.pickupLongitude);
  const deliveryLat = Number(formData.deliveryLatitude);
  const deliveryLon = Number(formData.deliveryLongitude);

  if (!isFinite(pickupLat) || pickupLat < -90 || pickupLat > 90) {
    uni.showToast({ title: "取货纬度不合法", icon: "error" });
    return;
  }
  if (!isFinite(pickupLon) || pickupLon < -180 || pickupLon > 180) {
    uni.showToast({ title: "取货经度不合法", icon: "error" });
    return;
  }
  if (!isFinite(deliveryLat) || deliveryLat < -90 || deliveryLat > 90) {
    uni.showToast({ title: "送达纬度不合法", icon: "error" });
    return;
  }
  if (!isFinite(deliveryLon) || deliveryLon < -180 || deliveryLon > 180) {
    uni.showToast({ title: "送达经度不合法", icon: "error" });
    return;
  }

  const rewardYuan = Number(formData.rewardAmountYuan);
  if (!isFinite(rewardYuan) || rewardYuan <= 0) {
    uni.showToast({ title: "奖励金额不合法", icon: "error" });
    return;
  }
  const rewardAmountFen = Math.round(rewardYuan * 100);

  const acceptTimeout = parseInt(String(formData.acceptTimeoutMinutes), 10);
  if (!Number.isInteger(acceptTimeout) || acceptTimeout <= 0) {
    uni.showToast({ title: "接单超时分钟数不合法", icon: "error" });
    return;
  }

  const expectFinishAt = String(formData.expectFinishAt || "").trim();
  if (!expectFinishAt || isNaN(new Date(expectFinishAt).getTime())) {
    uni.showToast({ title: "期望完成时间格式不合法，请使用 ISO 格式，例如 2026-04-28T18:30:00", icon: "error" });
    return;
  }

  loading.value = true;
  try {
    const payload = {
      title,
      description: formData.description || undefined,
      pickupAddress,
      deliveryAddress,
      pickupLatitude: pickupLat,
      pickupLongitude: pickupLon,
      deliveryLatitude: deliveryLat,
      deliveryLongitude: deliveryLon,
      rewardAmountFen,
      acceptTimeoutMinutes: acceptTimeout,
      expectFinishAt,
    };

    await post("/api/v1/tasks", payload);
    uni.showToast({ title: "任务已发布", icon: "success" });
    setTimeout(() => {
      uni.reLaunch({ url: "/pages/home/home" });
    }, 1000);
  } catch (err) {
    showError((err as string) || '发布失败');
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <view class="min-h-screen bg-gray-50 px-4 py-3">
    <view v-if="!canPublish" class="rounded-xl bg-white p-4 shadow-sm">
      <view v-if="userStore.role === 'ADMIN' || userStore.role === 'SUPER_ADMIN'">
        <view class="text-lg font-bold text-gray-900">管理员不参与订单发布</view>
        <view class="mt-2 text-sm text-gray-600">管理员账号仅负责用户和跑手审核管理。如需发布任务，请使用学生或跑手账号。</view>
      </view>
      <view v-else>
        <view class="text-lg font-bold text-gray-900">请先登录</view>
        <view class="mt-2 text-sm text-gray-600">仅学生或跑手账号可发布任务。登录后即可发布。</view>
      </view>
      <view class="mt-4">
        <t-button block theme="primary" shape="round" @click="goHome">返回首页</t-button>
      </view>
    </view>

    <template v-else>
    <view class="space-y-3">
      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">任务标题</view>
        <t-input v-model:value="formData.title" placeholder="例如：帮忙取快递" borderless />
      </view>

      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">任务描述</view>
        <textarea
          v-model="formData.description"
          placeholder="补充任务说明（可选）"
          :auto-height="true"
          class="w-full text-sm text-gray-900"
          style="min-height: 80px;"
        />
      </view>

      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">取货地点</view>
        <t-input v-model:value="formData.pickupAddress" placeholder="例如：南门快递点" borderless />
      </view>

      <view class="rounded-xl bg-white px-4 py-3 shadow-sm">
        <view class="text-sm text-gray-500 mb-1">送达地点</view>
        <t-input v-model:value="formData.deliveryAddress" placeholder="例如：3号宿舍楼" borderless />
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
        <view
          class="rounded-lg border border-gray-200 bg-white px-3 py-3 text-sm text-gray-900"
          @click="openTimePicker"
        >
          <text v-if="formData.expectFinishAt">{{ formData.expectFinishAt }}</text>
          <text v-else class="text-gray-400">请选择期望完成时间</text>
        </view>
        <view class="mt-2 text-xs text-gray-500">
          点击选择，提交时会自动按后端接受的时间格式发送。
        </view>
      </view>

      <view class="pt-3">
        <t-button block theme="primary" shape="round" :loading="loading" @click="submit">发布任务</t-button>
      </view>
    </view>

    <t-date-time-picker
      :visible="timePickerVisible"
      mode="minute"
      title="选择期望完成时间"
      format="YYYY-MM-DDTHH:mm:ss"
      :start="pickerStart"
      :end="pickerEnd"
      @confirm="confirmExpectFinishAt"
      @cancel="closeTimePicker"
      @close="closeTimePicker"
    />
    </template>
  </view>
</template>
