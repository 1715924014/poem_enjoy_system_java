"use client"

import { useState, useEffect, useCallback } from "react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Badge } from "@/components/ui/badge"
import { flyingFlowerService } from "@/services/flying-flower.service"
import { toast } from "@/components/ui/toast"
import type { FlyingFlowerGame, GameRound, RoundVO } from "@/types/api"

interface FlyingFlowerGameProps {
  open: boolean
  onOpenChange: (open: boolean) => void
}

export function FlyingFlowerGame({ open, onOpenChange }: FlyingFlowerGameProps) {
  const [keyword, setKeyword] = useState("月")
  const [userInput, setUserInput] = useState("")
  const [gameStarted, setGameStarted] = useState(false)
  const [currentGame, setCurrentGame] = useState<FlyingFlowerGame | null>(null)
  const [currentRound, setCurrentRound] = useState<GameRound | null>(null)
  const [loading, setLoading] = useState(false)
  const [isMyTurn, setIsMyTurn] = useState(true)

  // 轮询游戏状态
  useEffect(() => {
    if (!gameStarted || !currentGame || currentGame.status === 'finished') {
      return
    }

    const pollInterval = setInterval(async () => {
      try {
        // 重新获取游戏信息
        const gameInfo = await flyingFlowerService.getGameDetail(currentGame.id)
        setCurrentGame(gameInfo)

        // 获取当前回合
        const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
        setCurrentRound(roundData)

        // 检查是否轮到自己
        if (gameInfo.currentPlayerId && gameInfo.players) {
          const myPlayerId = gameInfo.players[0]?.userId
          setIsMyTurn(gameInfo.currentPlayerId === myPlayerId)
        }

        // 检查游戏是否结束
        if (gameInfo.status === 'finished') {
          clearInterval(pollInterval)
          showGameResult(gameInfo)
        }
      } catch (error) {
        console.error('轮询游戏状态失败:', error)
      }
    }, 2000) // 每2秒轮询一次

    return () => clearInterval(pollInterval)
  }, [gameStarted, currentGame])

  // 显示游戏结果
  const showGameResult = (game: FlyingFlowerGame) => {
    const winner = game.players?.find(p => p.userId === game.winnerId)
    if (winner) {
      toast.success(`游戏结束！获胜者: ${winner.username}`)
    } else if (game.finishReason === 'timeout') {
      toast.info('游戏结束：超时')
    } else {
      toast.info('游戏结束')
    }

    // 延迟关闭对话框
    setTimeout(() => {
      setGameStarted(false)
      setCurrentGame(null)
      setCurrentRound(null)
    }, 3000)
  }

  // 重置状态
  useEffect(() => {
    if (!open) {
      setGameStarted(false)
      setCurrentGame(null)
      setCurrentRound(null)
      setUserInput("")
      setIsMyTurn(true)
    }
  }, [open])

  const startAIGame = async () => {
    setLoading(true)
    try {
      const game = await flyingFlowerService.createGame({
        mode: "ai",
        keyword,
      })
      setCurrentGame(game)
      setGameStarted(true)

      // Load first round
      const roundData = await flyingFlowerService.getCurrentRound(game.id)
      setCurrentRound(roundData)

      toast.success('游戏创建成功！')
    } catch (error: any) {
      console.error("创建游戏失败:", error)
      toast.error("创建游戏失败: " + error.message)
    } finally {
      setLoading(false)
    }
  }

  const submitPoem = async () => {
    if (!currentGame || !userInput.trim()) {
      toast.warning('请输入诗句')
      return
    }

    if (!isMyTurn) {
      toast.warning('请等待对方回合')
      return
    }

    setLoading(true)
    try {
      const result = await flyingFlowerService.submitPoem(currentGame.id, {
        content: userInput.trim(),
      })

      // 立即刷新状态（无论成功或失败）
      const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
      setCurrentRound(roundData)

      // 重新获取游戏状态（检查是否已结束）
      const gameInfo = await flyingFlowerService.getGameDetail(currentGame.id)
      setCurrentGame(gameInfo)

      // 检查提交结果
      const lastSubmission = Array.isArray(result) ? result[result.length - 1] : result
      if (lastSubmission?.isValid === false) {
        toast.error(lastSubmission.invalidReason || '诗句不符合要求，游戏结束')

        // 如果游戏已结束，显示结果
        if (gameInfo.status === 'finished') {
          showGameResult(gameInfo)
        }
        setUserInput("")
        return
      }

      toast.success('提交成功！')
      setUserInput("")
    } catch (error: any) {
      console.error("提交诗句失败:", error)
      toast.error("提交失败: " + error.message)
    } finally {
      setLoading(false)
    }
  }

  // 渲染提交记录
  const renderSubmissions = () => {
    if (!currentRound?.submissions || currentRound.submissions.length === 0) {
      return (
        <p className="text-center text-muted-foreground text-sm py-8">
          游戏开始！请输入包含"<span className="font-bold text-primary">{currentGame?.keyword || keyword}</span>"字的诗句
        </p>
      )
    }

    return currentRound.submissions.map((submission: RoundVO, index: number) => (
      <div key={submission.id || index} className="p-3 rounded bg-secondary/30 space-y-1">
        <div className="flex items-center justify-between">
          <p className="text-xs text-muted-foreground">
            {submission.playerName}
            {submission.isAi && <Badge variant="outline" className="ml-2 text-xs">AI</Badge>}
          </p>
          {!submission.isValid && (
            <Badge variant="destructive" className="text-xs">无效</Badge>
          )}
        </div>
        <p className="text-sm font-medium">{submission.content}</p>
        {submission.poemTitle && (
          <p className="text-xs text-muted-foreground">
            —— {submission.poemDynasty || ''} {submission.poemAuthor}《{submission.poemTitle}》
          </p>
        )}
        {submission.invalidReason && (
          <p className="text-xs text-destructive">{submission.invalidReason}</p>
        )}
      </div>
    ))
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle className="text-center text-xl">飞花令</DialogTitle>
        </DialogHeader>

        {!gameStarted ? (
          <div className="space-y-6 py-6">
            <div className="text-center space-y-4">
              <p className="text-muted-foreground">选择关键字，与AI或其他诗友对诗</p>
              <div className="flex gap-2 justify-center flex-wrap">
                {["月", "春", "花", "风", "雪", "山", "水", "云"].map((char) => (
                  <Button
                    key={char}
                    variant={keyword === char ? "default" : "outline"}
                    onClick={() => setKeyword(char)}
                    className="w-12 h-12 text-xl"
                  >
                    {char}
                  </Button>
                ))}
              </div>
            </div>
            <div className="flex gap-2">
              <Button className="flex-1" size="lg" onClick={startAIGame} disabled={loading}>
                {loading ? "创建中..." : "人机对战"}
              </Button>
              <Button
                className="flex-1"
                size="lg"
                variant="outline"
                onClick={() => toast.info("PVP功能即将开放")}
              >
                匹配诗友
              </Button>
            </div>
          </div>
        ) : (
          <div className="space-y-4 py-4">
            {/* Game Info */}
            <div className="flex items-center justify-between">
              <Badge variant="secondary">
                第 {currentRound?.roundNumber || currentGame?.currentRound || 1} 回合
              </Badge>
              <div className="text-sm">
                关键字: <span className="font-bold text-primary text-lg">{currentGame?.keyword || keyword}</span>
              </div>
              {currentGame?.status === 'finished' && (
                <Badge variant="destructive">已结束</Badge>
              )}
            </div>

            {/* Game History */}
            <div className="space-y-2 max-h-60 overflow-y-auto">
              {renderSubmissions()}
            </div>

            {/* Input */}
            {currentGame?.status !== 'finished' && (
              <div className="space-y-2">
                {!isMyTurn && currentGame?.mode === 'ai' && (
                  <p className="text-sm text-center text-muted-foreground">
                    AI 正在思考中...
                  </p>
                )}
                <Input
                  placeholder={`请输入包含"${currentGame?.keyword || keyword}"字的诗句...`}
                  value={userInput}
                  onChange={(e) => setUserInput(e.target.value)}
                  onKeyDown={(e) => e.key === "Enter" && !loading && submitPoem()}
                  disabled={loading || !isMyTurn}
                />
                <div className="flex gap-2">
                  <Button
                    onClick={submitPoem}
                    className="flex-1"
                    disabled={!userInput.trim() || loading || !isMyTurn}
                  >
                    {loading ? "提交中..." : "提交"}
                  </Button>
                  <Button
                    variant="outline"
                    onClick={() => {
                      setGameStarted(false)
                      setCurrentGame(null)
                      setCurrentRound(null)
                    }}
                  >
                    结束游戏
                  </Button>
                </div>
              </div>
            )}

            <p className="text-xs text-center text-muted-foreground">
              提示：输入包含关键字的诗词，系统会自动验证
            </p>
          </div>
        )}
      </DialogContent>
    </Dialog>
  )
}
