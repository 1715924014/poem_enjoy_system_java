sequenceDiagram
    autonumber
    
    participant U as 用户
    participant F as 前端Web/App
    participant G as API Gateway
    participant A as Auth Service
    participant PS as Post Service
    participant WS as Work Service
    particle FS as FlyingFlower Service
    participant NS as Notification Service
    participant AS as Achievement Service
    participant AI as AI Service
    participant DB as MySQL Database
    participant Cache as Redis Cache
    participant OSS as 对象存储OSS
    participant SMS as 短信服务

    %% ==================== 用户登录流程 ====================
    rect rgb(227, 242, 253)
        Note over U,SMS: 场景1: 用户登录流程
        U->>F: 点击手机号登录
        F->>G: POST /api/auth/sms/send
        G->>A: 请求发送验证码
        A->>DB: 检查phone是否存在
        DB-->>A: 返回用户信息
        A->>SMS: 发送验证码
        SMS-->>A: 发送成功
        A->>DB: 保存验证码记录(sms_code表)
        A-->>F: 返回过期时间
        F-->>U: 提示验证码已发送
        
        U->>F: 输入验证码并提交
        F->>G: POST /api/auth/phone/login
        G->>A: 验证登录请求
        A->>DB: 校验验证码(sms_code表)
        DB-->>A: 验证码有效
        
        alt 用户不存在
            A->>DB: INSERT INTO user
            A->>DB: INSERT INTO user_stats
            A->>DB: INSERT INTO login_streak
        end
        
        A->>A: 生成JWT Token
        A->>DB: INSERT INTO login_history
        A->>DB: UPDATE login_streak
        A->>Cache: 缓存用户session
        A-->>F: 返回token和用户信息
        F->>F: 存储token到localStorage
        F-->>U: 登录成功,跳转首页
    end

    %% ==================== 浏览诗词并收藏 ====================
    rect rgb(232, 245, 233)
        Note over U,Cache: 场景2: 浏览诗词并收藏
        U->>F: 进入藏经阁
        F->>G: GET /api/poems/daily
        G->>Cache: 查询今日诗词缓存
        
        alt 缓存未命中
            G->>DB: SELECT FROM daily_poem
            DB-->>G: 返回诗词数据
            G->>Cache: 缓存今日诗词(24小时)
        end
        
        Cache-->>F: 返回诗词数据
        F-->>U: 展示每日一诗
        
        U->>F: 筛选"唐诗-写景"
        F->>G: GET /api/poems?dynasty=唐&theme=写景
        G->>DB: SELECT FROM poem WHERE...
        DB-->>G: 返回诗词列表
        G-->>F: 返回分页数据
        F-->>U: 展示筛选结果
        
        U->>F: 点击诗词详情
        F->>G: GET /api/poems/:id
        G->>DB: SELECT FROM poem
        G->>DB: UPDATE view_count
        G->>DB: INSERT INTO view_history
        DB-->>G: 返回完整诗词信息
        G-->>F: 返回诗词详情(含译文/注释)
        F-->>U: 展示详情弹窗
        
        U->>F: 点击收藏按钮
        F->>G: POST /api/poems/:id/collect
        G->>A: 验证Token
        A-->>G: 用户已认证
        G->>DB: INSERT INTO collection
        G->>DB: UPDATE poem.collect_count
        DB-->>G: 收藏成功
        G->>Cache: 更新用户收藏缓存
        G-->>F: 返回成功
        F-->>U: 提示"已收藏"
    end

    %% ==================== 发布帖子流程 ====================
    rect rgb(243, 229, 245)
        Note over U,AS: 场景3: 发布帖子并获得经验
        U->>F: 点击发布帖子
        F-->>U: 展示发布表单
        U->>F: 填写标题/内容/上传图片
        
        opt 上传图片
            F->>OSS: 上传图片文件
            OSS-->>F: 返回图片URL
        end
        
        U->>F: 点击发布
        F->>G: POST /api/posts
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>PS: 创建帖子请求
        PS->>AI: 敏感词检测
        AI-->>PS: 检测结果(level=1,替换词)
        
        alt 严重违规(level=3)
            PS-->>F: 返回错误"内容违规"
            F-->>U: 提示发布失败
        else 轻度违规(level=1)
            PS->>PS: 替换敏感词
            PS->>DB: INSERT INTO post
            PS->>DB: Trigger自动更新user_stats
            DB-->>PS: 帖子创建成功
            
            PS->>AS: 触发成就检查
            AS->>DB: SELECT FROM user_stats
            DB-->>AS: posts_count=10
            
            alt 满足成就条件
                AS->>DB: INSERT INTO user_achievement
                AS->>DB: UPDATE user.exp
                AS->>NS: 发送成就通知
            end
            
            PS-->>F: 返回帖子信息
            F-->>U: 提示"发布成功"
        end
    end

    %% ==================== 评论与通知 ====================
    rect rgb(255, 243, 224)
        Note over U,NS: 场景4: 评论帖子并触发通知
        U->>F: 浏览帖子详情
        F->>G: GET /api/posts/:id
        G->>DB: SELECT FROM post
        G->>DB: UPDATE post.view_count
        DB-->>G: 返回帖子数据
        G-->>F: 返回详情
        
        U->>F: 点击评论
        F-->>U: 展开评论框
        U->>F: 输入评论内容并提交
        F->>G: POST /api/posts/:postId/comments
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>PS: 创建评论请求
        PS->>AI: 敏感词检测
        AI-->>PS: 内容安全
        PS->>DB: INSERT INTO comment
        PS->>DB: Trigger自动更新post.comment_count
        PS->>DB: Trigger自动更新user_stats.comments_count
        DB-->>PS: 评论创建成功
        
        PS->>NS: 发送评论通知
        NS->>DB: SELECT FROM post(获取作者信息)
        NS->>DB: INSERT INTO notification
        NS->>Cache: 更新未读消息计数
        
        opt 推送通知
            NS->>U: 推送App通知(异步)
        end
        
        PS-->>F: 返回评论数据
        F-->>U: 评论发布成功
    end

    %% ==================== 创作与AI辅助 ====================
    rect rgb(224, 242, 241)
        Note over U,AI: 场景5: 创作诗词并AI检查
        U->>F: 进入笔架山
        F->>G: GET /api/cipai
        G->>Cache: 查询词牌列表缓存
        
        alt 缓存未命中
            G->>DB: SELECT FROM cipai
            DB-->>G: 返回词牌列表
            G->>Cache: 缓存词牌数据
        end
        
        Cache-->>F: 返回词牌列表
        F-->>U: 展示词牌选择
        
        U->>F: 选择"水调歌头"
        F->>G: GET /api/cipai/水调歌头
        G->>DB: SELECT FROM cipai
        DB-->>G: 返回格律信息
        G-->>F: 返回词牌详情
        F-->>U: 显示格律参考
        
        U->>F: 填写诗词内容
        U->>F: 点击"AI检查"
        F->>G: POST /api/works/check-meter
        G->>AI: 调用格律检查模型
        AI->>AI: 分析平仄/押韵
        AI-->>G: 返回检查结果
        G-->>F: 返回建议列表
        F-->>U: 展示改进建议
        
        U->>F: 修改后点击"发布"
        F->>G: POST /api/works
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>WS: 创建作品请求
        WS->>DB: INSERT INTO work(status=published)
        WS->>DB: Trigger自动更新user_stats.works_count
        WS->>DB: UPDATE user.exp
        DB-->>WS: 作品发布成功
        
        WS->>AS: 检查创作成就
        AS->>DB: SELECT works_count
        
        alt 首次发布
            AS->>DB: INSERT user_achievement(first_work)
            AS->>NS: 发送成就通知
            NS->>DB: INSERT notification
        end
        
        WS-->>F: 返回作品信息
        F-->>U: 提示"发布成功"
    end

    %% ==================== 飞花令游戏 ====================
    rect rgb(255, 235, 238)
        Note over U,AS: 场景6: 飞花令人机对战
        U->>F: 进入飞花令广场
        F->>G: GET /api/flying-flower/leaderboard?period=daily
        G->>Cache: 查询排行榜缓存
        
        alt 缓存未命中
            G->>DB: SELECT FROM flying_flower_leaderboard
            DB-->>G: 返回排行数据
            G->>Cache: 缓存排行榜(1小时)
        end
        
        Cache-->>F: 返回排行榜
        F-->>U: 展示今日排行
        
        U->>F: 选择"月"字,点击人机对战
        F->>G: POST /api/flying-flower/games
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>FS: 创建游戏请求
        FS->>DB: INSERT INTO flying_flower_game
        FS->>DB: INSERT INTO flying_flower_player(×2)
        DB-->>FS: 游戏创建成功
        FS-->>F: 返回游戏ID和状态
        F-->>U: 游戏开始,玩家先手
        
        loop 游戏回合
            U->>F: 提交诗句"明月几时有"
            F->>G: POST /api/flying-flower/games/:id/submit
            G->>FS: 验证诗句请求
            
            FS->>AI: 验证诗句有效性
            AI->>AI: 检查是否包含"月"
            AI->>AI: 检查是否为古诗
            AI->>AI: 检查是否已使用
            AI-->>FS: 验证通过
            
            FS->>DB: INSERT INTO flying_flower_round
            FS->>DB: UPDATE flying_flower_game.current_round
            DB-->>FS: 回合保存成功
            FS-->>F: 返回"有效",等待AI
            F-->>U: 显示你的诗句
            
            FS->>AI: AI生成诗句
            AI->>AI: 基于关键字检索诗库
            AI-->>FS: "海上生明月"
            FS->>DB: INSERT INTO flying_flower_round
            FS-->>F: 推送AI诗句
            F-->>U: 显示AI回合
        end
        
        alt 玩家输入无效诗句
            FS->>DB: UPDATE flying_flower_game(status=finished)
            FS->>DB: INSERT flying_flower_leaderboard
            FS->>Cache: 更新排行榜缓存
            
            FS->>AS: 检查游戏成就
            AS->>DB: SELECT FROM flying_flower_leaderboard
            
            alt 单场20回合
                AS->>DB: INSERT user_achievement(feihua_rounds_20)
                AS->>DB: UPDATE user.exp
                AS->>NS: 发送成就通知
            end
            
            FS-->>F: 返回游戏结果
            F-->>U: 显示"游戏结束,AI获胜"
        end
    end

    %% ==================== 关注与推荐 ====================
    rect rgb(232, 234, 246)
        Note over U,NS: 场景7: 关注用户流程
        U->>F: 浏览诗友推荐
        F->>G: GET /api/users/recommendations
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>DB: 推荐算法查询
        Note right of G: 基于共同关注/兴趣标签<br/>排除已关注用户
        DB-->>G: 返回推荐用户列表
        G-->>F: 返回推荐数据
        F-->>U: 展示推荐诗友
        
        U->>F: 点击关注按钮
        F->>G: POST /api/users/:userId/follow
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>DB: INSERT INTO user_follow
        G->>DB: Trigger自动更新双方stats
        DB-->>G: 关注成功
        
        G->>NS: 发送关注通知
        NS->>DB: INSERT INTO notification
        NS->>Cache: 更新未读消息
        NS-->>G: 通知发送成功
        
        G->>AS: 检查社交成就
        AS->>DB: SELECT following_count
        
        alt 首次关注
            AS->>DB: INSERT user_achievement(first_follow)
            AS->>NS: 发送成就通知
        end
        
        G-->>F: 返回关注状态
        F-->>U: 按钮变为"已关注"
    end

    %% ==================== 查看个人中心 ====================
    rect rgb(224, 247, 250)
        Note over U,Cache: 场景8: 查看个人中心
        U->>F: 点击"我的"
        F->>G: GET /api/users/me
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>Cache: 查询用户信息缓存
        
        alt 缓存未命中
            G->>DB: SELECT FROM user
            G->>DB: SELECT FROM user_stats
            G->>DB: SELECT FROM user_level_config
            DB-->>G: 返回完整用户信息
            G->>Cache: 缓存用户信息(30分钟)
        end
        
        Cache-->>F: 返回用户数据
        F-->>U: 展示个人信息卡
        
        U->>F: 点击"我的成就"
        F->>G: GET /api/users/me/achievements
        G->>DB: SELECT FROM user_achievement
        G->>DB: JOIN achievement_config
        DB-->>G: 返回成就列表
        G-->>F: 返回成就数据
        F-->>U: 展示成就墙
        
        U->>F: 点击"消息通知"
        F->>G: GET /api/notifications?is_read=0
        G->>Cache: 查询未读消息缓存
        Cache-->>G: 返回未读列表
        G-->>F: 返回通知数据
        F-->>U: 展示消息列表(带红点)
        
        U->>F: 点击某条通知
        F->>G: PATCH /api/notifications/:id/read
        G->>DB: UPDATE notification SET is_read=1
        G->>Cache: 更新未读计数
        DB-->>G: 标记成功
        G-->>F: 返回成功
        F->>F: 跳转到相关内容
    end

    %% ==================== 举报处理 ====================
    rect rgb(255, 249, 196)
        Note over U,NS: 场景9: 举报内容与管理员处理
        U->>F: 点击帖子"举报"按钮
        F-->>U: 展示举报表单
        U->>F: 选择举报原因并提交
        F->>G: POST /api/reports
        G->>A: 验证Token
        A-->>G: 用户已认证
        
        G->>DB: INSERT INTO report
        DB-->>G: 举报提交成功
        G->>NS: 通知管理员(异步)
        NS->>DB: SELECT FROM admin
        NS->>DB: INSERT notification(type=system)
        G-->>F: 返回成功
        F-->>U: 提示"已提交举报"
        
        Note over U,NS: --- 管理员处理 ---
        
        U->>F: 管理员登录后台
        F->>G: GET /api/admin/reports?status=pending
        G->>A: 验证管理员权限
        A-->>G: 权限验证通过
        G->>DB: SELECT FROM report
        DB-->>G: 返回待处理举报
        G-->>F: 返回举报列表
        F-->>U: 展示举报管理页面
        
        U->>F: 选择"删除内容"
        F->>G: POST /api/admin/reports/:id/handle
        G->>A: 验证管理员权限
        A-->>G: 权限验证通过
        
        G->>DB: UPDATE report SET status=resolved
        G->>DB: UPDATE post SET status=0(deleted)
        G->>DB: INSERT INTO operation_log
        DB-->>G: 处理完成
        
        G->>NS: 通知举报者
        NS->>DB: INSERT notification
        G->>NS: 通知被举报者
        NS->>DB: INSERT notification
        
        G-->>F: 返回处理结果
        F-->>U: 提示"处理完成"
    end