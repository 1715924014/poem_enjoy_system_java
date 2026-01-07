"use client"

import { useState, useEffect, useMemo } from "react"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Card } from "@/components/ui/card"
import { Badge } from "@/components/ui/badge"
import { Search, ChevronRight, Volume2 } from "lucide-react"
import { PoemDetail } from "@/components/poem-detail"
import { poemService } from "@/services/poem.service"
import { searchService } from "@/services/search.service"
import type { Poem } from "@/types/api"

const CATEGORIES = ["全部", "唐诗", "宋词", "元曲", "古文"]
const THEMES = ["全部", "写景", "抒情", "思乡", "离别", "哲理"]

interface LibraryProps {
  searchQuery?: string
  onSearchComplete?: () => void
  isLoggedIn?: boolean
  requireAuth?: (action: () => void) => void
}

export function Library({
  searchQuery: externalSearchQuery,
  onSearchComplete,
  isLoggedIn = false,
  requireAuth = (action) => action()
}: LibraryProps = {}) {
  const [selectedCategory, setSelectedCategory] = useState("全部")
  const [selectedTheme, setSelectedTheme] = useState("全部")
  const [searchQuery, setSearchQuery] = useState("")
  const [selectedPoem, setSelectedPoem] = useState<Poem | null>(null)
  const [poems, setPoems] = useState<Poem[]>([])
  const [dailyPoem, setDailyPoem] = useState<Poem | null>(null)
  const [loading, setLoading] = useState(false)
  const [detailLoading, setDetailLoading] = useState(false)
  const [page, setPage] = useState(1)
  const [total, setTotal] = useState(0)
  const pageSize = 20

  // 加载诗词详情
  const loadPoemDetail = async (poemId: number) => {
    setDetailLoading(true)
    try {
      const detail = await poemService.getDetail(poemId)
      setSelectedPoem(detail)
    } catch (error: any) {
      console.error("加载诗词详情失败:", error.message)
    } finally {
      setDetailLoading(false)
    }
  }

  // 加载诗词列表
  const loadPoems = async (pageNum: number = 1) => {
    setLoading(true)
    try {
      const dynasty = selectedCategory !== "全部" ? selectedCategory.replace("诗", "").replace("词", "") : undefined
      const response = await poemService.getList({
        page: pageNum,
        pageSize,
        dynasty,
        title: searchQuery || undefined,
      })
      setPoems(pageNum === 1 ? response.records : [...poems, ...response.records])
      setTotal(response.total)
      setPage(pageNum)
    } catch (error: any) {
      console.error("加载诗词失败:", error.message)
    } finally {
      setLoading(false)
    }
  }

  // 搜索诗词
  const searchPoems = async () => {
    if (!searchQuery.trim()) {
      loadPoems(1)
      return
    }

    setLoading(true)
    try {
      const response = await searchService.searchPoems(searchQuery, 1, pageSize)
      setPoems(response.records)
      setTotal(response.total)
      setPage(1)
    } catch (error: any) {
      console.error("搜索诗词失败:", error.message)
    } finally {
      setLoading(false)
    }
  }

  // 加载每日一诗
  useEffect(() => {
    const loadDailyPoem = async () => {
      try {
        const poem = await poemService.getDaily()
        setDailyPoem(poem)
      } catch (error: any) {
        console.error("加载每日一诗失败:", error.message)
      }
    }
    loadDailyPoem()
  }, [])

  // 初始加载
  useEffect(() => {
    loadPoems(1)
  }, [selectedCategory])

  // 外部搜索查询
  useEffect(() => {
    if (externalSearchQuery) {
      setSearchQuery(externalSearchQuery)
      onSearchComplete?.()
    }
  }, [externalSearchQuery, onSearchComplete])

  // 搜索查询变化
  useEffect(() => {
    const timer = setTimeout(() => {
      if (searchQuery.trim()) {
        searchPoems()
      } else {
        loadPoems(1)
      }
    }, 500)

    return () => clearTimeout(timer)
  }, [searchQuery])

  const isSearching = searchQuery.trim().length > 0

  return (
    <div className="container mx-auto px-4 py-6 max-w-4xl">
      {!isSearching && dailyPoem && (
        <Card className="p-6 mb-6 bg-gradient-to-br from-secondary/50 to-background border-border/50">
          <div className="text-center space-y-4">
            <Badge variant="secondary" className="mb-2">
              每日一诗
            </Badge>
            <h2 className="text-2xl font-bold text-balance">{dailyPoem.title}</h2>
            <p className="text-sm text-muted-foreground">
              {dailyPoem.dynasty} · {dailyPoem.author}
            </p>
            <p className="text-lg leading-relaxed whitespace-pre-line text-pretty">{dailyPoem.content}</p>
            <Button variant="outline" size="sm">
              <Volume2 className="mr-2 h-4 w-4" />
              朗诵
            </Button>
          </div>
        </Card>
      )}

      {/* Search */}
      <div className="relative mb-6">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
        <Input
          id="library-search"
          name="search"
          type="search"
          placeholder="搜索诗词、作者..."
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          className="pl-10"
        />
      </div>

      {isSearching && (
        <div className="mb-4 text-sm text-muted-foreground">
          找到 <span className="font-medium text-foreground">{total}</span> 首相关诗词
        </div>
      )}

      {/* Filters */}
      <div className="space-y-3 mb-6">
        <div className="flex gap-2 overflow-x-auto pb-2">
          {CATEGORIES.map((cat) => (
            <Button
              key={cat}
              variant={selectedCategory === cat ? "default" : "outline"}
              size="sm"
              onClick={() => setSelectedCategory(cat)}
              className="whitespace-nowrap"
            >
              {cat}
            </Button>
          ))}
        </div>
      </div>

      {loading && poems.length === 0 ? (
        <div className="text-center py-12 text-muted-foreground">
          <p>加载中...</p>
        </div>
      ) : (
        <>
          <div className="space-y-3">
            {poems.length > 0 ? (
              poems.map((poem) => (
                <Card
                  key={poem.id}
                  className="p-4 cursor-pointer hover:bg-secondary/50 transition-colors"
                  onClick={() => loadPoemDetail(poem.id)}
                >
                  <div className="flex items-center justify-between">
                    <div className="flex-1">
                      <div className="flex items-center gap-2 mb-2">
                        <h3 className="font-semibold">{poem.title}</h3>
                        <Badge variant="outline" className="text-xs">
                          {poem.category}
                        </Badge>
                      </div>
                      <p className="text-sm text-muted-foreground">
                        {poem.dynasty} · {poem.author}
                      </p>
                      <p className="text-sm mt-2 line-clamp-2 text-pretty">{poem.content}</p>
                    </div>
                    <ChevronRight className="h-5 w-5 text-muted-foreground flex-shrink-0 ml-4" />
                  </div>
                </Card>
              ))
            ) : (
              <div className="text-center py-12 text-muted-foreground">
                <p>未找到相关诗词</p>
                <p className="text-sm mt-2">试试其他关键词或筛选条件</p>
              </div>
            )}
          </div>

          {/* Load More */}
          {!isSearching && poems.length < total && (
            <div className="mt-6 text-center">
              <Button
                variant="outline"
                onClick={() => loadPoems(page + 1)}
                disabled={loading}
              >
                {loading ? "加载中..." : "加载更多"}
              </Button>
            </div>
          )}
        </>
      )}

      {/* Poem Detail Dialog */}
      {selectedPoem && (
        <PoemDetail
          poem={selectedPoem}
          open={!!selectedPoem}
          onOpenChange={(open) => !open && setSelectedPoem(null)}
          isLoggedIn={isLoggedIn}
          requireAuth={requireAuth}
        />
      )}

      {/* Loading state for detail */}
      {detailLoading && (
        <div className="fixed inset-0 bg-background/80 flex items-center justify-center z-50">
          <div className="text-center">
            <p className="text-muted-foreground">加载诗词详情中...</p>
          </div>
        </div>
      )}
    </div>
  )
}
