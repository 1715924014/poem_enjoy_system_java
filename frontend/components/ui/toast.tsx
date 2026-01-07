"use client"

import * as React from "react"
import { X, CheckCircle, AlertCircle, Info, AlertTriangle } from "lucide-react"
import { cn } from "@/lib/utils"

type ToastProps = {
  title?: string
  message: string
  variant?: "success" | "error" | "info" | "warning"
  duration?: number
  onClose?: () => void
}

export function Toast({
  title,
  message,
  variant = "info",
  duration = 3000,
  onClose,
}: ToastProps) {
  const [visible, setVisible] = React.useState(true)

  React.useEffect(() => {
    const timer = setTimeout(() => {
      setVisible(false)
      onClose?.()
    }, duration)

    return () => clearTimeout(timer)
  }, [duration, onClose])

  if (!visible) return null

  const icons = {
    success: <CheckCircle className="h-5 w-5 text-green-500" />,
    error: <AlertCircle className="h-5 w-5 text-destructive" />,
    info: <Info className="h-5 w-4 text-blue-500" />,
    warning: <AlertTriangle className="h-5 w-5 text-yellow-500" />,
  }

  return (
    <div className="fixed top-4 right-4 z-50 animate-in slide-in-from-top-2">
      <div className="flex items-start gap-3 rounded-lg border bg-background p-4 shadow-lg max-w-md">
        {icons[variant]}
        <div className="flex-1 space-y-1">
          {title && <p className="font-semibold">{title}</p>}
          <p className="text-sm text-muted-foreground">{message}</p>
        </div>
        <button
          onClick={() => {
            setVisible(false)
            onClose?.()
          }}
          className="rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100"
        >
          <X className="h-4 w-4" />
        </button>
      </div>
    </div>
  )
}

// 简单的 Toast 管理
let toastListeners: ((toast: ToastProps) => void)[] = []

export const toast = {
  show: (props: Omit<ToastProps, "onClose">) => {
    toastListeners.forEach((listener) => listener(props))
  },
  success: (message: string, title?: string) => {
    toast.show({ message, title, variant: "success" })
  },
  error: (message: string, title?: string) => {
    toast.show({ message, title, variant: "error" })
  },
  info: (message: string, title?: string) => {
    toast.show({ message, title, variant: "info" })
  },
  warning: (message: string, title?: string) => {
    toast.show({ message, title, variant: "warning" })
  },
  subscribe: (listener: (toast: ToastProps) => void) => {
    toastListeners.push(listener)
    return () => {
      toastListeners = toastListeners.filter((l) => l !== listener)
    }
  },
}

export function ToastProvider() {
  const [toasts, setToasts] = React.useState<Array<{ id: string; props: ToastProps }>>([])

  React.useEffect(() => {
    const unsubscribe = toast.subscribe((props) => {
      const id = Math.random().toString(36).substr(2, 9)
      setToasts((prev) => [...prev, { id, props }])
    })
    return unsubscribe
  }, [])

  const removeToast = (id: string) => {
    setToasts((prev) => prev.filter((t) => t.id !== id))
  }

  return (
    <>
      {toasts.map(({ id, props }) => (
        <Toast key={id} {...props} onClose={() => removeToast(id)} />
      ))}
    </>
  )
}
