import { post } from '@/utils/http'
import { resolveTerminal } from '../../platform'
import { ROLE_LABEL, TERMINAL_LABEL } from '@/constants'

export default defineStore('useUserStore', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const userId = ref<number | null>(uni.getStorageSync('userId') || null)
  const loginName = ref(uni.getStorageSync('loginName') || '')
  const userName = ref(uni.getStorageSync('userName') || '')
  const role = ref(uni.getStorageSync('role') || '')
  const terminal = ref(uni.getStorageSync('terminal') || resolveTerminal())

  const isLoggedIn = computed(() => !!token.value)

  const roleLabel = computed(() => ROLE_LABEL[role.value] || '未知角色')

  const terminalLabel = computed(() => TERMINAL_LABEL[terminal.value] || terminal.value || '未知')

  function setUserInfo(
    data: { token: string; userId: number | string; role: string; terminal: string },
    profile: { loginName?: string; userName?: string } = {},
  ) {
    token.value = data.token
    userId.value = data.userId
    loginName.value = profile.loginName || loginName.value || ''
    userName.value = profile.userName || profile.loginName || userName.value || ''
    role.value = data.role || ''
    terminal.value = data.terminal || resolveTerminal()

    uni.setStorageSync('token', data.token)
    uni.setStorageSync('userId', data.userId)
    uni.setStorageSync('loginName', loginName.value)
    uni.setStorageSync('userName', userName.value)
    uni.setStorageSync('role', role.value)
    uni.setStorageSync('terminal', terminal.value)
  }

  function register(data: { account: string; password: string; role: string; terminal: string }) {
    return post('/api/v1/auth/register', data)
  }

  function login(data: { account: string; password: string; terminal: string }) {
    return post('/api/v1/auth/login', data)
  }

  function logout() {
    const currentToken = token.value
    token.value = ''
    userId.value = null
    loginName.value = ''
    userName.value = ''
    role.value = ''
    terminal.value = resolveTerminal()
    uni.removeStorageSync('token')
    uni.removeStorageSync('refreshToken')
    uni.removeStorageSync('userId')
    uni.removeStorageSync('loginName')
    uni.removeStorageSync('userName')
    uni.removeStorageSync('role')
    uni.removeStorageSync('terminal')

    if (currentToken) {
      return post('/api/v1/auth/logout', {}, {
        headers: {
          Authorization: `Bearer ${currentToken}`,
        },
      }).catch(() => undefined)
    }

    return Promise.resolve(undefined)
  }

  return { token, userId, loginName, userName, role, terminal, isLoggedIn, roleLabel, terminalLabel, setUserInfo, register, login, logout }
})