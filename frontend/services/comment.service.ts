import axiosInstance from '@/lib/axios-instance'
import type {
  PageResponse,
  Comment,
  CreateCommentRequest,
} from '@/types/api'

export const commentService = {
  /**
   * 发表评论
   */
  async create(postId: number, data: CreateCommentRequest): Promise<Comment> {
    return await axiosInstance.post<any>(
      `/posts/${postId}/comments`,
      data
    ) as unknown as Comment
  },

  /**
   * 删除评论
   */
  async delete(id: number): Promise<void> {
    await axiosInstance.delete(`/comments/${id}`)
  },

  /**
   * 获取帖子评论列表
   */
  async getList(
    postId: number,
    page: number = 1,
    pageSize: number = 20
  ): Promise<PageResponse<Comment>> {
    return await axiosInstance.get<any>(
      `/posts/${postId}/comments`,
      { params: { page, pageSize } }
    ) as unknown as PageResponse<Comment>
  },

  /**
   * 点赞评论
   */
  async like(id: number): Promise<void> {
    await axiosInstance.post(`/comments/${id}/like`)
  },

  /**
   * 取消点赞评论
   */
  async unlike(id: number): Promise<void> {
    await axiosInstance.delete(`/comments/${id}/like`)
  },
}

export default commentService
