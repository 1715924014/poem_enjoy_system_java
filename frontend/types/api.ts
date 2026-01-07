// API响应类型定义
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 分页响应类型
export interface PageResponse<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}

// 认证相关类型
export interface LoginRequest {
  phone: string
  code: string
}

export interface LoginResponse {
  userId: number
  username: string
  token: string
  refreshToken: string
  isNewUser: boolean
}

export interface SendSmsRequest {
  phone: string
  type: 'login' | 'bind'
}

// 用户相关类型
export interface User {
  userId: number  // 后端返回的是 userId 不是 id
  phone?: string
  username: string
  nickname?: string
  avatar?: string
  bio?: string
  gender?: 'male' | 'female'
  birthday?: string
  level: number
  exp: number
  followerCount: number
  followingCount: number
  isFollowing?: boolean
  createdAt: string
}

export interface UpdateUserRequest {
  username?: string  // 昵称（后端字段是username）
  avatar?: string
  bio?: string
  gender?: number  // 0-未知 1-男 2-女
  location?: string  // 地理位置
}

// 诗词相关类型
export interface Poem {
  id: number
  title: string
  author: string
  dynasty: string
  content: string
  category: string
  theme?: string
  viewCount?: number
  collected?: boolean
  translation?: string // 译文
  annotations?: Annotation[] // 注释列表
  appreciation?: string // 赏析
}

// 注释对象
export interface Annotation {
  word: string // 词语
  meaning: string // 解释
}

export interface PoemListParams {
  page?: number
  pageSize?: number
  author?: string
  dynasty?: string
  title?: string
  category?: string
}

export interface DailyPoemResponse {
  poem: Poem
  date: string
}

// 帖子相关类型
export interface Post {
  id: number
  type: 'discussion' | 'appreciation' | 'creation'
  title: string
  content: string
  author: {
    id: number
    username: string
    avatar?: string
  }
  images?: string[]
  tags?: string[]
  likeCount: number
  liked?: boolean  // 后端返回的是 liked (小写)
  commentCount: number
  viewCount: number
  createdAt: string
}

export interface CreatePostRequest {
  type: 'discussion' | 'appreciation' | 'creation'
  title: string
  content: string
  images?: string[]
  tags?: string[]
  isPublic?: boolean
}

export interface PostListParams {
  page?: number
  pageSize?: number
  type?: string
  userId?: number
  tag?: string
  sort?: 'latest' | 'hot'
}

// 评论相关类型
export interface Comment {
  id: number
  content: string
  parentId: number
  author: {
    id: number
    username: string
    avatar?: string
  }
  likeCount: number
  liked?: boolean  // 后端返回的是 liked (小写)
  createdAt: string
  replies?: Comment[]
}

export interface CreateCommentRequest {
  content: string
  parentId: number
  replyToId?: number  // 回复具体评论时，需要指定被回复的评论ID
  images?: string[]   // 可选的图片数组
}

// 作品相关类型
export interface Work {
  id: number
  title: string
  content?: string  // 完整内容(详情页有)
  contentPreview?: string  // 内容预览(列表页有,前100字)
  author: {
    id: number
    username: string
    avatar?: string
    level?: number
  }
  cipai?: string  // 词牌名
  category?: string  // 分类
  status: 'draft' | 'published'
  likeCount: number
  commentCount: number
  collectCount: number
  viewCount: number
  isLiked?: boolean  // 用户是否点赞
  isCollected?: boolean  // 用户是否收藏
  createdAt: string
  publishedAt?: string
  updatedAt?: string
}

export interface CreateWorkRequest {
  title: string
  content: string
  cipai?: string  // 词牌名(可选)
  status?: 'draft' | 'published'  // draft草稿/published发布
}

// 飞花令游戏相关类型
export interface FlyingFlowerGame {
  id: number
  mode: 'ai' | 'pvp'
  keyword: string
  roomCode?: string
  status: 'waiting' | 'playing' | 'finished'
  players?: Array<{
    id: number
    userId: number
    username: string
    avatar?: string
  }>
  currentRound?: number
  currentPlayerId?: number
  winnerId?: number
  finishReason?: string
  startedAt?: string
  finishedAt?: string
  createdAt: string
  recentRounds?: RoundVO[]
}

export interface CreateGameRequest {
  mode: 'ai' | 'pvp'
  keyword: string
}

export interface SubmitPoemRequest {
  content: string  // 后端期望的字段名是 content，不是 poem
}

// 单个回合提交记录（后端 RoundVO）
export interface RoundVO {
  id: number
  roundNumber: number
  playerId: number
  playerName: string
  playerAvatar?: string
  isAi: boolean
  content: string
  isValid: boolean
  poemTitle?: string
  poemAuthor?: string
  poemDynasty?: string
  invalidReason?: string
  duration?: number
  createdAt: string
}

// 当前回合信息（包含所有提交）
export interface GameRound {
  roundNumber: number
  currentPlayerId: number
  currentPlayerName: string
  isAiTurn: boolean
  submissions: RoundVO[]
  startedAt?: string
}

export interface LeaderboardEntry {
  rank: number
  user: {
    id: number
    username: string
    avatar?: string
  }
  score: number
  winCount: number
  gameCount: number
}

export interface GameStats {
  totalGames: number
  winCount: number
  loseCount: number
  winRate: number
  totalScore: number
  avgScore: number
}

// 成就相关类型
export interface Achievement {
  id: number
  name: string
  description: string
  type: 'CREATION' | 'SOCIAL' | 'GAME' | 'ACTIVITY'
  icon?: string
  achievedAt?: string
  rewardExp?: number
}

// 通知相关类型
export interface Notification {
  id: number
  type: 'like' | 'comment' | 'follow' | 'system'
  title: string
  content: string
  isRead: boolean
  createdAt: string
}

// 搜索相关类型
export interface SearchParams {
  q: string
  page?: number
  pageSize?: number
}

// 词牌相关类型
export interface Cipai {
  id: number
  name: string
  description?: string
  pattern?: string
  examples?: string[]
}
