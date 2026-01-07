import axiosInstance from '@/lib/axios-instance'
import type {
  PageResponse,
  Post,
  CreatePostRequest,
  PostListParams,
} from '@/types/api'

export const postService = {
  /**
   * 创建帖子
   */
  async create(data: CreatePostRequest): Promise<Post> {
    return await axiosInstance.post<any>('/posts', data) as unknown as Post
  },

  /**
   * 更新帖子
   */
  async update(id: number, data: CreatePostRequest): Promise<Post> {
    return await axiosInstance.put<any>(
      `/posts/${id}`,
      data
    ) as unknown as Post
  },

  /**
   * 删除帖子
   */
  async delete(id: number): Promise<void> {
    await axiosInstance.delete(`/posts/${id}`)
  },

  /**
   * 获取帖子详情
   */
  async getDetail(id: number): Promise<Post> {
    return await axiosInstance.get<any>(`/posts/${id}`) as unknown as Post
  },

  /**
   * 获取帖子列表
   */
  async getList(params?: PostListParams): Promise<PageResponse<Post>> {
    return await axiosInstance.get<any>(
      '/posts',
      { params }
    ) as unknown as PageResponse<Post>
  },

  /**
   * 获取我的帖子列表
   * 使用后端专用的接口
   */
  async getMyPosts(page: number = 1, pageSize: number = 20): Promise<PageResponse<Post>> {
    return await axiosInstance.get<any>(
      '/posts/my',
      { params: { page, pageSize } }
    ) as unknown as PageResponse<Post>
  },

  /**
   * 点赞帖子
   */
  async like(id: number): Promise<void> {
    await axiosInstance.post(`/posts/${id}/like`)
  },

  /**
   * 取消点赞帖子
   */
  async unlike(id: number): Promise<void> {
    await axiosInstance.delete(`/posts/${id}/like`)
  },
}

export default postService
