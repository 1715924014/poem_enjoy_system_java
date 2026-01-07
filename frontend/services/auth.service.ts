import axiosInstance from '@/lib/axios-instance'
import { TOKEN_KEY, REFRESH_TOKEN_KEY, USER_KEY } from '@/lib/api-config'
import type {
  LoginRequest,
  LoginResponse,
  SendSmsRequest,
} from '@/types/api'

export const authService = {
  /**
   * 发送短信验证码
   */
  async sendSms(data: SendSmsRequest): Promise<void> {
    await axiosInstance.post('/auth/sms/send', data)
  },

  /**
   * 手机号登录
   */
  async login(data: LoginRequest): Promise<LoginResponse> {
    const loginData = await axiosInstance.post<any>(
      '/auth/phone/login',
      data
    ) as unknown as LoginResponse

    // 保存Token和用户信息
    if (loginData) {
      // 后端返回的是 accessToken,需要转换为 token
      const token = (loginData as any).accessToken || loginData.token
      const refreshToken = (loginData as any).refreshToken

      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)
      localStorage.setItem(USER_KEY, JSON.stringify(loginData))
    }

    return loginData
  },

  /**
   * 退出登录
   */
  async logout(): Promise<void> {
    try {
      await axiosInstance.post('/auth/logout')
    } finally {
      // 清除本地存储
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(REFRESH_TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  },

  /**
   * 刷新Token
   */
  async refreshToken(refreshToken: string): Promise<LoginResponse> {
    const loginData = await axiosInstance.post<any>(
      '/auth/refresh',
      null,
      {
        headers: {
          'Refresh-Token': refreshToken,
        },
      }
    ) as unknown as LoginResponse

    // 更新Token
    if (loginData) {
      // 后端返回的是 accessToken
      const token = (loginData as any).accessToken || loginData.token
      const newRefreshToken = (loginData as any).refreshToken

      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem(REFRESH_TOKEN_KEY, newRefreshToken)
      localStorage.setItem(USER_KEY, JSON.stringify(loginData))
    }

    return loginData
  },

  /**
   * 获取当前登录的用户信息
   */
  getCurrentUser(): LoginResponse | null {
    const userStr = localStorage.getItem(USER_KEY)
    if (userStr) {
      try {
        return JSON.parse(userStr)
      } catch {
        return null
      }
    }
    return null
  },

  /**
   * 获取Token
   */
  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY)
  },

  /**
   * 检查是否已登录
   */
  isAuthenticated(): boolean {
    return !!this.getToken()
  },
}

export default authService
