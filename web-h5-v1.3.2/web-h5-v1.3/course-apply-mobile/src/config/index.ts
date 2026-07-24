// ============================================================
// 集中配置 — 从环境变量读取所有可配置项
// ============================================================

/** API 基础地址 */
export const API_BASE_URL = import.meta.env.VITE_API_URL || '';

/** API 版本前缀 */
export const API_PREFIX = '/api/v1';

/** 拼接完整 API 地址 */
export function apiUrl(path: string): string {
  const base = API_BASE_URL;
  const cleanPath = path.startsWith('/') ? path : `/${path}`;
  return `${base}${API_PREFIX}${cleanPath}`;
}

/** 微信小程序 AppID */
export const MP_APPID = import.meta.env.VITE_MP_APPID || '';

/** 静态资源 CDN 地址 */
export const ASSETS_URL = import.meta.env.VITE_ASSETS_URL || '';

/** 是否为开发环境 */
export const IS_DEV = import.meta.env.DEV;

/** 是否为生产环境 */
export const IS_PROD = import.meta.env.PROD;

/** 当前构建模式 */
export const MODE = import.meta.env.MODE;
