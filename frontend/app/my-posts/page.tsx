"use client"

import { useState, useEffect } from "react"
import { useRouter, useSearchParams } from "next/navigation"
import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { ArrowLeft, MessageSquare, Trash2, Edit } from "lucide-react"
import { postService } from "@/services/post.service"
import { authService } from "@/services/auth.service"
import { PostDetail } from "@/components/post-detail"
import { EditPostDialog } from "@/components/edit-post-dialog"
import type { Post } from "@/types/api"

export default function MyPostsPage() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const from = searchParams.get("from") // 检测来源

  const [posts, setPosts] = useState<Post[]>([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(1)
  const [total, setTotal] = useState(0)
  const [selectedPost, setSelectedPost] = useState<Post | null>(null)
  const [showPostDetail, setShowPostDetail] = useState(false)
  const [editingPost, setEditingPost] = useState<Post | null>(null)
  const [showEditDialog, setShowEditDialog] = useState(false)
  const [isLoggedIn, setIsLoggedIn] = useState(false)
  const pageSize = 20

  // 检查登录状态
  useEffect(() => {
    setIsLoggedIn(authService.isAuthenticated())
  }, [])

  // 简单的 requireAuth 实现
  const requireAuth = (action: () => void) => {
    if (!isLoggedIn) {
      router.push("/#profile")
      return
    }
    action()
  }

  // 处理返回按钮点击
  const handleBack = () => {
    if (from === "profile") {
      router.replace("/#profile")
    } else {
      router.back()
    }
  }

  // 处理帖子卡片点击
  const handlePostClick = (post: Post) => {
    setSelectedPost(post)
    setShowPostDetail(true)
  }

  useEffect(() => {
    loadPosts()
  }, [page])

  const loadPosts = async () => {
    setLoading(true)
    try {
      const response = await postService.getMyPosts(page, pageSize)
      console.log('[我的帖子] 响应:', response)
      console.log('[我的帖子] records:', response.records)
      setPosts(response.records)
      setTotal(response.total)
    } catch (error: any) {
      console.error('[我的帖子] 加载失败:', error.message)
    } finally {
      setLoading(false)
    }
  }

  const handleDeletePost = async (postId: number) => {
    if (!confirm("确定要删除这篇帖子吗？")) {
      return
    }

    try {
      await postService.delete(postId)
      // 重新加载当前页
      loadPosts()
    } catch (error: any) {
      console.error('[我的帖子] 删除失败:', error.message)
      alert("删除失败: " + error.message)
    }
  }

  const handleEditPost = (post: Post) => {
    setEditingPost(post)
    setShowEditDialog(true)
  }

  const handlePostUpdated = () => {
    // 帖子更新后重新加载列表
    loadPosts()
  }

  const totalPages = Math.ceil(total / pageSize)

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900">
      {/* 头部导航 */}
      <div className="border-b bg-white/80 dark:bg-gray-900/80 backdrop-blur-sm sticky top-0 z-10">
        <div className="container mx-auto px-4 py-4">
          <div className="flex items-center gap-4">
            <Button
              variant="ghost"
              size="icon"
              onClick={handleBack}
              className="shrink-0"
            >
              <ArrowLeft className="h-5 w-5" />
            </Button>
            <div className="flex items-center gap-2">
              <MessageSquare className="h-6 w-6 text-blue-600" />
              <h1 className="text-2xl font-bold">我的帖子</h1>
            </div>
            <Badge variant="secondary" className="ml-auto">
              共 {total} 篇
            </Badge>
          </div>
        </div>
      </div>

      {/* 内容区域 */}
      <div className="container mx-auto px-4 py-8 max-w-4xl">
        {loading ? (
          <div className="text-center py-12">
            <div className="animate-pulse text-gray-400">加载中...</div>
          </div>
        ) : posts.length === 0 ? (
          <Card className="p-12 text-center">
            <MessageSquare className="h-16 w-16 mx-auto mb-4 text-gray-300" />
            <h3 className="text-xl font-semibold mb-2">还没有发布过帖子</h3>
            <p className="text-gray-500 mb-6">去论坛分享你的诗词感悟吧</p>
            <Button onClick={() => router.push('/#forum')}>
              前往论坛
            </Button>
          </Card>
        ) : (
          <>
            {/* 帖子列表 */}
            <div className="space-y-4">
              {posts.map((post) => (
                <Card
                  key={post.id}
                  className="p-6 hover:shadow-lg transition-shadow cursor-pointer group"
                  onClick={() => handlePostClick(post)}
                >
                  {/* 标题 */}
                  <h3 className="text-xl font-bold mb-3 group-hover:text-blue-600 transition-colors">
                    {post.title}
                  </h3>

                  {/* 作者信息 */}
                  <div className="flex items-center gap-2 mb-4">
                    <Badge variant="outline" className="text-xs">
                      {post.type === 'discussion' ? '主题讨论' :
                       post.type === 'appreciation' ? '诗词赏析' :
                       post.type === 'creation' ? '原创作品' : '其他'}
                    </Badge>
                    <span className="text-sm text-gray-600 dark:text-gray-400">
                      {post.createdAt}
                    </span>
                  </div>

                  {/* 内容预览 */}
                  <p className="text-gray-700 dark:text-gray-300 line-clamp-3 mb-4 leading-relaxed">
                    {post.content}
                  </p>

                  {/* 统计信息 */}
                  <div className="flex items-center gap-4 text-sm text-muted-foreground mb-4">
                    <span>👍 {post.likeCount || 0}</span>
                    <span>💬 {post.commentCount || 0}</span>
                    <span>👁️ {post.viewCount || 0}</span>
                  </div>

                  {/* 操作按钮 */}
                  <div className="flex gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={(e) => {
                        e.stopPropagation()
                        handleEditPost(post)
                      }}
                    >
                      <Edit className="h-4 w-4 mr-1" />
                      编辑
                    </Button>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={(e) => {
                        e.stopPropagation()
                        handleDeletePost(post.id)
                      }}
                    >
                      <Trash2 className="h-4 w-4 mr-1" />
                      删除
                    </Button>
                  </div>
                </Card>
              ))}
            </div>

            {/* 分页 */}
            {totalPages > 1 && (
              <div className="flex justify-center gap-2 mt-8">
                <Button
                  variant="outline"
                  onClick={() => setPage(p => Math.max(1, p - 1))}
                  disabled={page === 1}
                >
                  上一页
                </Button>
                <div className="flex items-center gap-2">
                  {Array.from({ length: totalPages }, (_, i) => i + 1).map((pageNum) => (
                    <Button
                      key={pageNum}
                      variant={page === pageNum ? "default" : "outline"}
                      size="icon"
                      className="w-10 h-10"
                      onClick={() => setPage(pageNum)}
                    >
                      {pageNum}
                    </Button>
                  ))}
                </div>
                <Button
                  variant="outline"
                  onClick={() => setPage(p => Math.min(totalPages, p + 1))}
                  disabled={page === totalPages}
                >
                  下一页
                </Button>
              </div>
            )}
          </>
        )}

        {/* 帖子详情对话框 */}
        {selectedPost && (
          <PostDetail
            post={selectedPost}
            open={showPostDetail}
            onOpenChange={setShowPostDetail}
            isLoggedIn={isLoggedIn}
            requireAuth={requireAuth}
            currentUserId={0} // 从 localStorage 获取
            onPostDeleted={() => {
              // 帖子删除后重新加载列表
              loadPosts()
            }}
          />
        )}

        {/* 编辑帖子对话框 */}
        {editingPost && (
          <EditPostDialog
            post={editingPost}
            open={showEditDialog}
            onOpenChange={setShowEditDialog}
            onPostUpdated={handlePostUpdated}
          />
        )}
      </div>
    </div>
  )
}
