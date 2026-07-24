// ============================================================
// 业务常量 — 集中管理错误码、角色、平台等常量
// ============================================================

/** API 错误码 */
export const ERROR_CODE = {
  SUCCESS: 0,
  PARAM_ERROR: 40001,
  UNAUTHORIZED: 40101,
  FORBIDDEN: 40301,
  NOT_FOUND: 40401,
  CONFLICT_TASK_GRABBED: 40911,
  CONFLICT_DUPLICATE: 40912,
  CONFLICT_LOCK_FAILED: 40913,
  CONFLICT_RUNNER_NOT_APPROVED: 40303,
  RATE_LIMITED: 42901,
  SYSTEM_ERROR: 50000,
} as const;

/** 用户角色 */
export const ROLE = {
  SUPER_ADMIN: 'SUPER_ADMIN',
  ADMIN: 'ADMIN',
  RUNNER: 'RUNNER',
  STUDENT: 'STUDENT',
} as const;

/** 终端类型 */
export const TERMINAL = {
  H5: 'H5',
  APP: 'APP',
  MP_WEIXIN: 'MP-WEIXIN',
} as const;

/** 终端中文映射 */
export const TERMINAL_LABEL: Record<string, string> = {
  H5: '网页版',
  'mp-weixin': '微信小程序',
  APP: '原生应用',
};

/** 角色中文映射 */
export const ROLE_LABEL: Record<string, string> = {
  STUDENT: '学生',
  RUNNER: '跑手',
  ADMIN: '管理员',
  SUPER_ADMIN: '超级管理员',
};

/** 后端错误消息 → 中文映射 */
export const ERROR_MESSAGE_MAP: Record<string, string> = {
  INVALID_CREDENTIALS: '账号或密码错误',
  ACCOUNT_DISABLED: '账号已被禁用，请联系管理员',
  ACCOUNT_ALREADY_EXISTS: '账号已存在',
  TASK_NOT_FOUND: '订单不存在',
  TASK_NOT_OPEN: '订单状态不允许此操作',
  TASK_ALREADY_GRABBED: '订单已被其他跑手抢走',
  TASK_ALREADY_CANCELLED: '订单已取消',
  NOT_TASK_OWNER: '无权操作此订单',
  INTERNAL_ERROR: '服务器内部错误，请稍后重试',
  UNAUTHORIZED: '登录已过期，请重新登录',
  OLD_PASSWORD_INCORRECT: '请输入正确旧密码',
  'password requires digit': '新密码需包含数字',
  'password requires uppercase letter': '新密码需包含大写字母',
  'password length not enough': '新密码长度至少8位',
};

/** 路由路径 */
export const ROUTES = {
  HOME: '/pages/home/home',
  LOGIN: '/pages/auth/login',
  REGISTER: '/pages/auth/register',
  MINE: '/pages/mine/mine',
  TASK_DETAIL: '/pages/task/detail',
  TASK_EDIT: '/pages/task/edit',
  PUBLISH: '/pages/student/publish',
  RUNNER_APPLY: '/pages/student/apply',
  RUNNER_APPLICATION: '/pages/student/runner-application',
  MY_ORDERS: '/pages/mine/my-orders',
  CHANGE_PASSWORD: '/pages/mine/change-password',
  ADMIN_RUNNER_APPLICATIONS: '/pages/admin/runner-applications',
  ADMIN_USER_MANAGEMENT: '/pages/admin/user-management',
} as const;
