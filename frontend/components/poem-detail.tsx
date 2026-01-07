"use client"

import { useState, useEffect } from "react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogTitle, DialogHeader } from "@/components/ui/dialog"
import { Badge } from "@/components/ui/badge"
import { Volume2, BookmarkPlus, Share2, X, BookmarkCheck } from "lucide-react"
import { poemService } from "@/services/poem.service"
import type { Poem } from "@/types/api"

interface PoemDetailProps {
  poem: Poem
  open: boolean
  onOpenChange: (open: boolean) => void
  isLoggedIn: boolean
  requireAuth: (action: () => void) => void
  onCollectionChange?: () => void // 添加收藏变化回调
}

export function PoemDetail({ poem, open, onOpenChange, isLoggedIn, requireAuth, onCollectionChange }: PoemDetailProps) {
  const [isCollected, setIsCollected] = useState(poem.collected || false)
  const [collectLoading, setCollectLoading] = useState(false)

  // 解析 annotations（可能是 JSON 字符串或已解析的数组）
  const parsedAnnotations = (() => {
    if (!poem.annotations) return []

    try {
      // 如果是字符串，尝试解析为 JSON
      if (typeof poem.annotations === 'string') {
        return JSON.parse(poem.annotations)
      }
      // 如果已经是数组，直接返回
      if (Array.isArray(poem.annotations)) {
        return poem.annotations
      }
    } catch (error) {
      console.error('[诗词详情] 解析 annotations 失败:', error)
      return []
    }

    return []
  })()

  // 当 poem 对象变化时，同步更新收藏状态
  useEffect(() => {
    setIsCollected(poem.collected || false)
  }, [poem.collected])

  const handleCollect = async () => {
    requireAuth(async () => {
      try {
        setCollectLoading(true)
        if (isCollected) {
          await poemService.uncollect(poem.id)
          setIsCollected(false)
        } else {
          await poemService.collect(poem.id)
          setIsCollected(true)
        }
        // 通知父组件刷新数据
        onCollectionChange?.()
      } catch (error: any) {
        // 忽略"已经收藏过了"或"未收藏"这类业务错误
        if (error.message?.includes('已经收藏') || error.message?.includes('未收藏')) {
          // 同步状态为实际状态
          setIsCollected(!isCollected)
          return
        }
        console.error('收藏操作失败:', error.message)
      } finally {
        setCollectLoading(false)
      }
    })
  }

  // 处理诗词内容,确保换行符正确显示
  const formatPoemContent = (content: string) => {
    // 如果后端已经返回了带换行符的内容,直接返回
    // 否则,按照标点符号添加换行
    if (content.includes('\n')) {
      return content
    }
    // 按照句号或问号、感叹号分割
    const sentences = content.match(/[^。？！，,.?]+[。？！，,.?]?/g) || []
    return sentences.join('\n')
  }

  const formattedContent = formatPoemContent(poem.content)

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl" showCloseButton={false}>
        <DialogHeader className="relative">
          <button
            onClick={() => onOpenChange(false)}
            className="absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 hover:bg-secondary/50 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2"
          >
            <X className="h-4 w-4" />
            <span className="sr-only">关闭</span>
          </button>
          <DialogTitle className="text-2xl text-center text-balance pr-8">{poem.title}</DialogTitle>
          <p className="text-center text-muted-foreground text-sm mt-1">
            {poem.dynasty} · {poem.author}
          </p>
        </DialogHeader>

        {/* Scrollable content area */}
        <div className="max-h-[70vh] overflow-y-auto p-6 space-y-6 mt-4">
          {/* Original Text */}
          <div className="text-center space-y-4">
            <p className="text-lg leading-loose whitespace-pre-line">{formattedContent}</p>
            <div className="flex gap-2 justify-center flex-wrap">
              <Badge variant="secondary">{poem.category}</Badge>
              {poem.theme && <Badge variant="outline">{poem.theme}</Badge>}
            </div>
          </div>

          {/* Actions */}
          <div className="flex gap-2 justify-center flex-wrap">
            <Button variant="outline" size="sm">
              <Volume2 className="mr-2 h-4 w-4" />
              朗诵
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={handleCollect}
              disabled={collectLoading}
            >
              {isCollected ? (
                <BookmarkCheck className="mr-2 h-4 w-4" />
              ) : (
                <BookmarkPlus className="mr-2 h-4 w-4" />
              )}
              {isCollected ? '已收藏' : '收藏'}
            </Button>
            <Button variant="outline" size="sm">
              <Share2 className="mr-2 h-4 w-4" />
              分享
            </Button>
          </div>

          {/* Translation */}
          {poem.translation && (
            <div className="border-t pt-4">
              <h3 className="font-semibold mb-2">译文</h3>
              <p className="text-sm text-muted-foreground leading-relaxed whitespace-pre-line">
                {poem.translation}
              </p>
            </div>
          )}

          {/* Annotation */}
          {parsedAnnotations && parsedAnnotations.length > 0 && (
            <div className="border-t pt-4">
              <h3 className="font-semibold mb-2">注释</h3>
              <div className="text-sm text-muted-foreground space-y-2">
                {parsedAnnotations.map((annotation, index) => (
                  <p key={index}>
                    <strong>{annotation.word}:</strong>{annotation.meaning}
                  </p>
                ))}
              </div>
            </div>
          )}

          {/* Appreciation */}
          {poem.appreciation && (
            <div className="border-t pt-4 bg-secondary/30 p-4 rounded-lg">
              <h3 className="font-semibold mb-2 flex items-center gap-2">
                <span>📖</span>
                赏析
              </h3>
              <p className="text-sm text-muted-foreground leading-relaxed whitespace-pre-line">
                {poem.appreciation}
              </p>
            </div>
          )}

          {/* Fallback: Show default messages if no translation/annotations */}
          {!poem.translation && (!parsedAnnotations || parsedAnnotations.length === 0) && (
            <div className="border-t pt-4 bg-muted/30 p-4 rounded-lg text-center">
              <p className="text-sm text-muted-foreground">
                暂无译文和注释数据
              </p>
            </div>
          )}
        </div>
      </DialogContent>
    </Dialog>
  )
}
