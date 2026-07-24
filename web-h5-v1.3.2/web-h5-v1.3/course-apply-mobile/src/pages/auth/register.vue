<script setup lang="ts">
import useUserStore from "@/stores/useUserStore";
import { resolveTerminal } from "../../../platform";
import { showError } from '@/utils/toast';
// using auto-imported globals `ref` and `reactive`

const userStore = useUserStore();
const loading = ref(false);
const formRef = ref();
const showPassword = ref(false);
const showConfirmPassword = ref(false);

const formData = reactive({
  account: "",
  password: "",
  confirmPassword: "",
  role: "STUDENT",
  terminal: resolveTerminal(),
});

const rules = {
  account: [
    { required: true, message: "请输入登录名" },
    { min: 3, message: "登录名至少3个字符" },
  ],
  password: [
    { required: true, message: "请输入密码" },
    { min: 6, message: "密码至少6个字符" },
  ],
  confirmPassword: [
    { required: true, message: "请确认密码" },
    {
      validator: (val: string) => val === formData.password,
      message: "两次密码输入不一致",
    },
  ],
};

function formatTerminal(terminal: string) {
  const terminalMap: Record<string, string> = {
    H5: "网页版",
    "mp-weixin": "微信小程序",
    APP: "原生应用",
  };
  return terminalMap[terminal] || terminal;
}

const submit = async () => {
  const vaild = await formRef.value.validate();
  if (vaild !== true) return;
  loading.value = true;
  try {
    const { confirmPassword, ...payload } = formData;
    const res = await userStore.register(payload);
    userStore.setUserInfo(res, { loginName: payload.account, userName: payload.account });
    if (res.refreshToken) {
      uni.setStorageSync("refreshToken", res.refreshToken);
    }
    uni.showToast({ title: "注册成功", icon: "success" });
    setTimeout(() => {
      uni.reLaunch({ url: "/pages/home/home" });
    }, 1500);
  } catch (err: any) {
    showError(err || '注册失败');
  } finally {
    loading.value = false;
  }
};

const goToLogin = () => {
  uni.navigateTo({ url: "/pages/auth/login" });
};

</script>

<template>
  <t-form
    ref="formRef"
    :data="formData"
    :rules="rules"
    show-error-message
    label-width="120"
    label-align="top"
  >
    <t-form-item label="账号" name="account">
      <t-input
        v-model:value="formData.account"
        placeholder="请输入账号"
        clearable
        borderless
      />
    </t-form-item>

    <t-form-item label="密码" name="password">
      <view class="flex items-center gap-2">
        <t-input
          v-model:value="formData.password"
          :type="showPassword ? 'text' : 'password'"
          placeholder="请输入密码"
          clearable
          borderless
          class="flex-1"
        />
        <view class="cursor-pointer px-2" @click="showPassword = !showPassword">
          <image :src="showPassword ? '/static/images/preview-open.png' : '/static/images/preview-close.png'" class="w-5 h-5" mode="aspectFit" />
        </view>
      </view>
    </t-form-item>

    <t-form-item label="确认密码" name="confirmPassword">
      <view class="flex items-center gap-2">
        <t-input
          v-model:value="formData.confirmPassword"
          :type="showConfirmPassword ? 'text' : 'password'"
          placeholder="请再次输入密码"
          clearable
          borderless
          class="flex-1"
        />
        <view class="cursor-pointer px-2" @click="showConfirmPassword = !showConfirmPassword">
          <image :src="showConfirmPassword ? '/static/images/preview-open.png' : '/static/images/preview-close.png'" class="w-5 h-5" mode="aspectFit" />
        </view>
      </view>
    </t-form-item>

    <view class="px-4 pb-2 mt-4 text-sm text-gray-600">
      <view class="mb-2"><text class="font-medium">账户类型：学生</text></view>
      <view class="text-xs text-gray-500">注册后初始为学生账户。如需成为跑手，登陆后可在个人中心提交跑手申请。</view>
    </view>

    <view class="px-4 pb-2 text-xs text-gray-500">
      当前终端：<text class="font-medium">{{ formatTerminal(formData.terminal) }}</text>
    </view>

    <view class="px-4">
      <t-button
        class="mt-6"
        theme="primary"
        block
        shape="round"
        size="large"
        @click="submit"
        :loading="loading"
      >
        注册
      </t-button>
    </view>
  </t-form>

  <view class="mt-6 text-center">
    <text class="text-sm text-gray-500">已有账号？</text>
    <text class="text-sm text-brand font-medium ml-1" @click="goToLogin"
      >去登录</text
    >
  </view>
</template>
