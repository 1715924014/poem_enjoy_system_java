import axiosInstance from '@/lib/axios-instance'
import type { Cipai } from '@/types/api'

export const cipaiService = {
  /**
   * 获取所有词牌
   */
  async getAllCipai(): Promise<Cipai[]> {
    return await axiosInstance.get<any>('/cipai/list') as unknown as Cipai[]
  },

  /**
   * 获取词牌详情
   */
  async getCipaiDetail(id: number): Promise<Cipai> {
    return await axiosInstance.get<any>(`/cipai/${id}`) as unknown as Cipai
  },

  /**
   * 搜索词牌
   */
  async searchCipai(q: string): Promise<Cipai[]> {
    return await axiosInstance.get<any>('/cipai/search', {
      params: { q },
    }) as unknown as Cipai[]
  },
}

export default cipaiService
