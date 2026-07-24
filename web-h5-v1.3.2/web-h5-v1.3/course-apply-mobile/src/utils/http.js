import { ERROR_CODE, ERROR_MESSAGE_MAP, ROUTES } from '@/constants';

const t = (msg) => ERROR_MESSAGE_MAP[msg] || msg;

export function request(url, data, method, options = {}) {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync("token") || "";
    if (import.meta.env.DEV) {
      console.log('[http] request:', { url, method, token: token ? token.substring(0, 20) + '...' : 'NONE', suppressAuthRedirect: options.suppressAuthRedirect });
    }
    const headers = {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {}),
    };

    const requestMethod = (method || 'GET').toUpperCase();

    if ((requestMethod === 'POST' || requestMethod === 'PUT' || requestMethod === 'DELETE') && options.disableIdempotency !== true) {
      const key = options.idempotencyKey || generateIdempotencyKey();
      headers['Idempotency-Key'] = key;
    }

    function generateIdempotencyKey() {
      return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
        const r = (Math.random() * 16) | 0;
        const v = c === 'x' ? r : (r & 0x3) | 0x8;
        return v.toString(16);
      });
    }
    const baseURL = import.meta.env.VITE_API_URL || '';
    // #ifdef MP-WEIXIN
    if (!baseURL && import.meta.env.PROD) {
      console.warn('[http] VITE_API_URL 未配置，小程序将无法发起网络请求，请在 .env.production 或 .env.local 中设置');
    }
    // #endif
    if (import.meta.env.DEV) {
      console.log('【最终请求地址】', baseURL + url);
    }
    uni.request({
      header: headers,
      url: baseURL + url,
      method: requestMethod,
      dataType: "json",
      data,
    success: ({ data, statusCode }) => {
      if (url.includes('/auth/login')) {
        if (data.code === 0) {
          resolve(data.data || data);
        } else {
          reject(t(data.message) || '登录失败');
        }
        return;
      }

      if (statusCode === 200 && data.code === 0) {
        resolve(data.data);
        return;
      }

      if (data && data.code === ERROR_CODE.UNAUTHORIZED) {
        const autoLogout = options.suppressAuthRedirect !== true;
        if (autoLogout) {
          uni.removeStorageSync("token");
          uni.removeStorageSync("refreshToken");
          uni.reLaunch({ url: ROUTES.HOME });
        }
        reject(t(data.message) || "登录已过期");
        return;
      }

      // 其他业务错误 — 拒绝并携带后端消息
      reject(t(data.message) || `请求失败 (${data.code || statusCode})`);
    },
      fail: (err) => {
        console.error("请求异常", err);
        const errMsg = err?.errMsg || err?.message || JSON.stringify(err) || "请求失败";
        reject(errMsg);
      },
    });
  });
}

export const get = (url, data, options) => request(url, data, "GET", options);
export const post = (url, data, options) => request(url, data, "POST", options);
export const put = (url, data, options) => request(url, data, "PUT", options);
export const del = (url, data, options) => request(url, data, "DELETE", options);