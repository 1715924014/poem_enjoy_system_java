import axiosInstance from '@/lib/axios-instance'
import type {
  User,
  UpdateUserRequest,
  PageResponse,
  Poem,
} from '@/types/api'

export const userService = {
  /**
   * 获取当前用户信息
   */
  async getMe(): Promise<User> {
    return await axiosInstance.get<any>('/users/me') as unknown as User
  },

  /**
   * 更新当前用户信息
   */
  async updateMe(data: UpdateUserRequest): Promise<void> {
    await axiosInstance.put('/users/me', data)
  },

  /**
   * 获取指定用户信息
   */
  async getUser(id: number): Promise<User> {
    return await axiosInstance.get<any>(`/users/${id}`) as unknown as User
  },

  /**
   * 获取我的收藏列表
   */
  async getMyCollections(
    page: number = 1,
    pageSize: number = 20
  ): Promise<PageResponse<Poem>> {
    return await axiosInstance.get<any>(
      '/users/me/collections',
      { params: { page, pageSize } }
    ) as unknown as PageResponse<Poem>
  },

  /**
   * 收藏诗词
   */
  async addCollection(poemId: number): Promise<void> {
    await axiosInstance.post(`/poems/${poemId}/collect`)
  },

  /**
   * 取消收藏诗词
   */
  async removeCollection(poemId: number): Promise<void> {
    await axiosInstance.delete(`/poems/${poemId}/collect`)
  },

  /**
   * 关注用户
   */
  async follow(userId: number): Promise<void> {
    await axiosInstance.post(`/users/${userId}/follow`)
  },

  /**
   * 取消关注用户
   */
  async unfollow(userId: number): Promise<void> {
    await axiosInstance.delete(`/users/${userId}/follow`)
  },

  /**
   * 检查关注状态
   */
  async checkFollowStatus(userId: number): Promise<boolean> {
    return await axiosInstance.get<any>(
      `/users/${userId}/follow/check`
    ) as unknown as boolean
  },

  /**
   * 获取关注列表
   */
  async getFollowing(
    page: number = 1,
    size: number = 20
  ): Promise<PageResponse<User>> {
    return await axiosInstance.get<any>(
      '/users/following',
      { params: { page, size } }
    ) as unknown as PageResponse<User>
  },

  /**
   * 获取粉丝列表
   */
  async getFollowers(
    page: number = 1,
    size: number = 20
  ): Promise<PageResponse<User>> {
    return await axiosInstance.get<any>(
      '/users/followers',
      { params: { page, size } }
    ) as unknown as PageResponse<User>
  },

  /**
   * 获取互关列表
   */
  async getMutualFollow(
    page: number = 1,
    size: number = 20
  ): Promise<PageResponse<User>> {
    return await axiosInstance.get<any>(
      '/users/mutual-follow',
      { params: { page, size } }
    ) as unknown as PageResponse<User>
  },
}

export default userService
