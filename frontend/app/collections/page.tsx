"use client"

import { useState, useEffect } from "react"
import { useRouter, useSearchParams } from "next/navigation"
import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { BookmarkX, ArrowLeft, BookOpen } from "lucide-react"
import { userService } from "@/services/user.service"
import { authService } from "@/services/auth.service"
import { PoemDetail } from "@/components/poem-detail"
import type { Poem } from "@/types/api"

export default function CollectionsPage() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const from = searchParams.get("from") // 检测来源

  const [collections, setCollections] = useState<Poem[]>([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(1)
  const [total, setTotal] = useState(0)
  const [selectedPoem, setSelectedPoem] = useState<Poem | null>(null)
  const [showPoemDetail, setShowPoemDetail] = useState(false)
  const [isLoggedIn, setIsLoggedIn] = useState(false)
  const pageSize = 12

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

  // 处理诗词卡片点击
  const handlePoemClick = (poem: Poem) => {
    setSelectedPoem(poem)
    setShowPoemDetail(true)
  }

  // 处理收藏变化，刷新列表
  const handleCollectionChange = () => {
    console.log('[收藏页面] 收藏状态变化，刷新列表')
    loadCollections()
  }

  useEffect(() => {
    loadCollections()
  }, [page])

  const loadCollections = async () => {
    setLoading(true)
    try {
      const response = await userService.getMyCollections(page, pageSize)
      console.log('[收藏页面] 收藏列表:', response)
      console.log('[收藏页面] records.length:', response.records.length)
      console.log('[收藏页面] total:', response.total)
      console.log('[收藏页面] 是否一致:', response.records.length === response.total)

      // 使用 records.length 而不是 total，因为 total 不准确
      const actualTotal = response.records.length
      setCollections(response.records)
      setTotal(actualTotal) // 使用实际数量
    } catch (error: any) {
      console.error('[收藏页面] 加载失败:', error.message)
    } finally {
      setLoading(false)
    }
  }

  const handleRemoveCollection = async (poemId: number) => {
    try {
      console.log('[收藏页面] 开始取消收藏, poemId:', poemId)
      await userService.removeCollection(poemId)

      // 等待后端事务完成
      await new Promise(resolve => setTimeout(resolve, 100))

      console.log('[收藏页面] 取消收藏成功，重新加载列表')
      // 重新加载当前页，等待加载完成
      await loadCollections()
    } catch (error: any) {
      console.error('[收藏页面] 取消收藏失败:', error.message)
    }
  }

  const totalPages = Math.ceil(total / pageSize)

  return (
    <div className="min-h-screen bg-gradient-to-br from-amber-50 via-orange-50 to-yellow-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900">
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
              <BookmarkX className="h-6 w-6 text-orange-600" />
              <h1 className="text-2xl font-bold">我的收藏</h1>
            </div>
            <Badge variant="secondary" className="ml-auto">
              共 {collections.length} 首
            </Badge>
          </div>
        </div>
      </div>

      {/* 内容区域 */}
      <div className="container mx-auto px-4 py-8 max-w-7xl">
        {loading ? (
          <div className="text-center py-12">
            <div className="animate-pulse text-gray-400">加载中...</div>
          </div>
        ) : collections.length === 0 ? (
          <Card className="p-12 text-center">
            <BookOpen className="h-16 w-16 mx-auto mb-4 text-gray-300" />
            <h3 className="text-xl font-semibold mb-2">还没有收藏任何诗词</h3>
            <p className="text-gray-500 mb-6">去诗词广场逛逛，收藏你喜欢的诗词吧</p>
            <Button onClick={() => router.push('/#library')}>
              前往诗词广场
            </Button>
          </Card>
        ) : (
          <>
            {/* 诗词网格 */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {collections.map((poem) => (
                <Card
                  key={poem.id}
                  className="p-6 hover:shadow-lg transition-shadow cursor-pointer group"
                  onClick={() => handlePoemClick(poem)}
                >
                  {/* 标题 */}
                  <h3 className="text-xl font-bold mb-3 group-hover:text-orange-600 transition-colors">
                    {poem.title}
                  </h3>

                  {/* 作者和朝代 */}
                  <div className="flex items-center gap-2 mb-4">
                    <Badge variant="outline" className="text-xs">
                      {poem.dynasty}
                    </Badge>
                    <span className="text-sm text-gray-600 dark:text-gray-400">
                      {poem.author}
                    </span>
                  </div>

                  {/* 内容预览 */}
                  <p className="text-gray-700 dark:text-gray-300 line-clamp-4 mb-4 leading-relaxed">
                    {poem.content}
                  </p>

                  {/* 操作按钮 */}
                  <div className="flex gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      className="flex-1"
                      onClick={(e) => {
                        e.stopPropagation()
                        handleRemoveCollection(poem.id)
                      }}
                    >
                      <BookmarkX className="h-4 w-4 mr-1" />
                      取消收藏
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

        {/* 诗词详情对话框 */}
        {selectedPoem && (
          <PoemDetail
            poem={selectedPoem}
            open={showPoemDetail}
            onOpenChange={setShowPoemDetail}
            isLoggedIn={isLoggedIn}
            requireAuth={requireAuth}
            onCollectionChange={handleCollectionChange}
          />
        )}
      </div>
    </div>
  )
}
