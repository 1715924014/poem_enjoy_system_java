"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Smartphone, MessageCircle } from "lucide-react"
import { authService } from "@/services/auth.service"
import { userService } from "@/services/user.service"
import type { User } from "@/types/api"

interface LoginDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onLoginSuccess: (user: { userId: number; name: string; avatar: string }) => void
}

export function LoginDialog({ open, onOpenChange, onLoginSuccess }: LoginDialogProps) {
  const [loginMethod, setLoginMethod] = useState<"wechat" | "phone" | null>(null)
  const [phone, setPhone] = useState("")
  const [code, setCode] = useState("")
  const [loading, setLoading] = useState(false)
  const [sendingCode, setSendingCode] = useState(false)
  const [countdown, setCountdown] = useState(0)
  const [error, setError] = useState("")

  // 发送验证码
  const handleSendCode = async () => {
    if (!phone || phone.length !== 11) {
      setError("请输入正确的手机号")
      return
    }

    setSendingCode(true)
    setError("")

    try {
      await authService.sendSms({ phone, type: "login" })

      // 开始倒计时
      setCountdown(60)
      const timer = setInterval(() => {
        setCountdown((prev) => {
          if (prev <= 1) {
            clearInterval(timer)
            return 0
          }
          return prev - 1
        })
      }, 1000)
    } catch (err: any) {
      setError(err.message || "发送验证码失败")
    } finally {
      setSendingCode(false)
    }
  }

  // 手机号登录
  const handlePhoneLogin = async () => {
    if (!phone || phone.length !== 11) {
      setError("请输入正确的手机号")
      return
    }

    if (!code || code.length !== 6) {
      setError("请输入6位验证码")
      return
    }

    setLoading(true)
    setError("")

    try {
      // 登录
      const loginData = await authService.login({ phone, code })

      // 获取用户详细信息
      const user = await userService.getMe()

      console.log('Login success, user from getMe():', user)
      console.log('User userId:', user.userId, 'Type:', typeof user.userId)

      onLoginSuccess({
        userId: user.userId,
        name: user.nickname || user.username,
        avatar: user.avatar || "/diverse-avatars.png",
      })

      onOpenChange(false)

      // 重置表单
      setPhone("")
      setCode("")
      setLoginMethod(null)
    } catch (err: any) {
      setError(err.message || "登录失败")
    } finally {
      setLoading(false)
    }
  }

  // 微信登录(暂未实现)
  const handleWechatLogin = () => {
    setError("微信登录功能暂未开放")
  }

  // 选择登录方式
  if (loginMethod === null) {
    return (
      <Dialog open={open} onOpenChange={onOpenChange}>
        <DialogContent className="sm:max-w-md">
          <DialogHeader>
            <DialogTitle className="text-center text-xl">客官请先登录</DialogTitle>
            <DialogDescription className="text-center">方可与诗友畅谈</DialogDescription>
          </DialogHeader>
          <div className="flex flex-col gap-3 py-4">
            <Button
              onClick={() => handleWechatLogin()}
              className="w-full h-12 text-base"
              variant="default"
            >
              <MessageCircle className="mr-2 h-5 w-5" />
              微信一键登录
            </Button>
            <Button
              onClick={() => setLoginMethod("phone")}
              className="w-full h-12 text-base"
              variant="outline"
            >
              <Smartphone className="mr-2 h-5 w-5" />
              手机号登录
            </Button>
          </div>
          <p className="text-xs text-center text-muted-foreground">登录即表示同意《用户协议》和《隐私政策》</p>
        </DialogContent>
      </Dialog>
    )
  }

  // 手机号登录表单
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle className="text-center text-xl">手机号登录</DialogTitle>
          <DialogDescription className="text-center">输入手机号和验证码登录</DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          <div className="space-y-2">
            <Input
              id="login-phone"
              name="phone"
              type="tel"
              placeholder="请输入手机号"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              maxLength={11}
              disabled={loading}
              autoComplete="tel"
            />
          </div>

          <div className="space-y-2">
            <div className="flex gap-2">
              <Input
                id="login-code"
                name="code"
                type="text"
                placeholder="请输入验证码"
                value={code}
                onChange={(e) => setCode(e.target.value)}
                maxLength={6}
                disabled={loading}
                autoComplete="one-time-code"
              />
              <Button
                onClick={handleSendCode}
                disabled={countdown > 0 || sendingCode || loading}
                variant="outline"
                className="whitespace-nowrap"
              >
                {sendingCode
                  ? "发送中..."
                  : countdown > 0
                  ? `${countdown}秒后重试`
                  : "获取验证码"}
              </Button>
            </div>
          </div>

          {error && (
            <p className="text-sm text-destructive">{error}</p>
          )}

          <Button
            onClick={handlePhoneLogin}
            disabled={loading}
            className="w-full"
          >
            {loading ? "登录中..." : "登 录"}
          </Button>

          <Button
            onClick={() => {
              setLoginMethod(null)
              setError("")
            }}
            variant="ghost"
            className="w-full"
            disabled={loading}
          >
            返回
          </Button>
        </div>

        <p className="text-xs text-center text-muted-foreground">登录即表示同意《用户协议》和《隐私政策》</p>
      </DialogContent>
    </Dialog>
  )
}
