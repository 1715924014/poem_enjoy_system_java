"use client"

import { useState, useEffect } from "react"
import { useRouter, useSearchParams } from "next/navigation"
import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Avatar } from "@/components/ui/avatar"
import { ArrowLeft, Users, UserPlus, UserMinus, MessageCircle } from "lucide-react"
import { userService } from "@/services/user.service"
import type { User } from "@/types/api"

export default function SocialPage() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const tab = searchParams.get("tab") || "following"
  const from = searchParams.get("from") // 检测来源

  const [following, setFollowing] = useState<User[]>([])
  const [followers, setFollowers] = useState<User[]>([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(1)
  const [total, setTotal] = useState(0)
  const pageSize = 20

  // 处理返回按钮点击
  const handleBack = () => {
    if (from === "profile") {
      router.replace("/#profile")
    } else {
      router.back()
    }
  }

  useEffect(() => {
    if (tab === "following") {
      loadFollowing()
    } else if (tab === "followers") {
      loadFollowers()
    }
  }, [tab, page])

  const loadFollowing = async () => {
    setLoading(true)
    try {
      const response = await userService.getFollowing(page, pageSize)
      console.log('[社交页面] 关注列表:', response)
      setFollowing(response.records)
      setTotal(response.total)
    } catch (error: any) {
      console.error('[社交页面] 加载关注列表失败:', error.message)
    } finally {
      setLoading(false)
    }
  }

  const loadFollowers = async () => {
    setLoading(true)
    try {
      const response = await userService.getFollowers(page, pageSize)
      console.log('[社交页面] 粉丝列表:', response)
      setFollowers(response.records)
      setTotal(response.total)
    } catch (error: any) {
      console.error('[社交页面] 加载粉丝列表失败:', error.message)
    } finally {
      setLoading(false)
    }
  }

  const handleFollow = async (userId: number) => {
    try {
      await userService.follow(userId)
      // 重新加载
      if (tab === "following") {
        loadFollowing()
      } else {
        loadFollowers()
      }
    } catch (error: any) {
      console.error('[社交页面] 关注失败:', error.message)
    }
  }

  const handleUnfollow = async (userId: number) => {
    try {
      await userService.unfollow(userId)
      // 重新加载
      if (tab === "following") {
        loadFollowing()
      } else {
        loadFollowers()
      }
    } catch (error: any) {
      console.error('[社交页面] 取消关注失败:', error.message)
    }
  }

  const currentList = tab === "following" ? following : followers

  // 确保列表不是 undefined
  const safeCurrentList = currentList || []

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
              <Users className="h-6 w-6 text-blue-600" />
              <h1 className="text-2xl font-bold">社交中心</h1>
            </div>
          </div>

          {/* 标签切换 */}
          <div className="flex gap-2 mt-4">
            <Button
              variant={tab === "following" ? "default" : "outline"}
              onClick={() => {
                setPage(1)
                router.replace("/social?tab=following&from=" + (from || ""))
              }}
            >
              我的关注
            </Button>
            <Button
              variant={tab === "followers" ? "default" : "outline"}
              onClick={() => {
                setPage(1)
                router.replace("/social?tab=followers&from=" + (from || ""))
              }}
            >
              我的粉丝
            </Button>
          </div>
        </div>
      </div>

      {/* 内容区域 */}
      <div className="container mx-auto px-4 py-8 max-w-4xl">
        {loading ? (
          <div className="text-center py-12">
            <div className="animate-pulse text-gray-400">加载中...</div>
          </div>
        ) : safeCurrentList.length === 0 ? (
          <Card className="p-12 text-center">
            <Users className="h-16 w-16 mx-auto mb-4 text-gray-300" />
            <h3 className="text-xl font-semibold mb-2">
              {tab === "following" ? "还没有关注任何人" : "还没有粉丝"}
            </h3>
            <p className="text-gray-500 mb-6">
              {tab === "following"
                ? "去诗词广场发现有趣的诗友吧"
                : "发布更多作品吸引粉丝关注你"}
            </p>
            <Button onClick={() => router.push("/forum")}>
              前往诗词广场
            </Button>
          </Card>
        ) : (
          <>
            {/* 用户列表 */}
            <div className="space-y-4">
              {safeCurrentList.map((user) => (
                <Card key={user.id} className="p-4">
                  <div className="flex items-center gap-4">
                    {/* 头像 */}
                    <Avatar className="h-16 w-16">
                      <img
                        src={user.avatar || "/placeholder.svg"}
                        alt={user.username || "用户"}
                        className="object-cover"
                      />
                    </Avatar>

                    {/* 用户信息 */}
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2 mb-1">
                        <h3 className="font-semibold text-lg truncate">
                          {user.nickname || user.username || "未知用户"}
                        </h3>
                        {user.level && (
                          <Badge variant="secondary" className="text-xs">
                            Lv.{user.level}
                          </Badge>
                        )}
                      </div>
                      {user.bio && (
                        <p className="text-sm text-gray-600 dark:text-gray-400 line-clamp-1">
                          {user.bio}
                        </p>
                      )}
                      <div className="flex gap-4 mt-2 text-xs text-gray-500">
                        <span>关注: {user.followingCount || 0}</span>
                        <span>粉丝: {user.followerCount || 0}</span>
                      </div>
                    </div>

                    {/* 操作按钮 */}
                    <div className="flex gap-2">
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => router.push(`/users/${user.id}`)}
                      >
                        查看主页
                      </Button>
                      {tab === "following" ? (
                        <Button
                          variant="destructive"
                          size="sm"
                          onClick={() => handleUnfollow(user.id)}
                        >
                          <UserMinus className="h-4 w-4 mr-1" />
                          取消关注
                        </Button>
                      ) : (
                        <Button
                          variant="default"
                          size="sm"
                          onClick={() => handleFollow(user.id)}
                        >
                          <UserPlus className="h-4 w-4 mr-1" />
                          回关
                        </Button>
                      )}
                    </div>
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
      </div>
    </div>
  )
}
