import axiosInstance from '@/lib/axios-instance'
import type { PageResponse, Poem, User } from '@/types/api'

export const searchService = {
  /**
   * 搜索诗词
   */
  async searchPoems(
    q: string,
    page: number = 1,
    pageSize: number = 20
  ): Promise<PageResponse<Poem>> {
    return await axiosInstance.get<any>(
      '/search/poems',
      { params: { q, page, pageSize } }
    ) as unknown as PageResponse<Poem>
  },

  /**
   * 获取推荐用户
   */
  async getRecommendedUsers(limit: number = 10): Promise<User[]> {
    return await axiosInstance.get<any>(
      '/users/recommendations',
      { params: { limit } }
    ) as unknown as User[]
  },

  /**
   * 获取活跃用户
   */
  async getActiveUsers(limit: number = 10): Promise<User[]> {
    return await axiosInstance.get<any>(
      '/users/active',
      { params: { limit } }
    ) as unknown as User[]
  },

  /**
   * 获取热门用户
   */
  async getPopularUsers(limit: number = 10): Promise<User[]> {
    return await axiosInstance.get<any>(
      '/users/popular',
      { params: { limit } }
    ) as unknown as User[]
  },
}

export default searchService
