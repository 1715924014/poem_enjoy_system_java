import axiosInstance from '@/lib/axios-instance'
import type {
  FlyingFlowerGame,
  CreateGameRequest,
  SubmitPoemRequest,
  GameRound,
  RoundVO,
  LeaderboardEntry,
  GameStats,
} from '@/types/api'

export const flyingFlowerService = {
  /**
   * 创建游戏
   */
  async createGame(data: CreateGameRequest): Promise<FlyingFlowerGame> {
    return await axiosInstance.post<any>(
      '/flying-flower/games',
      data
    ) as unknown as FlyingFlowerGame
  },

  /**
   * 通过房间号加入游戏
   */
  async joinByCode(roomCode: string): Promise<FlyingFlowerGame> {
    return await axiosInstance.post<any>(
      '/flying-flower/games/join-by-code',
      { roomCode }
    ) as unknown as FlyingFlowerGame
  },

  /**
   * 获取游戏详情
   */
  async getGameDetail(id: number): Promise<FlyingFlowerGame> {
    return await axiosInstance.get<any>(
      `/flying-flower/games/${id}`
    ) as unknown as FlyingFlowerGame
  },

  /**
   * 提交诗句
   */
  async submitPoem(gameId: number, data: SubmitPoemRequest): Promise<any> {
    return await axiosInstance.post<any>(
      `/flying-flower/games/${gameId}/submit`,
      data
    ) as unknown as any
  },

  /**
   * 获取当前回合信息
   */
  async getCurrentRound(gameId: number): Promise<GameRound> {
    const response = await axiosInstance.get<any>(
      `/flying-flower/games/${gameId}/current-round`
    )

    // 后端返回的是Map结构，需要适配
    const data = response as any

    // 提取回合记录列表
    const recentRounds = data.recentRounds || []

    // 转换为RoundVO格式
    const submissions: RoundVO[] = recentRounds.map((round: any) => ({
      id: round.id,
      roundNumber: round.roundNumber,
      playerId: round.playerId,
      playerName: round.playerId === null ? 'AI' : '玩家', // 简化处理
      playerAvatar: undefined,
      isAi: round.isAi,
      content: round.content,
      isValid: round.isValid,
      poemTitle: round.poemTitle,
      poemAuthor: round.poemAuthor,
      poemDynasty: round.poemDynasty,
      invalidReason: round.invalidReason,
      duration: round.duration,
      createdAt: round.createdAt
    }))

    return {
      roundNumber: data.currentRound || 1,
      currentPlayerId: data.currentPlayerId,
      currentPlayerName: data.currentPlayerId ? '当前玩家' : 'AI',
      isAiTurn: data.currentPlayerId === null,
      submissions: submissions,
      startedAt: undefined
    }
  },

  /**
   * 获取排行榜
   */
  async getLeaderboard(
    period: 'all' | 'week' | 'month' = 'all',
    limit: number = 10
  ): Promise<LeaderboardEntry[]> {
    // 前端的 'week' 需要映射到后端的 'weekly'
    const periodMap: Record<string, string> = {
      'all': 'all',
      'week': 'weekly',
      'month': 'monthly'
    }
    const backendPeriod = periodMap[period] || 'all'

    const response = await axiosInstance.get<any>(
      '/flying-flower/games/leaderboard',
      { params: { period: backendPeriod, limit } }
    )

    console.log('[排行榜] 原始响应:', response)

    // 适配后端返回的数据格式
    // 后端可能返回: { code: 200, data: [...] } 或直接返回数组
    const dataArray = Array.isArray(response) ? response : (response?.data || [])

    console.log('[排行榜] 数据数组:', dataArray)

    // 适配每个排行榜条目
    return dataArray.map((item: any, index: number) => {
      // 检查是否是平铺结构（直接有 userId, username 等字段）
      const isFlatStructure = item.userId !== undefined || item.user_id !== undefined

      if (isFlatStructure) {
        // 平铺结构: { rank, userId, username, avatar, wins, totalRounds, level, ... }
        return {
          rank: item.rank || (index + 1),
          user: {
            id: item.userId || item.user_id || item.id,
            username: item.username || item.nickname || '未知玩家',
            avatar: item.avatar || item.headImg || "/placeholder.svg"
          },
          score: item.score || (item.wins || 0) * 10, // 如果没有score，用胜场数*10作为积分
          winCount: item.wins || item.winCount || item.win_count || 0,
          gameCount: item.totalRounds || item.gameCount || item.game_count || 0
        }
      } else {
        // 嵌套结构: { rank, user: { id, username, avatar }, score, ... }
        return {
          rank: item.rank || (index + 1),
          user: {
            id: item.user?.id || item.user?.userId,
            username: item.user?.username || item.user?.nickname || '未知玩家',
            avatar: item.user?.avatar || item.user?.headImg || "/placeholder.svg"
          },
          score: item.score || (item.user?.wins || 0) * 10,
          winCount: item.user?.wins || item.winCount || item.win_count || 0,
          gameCount: item.user?.totalRounds || item.gameCount || item.game_count || 0
        }
      }
    })
  },

  /**
   * 获取我的排名
   */
  async getMyRanking(
    period: 'all' | 'week' | 'month' = 'all'
  ): Promise<{ rank: number; score: number; winCount: number; gameCount: number }> {
    // 前端的 'week' 需要映射到后端的 'weekly'
    const periodMap: Record<string, string> = {
      'all': 'all',
      'week': 'weekly',
      'month': 'monthly'
    }
    const backendPeriod = periodMap[period] || 'all'

    return await axiosInstance.get<any>(
      '/flying-flower/games/leaderboard/my-ranking',
      { params: { period: backendPeriod } }
    ) as unknown as { rank: number; score: number; winCount: number; gameCount: number }
  },

  /**
   * 获取我的游戏统计
   */
  async getMyStats(): Promise<GameStats> {
    return await axiosInstance.get<any>(
      '/flying-flower/games/stats/my'
    ) as unknown as GameStats
  },

  /**
   * 获取全局游戏统计
   */
  async getGlobalStats(): Promise<{
    totalGames: number
    totalPlayers: number
    todayGames: number
    activePlayers: number
  }> {
    return await axiosInstance.get<any>(
      '/flying-flower/games/stats/global'
    ) as unknown as {
      totalGames: number
      totalPlayers: number
      todayGames: number
      activePlayers: number
    }
  },
}

export default flyingFlowerService
