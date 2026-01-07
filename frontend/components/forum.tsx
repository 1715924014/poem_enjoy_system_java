"use client"

import { useState, useEffect, useCallback } from "react"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { Badge } from "@/components/ui/badge"
import { Avatar } from "@/components/ui/avatar"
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
import { MessageCircle, Heart, Share2, Star, Plus } from "lucide-react"
import { PostDetail } from "@/components/post-detail"
import { FlyingFlowerGame } from "@/components/flying-flower-game"
import { CreatePostDialog } from "@/components/create-post-dialog"
import { postService } from "@/services/post.service"
import { flyingFlowerService } from "@/services/flying-flower.service"
import { searchService } from "@/services/search.service"
import type { Post, LeaderboardEntry } from "@/types/api"

interface ForumProps {
  isLoggedIn: boolean
  requireAuth: (action: () => void) => void
  searchQuery?: string
  onSearchComplete?: () => void
  currentUserId?: number  // 添加当前用户ID
  filter?: string  // 添加过滤参数（如 my-posts）
}

export function Forum({ isLoggedIn, requireAuth, searchQuery: externalSearchQuery, onSearchComplete, currentUserId, filter }: ForumProps) {
  console.log('Forum component rendered with currentUserId:', currentUserId, 'filter:', filter)

  const [selectedPost, setSelectedPost] = useState<Post | null>(null)
  const [showFlyingFlower, setShowFlyingFlower] = useState(false)
  const [showCreatePost, setShowCreatePost] = useState(false)
  const [activeSection, setActiveSection] = useState<"discussion" | "game" | "friends">("discussion")
  const [searchQuery, setSearchQuery] = useState("")

  // Posts state
  const [posts, setPosts] = useState<Post[]>([])
  const [loadingPosts, setLoadingPosts] = useState(false)
  const [page, setPage] = useState(1)
  const [total, setTotal] = useState(0)
  const pageSize = 20

  // Leaderboard state
  const [leaderboard, setLeaderboard] = useState<LeaderboardEntry[]>([])
  const [loadingLeaderboard, setLoadingLeaderboard] = useState(false)
  const [period, setPeriod] = useState<'all' | 'week' | 'month'>('week')

  // Recommended users state
  const [recommendedUsers, setRecommendedUsers] = useState<any[]>([])
  const [loadingUsers, setLoadingUsers] = useState(false)

  // Post detail loading state
  const [loadingPostDetail, setLoadingPostDetail] = useState(false)

  // Delete post dialog state
  const [deletePostId, setDeletePostId] = useState<number | null>(null)

  // Load posts
  const loadPosts = useCallback(async (pageNum: number = 1) => {
    setLoadingPosts(true)
    try {
      let response
      // 如果 filter 是 my-posts，则加载我的帖子
      if (filter === "my-posts") {
        console.log('[论坛] 加载我的帖子')
        response = await postService.getMyPosts(pageNum, pageSize)
      } else {
        // 否则加载所有帖子
        console.log('[论坛] 加载所有帖子, page:', pageNum, 'pageSize:', pageSize)
        response = await postService.getList({
          page: pageNum,
          pageSize,
          sort: "latest",
        })
      }
      console.log('[论坛] 响应数据:', response)
      console.log('[论坛] records 数量:', response.records?.length)
      console.log('[论坛] total:', response.total)
      console.log('[论坛] 第一条数据:', response.records?.[0])
      // 使用函数式更新避免依赖 posts
      setPosts(prevPosts => pageNum === 1 ? response.records : [...prevPosts, ...response.records])
      setTotal(response.total)
      setPage(pageNum)
    } catch (error: any) {
      console.error("加载帖子失败:", error.message)
      console.error("错误详情:", error)
    } finally {
      setLoadingPosts(false)
    }
  }, [filter, pageSize]) // 只依赖 filter 和 pageSize

  // Load leaderboard
  const loadLeaderboard = async (selectedPeriod: 'all' | 'week' | 'month' = 'week') => {
    setLoadingLeaderboard(true)
    try {
      console.log(`加载排行榜 (${selectedPeriod})...`)
      const data = await flyingFlowerService.getLeaderboard(selectedPeriod, 10)
      console.log("排行榜数据:", data)
      setLeaderboard(data)
    } catch (error: any) {
      console.error("加载排行榜失败:", error)
      console.error("错误详情:", error.response?.data)
    } finally {
      setLoadingLeaderboard(false)
    }
  }

  // Load recommended users
  const loadRecommendedUsers = async () => {
    setLoadingUsers(true)
    try {
      const users = await searchService.getRecommendedUsers(10)
      setRecommendedUsers(users)
    } catch (error: any) {
      console.error("加载推荐用户失败:", error.message)
    } finally {
      setLoadingUsers(false)
    }
  }

  useEffect(() => {
    if (externalSearchQuery) {
      setSearchQuery(externalSearchQuery)
      setActiveSection("discussion")
      onSearchComplete?.()
    }
  }, [externalSearchQuery, onSearchComplete])

  // Initial load based on active section
  useEffect(() => {
    if (activeSection === "discussion") {
      loadPosts(1)
    } else if (activeSection === "game") {
      loadLeaderboard()
    } else if (activeSection === "friends") {
      loadRecommendedUsers()
    }
  }, [activeSection, filter, loadPosts]) // 添加 filter 和 loadPosts 依赖

  // 点赞操作的loading状态，防止重复点击
  const [likingPostIds, setLikingPostIds] = useState<Set<number>>(new Set())

  const handleLike = async (postId: number, liked: boolean) => {
    requireAuth(async () => {
      console.log('[点赞开始] postId:', postId, 'liked:', liked, '时间:', new Date().toISOString())

      // 防止重复点击（使用时间戳更严格的防抖）
      const now = Date.now()
      const lastLikeTime = (window as any).__lastLikeTime__ || {}
      if (lastLikeTime[postId] && now - lastLikeTime[postId] < 1000) {
        console.log('[点赞被拦截] 1秒内重复点击， postId:', postId)
        return
      }
      lastLikeTime[postId] = now
      ;(window as any).__lastLikeTime__ = lastLikeTime

      // 防止重复点击
      if (likingPostIds.has(postId)) {
        console.log('[点赞被拦截] 正在处理中， postId:', postId)
        return
      }

      // 标记为正在处理
      setLikingPostIds(new Set(likingPostIds).add(postId))

      try {
        console.log('[点赞API调用前] postId:', postId, 'liked:', liked)

        // 先调用API
        if (liked) {
          await postService.unlike(postId)
        } else {
          await postService.like(postId)
        }

        console.log('[点赞API调用成功] postId:', postId)

        // API成功后，只从服务器获取这个帖子的最新数据
        const updatedPost = await postService.getDetail(postId)
        console.log('[获取到最新帖子数据]', updatedPost)

        // 更新本地状态
        setPosts(posts.map(p => p.id === postId ? updatedPost : p))

        console.log('[点赞完成] postId:', postId)
      } catch (error: any) {
        console.error("点赞操作失败:", error.message)
        alert("点赞操作失败: " + error.message)
      } finally {
        // 移除处理标记
        setLikingPostIds(prev => {
          const newSet = new Set(prev)
          newSet.delete(postId)
          return newSet
        })
      }
    })
  }

  const handleComment = async (postId: number) => {
    requireAuth(async () => {
      setLoadingPostDetail(true)
      try {
        const postDetail = await postService.getDetail(postId)
        setSelectedPost(postDetail)
      } catch (error: any) {
        console.error("加载帖子详情失败:", error.message)
      } finally {
        setLoadingPostDetail(false)
      }
    })
  }

  const handleDeletePost = (postId: number) => {
    setDeletePostId(postId)
  }

  const confirmDeletePost = async () => {
    if (!deletePostId) return

    try {
      await postService.delete(deletePostId)
      setDeletePostId(null)
      // Reload posts
      loadPosts(1)
    } catch (error: any) {
      console.error("删除帖子失败:", error.message)
      alert("删除帖子失败: " + error.message)
      setDeletePostId(null)
    }
  }

  return (
    <div className="container mx-auto px-4 py-6 max-w-4xl">
      {/* Section Tabs */}
      <div className="flex gap-2 mb-6 overflow-x-auto pb-2">
        <Button
          variant={activeSection === "discussion" ? "default" : "outline"}
          onClick={() => setActiveSection("discussion")}
        >
          主题讨论
        </Button>
        <Button variant={activeSection === "game" ? "default" : "outline"} onClick={() => setActiveSection("game")}>
          飞花令广场
        </Button>
        <Button
          variant={activeSection === "friends" ? "default" : "outline"}
          onClick={() => setActiveSection("friends")}
        >
          诗友会
        </Button>
      </div>

      {/* Discussion Section */}
      {activeSection === "discussion" && (
        <>
          {/* My Posts Title Indicator */}
          {filter === "my-posts" && (
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-xl font-semibold">我的帖子</h2>
              <Button
                variant="ghost"
                size="sm"
                onClick={() => {
                  // 清除 filter，重新加载所有帖子
                  console.log('[论坛] 清除 filter，加载所有帖子')
                  // 这里需要触发父组件清除 filter
                  window.dispatchEvent(new CustomEvent('clear-forum-filter'))
                }}
              >
                查看所有帖子
              </Button>
            </div>
          )}

          {/* Create Post Button */}
          <Button className="w-full mb-6" size="lg" onClick={() => requireAuth(() => setShowCreatePost(true))}>
            <Plus className="mr-2 h-5 w-5" />
            发布新帖
          </Button>

          {/* Posts List */}
          <div className="space-y-4">
            {loadingPosts && posts.length === 0 ? (
              <div className="text-center py-12 text-muted-foreground">
                <p>加载中...</p>
              </div>
            ) : (
              <>
                {console.log('渲染帖子列表, currentUserId:', currentUserId, 'posts:', posts)}
                {posts.map((post) => (
                  <Card key={post.id} className="p-4">
                    <div>
                      <div className="flex items-start justify-between mb-2">
                        <div className="flex-1 cursor-pointer" onClick={() => handleComment(post.id)}>
                          <h3 className="font-semibold mb-2 text-balance">{post.title}</h3>

                          <div className="flex items-center gap-2 mb-3">
                            <Avatar className="h-6 w-6">
                              <img src={post.author.avatar || "/placeholder.svg"} alt={post.author.username} />
                            </Avatar>
                            <span className="text-sm text-muted-foreground">{post.author.username}</span>
                          </div>

                          <p className="text-sm text-muted-foreground mb-3 line-clamp-2 text-pretty">{post.content}</p>

                          {post.tags && post.tags.length > 0 && (
                            <div className="flex gap-2 mb-3 flex-wrap">
                              {post.tags.map((tag) => (
                                <Badge key={tag} variant="secondary" className="text-xs">
                                  {tag}
                                </Badge>
                              ))}
                            </div>
                          )}
                        </div>

                        {/* 删除按钮 - 只对作者显示 */}
                        {currentUserId === post.author.id && (
                          <button
                            onClick={(e) => {
                              e.stopPropagation()
                              console.log('删除帖子按钮被点击, postId:', post.id, 'currentUserId:', currentUserId, 'authorId:', post.author.id)
                              handleDeletePost(post.id)
                            }}
                            className="text-xs text-muted-foreground hover:text-destructive transition-colors px-2 py-1 flex-shrink-0 ml-2"
                          >
                            删除
                          </button>
                        )}
                      </div>
                    </div>

                    <div className="flex items-center gap-4 text-sm text-muted-foreground">
                      <button
                        className={`flex items-center gap-1 hover:text-primary transition-colors ${post.liked ? 'text-red-500' : ''}`}
                        onClick={(e) => {
                          e.stopPropagation()
                          console.log('点赞按钮被点击, postId:', post.id, 'liked:', post.liked)
                          handleLike(post.id, post.liked || false)
                        }}
                      >
                        <Heart className={`h-4 w-4 ${post.liked ? 'fill-current' : ''}`} />
                        <span>{post.likeCount}</span>
                      </button>
                      <button
                        className="flex items-center gap-1 hover:text-primary transition-colors"
                        onClick={(e) => {
                          e.stopPropagation()
                          handleComment(post.id)
                        }}
                      >
                        <MessageCircle className="h-4 w-4" />
                        <span>{post.commentCount}</span>
                      </button>
                      <button className="flex items-center gap-1 hover:text-primary transition-colors">
                        <Share2 className="h-4 w-4" />
                      </button>
                    </div>
                  </Card>
                ))}
                {posts.length === 0 && (
                  <div className="text-center py-12 text-muted-foreground">
                    <p>暂无帖子</p>
                    <p className="text-sm mt-2">快来发布第一个帖子吧</p>
                  </div>
                )}
              </>
            )}

            {/* Load More */}
            {!loadingPosts && posts.length < total && (
              <div className="mt-6 text-center">
                <Button
                  variant="outline"
                  onClick={() => loadPosts(page + 1)}
                  disabled={loadingPosts}
                >
                  {loadingPosts ? "加载中..." : "加载更多"}
                </Button>
              </div>
            )}
          </div>
        </>
      )}

      {/* Flying Flower Game Section */}
      {activeSection === "game" && (
        <div className="space-y-4">
          <Card className="p-6 text-center">
            <h2 className="text-xl font-bold mb-2">飞花令</h2>
            <p className="text-muted-foreground mb-4">以诗会友，挑战你的诗词储备</p>
            <Button size="lg" onClick={() => requireAuth(() => setShowFlyingFlower(true))}>
              开始游戏
            </Button>
          </Card>

          <Card className="p-4">
            <div className="flex items-center justify-between mb-3">
              <h3 className="font-semibold">排行榜</h3>
              <div className="flex gap-1">
                <Button
                  size="sm"
                  variant={period === 'week' ? 'default' : 'ghost'}
                  onClick={() => { setPeriod('week'); loadLeaderboard('week'); }}
                >
                  本周
                </Button>
                <Button
                  size="sm"
                  variant={period === 'month' ? 'default' : 'ghost'}
                  onClick={() => { setPeriod('month'); loadLeaderboard('month'); }}
                >
                  本月
                </Button>
                <Button
                  size="sm"
                  variant={period === 'all' ? 'default' : 'ghost'}
                  onClick={() => { setPeriod('all'); loadLeaderboard('all'); }}
                >
                  总榜
                </Button>
              </div>
            </div>

            {loadingLeaderboard ? (
              <div className="text-center py-8 text-muted-foreground">
                <p>加载中...</p>
              </div>
            ) : leaderboard.length > 0 ? (
              <div className="space-y-2">
                {leaderboard.map((entry) => (
                  <div key={entry.rank} className="flex items-center justify-between p-2 rounded hover:bg-secondary/50 transition-colors">
                    <div className="flex items-center gap-3">
                      <div className={`
                        flex items-center justify-center w-8 h-8 rounded-full font-bold text-sm
                        ${entry.rank === 1 ? 'bg-yellow-100 text-yellow-700' : ''}
                        ${entry.rank === 2 ? 'bg-gray-100 text-gray-700' : ''}
                        ${entry.rank === 3 ? 'bg-orange-100 text-orange-700' : ''}
                        ${entry.rank > 3 ? 'bg-primary/10 text-primary' : ''}
                      `}>
                        {entry.rank}
                      </div>
                      {entry.rank <= 3 && (
                        <span className="text-lg">
                          {entry.rank === 1 && '🥇'}
                          {entry.rank === 2 && '🥈'}
                          {entry.rank === 3 && '🥉'}
                        </span>
                      )}
                      <Avatar className="h-8 w-8">
                        <img src={entry.user?.avatar || "/placeholder.svg"} alt={entry.user?.username || "玩家"} />
                      </Avatar>
                      <span className="text-sm font-medium">{entry.user?.username || "未知玩家"}</span>
                    </div>
                    <div className="text-right">
                      <div className="text-sm font-bold text-primary">{entry.score} 分</div>
                      <div className="text-xs text-muted-foreground">{entry.winCount}胜 / {entry.gameCount}场</div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-8 text-muted-foreground">
                <p>暂无排行数据</p>
                <p className="text-xs mt-1">完成几场游戏后即可上榜</p>
              </div>
            )}
          </Card>
        </div>
      )}

      {/* Friends Section */}
      {activeSection === "friends" && (
        <div className="space-y-4">
          <Card className="p-4">
            <h3 className="font-semibold mb-3">推荐诗友</h3>
            {loadingUsers ? (
              <div className="text-center py-8 text-muted-foreground">
                <p>加载中...</p>
              </div>
            ) : (
              <div className="space-y-3">
                {recommendedUsers.map((user) => (
                  <div key={user.id} className="flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      <Avatar className="h-10 w-10">
                        <img src={user.avatar || "/placeholder.svg"} alt={user.username} />
                      </Avatar>
                      <div>
                        <p className="font-medium text-sm">{user.nickname || user.username}</p>
                        <p className="text-xs text-muted-foreground">
                          {user.bio || `等级 ${user.level}`}
                        </p>
                      </div>
                    </div>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() => requireAuth(() => console.log("Follow user:", user.id))}
                    >
                      关注
                    </Button>
                  </div>
                ))}
                {recommendedUsers.length === 0 && (
                  <div className="text-center py-8 text-muted-foreground">
                    <p>暂无推荐用户</p>
                  </div>
                )}
              </div>
            )}
          </Card>
        </div>
      )}

      {/* Post Detail Dialog */}
      {selectedPost && (
        <PostDetail
          post={selectedPost}
          open={!!selectedPost}
          onOpenChange={(open) => !open && setSelectedPost(null)}
          isLoggedIn={isLoggedIn}
          requireAuth={requireAuth}
          currentUserId={currentUserId}
          onPostDeleted={() => loadPosts(1)}
          onPostLiked={() => loadPosts(page)}
        />
      )}
      {console.log('Passing to PostDetail currentUserId:', currentUserId)}

      {/* Flying Flower Game Dialog */}
      {showFlyingFlower && <FlyingFlowerGame open={showFlyingFlower} onOpenChange={setShowFlyingFlower} currentUserId={currentUserId} />}

      {/* Create Post Dialog */}
      <CreatePostDialog
        open={showCreatePost}
        onOpenChange={setShowCreatePost}
        onPostCreated={() => loadPosts(1)}
        isLoggedIn={isLoggedIn}
      />

      {/* Delete Post Confirm Dialog */}
      <ConfirmDialog open={deletePostId !== null} onOpenChange={() => setDeletePostId(null)}>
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
    </div>
  )
}
