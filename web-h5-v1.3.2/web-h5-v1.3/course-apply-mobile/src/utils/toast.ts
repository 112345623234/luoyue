import type { UniShowToastOptions } from '@dcloudio/types';

/** 显示错误提示（自动无图标 + 2.5s 时长，确保完整显示） */
export function showError(title: string) {
  uni.showToast({ title, icon: 'none', duration: 2500 });
}

/** 显示成功提示 */
export function showSuccess(title: string) {
  uni.showToast({ title, icon: 'success', duration: 2000 });
}

/** 显示信息提示 */
export function showInfo(title: string) {
  uni.showToast({ title, icon: 'none', duration: 2000 });
}
