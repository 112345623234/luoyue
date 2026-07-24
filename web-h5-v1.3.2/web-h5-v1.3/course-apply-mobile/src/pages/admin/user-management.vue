<script setup lang="ts">
import { ref, computed } from "vue";
import { get, post } from "@/utils/http";
import { showError } from '@/utils/toast';

interface UserItem {
  id: string;
  account: string;
  role: string;
  status: number;
  createdAt?: string;
}

const loading = ref(true);
const keyword = ref("");
const users = ref<UserItem[]>([]);
const pageNo = ref(1);
const pageSize = 10;
const total = ref(0);

const totalPages = computed(() => Math.ceil(total.value / pageSize));

const roleLabelMap: Record<string, string> = {
  STUDENT: "学生",
  RUNNER: "跑手",
  ADMIN: "管理员",
  SUPER_ADMIN: "超级管理员",
};

const roleThemeMap: Record<string, string> = {
  STUDENT: "primary",
  RUNNER: "success",
  ADMIN: "warning",
  SUPER_ADMIN: "danger",
};

function handleSearch() {
  pageNo.value = 1;
  fetchUsers();
}

function handleClear() {
  keyword.value = '';
  handleSearch();
}

function goPage(n: number) {
  pageNo.value = n;
  fetchUsers();
}

async function fetchUsers() {
  loading.value = true;
  try {
    const params: any = {
      pageNo: pageNo.value,
      pageSize: pageSize,
    };
    if (keyword.value.trim()) {
      params.account = keyword.value.trim();
    }
    const data = await get("/api/v1/admin/users", params);
    users.value = data?.records || [];
    total.value = data?.total || 0;
  } catch (err) {
    showError((err as string) || '获取用户列表失败');
  } finally {
    loading.value = false;
  }
}

async function handleDemote(user: UserItem) {
  const confirmed = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: "降级跑手",
      content: `确定将跑手「${user.account}」降级为普通学生吗？`,
      success: (res: any) => resolve(res.confirm),
    });
  });
  if (!confirmed) return;

  try {
    await post(`/api/v1/admin/users/${user.id}/demote`, {}, { disableIdempotency: false });
    uni.showToast({ title: "已降级为学生", icon: "success" });
    fetchUsers();
  } catch (err) {
    showError((err as string) || '操作失败');
  }
}

async function handleDelete(user: UserItem) {
  const confirmed = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: "删除用户",
      content: `确定删除用户「${user.account}」吗？此操作不可撤销。`,
      success: (res: any) => resolve(res.confirm),
    });
  });
  if (!confirmed) return;

  try {
    await post(`/api/v1/admin/users/${user.id}/delete`, {});
    uni.showToast({ title: "用户已删除", icon: "success" });
    fetchUsers();
  } catch (err) {
    showError((err as string) || '删除失败');
  }
}

onShow(fetchUsers);
</script>

<template>
  <view class="min-h-screen bg-gray-50 px-xl py-lg">
    <view class="card mb-lg">
      <view class="text-h3 font-bold text-gray-900">用户管理</view>
      <view class="mt-md text-caption text-gray-500">管理学生和跑手账户，支持搜索、降级和删除。</view>
    </view>

    <!-- 搜索栏 -->
    <view class="card mb-lg">
      <view class="flex gap-md items-center">
        <view class="flex-1">
          <t-input
            v-model:value="keyword"
            placeholder="搜索账号..."
            clearable
            @confirm="handleSearch"
            @clear="handleClear"
          />
        </view>
        <t-button theme="primary" size="small" @click="handleSearch">搜索</t-button>
      </view>
    </view>

    <!-- 加载 -->
    <view v-if="loading" class="space-y-lg">
      <view v-for="i in 3" :key="i" class="card animate-pulse">
        <view class="h-5 w-3/5 bg-gray-200 rounded mb-lg" />
        <view class="h-4 w-2/5 bg-gray-100 rounded" />
      </view>
    </view>

    <!-- 空 -->
    <view v-else-if="users.length === 0" class="pt-3xl">
      <t-empty :description="keyword ? '未找到匹配的用户' : '暂无用户'" />
    </view>

    <!-- 用户列表 -->
    <view v-else class="space-y-md mb-lg">
      <view
        v-for="user in users"
        :key="user.id"
        class="card"
      >
        <view class="flex items-center justify-between">
          <view class="flex-1 min-w-0">
            <text class="text-body font-medium text-gray-900 truncate block">{{ user.account }}</text>
            <view class="mt-sm flex items-center gap-sm flex-wrap">
              <t-tag
                size="small"
                :theme="roleThemeMap[user.role] || 'default'"
                variant="light"
              >
                {{ roleLabelMap[user.role] || user.role }}
              </t-tag>
              <t-tag
                size="small"
                :theme="user.status === 1 ? 'success' : 'default'"
                variant="light"
              >
                {{ user.status === 1 ? '正常' : '已禁用' }}
              </t-tag>
            </view>
          </view>

          <view v-if="user.role !== 'ADMIN' && user.role !== 'SUPER_ADMIN'" class="flex gap-sm shrink-0 ml-lg">
            <t-button
              v-if="user.role === 'RUNNER'"
              size="small"
              theme="warning"
              variant="outline"
              @click="handleDemote(user)"
            >
              降级
            </t-button>
            <t-button
              size="small"
              theme="danger"
              variant="outline"
              @click="handleDelete(user)"
            >
              删除
            </t-button>
          </view>

          <view v-else class="shrink-0 ml-lg">
            <t-tag size="small" theme="default" variant="light">受保护</t-tag>
          </view>
        </view>
      </view>
    </view>

    <!-- 分页器 -->
    <view v-if="totalPages > 1" class="card mb-lg">
      <view class="flex items-center justify-between">
        <t-button
          size="small"
          variant="outline"
          :disabled="pageNo <= 1"
          @click="goPage(pageNo - 1)"
        >
          上一页
        </t-button>
        <text class="text-caption text-gray-500">
          第 {{ pageNo }} / {{ totalPages }} 页 (共 {{ total }} 条)
        </text>
        <t-button
          size="small"
          variant="outline"
          :disabled="pageNo >= totalPages"
          @click="goPage(pageNo + 1)"
        >
          下一页
        </t-button>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
@import '../../styles/design-system.scss';

:deep(.t-tag) {
  border-radius: $radius-md;
}

:deep(.t-button) {
  border-radius: $radius-md;
}
</style>
