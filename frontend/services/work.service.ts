import axiosInstance from '@/lib/axios-instance'
import type {
  PageResponse,
  Work,
  CreateWorkRequest,
} from '@/types/api'

export const workService = {
  /**
   * 创建作品
   */
  async create(data: CreateWorkRequest): Promise<Work> {
    return await axiosInstance.post<any>('/works', data) as unknown as Work
  },

  /**
   * 更新作品
   */
  async update(id: number, data: CreateWorkRequest): Promise<Work> {
    return await axiosInstance.put<any>(
      `/works/${id}`,
      data
    ) as unknown as Work
  },

  /**
   * 删除作品
   */
  async delete(id: number): Promise<void> {
    await axiosInstance.delete(`/works/${id}`)
  },

  /**
   * 发布草稿
   */
  async publish(id: number): Promise<Work> {
    return await axiosInstance.post<any>(
      `/works/${id}/publish`
    ) as unknown as Work
  },

  /**
   * 获取作品详情
   */
  async getDetail(id: number): Promise<Work> {
    return await axiosInstance.get<any>(`/works/${id}`) as unknown as Work
  },

  /**
   * 获取我的作品列表
   */
  async getMyWorks(
    status?: 'draft' | 'published',
    page: number = 1,
    pageSize: number = 20
  ): Promise<PageResponse<Work>> {
    return await axiosInstance.get<any>(
      '/works',
      { params: { status, page, pageSize } }
    ) as unknown as PageResponse<Work>
  },

  /**
   * 获取指定用户作品列表
   */
  async getUserWorks(
    userId: number,
    page: number = 1,
    pageSize: number = 20
  ): Promise<PageResponse<Work>> {
    return await axiosInstance.get<any>(
      `/works/user/${userId}`,
      { params: { page, pageSize } }
    ) as unknown as PageResponse<Work>
  },

  /**
   * 获取公开作品列表
   */
  async getPublicWorks(
    page: number = 1,
    pageSize: number = 20
  ): Promise<PageResponse<Work>> {
    return await axiosInstance.get<any>(
      '/works/public',
      { params: { page, pageSize } }
    ) as unknown as PageResponse<Work>
  },

  /**
   * 点赞作品
   */
  async like(id: number): Promise<void> {
    await axiosInstance.post(`/works/${id}/like`)
  },

  /**
   * 取消点赞作品
   */
  async unlike(id: number): Promise<void> {
    await axiosInstance.delete(`/works/${id}/like`)
  },

  /**
   * 收藏作品
   */
  async collect(id: number): Promise<void> {
    await axiosInstance.post(`/works/${id}/collect`)
  },

  /**
   * 取消收藏作品
   */
  async uncollect(id: number): Promise<void> {
    await axiosInstance.delete(`/works/${id}/collect`)
  },
}

export default workService
