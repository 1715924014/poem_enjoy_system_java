"use client"

import { BookOpen, MessageCircle, PenTool, UserCircle } from "lucide-react"
import { cn } from "@/lib/utils"

interface NavigationProps {
  activeTab: "library" | "forum" | "creation" | "profile"
  onTabChange: (tab: "library" | "forum" | "creation" | "profile") => void
}

export function Navigation({ activeTab, onTabChange }: NavigationProps) {
  const tabs = [
    { id: "library" as const, label: "藏经阁", icon: BookOpen },
    { id: "forum" as const, label: "兰亭", icon: MessageCircle },
    { id: "creation" as const, label: "笔架山", icon: PenTool },
    { id: "profile" as const, label: "我的", icon: UserCircle },
  ]

  return (
    <>
      <nav className="hidden md:block fixed top-16 left-0 right-0 h-14 border-b border-border/40 bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 z-40">
        <div className="flex items-center justify-center gap-1 h-full max-w-screen-xl mx-auto px-4">
          {tabs.map((tab) => {
            const Icon = tab.icon
            const isActive = activeTab === tab.id
            return (
              <button
                key={tab.id}
                onClick={() => onTabChange(tab.id)}
                className={cn(
                  "flex items-center gap-2 px-6 py-2 rounded-lg transition-colors",
                  isActive
                    ? "bg-primary/10 text-primary font-medium"
                    : "text-muted-foreground hover:bg-accent hover:text-accent-foreground",
                )}
              >
                <Icon className="h-4 w-4" />
                <span>{tab.label}</span>
              </button>
            )
          })}
        </div>
      </nav>

      <nav className="fixed bottom-0 left-0 right-0 z-50 border-t border-border/40 bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 md:hidden">
        <div className="flex items-center justify-around h-16">
          {tabs.map((tab) => {
            const Icon = tab.icon
            const isActive = activeTab === tab.id
            return (
              <button
                key={tab.id}
                onClick={() => onTabChange(tab.id)}
                className={cn(
                  "flex flex-col items-center justify-center gap-1 flex-1 h-full transition-colors",
                  isActive ? "text-primary" : "text-muted-foreground",
                )}
              >
                <Icon className="h-5 w-5" />
                <span className="text-xs">{tab.label}</span>
              </button>
            )
          })}
        </div>
      </nav>
    </>
  )
}
