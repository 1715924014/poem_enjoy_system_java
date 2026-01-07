import axiosInstance from '@/lib/axios-instance'
import type {
  PageResponse,
  Poem,
  PoemListParams,
} from '@/types/api'

export const poemService = {
  /**
   * 获取诗词列表
   */
  async getList(params?: PoemListParams): Promise<PageResponse<Poem>> {
    return await axiosInstance.get<any>('/poems', { params }) as unknown as PageResponse<Poem>
  },

  /**
   * 获取诗词详情
   */
  async getDetail(id: number): Promise<Poem> {
    return await axiosInstance.get<any>(`/poems/${id}`) as unknown as Poem
  },

  /**
   * 获取每日一诗
   */
  async getDaily(): Promise<any> {
    return await axiosInstance.get<any>('/poems/daily')
  },

  /**
   * 收藏诗词
   */
  async collect(id: number): Promise<void> {
    await axiosInstance.post(`/poems/${id}/collect`)
  },

  /**
   * 取消收藏诗词
   */
  async uncollect(id: number): Promise<void> {
    await axiosInstance.delete(`/poems/${id}/collect`)
  },
}

export default poemService
