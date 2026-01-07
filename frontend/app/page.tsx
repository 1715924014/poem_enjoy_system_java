"use client"

import { useState, useEffect } from "react"
import { Library } from "@/components/library"
import { Forum } from "@/components/forum"
import { Creation } from "@/components/creation"
import { Profile } from "@/components/profile"
import { Header } from "@/components/header"
import { Navigation } from "@/components/navigation"
import { LoginDialog } from "@/components/login-dialog"
import { authService } from "@/services/auth.service"

export default function Home() {
  const [activeTab, setActiveTab] = useState<"library" | "forum" | "creation" | "profile">("library")
  const [isLoggedIn, setIsLoggedIn] = useState(false)
  const [showLoginDialog, setShowLoginDialog] = useState(false)
  const [user, setUser] = useState<{ userId: number; name: string; avatar: string } | null>(null)
  const [librarySearchQuery, setLibrarySearchQuery] = useState("")
  const [forumSearchQuery, setForumSearchQuery] = useState("")
  const [forumFilter, setForumFilter] = useState<string>("") // 论坛过滤参数（如 my-posts）

  // 在组件挂载时恢复登录状态和检测 hash
  useEffect(() => {
    // 恢复登录状态
    const currentUser = authService.getCurrentUser()
    if (currentUser && authService.isAuthenticated()) {
      console.log('[主页] 恢复登录状态:', currentUser)
      setUser({
        userId: currentUser.userId || currentUser.id || 0,
        name: currentUser.nickname || currentUser.username || "",
        avatar: currentUser.avatar || "/placeholder.svg"
      })
      setIsLoggedIn(true)
    }

    // 检测 URL hash 并切换到对应标签页的函数
    const handleHashChange = () => {
      const fullHash = window.location.hash // 保留完整的 hash（包括参数）
      const hash = fullHash.split("?")[0].replace("#", "")

      console.log('[主页] hash 变化:', fullHash)

      if (hash === "profile") {
        console.log('[主页] 检测到 #profile hash，切换到个人中心标签页')
        setActiveTab("profile")
        // 清除 hash
        window.history.replaceState(null, "", window.location.pathname)
      } else if (hash === "forum") {
        console.log('[主页] 检测到 #forum hash，切换到论坛标签页')
        setActiveTab("forum")
        // 解析过滤参数
        const urlParams = new URLSearchParams(fullHash.split("?")[1] || "")
        const filter = urlParams.get("filter")
        if (filter) {
          console.log('[主页] 设置论坛过滤参数:', filter)
          setForumFilter(filter)
        }
        // 清除 hash
        window.history.replaceState(null, "", window.location.pathname)
      } else if (hash === "library") {
        console.log('[主页] 检测到 #library hash，切换到诗词库标签页')
        setActiveTab("library")
        // 清除 hash
        window.history.replaceState(null, "", window.location.pathname)
      }
    }

    // 初始检测
    handleHashChange()

    // 监听 hash 变化
    window.addEventListener('hashchange', handleHashChange)

    // 监听自定义事件：切换到论坛标签页
    const handleSwitchToForum = (event: any) => {
      console.log('[主页] 收到切换到论坛事件:', event.detail)
      setActiveTab("forum")
      if (event.detail.filter) {
        console.log('[主页] 设置论坛过滤参数:', event.detail.filter)
        setForumFilter(event.detail.filter)
      }
    }
    window.addEventListener('switch-to-forum', handleSwitchToForum)

    // 监听清除论坛过滤器事件
    const handleClearForumFilter = () => {
      console.log('[主页] 清除论坛过滤参数')
      setForumFilter("")
    }
    window.addEventListener('clear-forum-filter', handleClearForumFilter)

    // 清理监听器
    return () => {
      window.removeEventListener('hashchange', handleHashChange)
      window.removeEventListener('switch-to-forum', handleSwitchToForum)
      window.removeEventListener('clear-forum-filter', handleClearForumFilter)
    }
  }, [])

  const handleLogin = (user: { userId: number; name: string; avatar: string }) => {
    console.log('handleLogin called with user:', user)
    setUser(user)
    setIsLoggedIn(true)
    setShowLoginDialog(false)
  }

  const handleLogout = () => {
    setIsLoggedIn(false)
    setUser(null)
  }

  const requireAuth = (action: () => void) => {
    if (!isLoggedIn) {
      setShowLoginDialog(true)
      return
    }
    action()
  }

  const handleSearchPoem = (query: string) => {
    setActiveTab("library")
    setLibrarySearchQuery(query)
  }

  const handleSearchPost = (query: string) => {
    setActiveTab("forum")
    setForumSearchQuery(query)
  }

  return (
    <div className="min-h-screen flex flex-col bg-background">
      <Header
        isLoggedIn={isLoggedIn}
        user={user}
        onLogout={handleLogout}
        onLoginClick={() => setShowLoginDialog(true)}
        onSearchPoem={handleSearchPoem}
        onSearchPost={handleSearchPost}
      />

      <Navigation activeTab={activeTab} onTabChange={setActiveTab} />

      <main className="flex-1 pb-20 md:pb-0 md:pt-14">
        {activeTab === "library" && (
          <Library
            searchQuery={librarySearchQuery}
            onSearchComplete={() => setLibrarySearchQuery("")}
            isLoggedIn={isLoggedIn}
            requireAuth={requireAuth}
          />
        )}
        {activeTab === "forum" && (
          <Forum
            isLoggedIn={isLoggedIn}
            requireAuth={requireAuth}
            searchQuery={forumSearchQuery}
            onSearchComplete={() => setForumSearchQuery("")}
            currentUserId={user?.userId}
            filter={forumFilter}
          />
        )}
        {activeTab === "creation" && <Creation isLoggedIn={isLoggedIn} requireAuth={requireAuth} />}
        {activeTab === "profile" && (
          <Profile isLoggedIn={isLoggedIn} user={user} onLoginClick={() => setShowLoginDialog(true)} />
        )}
      </main>

      <LoginDialog
        open={showLoginDialog}
        onOpenChange={setShowLoginDialog}
        onLoginSuccess={handleLogin}
      />
    </div>
  )
}
