<template>
  <view class="min-h-screen bg-gray-50">
    <!-- 用户信息区域 -->
    <view class="bg-white px-xl py-3xl border-b border-gray-200">
      <view class="flex items-center gap-lg mb-lg">
        <t-avatar image="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
        <view class="flex-1">
          <view class="text-h4 font-bold text-gray-900">
            {{ userStore.userName || userStore.loginName || '未登录' }}
          </view>
          <view v-if="isLoggedIn" class="mt-sm text-body-sm text-gray-500">
            {{ userStore.roleLabel }} · {{ userStore.terminalLabel }}
          </view>
        </view>
      </view>
    </view>

    <!-- 功能菜单区域 -->
    <view class="px-xl py-2xl space-y-lg">
      <!-- 未登录：仅显示登录按钮 -->
      <view v-if="!isLoggedIn" class="pt-lg">
        <t-button theme="primary" block @click="goLogin">去登录</t-button>
      </view>

      <template v-else>
      <!-- 跑手申请卡片：STUDENT 角色申请成为跑手 -->
      <view
        v-if="isStudent"
        class="card cursor-pointer hover:shadow-md transition-shadow"
        @click="navigateTo('/pages/student/apply')"
      >
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/runner_application.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">跑手申请</view>
              <view class="text-caption text-gray-500">申请成为跑手，审核通过后可接单</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 我的申请卡片：STUDENT 和 RUNNER 均可查看 -->
      <view
        v-if="isStudent || isRunner"
        class="card cursor-pointer hover:shadow-md transition-shadow"
        @click="navigateTo('/pages/student/runner-application')"
      >
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/Review.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">我的申请</view>
              <view class="text-caption text-gray-500">查看跑手申请记录和状态</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 跑手审核卡片：ADMIN 审核申请 -->
      <view
        v-if="isAdmin"
        class="card cursor-pointer hover:shadow-md transition-shadow"
        @click="navigateTo('/pages/admin/runner-applications')"
      >
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/Review.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">跑手审核</view>
              <view class="text-caption text-gray-500">审核跑手申请</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 用户管理卡片：ADMIN 管理账户 -->
      <view
        v-if="isAdmin"
        class="card cursor-pointer hover:shadow-md transition-shadow"
        @click="navigateTo('/pages/admin/user-management')"
      >
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/user_management.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">用户管理</view>
              <view class="text-caption text-gray-500">管理学生和跑手账户</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 订单管理卡片：ADMIN -->
      <view v-if="isAdmin" class="card cursor-pointer hover:shadow-md transition-shadow" @click="navigateTo('/pages/mine/my-orders?mode=admin')">
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/my_order.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">订单管理</view>
              <view class="text-caption text-gray-500">查看和管理全部订单</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 我的订单卡片：STUDENT / RUNNER -->
      <view v-if="isStudent || isRunner" class="card cursor-pointer hover:shadow-md transition-shadow" @click="navigateTo('/pages/mine/my-orders')">
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/my_order.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">我的订单</view>
              <view class="text-caption text-gray-500">查看已发布或已接取的订单</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 接取的订单卡片：RUNNER -->
      <view v-if="isRunner" class="card cursor-pointer hover:shadow-md transition-shadow" @click="navigateTo('/pages/mine/my-orders?mode=grabbed')">
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/my_order.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">接取的订单</view>
              <view class="text-caption text-gray-500">查看已接取、已完成和已取消的订单</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 修改密码卡片 -->
      <view class="card cursor-pointer hover:shadow-md transition-shadow" @click="handleChangePassword">
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/change_password.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">修改密码</view>
              <view class="text-caption text-gray-500">更新账户密码</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 关于我们卡片 -->
      <view class="card cursor-pointer hover:shadow-md transition-shadow" @click="handleAbout">
        <view class="flex items-center justify-between">
          <view class="flex items-center gap-lg">
            <image src="/static/images/about_us.png" class="w-6 h-6" mode="aspectFit" />
            <view>
              <view class="text-body font-medium text-gray-900">关于我们</view>
              <view class="text-caption text-gray-500">了解应用信息</view>
            </view>
          </view>
          <view class="text-gray-400">›</view>
        </view>
      </view>

      <!-- 退出登录按钮 -->
      <view class="pt-lg">
        <t-button 
          theme="error" 
          block 
          variant="outline"
          @click="handleLogout"
        >
          退出登录
        </t-button>
      </view>
      </template>
    </view>
  </view>
</template>

<script setup lang="ts">
import useUserStore from "@/stores/useUserStore";

const userStore = useUserStore();
const isLoggedIn = computed(() => userStore.isLoggedIn);
const isStudent = computed(() => userStore.role === "STUDENT");
const isRunner = computed(() => userStore.role === "RUNNER");
const isAdmin = computed(() => userStore.role === "ADMIN" || userStore.role === "SUPER_ADMIN");

function goLogin() {
  uni.navigateTo({ url: "/pages/auth/login" });
}

function navigateTo(path: string) {
  uni.navigateTo({ url: path });
}

function handleChangePassword() {
  if (!isLoggedIn.value) {
    goLogin();
    return;
  }
  uni.navigateTo({ url: '/pages/mine/change-password' });
}

function handleAbout() {
  uni.showToast({
    title: "校园跑腿系统 v1.0.0",
    icon: "none",
    duration: 1500,
  });
}

async function handleLogout() {
  await userStore.logout();
  uni.reLaunch({ url: "/pages/home/home" });
}
</script>

<style scoped lang="scss">
@import '../../styles/design-system.scss';

:deep(.t-avatar) {
  --td-avatar-size: 56px;
  border-radius: $radius-xl;
}

:deep(.t-button) {
  border-radius: $radius-lg;
  height: 44px;
}

// 卡片悬停效果
/* #ifdef H5 */
.card {
  cursor: pointer;
  
  &:hover {
    box-shadow: $shadow-md;
  }
}
/* #endif */
</style>
