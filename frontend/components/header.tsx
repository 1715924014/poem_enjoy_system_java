"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { Search, User, LogOut } from "lucide-react"
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from "@/components/ui/dropdown-menu"
import { Input } from "@/components/ui/input"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog"

interface HeaderProps {
  isLoggedIn: boolean
  user: { name: string; avatar: string } | null
  onLogout: () => void
  onLoginClick: () => void
  onSearchPoem?: (query: string) => void
  onSearchPost?: (query: string) => void
}

export function Header({ isLoggedIn, user, onLogout, onLoginClick, onSearchPoem, onSearchPost }: HeaderProps) {
  const [showSearch, setShowSearch] = useState(false)
  const [searchQuery, setSearchQuery] = useState("")
  const [searchType, setSearchType] = useState<"poem" | "post">("poem")

  const handleSearch = () => {
    if (!searchQuery.trim()) return

    if (searchType === "poem" && onSearchPoem) {
      onSearchPoem(searchQuery)
    } else if (searchType === "post" && onSearchPost) {
      onSearchPost(searchQuery)
    }

    setShowSearch(false)
    setSearchQuery("")
  }

  return (
    <>
      <header className="sticky top-0 z-50 border-b border-border/40 bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
        <div className="container mx-auto px-4 h-16 flex items-center justify-between">
          <div className="flex items-center gap-8">
            <h1 className="text-2xl font-bold tracking-wide text-primary">雅韵诗社</h1>
            <p className="hidden md:block text-sm text-muted-foreground">以文会友 · 品读经典</p>
          </div>

          <div className="flex items-center gap-4">
            <Button variant="ghost" size="icon" className="rounded-full" onClick={() => setShowSearch(true)}>
              <Search className="h-5 w-5" />
            </Button>

            {isLoggedIn && user ? (
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" size="icon" className="rounded-full">
                    <User className="h-5 w-5" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end" className="w-48">
                  <DropdownMenuItem className="font-medium">{user.name}</DropdownMenuItem>
                  <DropdownMenuItem onClick={onLogout}>
                    <LogOut className="mr-2 h-4 w-4" />
                    退出登录
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            ) : (
              <Button variant="outline" size="sm" onClick={onLoginClick} className="text-sm bg-transparent">
                登录
              </Button>
            )}
          </div>
        </div>
      </header>

      <Dialog open={showSearch} onOpenChange={setShowSearch}>
        <DialogContent className="sm:max-w-xl">
          <DialogHeader>
            <DialogTitle>全局搜索</DialogTitle>
          </DialogHeader>
          <div className="space-y-4">
            <div className="flex gap-2 mb-2">
              <Button
                variant={searchType === "poem" ? "default" : "outline"}
                size="sm"
                onClick={() => setSearchType("poem")}
              >
                搜索诗词
              </Button>
              <Button
                variant={searchType === "post" ? "default" : "outline"}
                size="sm"
                onClick={() => setSearchType("post")}
              >
                搜索帖子
              </Button>
            </div>
            <div className="relative">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
              <Input
                placeholder={searchType === "poem" ? "搜索诗词、作者..." : "搜索帖子、话题..."}
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                onKeyDown={(e) => e.key === "Enter" && handleSearch()}
                className="pl-10"
                autoFocus
              />
            </div>
            <div className="flex justify-end gap-2">
              <Button variant="outline" onClick={() => setShowSearch(false)}>
                取消
              </Button>
              <Button onClick={handleSearch} disabled={!searchQuery.trim()}>
                搜索
              </Button>
            </div>
            {/* Search suggestions */}
            <div className="border-t pt-4">
              <p className="text-sm text-muted-foreground mb-2">热门搜索</p>
              <div className="flex flex-wrap gap-2">
                {searchType === "poem"
                  ? ["李白", "静夜思", "思乡诗", "唐诗三百首"].map((keyword) => (
                      <Button
                        key={keyword}
                        variant="secondary"
                        size="sm"
                        onClick={() => {
                          setSearchQuery(keyword)
                        }}
                      >
                        {keyword}
                      </Button>
                    ))
                  : ["格律探讨", "飞花令", "诗词赏析", "创作交流"].map((keyword) => (
                      <Button
                        key={keyword}
                        variant="secondary"
                        size="sm"
                        onClick={() => {
                          setSearchQuery(keyword)
                        }}
                      >
                        {keyword}
                      </Button>
                    ))}
              </div>
            </div>
          </div>
        </DialogContent>
      </Dialog>
    </>
  )
}
