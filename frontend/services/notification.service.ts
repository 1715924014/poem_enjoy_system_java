import axiosInstance from '@/lib/axios-instance'
import type { Notification } from '@/types/api'

export const notificationService = {
  /**
   * 获取通知列表
   */
  async getNotifications(limit: number = 50): Promise<Notification[]> {
    return await axiosInstance.get<any>(
      '/notifications',
      { params: { limit } }
    ) as unknown as Notification[]
  },

  /**
   * 获取未读通知数
   */
  async getUnreadCount(): Promise<number> {
    return await axiosInstance.get<any>(
      '/notifications/unread-count'
    ) as unknown as number
  },

  /**
   * 标记通知为已读
   */
  async markAsRead(id: number): Promise<void> {
    await axiosInstance.put(`/notifications/${id}/read`)
  },

  /**
   * 标记所有通知为已读
   */
  async markAllAsRead(): Promise<{ markedCount: number }> {
    return await axiosInstance.put<any>(
      '/notifications/read-all'
    ) as unknown as { markedCount: number }
  },
}

export default notificationService
