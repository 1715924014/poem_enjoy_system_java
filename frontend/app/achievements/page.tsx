"use client"

import { useState, useEffect } from "react"
import { useRouter, useSearchParams } from "next/navigation"
import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Progress } from "@/components/ui/progress"
import { ArrowLeft, Trophy, Lock } from "lucide-react"

interface Achievement {
  id: number
  code: string
  title: string
  description: string
  icon: string
  type: string
  level: number
  condition: number
  unlockedAt?: string
}

interface AchievementsResponse {
  achievements: Achievement[]
  total: number
  unlockedCount: number
}

export default function AchievementsPage() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const from = searchParams.get("from") // 检测来源

  const [achievements, setAchievements] = useState<Achievement[]>([])
  const [loading, setLoading] = useState(true)
  const [unlockedCount, setUnlockedCount] = useState(0)
  const [totalCount, setTotalCount] = useState(0)

  // 处理返回按钮点击
  const handleBack = () => {
    if (from === "profile") {
      router.replace("/#profile")
    } else {
      router.back()
    }
  }

  useEffect(() => {
    loadAchievements()
  }, [])

  const loadAchievements = async () => {
    setLoading(true)
    try {
      // TODO: 替换为实际的API调用
      // const response = await userService.getMyAchievements()
      // setAchievements(response.achievements)
      // setUnlockedCount(response.unlockedCount)
      // setTotalCount(response.total)

      // 模拟数据（等待后端API实现）
      const mockData: Achievement[] = [
        {
          id: 1,
          code: "first_work",
          title: "初试笔锋",
          description: "发布第一篇作品",
          icon: "✍️",
          type: "creation",
          level: 1,
          condition: 1,
          unlockedAt: new Date().toISOString()
        },
        {
          id: 2,
          code: "poem_collector_10",
          title: "诗词收藏家",
          description: "收藏10首诗词",
          icon: "📚",
          type: "collection",
          level: 1,
          condition: 10,
          unlockedAt: new Date().toISOString()
        },
        {
          id: 3,
          code: "social_butterfly",
          title: "社交达人",
          description: "关注10位用户",
          icon: "👥",
          type: "social",
          level: 1,
          condition: 10
        },
        {
          id: 4,
          code: "flying_flower_master",
          title: "飞花令大师",
          description: "完成10场飞花令游戏",
          icon: "🌸",
          type: "game",
          level: 1,
          condition: 10
        },
        {
          id: 5,
          code: "popular_author",
          title: "人气作者",
          description: "作品获得100个点赞",
          icon: "⭐",
          type: "engagement",
          level: 1,
          condition: 100
        },
        {
          id: 6,
          code: "daily_poet",
          title: "每日诗人",
          description: "连续7天发布作品",
          icon: "📅",
          type: "consistency",
          level: 1,
          condition: 7
        },
        {
          id: 7,
          code: "forum_star",
          title: "论坛之星",
          description: "帖子获得50个回复",
          icon: "💬",
          type: "engagement",
          level: 1,
          condition: 50
        },
        {
          id: 8,
          code: "pvp_champion",
          title: "飞花令冠军",
          description: "在PVP对战中获胜10次",
          icon: "🏆",
          type: "game",
          level: 2,
          condition: 10
        }
      ]

      setAchievements(mockData)
      setUnlockedCount(2)
      setTotalCount(mockData.length)

      console.log('[成就页面] 成就列表:', mockData)
    } catch (error: any) {
      console.error('[成就页面] 加载失败:', error.message)
    } finally {
      setLoading(false)
    }
  }

  const progressPercentage = totalCount > 0 ? (unlockedCount / totalCount) * 100 : 0

  // 按类型分组成就
  const achievementsByType = achievements.reduce((acc, achievement) => {
    if (!acc[achievement.type]) {
      acc[achievement.type] = []
    }
    acc[achievement.type].push(achievement)
    return acc
  }, {} as Record<string, Achievement[]>)

  const typeLabels: Record<string, string> = {
    creation: "创作成就",
    collection: "收藏成就",
    social: "社交成就",
    game: "游戏成就",
    engagement: "互动成就",
    consistency: "坚持成就"
  }

  const typeIcons: Record<string, string> = {
    creation: "✍️",
    collection: "📚",
    social: "👥",
    game: "🎮",
    engagement: "❤️",
    consistency: "📅"
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-50 via-pink-50 to-orange-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900">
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
              <Trophy className="h-6 w-6 text-purple-600" />
              <h1 className="text-2xl font-bold">我的成就</h1>
            </div>
          </div>
        </div>
      </div>

      {/* 内容区域 */}
      <div className="container mx-auto px-4 py-8 max-w-6xl">
        {loading ? (
          <div className="text-center py-12">
            <div className="animate-pulse text-gray-400">加载中...</div>
          </div>
        ) : (
          <>
            {/* 总体进度 */}
            <Card className="p-6 mb-8 bg-gradient-to-r from-purple-500 to-pink-500 text-white border-0">
              <div className="flex items-center justify-between mb-4">
                <div>
                  <h2 className="text-3xl font-bold">{unlockedCount}/{totalCount}</h2>
                  <p className="text-purple-100">已解锁成就</p>
                </div>
                <Trophy className="h-16 w-16 opacity-80" />
              </div>
              <Progress value={progressPercentage} className="h-3 bg-white/20" />
              <p className="text-sm text-purple-100 mt-2">
                完成度 {progressPercentage.toFixed(1)}%
              </p>
            </Card>

            {/* 成就列表 */}
            {Object.entries(achievementsByType).map(([type, typeAchievements]) => (
              <div key={type} className="mb-8">
                <div className="flex items-center gap-2 mb-4">
                  <span className="text-2xl">{typeIcons[type] || "🏅"}</span>
                  <h3 className="text-xl font-bold">{typeLabels[type] || type}</h3>
                  <Badge variant="secondary">
                    {typeAchievements.filter(a => a.unlockedAt).length}/{typeAchievements.length}
                  </Badge>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {typeAchievements.map((achievement) => (
                    <Card
                      key={achievement.id}
                      className={`p-4 transition-all hover:shadow-lg ${
                        achievement.unlockedAt
                          ? "bg-gradient-to-br from-yellow-50 to-orange-50 dark:from-yellow-900/20 dark:to-orange-900/20"
                          : "bg-gray-50 dark:bg-gray-800/50 opacity-60"
                      }`}
                    >
                      <div className="flex items-start gap-4">
                        {/* 图标 */}
                        <div className={`text-4xl ${!achievement.unlockedAt && "grayscale"}`}>
                          {achievement.unlockedAt ? (
                            achievement.icon
                          ) : (
                            <Lock className="h-10 w-10 text-gray-400" />
                          )}
                        </div>

                        {/* 内容 */}
                        <div className="flex-1">
                          <div className="flex items-center gap-2 mb-1">
                            <h4 className="font-bold text-lg">{achievement.title}</h4>
                            {achievement.unlockedAt && (
                              <Badge className="bg-yellow-500 text-white">已解锁</Badge>
                            )}
                          </div>
                          <p className="text-sm text-gray-600 dark:text-gray-400 mb-2">
                            {achievement.description}
                          </p>
                          {achievement.unlockedAt && (
                            <p className="text-xs text-gray-500">
                              解锁时间: {new Date(achievement.unlockedAt).toLocaleDateString()}
                            </p>
                          )}
                          {!achievement.unlockedAt && (
                            <div className="mt-2">
                              <Progress value={0} className="h-2" />
                              <p className="text-xs text-gray-500 mt-1">
                                进度: 0/{achievement.condition}
                              </p>
                            </div>
                          )}
                        </div>
                      </div>
                    </Card>
                  ))}
                </div>
              </div>
            ))}

            {/* 空状态 */}
            {achievements.length === 0 && (
              <Card className="p-12 text-center">
                <Trophy className="h-16 w-16 mx-auto mb-4 text-gray-300" />
                <h3 className="text-xl font-semibold mb-2">还没有成就</h3>
                <p className="text-gray-500 mb-6">开始探索诗词世界，解锁你的第一个成就吧！</p>
                <Button onClick={() => router.push('/forum')}>
                  开始探索
                </Button>
              </Card>
            )}
          </>
        )}
      </div>
    </div>
  )
}
