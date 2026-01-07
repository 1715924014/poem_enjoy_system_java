"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { Badge } from "@/components/ui/badge"
import { X } from "lucide-react"
import { postService } from "@/services/post.service"

interface CreatePostDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onPostCreated: () => void
  isLoggedIn: boolean
}

const POST_TYPES = [
  { value: "discussion", label: "主题讨论" },
  { value: "appreciation", label: "诗词赏析" },
  { value: "creation", label: "原创展示" },
]

export function CreatePostDialog({ open, onOpenChange, onPostCreated, isLoggedIn }: CreatePostDialogProps) {
  const [type, setType] = useState<"discussion" | "appreciation" | "creation">("discussion")
  const [title, setTitle] = useState("")
  const [content, setContent] = useState("")
  const [tags, setTags] = useState("")
  const [loading, setLoading] = useState(false)

  const handleSubmit = async () => {
    if (!isLoggedIn) {
      alert("请先登录")
      return
    }

    if (!title.trim() || !content.trim()) {
      alert("请填写标题和内容")
      return
    }

    setLoading(true)
    try {
      await postService.create({
        type,
        title: title.trim(),
        content: content.trim(),
        tags: tags.trim() ? tags.split(",").map(t => t.trim()).filter(t => t) : [],
        isPublic: true,
      })

      // Reset form
      setTitle("")
      setContent("")
      setTags("")
      setType("discussion")

      // Close dialog and refresh list
      onOpenChange(false)
      onPostCreated()
    } catch (error: any) {
      console.error("发布失败:", error.message)
      alert("发布失败: " + error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <button
            onClick={() => onOpenChange(false)}
            className="absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 hover:bg-secondary/50"
          >
            <X className="h-4 w-4" />
            <span className="sr-only">关闭</span>
          </button>
          <DialogTitle>发布新帖</DialogTitle>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Post Type Selection */}
          <div className="space-y-2">
            <label className="text-sm font-medium">帖子类型</label>
            <div className="flex gap-2">
              {POST_TYPES.map((postType) => (
                <Badge
                  key={postType.value}
                  variant={type === postType.value ? "default" : "outline"}
                  className="cursor-pointer px-3 py-1"
                  onClick={() => setType(postType.value as any)}
                >
                  {postType.label}
                </Badge>
              ))}
            </div>
          </div>

          {/* Title */}
          <div className="space-y-2">
            <label className="text-sm font-medium">标题</label>
            <Input
              id="post-title"
              name="title"
              type="text"
              placeholder="请输入帖子标题..."
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              maxLength={100}
            />
          </div>

          {/* Content */}
          <div className="space-y-2">
            <label className="text-sm font-medium">内容</label>
            <Textarea
              id="post-content"
              name="content"
              placeholder="分享你的诗词见解..."
              value={content}
              onChange={(e) => setContent(e.target.value)}
              rows={10}
              className="resize-none"
            />
          </div>

          {/* Tags */}
          <div className="space-y-2">
            <label className="text-sm font-medium">标签（可选，用逗号分隔）</label>
            <Input
              id="post-tags"
              name="tags"
              type="text"
              placeholder="例如：唐诗,李白,思乡"
              value={tags}
              onChange={(e) => setTags(e.target.value)}
            />
          </div>
        </div>

        {/* Actions */}
        <div className="flex gap-2 justify-end">
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={loading}>
            取消
          </Button>
          <Button onClick={handleSubmit} disabled={!title.trim() || !content.trim() || loading}>
            {loading ? "发布中..." : "发布"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  )
}
