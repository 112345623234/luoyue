<script setup lang="ts">
import { showError } from "@/utils/toast";
import useUserStore from "@/stores/useUserStore";
import { resolveTerminal } from "../../../platform";

const userStore = useUserStore();
const loading = ref(false);
const formRef = ref();
const showPassword = ref(false);

const formData = reactive({
  account: "",
  password: "",
  terminal: resolveTerminal(),
});

const rules = {
  account: [{ required: true, message: "请输入账号" }],
  password: [{ required: true, message: "请输入密码" }],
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
  let valid: any = undefined;
  try {
    valid = await formRef.value?.validate?.();
  } catch (e) {
    console.warn('[login] validate threw', e);
  }
  if (import.meta.env.DEV) console.log('[login] validate result:', valid, 'formData:', JSON.parse(JSON.stringify(formData)));

  const hasInput = !!(formData.account && formData.password);
  if (valid !== true && !(valid && (typeof valid === 'object' && (valid.result === true || valid.valid === true))) && !hasInput) {
    return;
  }

  loading.value = true;
  try {
    if (import.meta.env.DEV) console.log('[login] sending request with', JSON.parse(JSON.stringify(formData)));
    // 🔥 核心：调用仓库的登录方法（完全保留你的原有逻辑）
    const res = await userStore.login(formData);
    if (import.meta.env.DEV) console.log('[login] response:', res);
    
    userStore.setUserInfo(res, { loginName: formData.account, userName: formData.account });
    if (res.refreshToken) {
      uni.setStorageSync("refreshToken", res.refreshToken);
    }
    
    uni.showToast({ title: '登录成功', icon: 'success' });
    setTimeout(() => {
      uni.reLaunch({ url: '/pages/home/home' });
    }, 1500);
  } catch (err: any) {
    console.error('[login] error:', err);
    showError((err && String(err)) || '登录失败');
  } finally {
    loading.value = false;
  }
};

const goToRegister = () => {
  uni.navigateTo({ url: "/pages/auth/register" });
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
          borderless
          class="flex-1"
        />
        <view class="cursor-pointer px-2" @click="showPassword = !showPassword">
          <image :src="showPassword ? '/static/images/preview-open.png' : '/static/images/preview-close.png'" class="w-5 h-5" mode="aspectFit" />
        </view>
      </view>
    </t-form-item>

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
        登录
      </t-button>
    </view>
  </t-form>

  <view class="mt-6 text-center">
    <text class="text-sm text-gray-500">没有账号？</text>
    <text class="text-sm text-brand font-medium ml-1" @click="goToRegister"
      >去注册</text
    >
  </view>
</template>

<style scoped>
/* #ifdef H5 */
/* 屏蔽浏览器自带的密码可见性按钮，避免与自定义图标重叠 */
input[type="password"]::-ms-reveal,
input[type="password"]::-webkit-credentials-auto-fill-button {
  display: none !important;
}
/* #endif */

/* 你原有样式保留 */
.flex {
  display: flex;
}
.items-center {
  align-items: center;
}
.gap-2 {
  gap: 16rpx;
}
.flex-1 {
  flex: 1;
}
/* #ifdef H5 || APP-PLUS */
.cursor-pointer {
  cursor: pointer;
}
/* #endif */
.px-2 {
  padding: 0 16rpx;
}
.px-4 {
  padding: 0 32rpx;
}
.pb-2 {
  padding-bottom: 16rpx;
}
.mt-6 {
  margin-top: 48rpx;
}
.text-xs {
  font-size: 24rpx;
}
.text-sm {
  font-size: 28rpx;
}
.text-gray-500 {
  color: #999;
}
.font-medium {
  font-weight: 500;
}
.text-brand {
  color: #007aff;
}
.text-center {
  text-align: center;
}
.w-5 {
  width: 40rpx;
}
.h-5 {
  height: 40rpx;
}
</style>