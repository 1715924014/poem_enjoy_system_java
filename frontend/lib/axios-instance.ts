import axios, { AxiosError, InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { API_BASE_URL, REQUEST_CONFIG, TOKEN_KEY, REFRESH_TOKEN_KEY } from '@/lib/api-config'

// 创建axios实例
const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  timeout: REQUEST_CONFIG.timeout,
  headers: REQUEST_CONFIG.headers,
})

// 获取Token的辅助函数
const getToken = (): string | null => {
  if (typeof window === 'undefined') return null
  const token = localStorage.getItem(TOKEN_KEY)
  // 检查token是否有效(不为null、undefined、"null"、"undefined"等)
  if (!token || token === 'null' || token === 'undefined') {
    return null
  }
  return token
}

// 请求拦截器
axiosInstance.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 从localStorage获取token(仅在浏览器环境)
    const token = getToken()
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
axiosInstance.interceptors.response.use(
  (response: AxiosResponse<any>) => {
    // 检查response.data是否存在
    if (!response.data) {
      return Promise.reject(new Error('服务器返回数据为空'))
    }

    const { code, message, data } = response.data

    // 成功响应 - 直接返回data部分
    if (code === 200) {
      return data as any
    }

    // 业务错误
    return Promise.reject(new Error(message || '请求失败'))
  },
  async (error: AxiosError<any>) => {
    const { response, config, code } = error

    // 网络错误 - 后端未启动或无法连接
    if (code === 'ERR_NETWORK' || !response) {
      console.error('网络错误:', {
        message: error.message,
        baseURL: API_BASE_URL,
        url: config?.url,
        fullURL: config ? `${API_BASE_URL}${config.url}` : 'unknown'
      })
      return Promise.reject(new Error(`无法连接到服务器 (${API_BASE_URL}),请确保后端服务已启动`))
    }

    // 401错误 - Token过期
    if (response?.status === 401) {
      // 尝试刷新Token
      const refreshToken = localStorage.getItem(REFRESH_TOKEN_KEY)

      if (refreshToken && config && !config.url?.includes('/auth/refresh')) {
        try {
          // 刷新Token
          const refreshResponse = await axios.post(`${API_BASE_URL}/auth/refresh`, null, {
            headers: {
              'Refresh-Token': refreshToken,
            },
          })

          const { data: refreshData } = refreshResponse.data

          // 后端返回的是 accessToken
          const newToken = refreshData.accessToken || refreshData.token

          // 保存新Token
          localStorage.setItem(TOKEN_KEY, newToken)
          localStorage.setItem(REFRESH_TOKEN_KEY, refreshData.refreshToken)

          // 重试原请求
          if (config.headers) {
            config.headers.Authorization = `Bearer ${newToken}`
          }

          return axiosInstance(config)
        } catch (refreshError) {
          // 刷新失败,清除Token并跳转登录
          localStorage.removeItem(TOKEN_KEY)
          localStorage.removeItem(REFRESH_TOKEN_KEY)

          // 如果在浏览器环境,跳转到登录页
          if (typeof window !== 'undefined') {
            window.location.href = '/login'
          }

          return Promise.reject(new Error('登录已过期,请重新登录'))
        }
      } else {
        // 没有refreshToken或已经是刷新请求,直接跳转登录
        localStorage.removeItem(TOKEN_KEY)
        localStorage.removeItem(REFRESH_TOKEN_KEY)

        if (typeof window !== 'undefined') {
          window.location.href = '/login'
        }

        return Promise.reject(new Error('未登录,请先登录'))
      }
    }

    // 其他错误
    const errorMessage = response?.data?.message || error.message || '网络请求失败'
    return Promise.reject(new Error(errorMessage))
  }
)

export default axiosInstance
