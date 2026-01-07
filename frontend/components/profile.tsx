"use client"

import { useState, useEffect } from "react"
import { useRouter } from "next/navigation"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { Avatar } from "@/components/ui/avatar"
import { Badge } from "@/components/ui/badge"
import { Settings, BookmarkPlus, PenTool, MessageCircle, Users, Award, ChevronRight } from "lucide-react"
import { userService } from "@/services/user.service"
import { authService } from "@/services/auth.service"
import type { User, Poem } from "@/types/api"

interface ProfileProps {
  isLoggedIn: boolean
  user: { name: string; avatar: string } | null
  onLoginClick: () => void
}

export function Profile({ isLoggedIn, user, onLoginClick }: ProfileProps) {
  const router = useRouter()
  const [fullUser, setFullUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(false)
  const [collections, setCollections] = useState<Poem[]>([])
  const [loadingCollections, setLoadingCollections] = useState(false)

  // Load user info when logged in
  useEffect(() => {
    if (isLoggedIn) {
      loadUserInfo()
      loadCollections()
    } else {
      setFullUser(null)
      setCollections([])
    }
  }, [isLoggedIn])

  const loadUserInfo = async () => {
    setLoading(true)
    try {
      const userInfo = await userService.getMe()
      console.log('[个人中心] 用户信息:', userInfo)
      setFullUser(userInfo)
    } catch (error: any) {
      console.error("加载用户信息失败:", error.message)
    } finally {
      setLoading(false)
    }
  }

  const loadCollections = async () => {
    setLoadingCollections(true)
    try {
      const response = await userService.getMyCollections(1, 5)
      console.log('[个人中心] 收藏列表:', response)
      setCollections(response.records)
    } catch (error: any) {
      console.error("加载收藏失败:", error.message)
    } finally {
      setLoadingCollections(false)
    }
  }

  const handleLogout = async () => {
    try {
      await authService.logout()
      window.location.reload()
    } catch (error: any) {
      console.error("退出登录失败:", error.message)
    }
  }

  // 导航到我的作品
  const handleMyWorks = () => {
    router.push('/works?filter=my&from=profile')
  }

  // 导航到我的收藏
  const handleMyCollections = () => {
    router.push('/collections?from=profile')
  }

  // 导航到我的帖子
  const handleMyPosts = () => {
    console.log('[个人中心] 点击我的帖子')
    router.push('/my-posts?from=profile')
  }

  // 导航到我的关注
  const handleMyFollowing = () => {
    router.push('/social?tab=following&from=profile')
  }

  // 导航到我的成就
  const handleMyAchievements = () => {
    router.push('/achievements?from=profile')
  }

  // 导航到设置页面
  const handleSettings = () => {
    router.push('/settings?from=profile')
  }

  if (!isLoggedIn) {
    return (
      <div className="container mx-auto px-4 py-12 max-w-4xl">
        <Card className="p-8 text-center space-y-4">
          <Avatar className="h-20 w-20 mx-auto">
            <div className="bg-secondary flex items-center justify-center h-full w-full">
              <Users className="h-10 w-10 text-muted-foreground" />
            </div>
          </Avatar>
          <h2 className="text-xl font-bold">登录后查看个人信息</h2>
          <p className="text-muted-foreground">加入雅韵诗社，与诗友共赏经典</p>
          <Button size="lg" onClick={onLoginClick}>
            立即登录
          </Button>
        </Card>
      </div>
    )
  }

  if (loading) {
    return (
      <div className="container mx-auto px-4 py-12 max-w-4xl">
        <div className="text-center text-muted-foreground">
          <p>加载中...</p>
        </div>
      </div>
    )
  }

  return (
    <div className="container mx-auto px-4 py-6 max-w-4xl">
      {/* User Info Card */}
      <Card className="p-6 mb-6">
        <div className="flex items-center gap-4 mb-4">
          <Avatar className="h-20 w-20">
            <img src={fullUser?.avatar || user?.avatar || "/placeholder.svg"} alt={fullUser?.username || user?.name} />
          </Avatar>
          <div className="flex-1">
            <h2 className="text-xl font-bold mb-1">{fullUser?.nickname || fullUser?.username || user?.name}</h2>
            <p className="text-sm text-muted-foreground mb-2">
              {fullUser?.bio || "诗词爱好者"}
            </p>
            <div className="flex gap-2 flex-wrap">
              <Badge variant="secondary">
                <Award className="mr-1 h-3 w-3" />
                等级 {fullUser?.level || 1}
              </Badge>
              <Badge variant="outline">
                {fullUser?.exp || 0} 经验
              </Badge>
            </div>
          </div>
          <Button
            variant="outline"
            size="icon"
            onClick={handleSettings}
            title="设置"
          >
            <Settings className="h-5 w-5" />
          </Button>
        </div>

        {/* Stats */}
        <div className="grid grid-cols-3 gap-4 pt-4 border-t">
          <div className="text-center">
            <p className="text-2xl font-bold text-primary">{fullUser?.followingCount || 0}</p>
            <p className="text-xs text-muted-foreground">关注</p>
          </div>
          <div className="text-center">
            <p className="text-2xl font-bold text-primary">{fullUser?.followerCount || 0}</p>
            <p className="text-xs text-muted-foreground">粉丝</p>
          </div>
          <div className="text-center">
            <p className="text-2xl font-bold text-primary">{fullUser?.level || 1}</p>
            <p className="text-xs text-muted-foreground">等级</p>
          </div>
        </div>
      </Card>

      {/* Collections Preview - 改为可点击卡片 */}
      {collections.length > 0 && (
        <Card
          className="p-4 mb-6 cursor-pointer hover:shadow-lg transition-shadow"
          onClick={handleMyCollections}
        >
          <div className="flex items-center justify-between">
            <div>
              <h3 className="font-semibold mb-1">最近收藏</h3>
              <p className="text-sm text-muted-foreground">
                共 {collections.length} 首诗词
              </p>
            </div>
            <ChevronRight className="h-5 w-5 text-muted-foreground" />
          </div>
        </Card>
      )}

      {/* Menu Items */}
      <div className="space-y-2">
        <Card className="p-4">
          <button
            className="w-full flex items-center justify-between hover:bg-secondary/50 -m-4 p-4 rounded transition-colors"
            onClick={handleMyWorks}
          >
            <div className="flex items-center gap-3">
              <PenTool className="h-5 w-5 text-muted-foreground" />
              <span>我的作品</span>
            </div>
            <ChevronRight className="h-5 w-5 text-muted-foreground" />
          </button>
        </Card>

        <Card className="p-4">
          <button
            className="w-full flex items-center justify-between hover:bg-secondary/50 -m-4 p-4 rounded transition-colors"
            onClick={handleMyCollections}
          >
            <div className="flex items-center gap-3">
              <BookmarkPlus className="h-5 w-5 text-muted-foreground" />
              <span>我的收藏</span>
            </div>
            <ChevronRight className="h-5 w-5 text-muted-foreground" />
          </button>
        </Card>

        <Card className="p-4">
          <button
            className="w-full flex items-center justify-between hover:bg-secondary/50 -m-4 p-4 rounded transition-colors"
            onClick={handleMyPosts}
          >
            <div className="flex items-center gap-3">
              <MessageCircle className="h-5 w-5 text-muted-foreground" />
              <span>我的帖子</span>
            </div>
            <ChevronRight className="h-5 w-5 text-muted-foreground" />
          </button>
        </Card>

        <Card className="p-4">
          <button
            className="w-full flex items-center justify-between hover:bg-secondary/50 -m-4 p-4 rounded transition-colors"
            onClick={handleMyFollowing}
          >
            <div className="flex items-center gap-3">
              <Users className="h-5 w-5 text-muted-foreground" />
              <span>我的关注</span>
            </div>
            <ChevronRight className="h-5 w-5 text-muted-foreground" />
          </button>
        </Card>

        <Card className="p-4">
          <button
            className="w-full flex items-center justify-between hover:bg-secondary/50 -m-4 p-4 rounded transition-colors"
            onClick={handleMyAchievements}
          >
            <div className="flex items-center gap-3">
              <Award className="h-5 w-5 text-muted-foreground" />
              <span>我的成就</span>
            </div>
            <ChevronRight className="h-5 w-5 text-muted-foreground" />
          </button>
        </Card>
      </div>
    </div>
  )
}
