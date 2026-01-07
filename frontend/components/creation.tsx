"use client"

import { useState, useEffect } from "react"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { Textarea } from "@/components/ui/textarea"
import { Input } from "@/components/ui/input"
import { Badge } from "@/components/ui/badge"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog"
import { Sparkles, Send, Edit, Eye, Trash2 } from "lucide-react"
import { workService } from "@/services/work.service"
import { cipaiService } from "@/services/cipai.service"
import { toast } from "@/components/ui/toast"
import type { Work, Cipai } from "@/types/api"

interface CreationProps {
  isLoggedIn: boolean
  requireAuth: (action: () => void) => void
}

export function Creation({ isLoggedIn, requireAuth }: CreationProps) {
  const [cipaiList, setCipaiList] = useState<Cipai[]>([])
  const [selectedCipai, setSelectedCipai] = useState<string>("")
  const [title, setTitle] = useState("")
  const [content, setContent] = useState("")
  const [showAssistant, setShowAssistant] = useState(false)

  // My works state
  const [myWorks, setMyWorks] = useState<Work[]>([])
  const [loadingWorks, setLoadingWorks] = useState(false)
  const [publishing, setPublishing] = useState(false)

  // Editing state
  const [editingWorkId, setEditingWorkId] = useState<number | null>(null)
  const [isEditMode, setIsEditMode] = useState(false)

  // Dialog states
  const [detailDialogOpen, setDetailDialogOpen] = useState(false)
  const [selectedWork, setSelectedWork] = useState<Work | null>(null)
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)
  const [workToDelete, setWorkToDelete] = useState<number | null>(null)

  // Load cipai list
  useEffect(() => {
    const loadCipai = async () => {
      try {
        const list = await cipaiService.getAllCipai()
        setCipaiList(list)
      } catch (error: any) {
        console.error("加载词牌失败:", error.message)
      }
    }
    loadCipai()
  }, [])

  // Load my works when logged in
  useEffect(() => {
    if (isLoggedIn) {
      loadMyWorks()
    }
  }, [isLoggedIn])

  const loadMyWorks = async () => {
    setLoadingWorks(true)
    try {
      const response = await workService.getMyWorks("all", 1, 10)
      console.log("作品列表响应:", response)
      console.log("作品记录:", response.records)
      setMyWorks(response.records || [])
    } catch (error: any) {
      console.error("加载作品失败:", error)
      console.error("错误详情:", error.message)
      console.error("错误堆栈:", error.stack)
    } finally {
      setLoadingWorks(false)
    }
  }

  const handlePublish = async () => {
    requireAuth(async () => {
      if (!title.trim() || !content.trim()) {
        return
      }

      setPublishing(true)
      try {
        await workService.create({
          title: title.trim(),
          content: content.trim(),
          cipai: selectedCipai || undefined,
          status: "published",
        })

        // Reset form
        setTitle("")
        setContent("")
        setSelectedCipai("")

        // Reload works
        await loadMyWorks()

        toast.success("作品发布成功！")
      } catch (error: any) {
        console.error("发布失败:", error.message)
        toast.error("发布失败: " + error.message)
      } finally {
        setPublishing(false)
      }
    })
  }

  const handleSaveDraft = async () => {
    requireAuth(async () => {
      if (!title.trim() || !content.trim()) {
        return
      }

      setPublishing(true)
      try {
        await workService.create({
          title: title.trim(),
          content: content.trim(),
          cipai: selectedCipai || undefined,
          status: "draft",
        })

        // Reset form
        setTitle("")
        setContent("")
        setSelectedCipai("")

        // Reload works
        await loadMyWorks()

        toast.success("草稿保存成功！")
      } catch (error: any) {
        console.error("保存草稿失败:", error.message)
        toast.error("保存失败: " + error.message)
      } finally {
        setPublishing(false)
      }
    })
  }

  // 编辑作品
  const handleEdit = (work: Work) => {
    requireAuth(() => {
      setTitle(work.title)
      setContent(work.content || "")
      setSelectedCipai(work.cipai || "")
      setEditingWorkId(work.id)
      setIsEditMode(true)

      // 滚动到编辑区域
      window.scrollTo({ top: 0, behavior: "smooth" })
    })
  }

  // 取消编辑
  const handleCancelEdit = () => {
    setTitle("")
    setContent("")
    setSelectedCipai("")
    setEditingWorkId(null)
    setIsEditMode(false)
  }

  // 更新作品
  const handleUpdate = async () => {
    if (!editingWorkId || !title.trim() || !content.trim()) {
      return
    }

    setPublishing(true)
    try {
      await workService.update(editingWorkId, {
        title: title.trim(),
        content: content.trim(),
        cipai: selectedCipai || undefined,
        status: "published",
      })

      // Reset form
      handleCancelEdit()

      // Reload works
      await loadMyWorks()

      toast.success("作品更新成功！")
    } catch (error: any) {
      console.error("更新失败:", error.message)
      toast.error("更新失败: " + error.message)
    } finally {
      setPublishing(false)
    }
  }

  // 删除作品 - 打开确认对话框
  const handleDeleteClick = (workId: number) => {
    setWorkToDelete(workId)
    setDeleteDialogOpen(true)
  }

  // 确认删除
  const confirmDelete = async () => {
    if (!workToDelete) return

    try {
      await workService.delete(workToDelete)
      await loadMyWorks()
      toast.success("作品删除成功！")
      setDeleteDialogOpen(false)
      setWorkToDelete(null)
    } catch (error: any) {
      console.error("删除失败:", error.message)
      toast.error("删除失败: " + error.message)
    }
  }

  // 查看详情
  const handleViewDetail = async (workId: number) => {
    try {
      const work = await workService.getDetail(workId)
      setSelectedWork(work)
      setDetailDialogOpen(true)
    } catch (error: any) {
      console.error("获取详情失败:", error.message)
      toast.error("获取详情失败: " + error.message)
    }
  }

  return (
    <div className="container mx-auto px-4 py-6 max-w-4xl">
      {/* Hero Card */}
      <Card className="p-6 mb-6 bg-gradient-to-br from-accent/20 to-background border-border/50">
        <div className="text-center space-y-2">
          <h2 className="text-xl font-bold">笔架山</h2>
          <p className="text-sm text-muted-foreground">提笔抒怀，挥毫泼墨</p>
        </div>
      </Card>

      {/* Creation Form */}
      <Card className="p-6 space-y-4">
        {/* Cipai Selection */}
        <div className="space-y-2">
          <label className="text-sm font-medium">词牌名（可选）</label>
          <Select value={selectedCipai} onValueChange={setSelectedCipai}>
            <SelectTrigger>
              <SelectValue placeholder="选择词牌名以获得格律辅助" />
            </SelectTrigger>
            <SelectContent>
              {cipaiList.map((cipai) => (
                <SelectItem key={cipai.id} value={cipai.name}>
                  {cipai.name}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          {selectedCipai && (
            <div className="p-3 rounded bg-secondary/50">
              <p className="text-xs text-muted-foreground mb-1">格律参考：</p>
              <p className="text-sm font-mono">{cipaiList.find((c) => c.name === selectedCipai)?.pattern}</p>
            </div>
          )}
        </div>

        {/* Title */}
        <div className="space-y-2">
          <label className="text-sm font-medium">标题</label>
          <Input
            placeholder="为你的作品起个雅致的标题..."
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            disabled={!isLoggedIn}
          />
        </div>

        {/* Content Editor */}
        <div className="space-y-2">
          <label className="text-sm font-medium">正文</label>
          <div className="relative">
            <Textarea
              placeholder={isLoggedIn ? "在此书写你的诗词..." : "登录后可创作"}
              value={content}
              onChange={(e) => setContent(e.target.value)}
              rows={10}
              className="font-serif text-base leading-relaxed"
              disabled={!isLoggedIn}
              style={{
                backgroundImage:
                  "repeating-linear-gradient(transparent, transparent 31px, rgba(0,0,0,0.05) 31px, rgba(0,0,0,0.05) 32px)",
                lineHeight: "32px",
              }}
            />
          </div>
        </div>

        {/* AI Assistant Toggle */}
        <Button variant="outline" size="sm" onClick={() => setShowAssistant(!showAssistant)} className="w-full">
          <Sparkles className="mr-2 h-4 w-4" />
          {showAssistant ? "隐藏" : "显示"}格律助手
        </Button>

        {/* AI Assistant Panel */}
        {showAssistant && (
          <Card className="p-4 bg-secondary/30">
            <h3 className="font-semibold mb-2 text-sm">✨ 格律建议</h3>
            <div className="space-y-2 text-sm text-muted-foreground">
              <p>• 第一句平仄正确 ✓</p>
              <p>• 第二句"明月"处建议改为平声字</p>
              <p>• 韵脚押韵正确 ✓</p>
            </div>
          </Card>
        )}

        {/* Actions */}
        <div className="flex gap-2">
          {isEditMode ? (
            <>
              <Button
                className="flex-1"
                size="lg"
                onClick={handleUpdate}
                disabled={!title.trim() || !content.trim() || publishing}
              >
                <Send className="mr-2 h-4 w-4" />
                {publishing ? "更新中..." : "更新作品"}
              </Button>
              <Button
                variant="outline"
                size="lg"
                onClick={handleCancelEdit}
                disabled={publishing}
              >
                取消编辑
              </Button>
            </>
          ) : (
            <>
              <Button
                className="flex-1"
                size="lg"
                onClick={handlePublish}
                disabled={!title.trim() || !content.trim() || publishing}
              >
                <Send className="mr-2 h-4 w-4" />
                {publishing ? "发布中..." : "发布作品"}
              </Button>
              <Button
                variant="outline"
                size="lg"
                onClick={handleSaveDraft}
                disabled={!title.trim() || !content.trim() || publishing}
              >
                {publishing ? "保存中..." : "保存草稿"}
              </Button>
            </>
          )}
        </div>
      </Card>

      {/* My Creations */}
      {isLoggedIn && (
        <div className="mt-6 space-y-3">
          <h3 className="font-semibold">我的作品</h3>
          {loadingWorks ? (
            <div className="text-center py-12 text-muted-foreground">
              <p>加载中...</p>
            </div>
          ) : (
            <>
              {myWorks.map((work) => (
                <Card key={work.id} className="p-4">
                  <div className="flex items-start justify-between">
                    <div
                      className="flex-1 cursor-pointer hover:bg-secondary/50 p-2 rounded -m-2"
                      onClick={() => handleViewDetail(work.id)}
                    >
                      <div className="flex items-center gap-2 mb-2">
                        <h4 className="font-medium">{work.title}</h4>
                        <Badge variant={work.status === "published" ? "default" : "secondary"} className="text-xs">
                          {work.status === "published" ? "已发布" : "草稿"}
                        </Badge>
                      </div>
                      <p className="text-sm text-muted-foreground line-clamp-2">{work.contentPreview || work.content}</p>
                      <p className="text-xs text-muted-foreground mt-2">
                        {work.likeCount} 点赞 · {work.commentCount} 评论 · {work.collectCount} 收藏
                      </p>
                    </div>
                    <div className="flex gap-1">
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => handleEdit(work)}
                        title="编辑"
                      >
                        <Edit className="h-4 w-4" />
                      </Button>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => handleDeleteClick(work.id)}
                        title="删除"
                      >
                        <Trash2 className="h-4 w-4 text-destructive" />
                      </Button>
                    </div>
                  </div>
                </Card>
              ))}
              {myWorks.length === 0 && (
                <div className="text-center py-12 text-muted-foreground">
                  <p>还没有作品</p>
                  <p className="text-sm mt-2">快来创作你的第一篇作品吧</p>
                </div>
              )}
            </>
          )}
        </div>
      )}

      {/* 作品详情对话框 */}
      <Dialog open={detailDialogOpen} onOpenChange={setDetailDialogOpen}>
        <DialogContent className="max-w-2xl max-h-[80vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle className="text-2xl">{selectedWork?.title}</DialogTitle>
            <div className="flex items-center gap-2 mt-2">
              <Badge variant={selectedWork?.status === "published" ? "default" : "secondary"}>
                {selectedWork?.status === "published" ? "已发布" : "草稿"}
              </Badge>
              {selectedWork?.cipai && (
                <Badge variant="outline">{selectedWork.cipai}</Badge>
              )}
            </div>
          </DialogHeader>

          <div className="space-y-4">
            {/* 作品内容 */}
            <div className="p-4 bg-secondary/50 rounded-lg">
              <pre className="whitespace-pre-wrap font-serif text-base leading-relaxed">
                {selectedWork?.content}
              </pre>
            </div>

            {/* 统计信息 */}
            <div className="grid grid-cols-3 gap-4">
              <div className="text-center p-3 bg-muted rounded-lg">
                <p className="text-2xl font-bold">{selectedWork?.likeCount}</p>
                <p className="text-sm text-muted-foreground">点赞</p>
              </div>
              <div className="text-center p-3 bg-muted rounded-lg">
                <p className="text-2xl font-bold">{selectedWork?.commentCount}</p>
                <p className="text-sm text-muted-foreground">评论</p>
              </div>
              <div className="text-center p-3 bg-muted rounded-lg">
                <p className="text-2xl font-bold">{selectedWork?.collectCount}</p>
                <p className="text-sm text-muted-foreground">收藏</p>
              </div>
            </div>

            {/* 作者信息 */}
            <div className="flex items-center justify-between text-sm text-muted-foreground">
              <span>作者: {selectedWork?.author.username}</span>
              <span>创建时间: {selectedWork?.createdAt ? new Date(selectedWork.createdAt).toLocaleString('zh-CN') : '-'}</span>
            </div>
          </div>
        </DialogContent>
      </Dialog>

      {/* 删除确认对话框 */}
      <Dialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>确认删除</DialogTitle>
            <DialogDescription>
              确定要删除这个作品吗？删除后将无法恢复。
            </DialogDescription>
          </DialogHeader>

          <DialogFooter>
            <Button variant="outline" onClick={() => setDeleteDialogOpen(false)}>
              取消
            </Button>
            <Button variant="destructive" onClick={confirmDelete}>
              确认删除
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
