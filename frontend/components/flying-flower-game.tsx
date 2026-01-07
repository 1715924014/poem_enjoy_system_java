"use client"

import React, { useState, useEffect } from "react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Badge } from "@/components/ui/badge"
import { flyingFlowerService } from "@/services/flying-flower.service"
import type { FlyingFlowerGame, GameRound } from "@/types/api"

interface FlyingFlowerGameProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  currentUserId?: number
}

export function FlyingFlowerGame({ open, onOpenChange, currentUserId }: FlyingFlowerGameProps) {
  const [keyword, setKeyword] = useState("月")
  const [userInput, setUserInput] = useState("")
  const [gameStarted, setGameStarted] = useState(false)
  const [currentGame, setCurrentGame] = useState<FlyingFlowerGame | null>(null)
  const [currentRound, setCurrentRound] = useState<GameRound | null>(null)
  const [loading, setLoading] = useState(false)
  const [myUserId, setMyUserId] = useState<number | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [successMessage, setSuccessMessage] = useState<string | null>(null)
  const [infoMessage, setInfoMessage] = useState<string | null>(null)
  const messagesEndRef = React.useRef<HTMLDivElement>(null)

  // PVP 相关状态
  const [gameMode, setGameMode] = useState<'select' | 'ai' | 'pvp-create' | 'pvp-join'>('select')
  const [roomCode, setRoomCode] = useState("")
  const [isWaiting, setIsWaiting] = useState(false)

  // 自动滚动到底部
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" })
  }

  // 当诗句更新时滚动到底部
  useEffect(() => {
    scrollToBottom()
  }, [currentRound?.submissions])

  // 轮询游戏状态
  useEffect(() => {
    if (!gameStarted || !currentGame || currentGame.status === 'finished') {
      return
    }

    // 设置我的用户ID - 从 prop 获取，而不是猜测
    if (currentUserId) {
      setMyUserId(currentUserId)
    }

    const pollInterval = setInterval(async () => {
      try {
        const gameInfo = await flyingFlowerService.getGameDetail(currentGame.id)
        setCurrentGame(gameInfo)

        // 如果不在等待状态，才获取回合信息
        if (!isWaiting) {
          const roundData = await flyingFlowerService.getCurrentRound(currentGame.id)
          setCurrentRound(roundData)
        }

        // 检查游戏是否结束
        if (gameInfo.status === 'finished') {
          clearInterval(pollInterval)
          handleGameEnd(gameInfo)
        }
      } catch (error) {
        console.error('轮询游戏状态失败:', error)
      }
    }, 2000) // 每2秒轮询一次

    return () => clearInterval(pollInterval)
  }, [gameStarted, currentGame?.id, isWaiting, currentUserId])

  // 游戏结束处理
  const handleGameEnd = (game: FlyingFlowerGame) => {
    const winner = game.players?.find(p => p.userId === game.winnerId)
    if (winner) {
      setSuccessMessage(`游戏结束！获胜者: ${winner.username}`)
    } else if (game.finishReason) {
      setInfoMessage(`游戏结束: ${game.finishReason}`)
    } else {
      setInfoMessage('游戏结束')
    }

    // 延迟关闭
    setTimeout(() => {
      setGameStarted(false)
      setCurrentGame(null)
      setCurrentRound(null)
      setSuccessMessage(null)
      setInfoMessage(null)
      onOpenChange(false)
    }, 3000)
  }

  // 重置状态
  useEffect(() => {
    if (!open) {
      setGameStarted(false)
      setCurrentGame(null)
      setCurrentRound(null)
      setUserInput("")
      setMyUserId(null)
      setErrorMessage(null)
      setSuccessMessage(null)
      setInfoMessage(null)
      setGameMode('select')
      setRoomCode("")
      setIsWaiting(false)
    }
  }, [open])

  const startAIGame = async () => {
    setLoading(true)
    setErrorMessage(null)
    setSuccessMessage(null)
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

      setSuccessMessage('游戏创建成功！')
      setTimeout(() => setSuccessMessage(null), 2000)
    } catch (error: any) {
      console.error("创建游戏失败:", error)
      setErrorMessage("创建游戏失败: " + error.message)
    } finally {
      setLoading(false)
    }
  }

  // 创建 PVP 房间
  const createPVPGame = async () => {
    setLoading(true)
    setErrorMessage(null)
    setSuccessMessage(null)
    try {
      const game = await flyingFlowerService.createGame({
        mode: "pvp",
        keyword,
      })
      setCurrentGame(game)
      setGameStarted(true)
      setIsWaiting(true)

      setSuccessMessage(`房间创建成功！房间号：${game.roomCode}`)
      setTimeout(() => setSuccessMessage(null), 3000)

      // 开始轮询等待对手加入
      pollForOpponent(game.id)
    } catch (error: any) {
      console.error("创建PVP房间失败:", error)
      setErrorMessage("创建PVP房间失败: " + error.message)
    } finally {
      setLoading(false)
    }
  }

  // 加入 PVP 房间
  const joinPVPGame = async () => {
    if (!roomCode.trim()) {
      setErrorMessage("请输入房间号")
      return
    }

    setLoading(true)
    setErrorMessage(null)
    setSuccessMessage(null)
    try {
      const game = await flyingFlowerService.joinByCode(roomCode.trim().toUpperCase())
      setCurrentGame(game)
      setGameStarted(true)
      setIsWaiting(false)

      setSuccessMessage('成功加入房间，游戏开始！')
      setTimeout(() => setSuccessMessage(null), 2000)

      // Load first round
      const roundData = await flyingFlowerService.getCurrentRound(game.id)
      setCurrentRound(roundData)
    } catch (error: any) {
      console.error("加入房间失败:", error)
      setErrorMessage(error.response?.data?.message || "加入房间失败: " + error.message)
    } finally {
      setLoading(false)
    }
  }

  // 轮询等待对手加入
  const pollForOpponent = (gameId: number) => {
    const pollInterval = setInterval(async () => {
      try {
        const gameInfo = await flyingFlowerService.getGameDetail(gameId)
        setCurrentGame(gameInfo)

        // 检查是否有对手加入
        if (gameInfo.status === 'playing' && gameInfo.players && gameInfo.players.length >= 2) {
          clearInterval(pollInterval)
          setIsWaiting(false)

          setSuccessMessage('对手已加入，游戏开始！')
          setTimeout(() => setSuccessMessage(null), 2000)

          // Load first round
          const roundData = await flyingFlowerService.getCurrentRound(gameInfo.id)
          setCurrentRound(roundData)
        }
      } catch (error) {
        console.error('轮询对手状态失败:', error)
      }
    }, 2000) // 每2秒轮询一次

    // 保存 interval ID 以便清理（如果需要）
    return pollInterval
  }

  const submitPoem = async () => {
    if (!currentGame || !userInput.trim()) {
      setErrorMessage('请输入诗句')
      return
    }

    // 移除前端的回合判断，让后端来验证
    // 前端只负责提交和显示后端返回的错误
    // 这样可以避免前端判断和后端不一致的问题

    setLoading(true)
    setErrorMessage(null)
    setSuccessMessage(null)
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
        const errorMsg = lastSubmission.invalidReason || '诗句不符合要求，游戏结束'
        setErrorMessage(errorMsg)

        // 如果游戏已结束，显示结果
        if (gameInfo.status === 'finished') {
          setTimeout(() => {
            handleGameEnd(gameInfo)
          }, 2000) // 延迟2秒，让用户看到错误信息
        }
        setUserInput("")
        return
      }

      setSuccessMessage('提交成功！')
      setTimeout(() => setSuccessMessage(null), 2000)
      setUserInput("")
    } catch (error: any) {
      console.error("提交诗句失败:", error)
      // 后端会返回"还未轮到你"等错误信息，直接显示
      setErrorMessage(error.response?.data?.message || error.message || "提交失败")
    } finally {
      setLoading(false)
    }
  }

  // 判断是否轮到自己
  const isMyTurn = currentRound?.currentPlayerId === myUserId
  const isAiTurn = currentRound?.isAiTurn || currentRound?.currentPlayerId === null

  return (
    <>
      {/* 游戏外的消息提示 */}
      {open && (errorMessage || successMessage || infoMessage) && (
        <div className="fixed top-20 left-1/2 -translate-x-1/2 z-[60] animate-in slide-in-from-top-4 fade-in duration-300">
          {errorMessage && (
            <div className="mx-4 max-w-md shadow-xl rounded-xl bg-white dark:bg-gray-900 border-2 border-destructive p-4 flex items-start gap-3">
              <div className="flex-shrink-0 w-10 h-10 rounded-full bg-destructive/10 flex items-center justify-center">
                <svg className="h-6 w-6 text-destructive" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
                </svg>
              </div>
              <div className="flex-1 pt-0.5">
                <p className="text-sm font-semibold text-destructive">出错了</p>
                <p className="text-sm text-gray-700 dark:text-gray-300 mt-1">{errorMessage}</p>
              </div>
              <button
                onClick={() => setErrorMessage(null)}
                className="flex-shrink-0 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 transition-colors"
              >
                <svg className="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clipRule="evenodd" />
                </svg>
              </button>
            </div>
          )}

          {successMessage && !errorMessage && (
            <div className="mx-4 max-w-md shadow-xl rounded-xl bg-white dark:bg-gray-900 border-2 border-green-500 p-4 flex items-start gap-3">
              <div className="flex-shrink-0 w-10 h-10 rounded-full bg-green-500/10 flex items-center justify-center">
                <svg className="h-6 w-6 text-green-500" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                </svg>
              </div>
              <div className="flex-1 pt-0.5">
                <p className="text-sm font-semibold text-green-600 dark:text-green-400">成功</p>
                <p className="text-sm text-gray-700 dark:text-gray-300 mt-1">{successMessage}</p>
              </div>
              <button
                onClick={() => setSuccessMessage(null)}
                className="flex-shrink-0 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 transition-colors"
              >
                <svg className="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clipRule="evenodd" />
                </svg>
              </button>
            </div>
          )}

          {infoMessage && !errorMessage && !successMessage && (
            <div className="mx-4 max-w-md shadow-xl rounded-xl bg-white dark:bg-gray-900 border-2 border-blue-500 p-4 flex items-start gap-3">
              <div className="flex-shrink-0 w-10 h-10 rounded-full bg-blue-500/10 flex items-center justify-center">
                <svg className="h-6 w-6 text-blue-500" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clipRule="evenodd" />
                </svg>
              </div>
              <div className="flex-1 pt-0.5">
                <p className="text-sm font-semibold text-blue-600 dark:text-blue-400">提示</p>
                <p className="text-sm text-gray-700 dark:text-gray-300 mt-1">{infoMessage}</p>
              </div>
              <button
                onClick={() => setInfoMessage(null)}
                className="flex-shrink-0 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 transition-colors"
              >
                <svg className="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clipRule="evenodd" />
                </svg>
              </button>
            </div>
          )}
        </div>
      )}

      <Dialog open={open} onOpenChange={onOpenChange}>
        <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle className="text-center text-xl">飞花令</DialogTitle>
          </DialogHeader>

        {!gameStarted ? (
          <div className="space-y-6 py-6">
            {gameMode === 'select' ? (
              <>
                {/* 游戏模式选择 */}
                <div className="text-center space-y-4">
                  <h2 className="text-2xl font-bold">选择游戏模式</h2>
                  <p className="text-muted-foreground">选择你想要的游戏方式</p>
                </div>

                <div className="space-y-4">
                  {/* 人机对战 */}
                  <div
                    className="p-6 border-2 rounded-xl hover:border-primary cursor-pointer transition-colors"
                    onClick={() => setGameMode('ai')}
                  >
                    <div className="flex items-center gap-4">
                      <div className="w-16 h-16 rounded-full bg-gradient-to-br from-blue-500 to-blue-600 flex items-center justify-center">
                        <svg className="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                        </svg>
                      </div>
                      <div className="flex-1">
                        <h3 className="text-xl font-bold mb-1">人机对战</h3>
                        <p className="text-sm text-muted-foreground">与 AI 对手对战，练习飞花令技巧</p>
                      </div>
                      <svg className="w-6 h-6 text-muted-foreground" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                      </svg>
                    </div>
                  </div>

                  {/* PVP 对战 */}
                  <div
                    className="p-6 border-2 rounded-xl hover:border-primary cursor-pointer transition-colors"
                    onClick={() => setGameMode('pvp-create')}
                  >
                    <div className="flex items-center gap-4">
                      <div className="w-16 h-16 rounded-full bg-gradient-to-br from-purple-500 to-purple-600 flex items-center justify-center">
                        <svg className="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                        </svg>
                      </div>
                      <div className="flex-1">
                        <h3 className="text-xl font-bold mb-1">匹配诗友</h3>
                        <p className="text-sm text-muted-foreground">创建房间或加入房间，与其他玩家对战</p>
                      </div>
                      <svg className="w-6 h-6 text-muted-foreground" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                      </svg>
                    </div>
                  </div>
                </div>
              </>
            ) : gameMode === 'ai' ? (
              <>
                {/* 人机对战 - 选择关键字 */}
                <div className="text-center space-y-4">
                  <p className="text-muted-foreground">选择关键字，与AI对诗</p>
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
                    {loading ? "创建中..." : "开始游戏"}
                  </Button>
                  <Button
                    className="flex-1"
                    size="lg"
                    variant="outline"
                    onClick={() => setGameMode('select')}
                  >
                    返回
                  </Button>
                </div>
              </>
            ) : gameMode === 'pvp-create' ? (
              <>
                {/* PVP 创建房间 - 选择关键字 */}
                <div className="text-center space-y-4">
                  <p className="text-muted-foreground">选择关键字，创建PVP房间</p>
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
                  <Button className="flex-1" size="lg" onClick={createPVPGame} disabled={loading}>
                    {loading ? "创建中..." : "创建房间"}
                  </Button>
                  <Button
                    className="flex-1"
                    size="lg"
                    variant="outline"
                    onClick={() => setGameMode('pvp-join')}
                  >
                    加入房间
                  </Button>
                  <Button
                    size="lg"
                    variant="ghost"
                    onClick={() => setGameMode('select')}
                  >
                    返回
                  </Button>
                </div>
              </>
            ) : (
              <>
                {/* PVP 加入房间 */}
                <div className="text-center space-y-4">
                  <p className="text-muted-foreground">输入房间号，加入PVP游戏</p>
                  <Input
                    placeholder="请输入6位房间号"
                    value={roomCode}
                    onChange={(e) => setRoomCode(e.target.value.toUpperCase())}
                    className="text-center text-2xl tracking-widest uppercase"
                    maxLength={6}
                  />
                </div>
                <div className="flex gap-2">
                  <Button className="flex-1" size="lg" onClick={joinPVPGame} disabled={loading}>
                    {loading ? "加入中..." : "加入游戏"}
                  </Button>
                  <Button
                    className="flex-1"
                    size="lg"
                    variant="outline"
                    onClick={() => setGameMode('pvp-create')}
                  >
                    创建房间
                  </Button>
                  <Button
                    size="lg"
                    variant="ghost"
                    onClick={() => setGameMode('select')}
                  >
                    返回
                  </Button>
                </div>
              </>
            )}
          </div>
        ) : (
          <div className="space-y-4 py-4">
            {/* 等待对手加入 */}
            {isWaiting && currentGame?.mode === 'pvp' && (
              <div className="text-center space-y-4 py-8">
                <div className="flex justify-center">
                  <div className="w-20 h-20 rounded-full bg-gradient-to-br from-purple-500 to-purple-600 flex items-center justify-center animate-pulse">
                    <svg className="w-10 h-10 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
                    </svg>
                  </div>
                </div>
                <div className="space-y-2">
                  <h3 className="text-xl font-bold">等待诗友加入...</h3>
                  {currentGame.roomCode && (
                    <div className="space-y-2">
                      <p className="text-sm text-muted-foreground">房间号</p>
                      <div className="text-4xl font-mono font-bold tracking-widest text-primary">
                        {currentGame.roomCode}
                      </div>
                      <p className="text-xs text-muted-foreground mt-4">分享房间号给好友，邀请TA加入游戏</p>
                    </div>
                  )}
                </div>
                <div className="flex items-center justify-center gap-2 text-sm text-muted-foreground">
                  <div className="w-2 h-2 rounded-full bg-green-500 animate-pulse"></div>
                  <span>正在等待对手加入...</span>
                </div>
              </div>
            )}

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

            {/* 游戏结束提示 */}
            {currentGame?.status === 'finished' && (
              <div className="p-4 rounded-lg bg-primary/15 border border-primary/50 text-center space-y-2">
                <div className="flex justify-center">
                  <svg className="h-12 w-12 text-primary" viewBox="0 0 20 20" fill="currentColor">
                    <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                  </svg>
                </div>
                <h3 className="text-lg font-bold text-primary">游戏结束</h3>
                {currentGame.winnerId ? (
                  <p className="text-sm text-muted-foreground">
                    获胜者: {currentGame.players?.find(p => p.userId === currentGame.winnerId)?.username || 'AI'}
                  </p>
                ) : (
                  <p className="text-sm text-muted-foreground">
                    AI 获胜
                  </p>
                )}
                {currentGame.finishReason && (
                  <p className="text-xs text-muted-foreground mt-1">
                    原因: {currentGame.finishReason === 'invalid_poem' ? '诗句无效' : currentGame.finishReason}
                  </p>
                )}
              </div>
            )}

            {/* Game History - 聊天式布局 */}
            {!isWaiting && (
              <div className="space-y-1 max-h-80 overflow-y-auto bg-gradient-to-b from-muted/20 to-muted/5 rounded-lg p-4">
                {currentRound?.submissions && currentRound.submissions.length > 0 ? (
                  <div className="space-y-4">
                    {currentRound.submissions.map((submission, index) => {
                      // 判断是否是当前用户的诗句
                      // PVP模式：通过playerId判断；AI模式：通过isAi判断
                      const isUser = currentGame?.mode === 'pvp'
                        ? submission.playerId === myUserId
                        : !submission.isAi

                      // 获取玩家名称
                      const playerName = currentGame?.mode === 'pvp'
                        ? submission.playerName
                        : (isUser ? '你' : 'AI 对手')

                      return (
                      <div
                        key={submission.id}
                        className={`flex gap-3 ${isUser ? 'flex-row-reverse' : 'flex-row'}`}
                      >
                        {/* 头像 */}
                        <div className={`flex-shrink-0 w-10 h-10 rounded-full flex items-center justify-center ${
                          isUser
                            ? 'bg-gradient-to-br from-blue-500 to-blue-600 text-white'
                            : 'bg-gradient-to-br from-purple-500 to-purple-600 text-white'
                        }`}>
                          {isUser ? (
                            <svg className="w-5 h-5" viewBox="0 0 20 20" fill="currentColor">
                              <path fillRule="evenodd" d="M10 9a3 3 0 100-6 3 3 0 000 6zm-7 9a7 7 0 1114 0H3z" clipRule="evenodd" />
                            </svg>
                          ) : (
                            <svg className="w-5 h-5" viewBox="0 0 20 20" fill="currentColor">
                              <path d="M10.394 2.08a1 1 0 00-.788 0l-7 3a1 1 0 000 1.84L5.25 8.051a.999.999 0 01.356-.257l4-1.714a1 1 0 11.788 1.838L7.667 9.088l1.94.831a1 1 0 00.787 0l7-3a1 1 0 000-1.838l-7-3zM3.31 9.397L5 10.12v4.102a8.969 8.969 0 00-1.05-.174 1 1 0 01-.89-.89 11.115 11.115 0 01.25-3.762zM9.3 16.573A9.026 9.026 0 007 14.935v-3.957l1.818.78a3 3 0 002.364 0l5.508-2.361a11.026 11.026 0 01.25 3.762 1 1 0 01-.89.89 8.968 8.968 0 00-5.35 2.524 1 1 0 01-1.4 0z" />
                            </svg>
                          )}
                        </div>

                        {/* 消息内容 */}
                        <div className={`flex-1 max-w-[70%] ${isUser ? 'text-right' : 'text-left'}`}>
                          {/* 玩家名称标签 */}
                          <div className="mb-1">
                            <span className={`text-xs font-medium px-2 py-0.5 rounded-full ${
                              isUser
                                ? 'bg-blue-100 text-blue-700 dark:bg-blue-900 dark:text-blue-300'
                                : 'bg-purple-100 text-purple-700 dark:bg-purple-900 dark:text-purple-300'
                            }`}>
                              {playerName}
                            </span>
                            {!submission.isValid && (
                              <Badge variant="destructive" className="ml-2 text-xs">无效</Badge>
                            )}
                          </div>

                          {/* 诗句卡片 */}
                          <div className={`p-4 rounded-2xl ${
                            isUser
                              ? 'bg-gradient-to-br from-blue-50 to-blue-100 dark:from-blue-900/30 dark:to-blue-800/30 border-2 border-blue-200 dark:border-blue-700'
                              : 'bg-gradient-to-br from-purple-50 to-purple-100 dark:from-purple-900/30 dark:to-purple-800/30 border-2 border-purple-200 dark:border-purple-700'
                          }`}>
                            <p className="text-base font-medium mb-2 leading-relaxed">
                              {submission.content}
                            </p>
                            {submission.poemTitle && (
                              <div className="text-xs text-muted-foreground border-t border-black/10 dark:border-white/10 pt-2 mt-2">
                                <p className="flex items-center gap-1">
                                  <svg className="w-3 h-3" viewBox="0 0 20 20" fill="currentColor">
                                    <path d="M9 4.804A7.968 7.968 0 005.5 4c-1.255 0-2.443.29-3.5.804v10A7.969 7.969 0 015.5 14c1.669 0 3.218.51 4.5 1.385A7.962 7.962 0 0114.5 14c1.255 0 2.443.29 3.5.804v-10A7.968 7.968 0 0014.5 4c-1.255 0-2.443.29-3.5.804V12a1 1 0 11-2 0V4.804z" />
                                  </svg>
                                  <span>{submission.poemDynasty || ''} · {submission.poemAuthor} · 《{submission.poemTitle}》</span>
                                </p>
                              </div>
                            )}
                            {submission.invalidReason && (
                              <div className="mt-2 p-2 bg-destructive/10 border border-destructive/30 rounded-lg">
                                <p className="text-xs text-destructive flex items-center gap-1">
                                  <svg className="w-3 h-3" viewBox="0 0 20 20" fill="currentColor">
                                    <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                                  </svg>
                                  {submission.invalidReason}
                                </p>
                              </div>
                            )}
                          </div>
                        </div>
                      </div>
                    )
                  })}
                </div>
              ) : (
                <div className="flex flex-col items-center justify-center py-12 text-center">
                  <div className="w-16 h-16 rounded-full bg-primary/10 flex items-center justify-center mb-4">
                    <svg className="w-8 h-8 text-primary" viewBox="0 0 20 20" fill="currentColor">
                      <path fillRule="evenodd" d="M18 10c0 3.866-3.582 7-8 7a8.841 8.841 0 01-4.083-.98L2 17l1.338-3.123C2.493 12.767 2 11.434 2 10c0-3.866 3.582-7 8-7s8 3.134 8 7zM7 9H5v2h2V9zm8 0h-2v2h2V9zM9 9h2v2H9V9z" clipRule="evenodd" />
                    </svg>
                  </div>
                  <p className="text-muted-foreground text-sm mb-2">
                    游戏开始！请输入包含"<span className="font-bold text-primary text-lg">「{currentGame?.keyword || keyword}」</span>"字的诗句
                  </p>
                  <p className="text-xs text-muted-foreground">
                    例如：床前明月光、海上生明月...
                  </p>
                </div>
              )}
              {/* 滚动锚点 - 用于自动滚动到底部 */}
              <div ref={messagesEndRef} />
            </div>
            )}

            {/* Input */}
            {currentGame?.status !== 'finished' && !isWaiting && (
              <div className="space-y-3">
                {/* AI 思考中提示 - 仅在 AI 模式下显示 */}
                {currentGame?.mode === 'ai' && isAiTurn && (
                  <div className="p-3 rounded-lg bg-blue-500/15 border border-blue-500/50 flex items-center gap-2">
                    <div className="h-2 w-2 rounded-full bg-blue-500 animate-pulse"></div>
                    <p className="text-sm font-medium text-blue-600 dark:text-blue-400">
                      AI 正在思考中...
                    </p>
                  </div>
                )}

                {/* PVP 等待对手提示 */}
                {currentGame?.mode === 'pvp' && currentRound && currentRound.currentPlayerId !== myUserId && (
                  <div className="p-3 rounded-lg bg-purple-500/15 border border-purple-500/50 flex items-center gap-2">
                    <div className="h-2 w-2 rounded-full bg-purple-500 animate-pulse"></div>
                    <p className="text-sm font-medium text-purple-600 dark:text-purple-400">
                      等待对手提交诗句...
                    </p>
                  </div>
                )}

                <Input
                  placeholder={`请输入包含"${currentGame?.keyword || keyword}"字的诗句...`}
                  value={userInput}
                  onChange={(e) => {
                    setUserInput(e.target.value)
                    // 输入时清除错误提示
                    if (errorMessage) setErrorMessage(null)
                  }}
                  onKeyDown={(e) => e.key === "Enter" && !loading && submitPoem()}
                  disabled={loading || (currentGame?.mode === 'ai' ? isAiTurn : currentRound?.currentPlayerId !== myUserId)}
                />
                <div className="flex gap-2">
                  <Button
                    onClick={submitPoem}
                    className="flex-1"
                    disabled={!userInput.trim() || loading || isAiTurn}
                  >
                    {loading ? "提交中..." : "提交"}
                  </Button>
                  <Button
                    variant="outline"
                    onClick={() => {
                      setGameStarted(false)
                      setCurrentGame(null)
                      setCurrentRound(null)
                      setErrorMessage(null)
                      setSuccessMessage(null)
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
    </>
  )
}
