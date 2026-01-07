// API配置
export const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080/api'

// 请求配置
export const REQUEST_CONFIG = {
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
}

// Token存储键
export const TOKEN_KEY = 'poetry_forum_token'
export const REFRESH_TOKEN_KEY = 'poetry_forum_refresh_token'
export const USER_KEY = 'poetry_forum_user'
