"use client"

import { useState, useEffect } from "react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogTitle, DialogHeader, DialogDescription } from "@/components/ui/dialog"
import {
  ConfirmDialog,
  ConfirmDialogContent,
  ConfirmDialogDescription,
  ConfirmDialogFooter,
  ConfirmDialogHeader,
  ConfirmDialogTitle,
  ConfirmDialogAction,
  ConfirmDialogCancel,
} from "@/components/ui/confirm-dialog"
import { Avatar } from "@/components/ui/avatar"
import { Heart, MessageCircle, X, ChevronLeft, Smile, ImageIcon, AlertTriangle } from "lucide-react"
import { commentService } from "@/services/comment.service"
import { postService } from "@/services/post.service"
import type { Comment } from "@/types/api"

interface PostDetailProps {
  post: {
    id: number
    title: string
    author: { id: number; username: string; avatar?: string }
    content: string
    likeCount: number
    liked?: boolean
    commentCount: number
    tags?: string[]
    createdAt: string
  }
  open: boolean
  onOpenChange: (open: boolean) => void
  isLoggedIn: boolean
  requireAuth: (action: () => void) => void
  currentUserId?: number  // 添加当前用户ID
  onPostDeleted?: () => void  // 帖子删除后的回调
  onPostLiked?: () => void  // 帖子点赞后的回调
}

export function PostDetail({ post, open, onOpenChange, isLoggedIn, requireAuth, currentUserId, onPostDeleted, onPostLiked }: PostDetailProps) {
  const [comment, setComment] = useState("")
  const [replyTo, setReplyTo] = useState<{ id: number; name: string } | null>(null)
  const [replyToCommentId, setReplyToCommentId] = useState<number | null>(null)  // 记录回复的评论ID
  const [comments, setComments] = useState<Comment[]>([])
  const [loadingComments, setLoadingComments] = useState(false)
  const [submittingComment, setSubmittingComment] = useState(false)

  // 帖子点赞状态
  const [localPost, setLocalPost] = useState(post)

  // 删除确认对话框状态
  const [deleteCommentId, setDeleteCommentId] = useState<number | null>(null)
  const [showDeletePostDialog, setShowDeletePostDialog] = useState(false)

  // 点赞操作的loading状态，防止重复点击
  const [likingPost, setLikingPost] = useState(false)
  const [likingCommentIds, setLikingCommentIds] = useState<Set<number>>(new Set())

  // 当 post 变化时更新本地状态
  useEffect(() => {
    setLocalPost(post)
  }, [post])

  // Load comments when post changes
  useEffect(() => {
    if (open && post.id) {
      loadComments()
    }
  }, [open, post.id])

  // 点赞/取消点赞帖子
  const handleLikePost = async () => {
    requireAuth(async () => {
      // 防止重复点击
      if (likingPost) {
        console.log('正在处理点赞操作，请勿重复点击')
        return
      }

      const liked = localPost.liked || false

      // 标记为正在处理
      setLikingPost(true)

      try {
        // 先调用API
        if (liked) {
          await postService.unlike(localPost.id)
        } else {
          await postService.like(localPost.id)
        }

        // API成功后，重新从服务器获取帖子数据
        const updatedPost = await postService.getDetail(localPost.id)
        setLocalPost(updatedPost)

        // 通知父组件更新列表
        onPostLiked?.()
      } catch (error: any) {
        console.error("点赞操作失败:", error.message)
        // 失败时恢复原来的状态
        setLocalPost(post)
        alert("点赞操作失败: " + error.message)
      } finally {
        // 移除处理标记
        setLikingPost(false)
      }
    })
  }

  const loadComments = async () => {
    setLoadingComments(true)
    try {
      const response = await commentService.getList(post.id, 1, 50)
      console.log('原始评论数据:', response.records)
      console.log('当前用户ID:', currentUserId)

      // 后端已经返回了嵌套的评论结构，包含 replies 数组
      // 直接使用返回的数据，其中一级评论包含 replies 字段
      setComments(response.records)
    } catch (error: any) {
      console.error("加载评论失败:", error.message)
    } finally {
      setLoadingComments(false)
    }
  }

  const handleSubmitComment = async () => {
    requireAuth(async () => {
      if (!comment.trim()) {
        return
      }

      setSubmittingComment(true)
      try {
        await commentService.create(post.id, {
          content: comment.trim(),
          parentId: replyTo?.id || 0,
          replyToId: replyToCommentId || undefined,  // 如果是回复具体评论，传递replyToId
          images: [],
        })

        // Clear form
        setComment("")
        setReplyTo(null)
        setReplyToCommentId(null)

        // Reload comments
        await loadComments()
      } catch (error: any) {
        console.error("发表评论失败:", error.message)
        alert("发表评论失败: " + error.message)
      } finally {
        setSubmittingComment(false)
      }
    })
  }

  // 点赞/取消点赞评论
  const handleLikeComment = async (commentId: number, liked: boolean) => {
    requireAuth(async () => {
      // 防止重复点击
      if (likingCommentIds.has(commentId)) {
        console.log('正在处理评论点赞操作，请勿重复点击')
        return
      }

      // 标记为正在处理
      setLikingCommentIds(new Set(likingCommentIds).add(commentId))

      try {
        // 先调用API
        if (liked) {
          await commentService.unlike(commentId)
        } else {
          await commentService.like(commentId)
        }

        // API成功后，重新从服务器获取评论数据
        await loadComments()
      } catch (error: any) {
        console.error("点赞操作失败:", error.message)
        // 失败时恢复原来的状态
        await loadComments()
        alert("点赞操作失败: " + error.message)
      } finally {
        // 移除处理标记
        setLikingCommentIds(prev => {
          const newSet = new Set(prev)
          newSet.delete(commentId)
          return newSet
        })
      }
    })
  }

  // 删除评论
  const handleDeleteComment = async (commentId: number) => {
    setDeleteCommentId(commentId)
  }

  const confirmDeleteComment = async () => {
    if (!deleteCommentId) return

    try {
      await commentService.delete(deleteCommentId)
      setDeleteCommentId(null)
      // Reload comments
      await loadComments()
    } catch (error: any) {
      console.error("删除评论失败:", error.message)
      alert("删除评论失败: " + error.message)
      setDeleteCommentId(null)
    }
  }

  // 删除帖子
  const handleDeletePost = () => {
    setShowDeletePostDialog(true)
  }

  const confirmDeletePost = async () => {
    try {
      await postService.delete(post.id)
      setShowDeletePostDialog(false)
      // 关闭详情页
      onOpenChange(false)
      // 通知父组件刷新列表
      onPostDeleted?.()
    } catch (error: any) {
      console.error("删除帖子失败:", error.message)
      alert("删除帖子失败: " + error.message)
      setShowDeletePostDialog(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent showCloseButton={false} className="max-w-3xl p-0 gap-0 h-[90vh] flex flex-col overflow-hidden">
        <DialogHeader className="flex-shrink-0 bg-background border-b px-6 py-4 flex-row items-center gap-4">
          <Button variant="ghost" size="icon" onClick={() => onOpenChange(false)} className="flex-shrink-0">
            <ChevronLeft className="h-5 w-5" />
          </Button>
          <div className="flex-1">
            <DialogTitle className="text-lg font-medium text-left">评论回复</DialogTitle>
            <DialogDescription>查看和回复帖子评论</DialogDescription>
          </div>
          <Button variant="ghost" size="icon" onClick={() => onOpenChange(false)} className="flex-shrink-0">
            <X className="h-5 w-5" />
          </Button>
        </DialogHeader>

        <div className="flex-1 overflow-y-auto">
          <div className="px-6 py-4 border-b bg-secondary/10">
            <div className="flex gap-3">
              <Avatar className="h-10 w-10 flex-shrink-0">
                <img src={post.author.avatar || "/placeholder.svg?height=40&width=40"} alt={post.author.username} />
              </Avatar>
              <div className="flex-1 min-w-0">
                <div className="flex items-center justify-between mb-1">
                  <span className="font-medium">{post.author.username}</span>
                  {currentUserId === post.author.id && (
                    <button
                      onClick={handleDeletePost}
                      className="text-xs text-muted-foreground hover:text-destructive transition-colors px-2 py-1"
                    >
                      删除帖子
                    </button>
                  )}
                </div>
                {post.title && (
                  <h3 className="font-semibold mb-2">{post.title}</h3>
                )}
                <p className="text-sm leading-relaxed text-pretty mb-2">{post.content}</p>
                <div className="flex items-center gap-3 text-xs text-muted-foreground">
                  <span>{new Date(post.createdAt).toLocaleString('zh-CN', { hour: '2-digit', minute: '2-digit' })}</span>
                  <button
                    className={`ml-auto flex items-center gap-1 hover:text-foreground transition-colors ${localPost.liked ? 'text-red-500' : ''}`}
                    onClick={handleLikePost}
                  >
                    <Heart className={`h-4 w-4 ${localPost.liked ? 'fill-current' : ''}`} />
                    <span>{localPost.likeCount}</span>
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div className="px-6 py-4">
            <div className="text-sm font-medium text-muted-foreground mb-4">
              {comments.reduce((sum, c) => sum + 1 + (c.replies?.length || 0), 0)} 条回复
            </div>

            {loadingComments ? (
              <div className="text-center py-8 text-muted-foreground">
                <p>加载评论中...</p>
              </div>
            ) : (
              <div className="space-y-0">
                {comments.map((comment) => (
                  <div key={comment.id}>
                    <div className="flex gap-3 py-3">
                      <Avatar className="h-10 w-10 flex-shrink-0">
                        <img src={comment.author.avatar || "/placeholder.svg"} alt={comment.author.username} />
                      </Avatar>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-start justify-between mb-1">
                          <span className="font-medium text-sm">{comment.author.username}</span>
                          {currentUserId === comment.author.id && (
                            <button
                              onClick={() => handleDeleteComment(comment.id)}
                              className="text-xs text-muted-foreground hover:text-destructive transition-colors px-2 py-1"
                            >
                              删除
                            </button>
                          )}
                        </div>
                        <p className="text-sm leading-relaxed text-pretty mb-2">{comment.content}</p>
                        <div className="flex items-center gap-3 text-xs text-muted-foreground">
                          <span>{new Date(comment.createdAt).toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })}</span>
                          <button
                            className="ml-auto flex items-center gap-1 hover:text-foreground transition-colors"
                            onClick={() => requireAuth(() => {
                              setReplyTo({ id: comment.id, name: comment.author.username })
                              setReplyToCommentId(comment.id)  // 设置回复的评论ID
                            })}
                          >
                            <MessageCircle className="h-3.5 w-3.5" />
                            <span>回复</span>
                          </button>
                          <button
                            className={`flex items-center gap-1 hover:text-foreground transition-colors ${comment.liked ? 'text-red-500' : ''}`}
                            onClick={() => handleLikeComment(comment.id, comment.liked || false)}
                          >
                            <Heart className={`h-3.5 w-3.5 ${comment.liked ? 'fill-current' : ''}`} />
                            <span>{comment.likeCount}</span>
                          </button>
                        </div>
                      </div>
                    </div>

                    {/* 回复评论 */}
                    {comment.replies && comment.replies.length > 0 && (
                      <div className="ml-[52px] space-y-0 border-l-2 border-border/50 pl-3">
                        {comment.replies.map((reply) => (
                          <div key={reply.id} className="flex gap-3 py-3">
                            <Avatar className="h-8 w-8 flex-shrink-0">
                              <img src={reply.author.avatar || "/placeholder.svg"} alt={reply.author.username} />
                            </Avatar>
                            <div className="flex-1 min-w-0">
                              <div className="flex items-start justify-between mb-1">
                                <div className="flex items-center gap-1.5 text-sm">
                                  <span className="font-medium">{reply.author.username}</span>
                                  <span className="text-muted-foreground">回复</span>
                                  <span className="font-medium">{comment.author.username}</span>
                                </div>
                                {currentUserId === reply.author.id && (
                                  <button
                                    onClick={() => handleDeleteComment(reply.id)}
                                    className="text-xs text-muted-foreground hover:text-destructive transition-colors px-2 py-1"
                                  >
                                    删除
                                  </button>
                                )}
                              </div>
                              <p className="text-sm leading-relaxed text-pretty mb-2">{reply.content}</p>
                              <div className="flex items-center gap-3 text-xs text-muted-foreground">
                                <span>{new Date(reply.createdAt).toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })}</span>
                                <button
                                  className="ml-auto flex items-center gap-1 hover:text-foreground transition-colors"
                                  onClick={() => requireAuth(() => {
                                    setReplyTo({ id: comment.id, name: comment.author.username })
                                    setReplyToCommentId(reply.id)  // 设置回复的二级评论ID
                                  })}
                                >
                                  <MessageCircle className="h-3.5 w-3.5" />
                                  <span>回复</span>
                                </button>
                                <button
                                  className={`flex items-center gap-1 hover:text-foreground transition-colors ${reply.liked ? 'text-red-500' : ''}`}
                                  onClick={() => handleLikeComment(reply.id, reply.liked || false)}
                                >
                                  <Heart className={`h-3.5 w-3.5 ${reply.liked ? 'fill-current' : ''}`} />
                                  <span>{reply.likeCount}</span>
                                </button>
                              </div>
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                ))}
                {comments.length === 0 && (
                  <div className="text-center py-8 text-muted-foreground">
                    <p>还没有评论，快来发表第一条评论吧</p>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        <div className="flex-shrink-0 border-t bg-background px-4 py-3">
          <div className="flex items-center gap-3">
            <Avatar className="h-9 w-9 flex-shrink-0">
              <img src="/current-user-profile.png" alt="You" />
            </Avatar>
            <div className="flex-1 flex flex-col gap-2">
              {replyTo && (
                <div className="flex items-center gap-2 text-sm text-muted-foreground px-1">
                  <span>回复 {replyTo.name}</span>
                  <button
                    onClick={() => {
                      setReplyTo(null)
                      setReplyToCommentId(null)
                    }}
                    className="hover:text-foreground"
                  >
                    ✕
                  </button>
                </div>
              )}
              <div className="flex items-center gap-2 bg-secondary/30 rounded-full px-4 py-2.5">
                <input
                  id="comment-input"
                  name="comment"
                  type="text"
                  placeholder={replyTo ? "写回复..." : "写评论..."}
                  value={comment}
                  onChange={(e) => setComment(e.target.value)}
                  disabled={!isLoggedIn}
                  className="flex-1 bg-transparent border-none outline-none text-sm placeholder:text-muted-foreground"
                />
                <Button variant="ghost" size="icon" className="h-8 w-8 flex-shrink-0 hover:bg-secondary/50">
                  <ImageIcon className="h-4 w-4" />
                </Button>
                <Button variant="ghost" size="icon" className="h-8 w-8 flex-shrink-0 hover:bg-secondary/50">
                  <Smile className="h-4 w-4" />
                </Button>
                <Button
                  onClick={handleSubmitComment}
                  disabled={!comment.trim() || !isLoggedIn || submittingComment}
                  className="rounded-full px-6 flex-shrink-0 h-8 ml-2"
                >
                  {submittingComment ? "发布中..." : "发布"}
                </Button>
              </div>
            </div>
          </div>
        </div>
      </DialogContent>

      {/* 删除评论确认对话框 */}
      <ConfirmDialog open={deleteCommentId !== null} onOpenChange={() => setDeleteCommentId(null)}>
        <ConfirmDialogContent>
          <ConfirmDialogHeader>
            <ConfirmDialogTitle>删除评论</ConfirmDialogTitle>
            <ConfirmDialogDescription>
              确定要删除这条评论吗？此操作无法撤销。
            </ConfirmDialogDescription>
          </ConfirmDialogHeader>
          <ConfirmDialogFooter>
            <ConfirmDialogCancel>取消</ConfirmDialogCancel>
            <ConfirmDialogAction onClick={confirmDeleteComment}>删除</ConfirmDialogAction>
          </ConfirmDialogFooter>
        </ConfirmDialogContent>
      </ConfirmDialog>

      {/* 删除帖子确认对话框 */}
      <ConfirmDialog open={showDeletePostDialog} onOpenChange={setShowDeletePostDialog}>
        <ConfirmDialogContent>
          <ConfirmDialogHeader>
            <ConfirmDialogTitle>删除帖子</ConfirmDialogTitle>
            <ConfirmDialogDescription>
              确定要删除这个帖子吗？此操作无法撤销，帖子及所有评论都将被删除。
            </ConfirmDialogDescription>
          </ConfirmDialogHeader>
          <ConfirmDialogFooter>
            <ConfirmDialogCancel>取消</ConfirmDialogCancel>
            <ConfirmDialogAction onClick={confirmDeletePost}>删除</ConfirmDialogAction>
          </ConfirmDialogFooter>
        </ConfirmDialogContent>
      </ConfirmDialog>
    </Dialog>
  )
}
