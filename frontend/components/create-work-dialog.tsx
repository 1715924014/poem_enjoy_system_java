"use client"

import { useState, useEffect } from "react"
import { Button } from "@/components/ui/button"
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { Badge } from "@/components/ui/badge"
import { X } from "lucide-react"
import { workService } from "@/services/work.service"
import type { Work, CreateWorkRequest } from "@/types/api"

interface CreateWorkDialogProps {
  work?: Work // 如果提供，则为编辑模式
  open: boolean
  onOpenChange: (open: boolean) => void
  onWorkCreated: () => void
}

const STATUSES = [
  { value: "draft", label: "草稿" },
  { value: "published", label: "发布" },
]

export function CreateWorkDialog({
  work,
  open,
  onOpenChange,
  onWorkCreated,
}: CreateWorkDialogProps) {
  const isEdit = !!work
  const [title, setTitle] = useState("")
  const [content, setContent] = useState("")
  const [cipai, setCipai] = useState("")
  const [status, setStatus] = useState<"draft" | "published">("draft")
  const [loading, setLoading] = useState(false)

  // 重置表单当 work 改变时
  useEffect(() => {
    if (work) {
      setTitle(work.title || "")
      setContent(work.content || "")
      setCipai(work.cipai || "")
      setStatus(work.status || "draft")
    } else {
      setTitle("")
      setContent("")
      setCipai("")
      setStatus("draft")
    }
  }, [work, open])

  const handleSubmit = async () => {
    if (!title.trim() || !content.trim()) {
      alert("请填写标题和内容")
      return
    }

    setLoading(true)
    try {
      const data: CreateWorkRequest = {
        title: title.trim(),
        content: content.trim(),
        cipai: cipai.trim() || undefined,
        status,
      }

      if (isEdit && work) {
        // 更新作品
        await workService.update(work.id, data)
      } else {
        // 创建作品
        await workService.create(data)
      }

      // 重置表单
      setTitle("")
      setContent("")
      setCipai("")
      setStatus("draft")

      // 关闭对话框并刷新列表
      onOpenChange(false)
      onWorkCreated()
    } catch (error: any) {
      console.error("操作失败:", error.message)
      alert("操作失败: " + error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <button
            onClick={() => onOpenChange(false)}
            className="absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 hover:bg-secondary/50"
          >
            <X className="h-4 w-4" />
            <span className="sr-only">关闭</span>
          </button>
          <DialogTitle>{isEdit ? "编辑作品" : "创作作品"}</DialogTitle>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Title */}
          <div className="space-y-2">
            <label className="text-sm font-medium">标题</label>
            <Input
              id="work-title"
              name="title"
              type="text"
              placeholder="请输入作品标题..."
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              maxLength={100}
            />
          </div>

          {/* Cipai (词牌名) */}
          <div className="space-y-2">
            <label className="text-sm font-medium">词牌名（可选）</label>
            <Input
              id="work-cipai"
              name="cipai"
              type="text"
              placeholder="例如：水调歌头、念奴娇"
              value={cipai}
              onChange={(e) => setCipai(e.target.value)}
            />
          </div>

          {/* Content */}
          <div className="space-y-2">
            <label className="text-sm font-medium">正文</label>
            <Textarea
              id="work-content"
              name="content"
              placeholder="请输入诗词内容..."
              value={content}
              onChange={(e) => setContent(e.target.value)}
              rows={15}
              className="resize-none whitespace-pre-wrap font-serif"
            />
          </div>

          {/* Status */}
          <div className="space-y-2">
            <label className="text-sm font-medium">状态</label>
            <div className="flex gap-2">
              {STATUSES.map((statusOption) => (
                <Badge
                  key={statusOption.value}
                  variant={status === statusOption.value ? "default" : "outline"}
                  className="cursor-pointer px-3 py-1"
                  onClick={() =>
                    setStatus(statusOption.value as "draft" | "published")
                  }
                >
                  {statusOption.label}
                </Badge>
              ))}
            </div>
            <p className="text-xs text-gray-500">
              {status === "draft"
                ? "草稿状态仅自己可见，发布后其他人可以看到"
                : "发布后所有人可见"}
            </p>
          </div>
        </div>

        {/* Actions */}
        <div className="flex gap-2 justify-end">
          <Button
            variant="outline"
            onClick={() => onOpenChange(false)}
            disabled={loading}
          >
            取消
          </Button>
          <Button
            onClick={handleSubmit}
            disabled={!title.trim() || !content.trim() || loading}
          >
            {loading ? "保存中..." : isEdit ? "保存" : "创作"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  )
}
