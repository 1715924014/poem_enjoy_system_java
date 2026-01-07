import axiosInstance from '@/lib/axios-instance'
import type { Achievement } from '@/types/api'

export const achievementService = {
  /**
   * 获取我的成就列表
   */
  async getMyAchievements(): Promise<Achievement[]> {
    return await axiosInstance.get<any>(
      '/achievements/my'
    ) as unknown as Achievement[]
  },

  /**
   * 获取所有成就配置
   */
  async getAllAchievements(): Promise<Achievement[]> {
    return await axiosInstance.get<any>(
      '/achievements'
    ) as unknown as Achievement[]
  },

  /**
   * 检查成就
   */
  async checkAchievements(type: 'CREATION' | 'SOCIAL' | 'GAME' | 'ACTIVITY'): Promise<{
    newlyUnlocked: Achievement[]
    totalUnlocked: number
  }> {
    return await axiosInstance.post<any>(
      '/achievements/check',
      { type }
    ) as unknown as {
      newlyUnlocked: Achievement[]
      totalUnlocked: number
    }
  },
}

export default achievementService
