"use client"

import { useState, useEffect } from "react"
import { useRouter, useSearchParams } from "next/navigation"
import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { Badge } from "@/components/ui/badge"
import { ArrowLeft, Settings, User as UserIcon, Bell, Lock, Palette, HelpCircle, CheckCircle, AlertCircle } from "lucide-react"
import { userService } from "@/services/user.service"
import { authService } from "@/services/auth.service"
import type { UpdateUserRequest } from "@/types/api"

export default function SettingsPage() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const from = searchParams.get("from")

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [saveStatus, setSaveStatus] = useState<{ type: 'success' | 'error' | null, message: string }>({ type: null, message: '' })
  const [userInfo, setUserInfo] = useState({
    username: "",  // 后端使用username作为昵称
    bio: "",
    gender: 0 as number,  // 0-未知 1-男 2-女
    location: "",
    avatar: ""
  })

  // 加载用户信息
  useEffect(() => {
    const loadUserInfo = async () => {
      setLoading(true)
      try {
        const user = await userService.getMe()
        console.log('[设置页面] 用户信息:', user)
        setUserInfo({
          username: user.nickname || user.username || "",
          bio: user.bio || "",
          gender: user.gender || 0,
          location: user.location || "",
          avatar: user.avatar || ""
        })
      } catch (error: any) {
        console.error("加载用户信息失败:", error.message)
      } finally {
        setLoading(false)
      }
    }
    loadUserInfo()
  }, [])

  // 处理返回按钮点击
  const handleBack = () => {
    if (from === "profile") {
      router.replace("/#profile")
    } else {
      router.back()
    }
  }

  // 保存用户信息
  const handleSave = async () => {
    setSaving(true)
    setSaveStatus({ type: null, message: '' })
    try {
      const updateData: UpdateUserRequest = {}

      // 只添加有值的字段（注意：gender 可以为 0，所以需要显式检查）
      if (userInfo.username) updateData.username = userInfo.username
      if (userInfo.bio) updateData.bio = userInfo.bio
      if (userInfo.gender !== undefined) updateData.gender = userInfo.gender
      if (userInfo.location) updateData.location = userInfo.location
      if (userInfo.avatar) updateData.avatar = userInfo.avatar

      console.log('[设置页面] 保存数据:', updateData)

      await userService.updateMe(updateData)
      setSaveStatus({ type: 'success', message: '保存成功' })

      // 2秒后自动返回
      setTimeout(() => {
        handleBack()
      }, 1500)
    } catch (error: any) {
      console.error("保存失败:", error.message)
      setSaveStatus({ type: 'error', message: '保存失败: ' + error.message })
    } finally {
      setSaving(false)
    }
  }

  // 退出登录
  const handleLogout = async () => {
    if (!confirm("确定要退出登录吗？")) {
      return
    }

    try {
      await authService.logout()
      window.location.reload()
    } catch (error: any) {
      console.error("退出登录失败:", error.message)
    }
  }

  const settingsSections = [
    {
      title: "账号设置",
      icon: UserIcon,
      items: [
        { key: "username", label: "昵称", type: "text", placeholder: "请输入昵称" },
        { key: "bio", label: "个人简介", type: "textarea", placeholder: "介绍一下自己..." },
        { key: "avatar", label: "头像URL", type: "text", placeholder: "请输入头像链接" },
      ]
    },
    {
      title: "隐私设置",
      icon: Lock,
      items: [
        { key: "gender", label: "性别", type: "select", options: [0, 1, 2], optionLabels: ["未设置", "男", "女"] },
        { key: "location", label: "地理位置", type: "text", placeholder: "请输入地理位置" },
      ]
    }
  ]

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-purple-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 relative">
      {/* 全屏浮层提示 */}
      {saveStatus.type && (
        <div className="fixed inset-0 z-50 flex items-center justify-center animate-in fade-in duration-300">
          {/* 背景遮罩 */}
          <div className="absolute inset-0 bg-black/50 backdrop-blur-sm"></div>

          {/* 提示卡片 */}
          <div
            className={`relative z-10 mx-4 p-8 rounded-2xl shadow-2xl flex flex-col items-center gap-4 animate-in zoom-in-95 duration-300 max-w-sm w-full ${
              saveStatus.type === 'success'
                ? 'bg-white dark:bg-gray-800'
                : 'bg-white dark:bg-gray-800'
            }`}
          >
            {/* 图标 */}
            <div
              className={`w-16 h-16 rounded-full flex items-center justify-center ${
                saveStatus.type === 'success'
                  ? 'bg-green-100 dark:bg-green-900/30'
                  : 'bg-red-100 dark:bg-red-900/30'
              }`}
            >
              {saveStatus.type === 'success' ? (
                <CheckCircle className="h-10 w-10 text-green-600 dark:text-green-400" />
              ) : (
                <AlertCircle className="h-10 w-10 text-red-600 dark:text-red-400" />
              )}
            </div>

            {/* 文字 */}
            <div className="text-center">
              <h3
                className={`text-xl font-bold mb-2 ${
                  saveStatus.type === 'success'
                    ? 'text-green-900 dark:text-green-100'
                    : 'text-red-900 dark:text-red-100'
                }`}
              >
                {saveStatus.type === 'success' ? '保存成功' : '保存失败'}
              </h3>
              <p className="text-gray-600 dark:text-gray-400">{saveStatus.message}</p>
            </div>

            {/* 进度条（仅成功时显示） */}
            {saveStatus.type === 'success' && (
              <div className="w-full h-1 bg-gray-200 dark:bg-gray-700 rounded-full overflow-hidden">
                <div className="h-full bg-green-500 dark:bg-green-400 animate-[width_1.5s_ease-out_forwards]" style={{ width: '100%' }}></div>
              </div>
            )}
          </div>
        </div>
      )}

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
              <Settings className="h-6 w-6 text-blue-600" />
              <h1 className="text-2xl font-bold">设置</h1>
            </div>
          </div>
        </div>
      </div>

      {/* 内容区域 */}
      <div className="container mx-auto px-4 py-8 max-w-3xl">

        {loading ? (
          <div className="text-center py-12">
            <div className="animate-pulse text-gray-400">加载中...</div>
          </div>
        ) : (
          <div className="space-y-6">
            {settingsSections.map((section) => {
              const Icon = section.icon
              return (
                <Card key={section.title} className="p-6">
                  <div className="flex items-center gap-2 mb-6">
                    <Icon className="h-5 w-5 text-muted-foreground" />
                    <h2 className="text-xl font-semibold">{section.title}</h2>
                  </div>

                  <div className="space-y-4">
                    {section.items.map((item) => (
                      <div key={item.key} className="space-y-2">
                        <label className="text-sm font-medium">{item.label}</label>

                        {item.type === "textarea" ? (
                          <Textarea
                            value={userInfo[item.key as keyof typeof userInfo] as string}
                            onChange={(e) => setUserInfo({ ...userInfo, [item.key]: e.target.value })}
                            placeholder={item.placeholder}
                            rows={3}
                          />
                        ) : item.type === "select" ? (
                          <div className="flex gap-2">
                            {(item.optionLabels || item.options).map((optionLabel, index) => (
                              <Badge
                                key={index}
                                variant={userInfo[item.key as keyof typeof userInfo] === item.options[index] ? "default" : "outline"}
                                className="cursor-pointer px-3 py-1"
                                onClick={() => setUserInfo({ ...userInfo, [item.key]: item.options[index] })}
                              >
                                {optionLabel}
                              </Badge>
                            ))}
                          </div>
                        ) : (
                          <Input
                            type={item.type}
                            value={userInfo[item.key as keyof typeof userInfo] as string}
                            onChange={(e) => setUserInfo({ ...userInfo, [item.key]: e.target.value })}
                            placeholder={item.placeholder}
                          />
                        )}
                      </div>
                    ))}
                  </div>
                </Card>
              )
            })}

            {/* 操作按钮 */}
            <div className="flex gap-4">
              <Button
                onClick={handleSave}
                disabled={saving}
                className="flex-1"
              >
                {saving ? "保存中..." : "保存更改"}
              </Button>

              <Button
                variant="outline"
                onClick={handleLogout}
                className="border-red-300 text-red-600 hover:bg-red-50 hover:border-red-400"
              >
                退出登录
              </Button>
            </div>

            {/* 其他设置 */}
            <Card className="p-6">
              <h3 className="text-lg font-semibold mb-4">其他设置</h3>
              <div className="space-y-3">
                <Button variant="ghost" className="w-full justify-start" disabled>
                  <Bell className="h-4 w-4 mr-2" />
                  通知设置（开发中）
                </Button>
                <Button variant="ghost" className="w-full justify-start" disabled>
                  <Palette className="h-4 w-4 mr-2" />
                  主题设置（开发中）
                </Button>
                <Button variant="ghost" className="w-full justify-start" disabled>
                  <HelpCircle className="h-4 w-4 mr-2" />
                  帮助与反馈（开发中）
                </Button>
              </div>
            </Card>
          </div>
        )}
      </div>
    </div>
  )
}
