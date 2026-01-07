"use client"

import { useState, useEffect } from "react"
import { useRouter, useSearchParams } from "next/navigation"
import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { ArrowLeft, PenTool, Eye, MessageCircle, Heart, Plus, Edit, Trash2, Send } from "lucide-react"
import { workService } from "@/services/work.service"
import { CreateWorkDialog } from "@/components/create-work-dialog"
import type { Work } from "@/types/api"

export default function WorksPage() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const filter = searchParams.get("filter") || "all"
  const from = searchParams.get("from") // 检测来源

  const [works, setWorks] = useState<Work[]>([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(1)
  const [total, setTotal] = useState(0)
  const [showCreateDialog, setShowCreateDialog] = useState(false)
  const [editingWork, setEditingWork] = useState<Work | null>(null)
  const [showEditDialog, setShowEditDialog] = useState(false)
  const pageSize = 12

  // 处理返回按钮点击
  const handleBack = () => {
    if (from === "profile") {
      // 如果是从个人中心进入的，直接替换当前页面为主页并跳转到个人中心
      router.replace("/#profile")
    } else {
      router.back()
    }
  }

  useEffect(() => {
    loadWorks()
  }, [filter, page])

  const loadWorks = async () => {
    setLoading(true)
    try {
      // 根据筛选条件加载作品
      let status: 'draft' | 'published' | undefined = undefined

      if (filter === 'published') {
        status = 'published'
      } else if (filter === 'draft') {
        status = 'draft'
      }

      const response = await workService.getMyWorks(status, page, pageSize)
      console.log('[作品页面] 加载成功:', response)
      setWorks(response.records)
      setTotal(response.total)
    } catch (error: any) {
      console.error('[作品页面] 加载失败:', error.message)
      setWorks([])
      setTotal(0)
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async (workId: number) => {
    if (!confirm("确定要删除这个作品吗？")) {
      return
    }

    try {
      await workService.delete(workId)
      // 重新加载
      loadWorks()
    } catch (error: any) {
      console.error('[作品页面] 删除失败:', error.message)
      alert("删除失败: " + error.message)
    }
  }

  const handlePublish = async (workId: number) => {
    if (!confirm("确定要发布这个作品吗？")) {
      return
    }

    try {
      await workService.publish(workId)
      // 重新加载
      loadWorks()
    } catch (error: any) {
      console.error('[作品页面] 发布失败:', error.message)
      alert("发布失败: " + error.message)
    }
  }

  const handleEditWork = (work: Work) => {
    setEditingWork(work)
    setShowEditDialog(true)
  }

  const handleWorkCreated = () => {
    // 作品创建后重新加载列表
    loadWorks()
  }

  const handleWorkUpdated = () => {
    // 作品更新后重新加载列表
    loadWorks()
  }

  const totalPages = Math.ceil(total / pageSize)

  return (
    <div className="min-h-screen bg-gradient-to-br from-green-50 via-teal-50 to-blue-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900">
      {/* 头部导航 */}
      <div className="border-b bg-white/80 dark:bg-gray-900/80 backdrop-blur-sm sticky top-0 z-10">
        <div className="container mx-auto px-4 py-4">
          <div className="flex items-center justify-between">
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
                <PenTool className="h-6 w-6 text-green-600" />
                <h1 className="text-2xl font-bold">诗词作品</h1>
              </div>
              <Badge variant="secondary" className="ml-2">
                共 {total} 首
              </Badge>
            </div>

            {/* 筛选按钮 */}
            <div className="flex gap-2">
              <Button
                variant={filter === "all" ? "default" : "outline"}
                size="sm"
                onClick={() => {
                  setPage(1)
                  router.replace("/works?filter=all&from=" + (from || ""))
                }}
              >
                全部
              </Button>
              <Button
                variant={filter === "published" ? "default" : "outline"}
                size="sm"
                onClick={() => {
                  setPage(1)
                  router.replace("/works?filter=published&from=" + (from || ""))
                }}
              >
                已发布
              </Button>
              <Button
                variant={filter === "draft" ? "default" : "outline"}
                size="sm"
                onClick={() => {
                  setPage(1)
                  router.replace("/works?filter=draft&from=" + (from || ""))
                }}
              >
                草稿
              </Button>
              <Button
                variant="default"
                size="sm"
                onClick={() => setShowCreateDialog(true)}
              >
                <Plus className="h-4 w-4 mr-1" />
                创作
              </Button>
            </div>
          </div>
        </div>
      </div>

      {/* 内容区域 */}
      <div className="container mx-auto px-4 py-8 max-w-7xl">
        {loading ? (
          <div className="text-center py-12">
            <div className="animate-pulse text-gray-400">加载中...</div>
          </div>
        ) : works.length === 0 ? (
          <Card className="p-12 text-center">
            <PenTool className="h-16 w-16 mx-auto mb-4 text-gray-300" />
            <h3 className="text-xl font-semibold mb-2">
              还没有作品
            </h3>
            <p className="text-gray-500 mb-6">
              开始创作你的第一首诗词吧
            </p>
            <Button onClick={() => setShowCreateDialog(true)}>
              <Plus className="h-4 w-4 mr-1" />
              创作作品
            </Button>
          </Card>
        ) : (
          <>
            {/* 作品网格 */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {works.map((work) => (
                <Card
                  key={work.id}
                  className="p-6 hover:shadow-lg transition-shadow cursor-pointer group"
                  onClick={() => router.push(`/works/${work.id}`)}
                >
                  {/* 标题和状态 */}
                  <div className="flex items-start justify-between mb-3">
                    <h3 className="text-xl font-bold group-hover:text-green-600 transition-colors line-clamp-1">
                      {work.title}
                    </h3>
                    <Badge
                      variant={work.status === "published" ? "default" : "secondary"}
                      className="shrink-0 ml-2"
                    >
                      {work.status === "published" ? "已发布" : "草稿"}
                    </Badge>
                  </div>

                  {/* 作者信息 */}
                  <div className="flex items-center gap-2 mb-3">
                    <img
                      src={work.author?.avatar || "/placeholder.svg"}
                      alt={work.author?.username || "作者"}
                      className="w-6 h-6 rounded-full object-cover"
                    />
                    <span className="text-sm text-gray-600 dark:text-gray-400">
                      {work.author?.username || "我"}
                    </span>
                    {work.cipai && (
                      <Badge variant="outline" className="text-xs">
                        {work.cipai}
                      </Badge>
                    )}
                  </div>

                  {/* 内容预览 */}
                  <p className="text-gray-700 dark:text-gray-300 line-clamp-4 mb-4 leading-relaxed whitespace-pre-wrap">
                    {work.contentPreview || work.content}
                  </p>

                  {/* 统计信息 */}
                  <div className="flex items-center gap-4 text-sm text-gray-500 mb-4">
                    <div className="flex items-center gap-1">
                      <Eye className="h-4 w-4" />
                      <span>{work.viewCount || 0}</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <Heart className="h-4 w-4" />
                      <span>{work.likeCount || 0}</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <MessageCircle className="h-4 w-4" />
                      <span>{work.commentCount || 0}</span>
                    </div>
                  </div>

                  {/* 操作按钮 */}
                  <div className="flex gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={(e) => {
                        e.stopPropagation()
                        handleEditWork(work)
                      }}
                    >
                      <Edit className="h-4 w-4 mr-1" />
                      编辑
                    </Button>
                    {work.status === "draft" && (
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={(e) => {
                          e.stopPropagation()
                          handlePublish(work.id)
                        }}
                      >
                        <Send className="h-4 w-4 mr-1" />
                        发布
                      </Button>
                    )}
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={(e) => {
                        e.stopPropagation()
                        handleDelete(work.id)
                      }}
                    >
                      <Trash2 className="h-4 w-4" />
                    </Button>
                  </div>

                  {/* 时间 */}
                  <div className="text-xs text-gray-400 mt-3">
                    {new Date(work.createdAt).toLocaleDateString()}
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

        {/* 创建作品对话框 */}
        <CreateWorkDialog
          open={showCreateDialog}
          onOpenChange={setShowCreateDialog}
          onWorkCreated={handleWorkCreated}
        />

        {/* 编辑作品对话框 */}
        {editingWork && (
          <CreateWorkDialog
            work={editingWork}
            open={showEditDialog}
            onOpenChange={setShowEditDialog}
            onWorkCreated={handleWorkUpdated}
          />
        )}
      </div>
    </div>
  )
}
