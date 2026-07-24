<script setup lang="ts">
import { post } from '@/utils/http.js';
import useUserStore from '@/stores/useUserStore';
import { showError } from '@/utils/toast';

const userStore = useUserStore();
const loading = ref(false);
const formRef = ref();
const showOldPassword = ref(false);
const showNewPassword = ref(false);

const formData = reactive({
  oldPassword: '',
  newPassword: ''
});

const rules = {
  oldPassword: [{ required: true, message: '请输入旧密码' }],
  newPassword: [{ required: true, message: '请输入新密码' }]
};

const submit = async () => {
  let valid: any = undefined;
  try {
    valid = await formRef.value?.validate?.();
  } catch (e) {
    console.warn('[change-password] validate threw', e);
  }
  const hasInput = !!(formData.oldPassword && formData.newPassword);
  if (valid !== true && !(valid && (typeof valid === 'object' && (valid.result === true || valid.valid === true))) && !hasInput) {
    return;
  }

  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
    setTimeout(() => {
        uni.reLaunch({ url: '/pages/home/home' });
      }, 800);
    return;
  }

  loading.value = true;
  try {
    await post('/api/v1/auth/change-password', {
      oldPassword: formData.oldPassword,
      newPassword: formData.newPassword
    }, { suppressAuthRedirect: true });
    uni.showToast({ title: '修改成功，请重新登录', icon: 'success' });
    setTimeout(async () => {
      await userStore.logout();
      uni.reLaunch({ url: '/pages/home/home' });
    }, 800);
  } catch (err: any) {
    console.error('[change-password] error:', err);
    // structured 401 error from http when suppressAuthRedirect was set
    if (err && typeof err === 'object' && err.code === 40101) {
      uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
      setTimeout(() => {
        uni.reLaunch({ url: '/pages/home/home' });
      }, 800);
      return;
    }
    showError((err && (err.message || String(err))) || '修改失败');
  } finally {
    loading.value = false;
  }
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
    <t-form-item label="旧密码" name="oldPassword">
      <view class="flex items-center gap-2">
        <t-input v-model:value="formData.oldPassword" :type="showOldPassword ? 'text' : 'password'" placeholder="请输入旧密码" clearable borderless class="flex-1" />
        <view class="cursor-pointer px-2" @click="showOldPassword = !showOldPassword">
          <image :src="showOldPassword ? '/static/images/preview-open.png' : '/static/images/preview-close.png'" class="w-5 h-5" mode="aspectFit" />
        </view>
      </view>
    </t-form-item>

    <t-form-item label="新密码" name="newPassword">
      <view class="flex items-center gap-2">
        <t-input v-model:value="formData.newPassword" :type="showNewPassword ? 'text' : 'password'" placeholder="请输入新密码（至少8位）" clearable borderless class="flex-1" />
        <view class="cursor-pointer px-2" @click="showNewPassword = !showNewPassword">
          <image :src="showNewPassword ? '/static/images/preview-open.png' : '/static/images/preview-close.png'" class="w-5 h-5" mode="aspectFit" />
        </view>
      </view>
    </t-form-item>

    <view class="px-4">
      <t-button class="mt-6" theme="primary" block shape="round" size="large" @click="submit" :loading="loading">
        提交
      </t-button>
    </view>
  </t-form>
</template>

<style scoped lang="scss">
@import '../../styles/design-system.scss';

:deep(.t-button) {
  border-radius: $radius-lg;
  height: 44px;
}
</style>
