graph TB
    Start([用户访问系统]) --> CheckLogin{是否登录?}
    
    CheckLogin -->|未登录| GuestMode[游客模式]
    CheckLogin -->|已登录| UserMode[用户模式]
    
    GuestMode --> GuestFunc[可浏览内容<br/>不可互动]
    GuestFunc --> LoginPrompt{需要互动功能?}
    LoginPrompt -->|是| LoginEntry[跳转登录]
    LoginPrompt -->|否| Continue1[继续浏览]
    
    %% 登录流程
    LoginEntry --> LoginChoice{选择登录方式}
    LoginChoice -->|微信登录| WechatAuth[微信授权]
    LoginChoice -->|手机登录| PhoneAuth[手机号验证]
    
    WechatAuth --> GetOpenid[获取openid]
    GetOpenid --> CheckUserExist{用户是否存在?}
    CheckUserExist -->|否| CreateUser[创建新用户]
    CheckUserExist -->|是| LoginSuccess
    CreateUser --> InitUserData[初始化用户数据<br/>user_stats/login_streak]
    
    PhoneAuth --> SendSMS[发送验证码]
    SendSMS --> VerifyCode{验证码正确?}
    VerifyCode -->|否| SendSMS
    VerifyCode -->|是| CheckPhone{手机号是否存在?}
    CheckPhone -->|否| CreateUser
    CheckPhone -->|是| LoginSuccess
    
    InitUserData --> LoginSuccess[登录成功]
    LoginSuccess --> IssueToken[发放JWT Token]
    IssueToken --> RecordLogin[记录登录历史]
    RecordLogin --> UpdateStreak[更新连续登录]
    UpdateStreak --> UserMode
    
    %% 用户模式主导航
    UserMode --> MainNav{选择模块}
    MainNav -->|藏经阁| Library[诗词库模块]
    MainNav -->|兰亭| Forum[论坛模块]
    MainNav -->|笔架山| Creation[创作模块]
    MainNav -->|我的| Profile[个人中心]
    MainNav -->|搜索| Search[全局搜索]
    
    %% 藏经阁流程
    Library --> LibAction{选择操作}
    LibAction -->|浏览列表| PoemList[获取诗词列表]
    LibAction -->|筛选| PoemFilter[按朝代/分类/主题]
    LibAction -->|搜索| PoemSearch[关键词搜索]
    LibAction -->|每日一诗| DailyPoem[获取今日推荐]
    
    PoemList --> PoemDetail{点击详情?}
    PoemFilter --> PoemList
    PoemSearch --> RecordSearchHistory[记录搜索历史]
    RecordSearchHistory --> PoemList
    
    PoemDetail -->|是| ShowPoem[展示诗词详情]
    ShowPoem --> PoemAction{选择操作}
    PoemAction -->|查看译文| ShowTranslation[显示译文注释]
    PoemAction -->|AI伴读| AIAnalysis[AI分析诗词]
    PoemAction -->|朗诵| TTS[TTS朗读]
    PoemAction -->|收藏| CollectPoem[添加收藏记录]
    PoemAction -->|分享| SharePoem[生成分享链接]
    
    CollectPoem --> UpdatePoemStats[更新诗词收藏数]
    SharePoem --> RecordShare[记录分享数据]
    
    %% 论坛流程
    Forum --> ForumNav{选择板块}
    ForumNav -->|主题讨论| Discussion[讨论区]
    ForumNav -->|飞花令| FlyingFlower[飞花令广场]
    ForumNav -->|诗友会| Friends[诗友推荐]
    
    Discussion --> PostList[获取帖子列表]
    PostList --> PostFilter{筛选排序}
    PostFilter -->|按类型| FilterType[discussion/appreciation/creation]
    PostFilter -->|按排序| FilterSort[最新/最热/精华]
    FilterType --> PostList
    FilterSort --> PostList
    
    PostList --> PostAction{选择操作}
    PostAction -->|查看帖子| ViewPost[帖子详情]
    PostAction -->|发布新帖| CreatePost[创建帖子表单]
    
    ViewPost --> RecordView[记录浏览历史<br/>更新浏览数]
    RecordView --> PostDetailAction{选择操作}
    PostDetailAction -->|点赞| LikePost[点赞/取消点赞]
    PostDetailAction -->|评论| CommentPost[发表评论]
    PostDetailAction -->|收藏| CollectPost[收藏帖子]
    PostDetailAction -->|分享| SharePost[分享帖子]
    PostDetailAction -->|举报| ReportPost[提交举报]
    
    LikePost --> UpdateLikeRecord[更新like_record表]
    UpdateLikeRecord --> SendNotification[发送点赞通知]
    SendNotification --> UpdatePostStats[更新帖子统计]
    
    CommentPost --> SensitiveCheck{敏感词检测}
    SensitiveCheck -->|通过| SaveComment[保存评论]
    SensitiveCheck -->|轻度| ReplaceWord[替换敏感词]
    SensitiveCheck -->|重度| RejectComment[拒绝发布]
    ReplaceWord --> SaveComment
    SaveComment --> TriggerComment[触发器更新统计]
    TriggerComment --> SendCommentNotify[发送评论通知]
    
    CreatePost --> FillPostForm[填写标题/内容/标签]
    FillPostForm --> UploadImages{上传图片?}
    UploadImages -->|是| UploadToOSS[上传到OSS]
    UploadImages -->|否| PostSensitiveCheck
    UploadToOSS --> PostSensitiveCheck{内容审核}
    PostSensitiveCheck -->|通过| PublishPost[发布帖子]
    PostSensitiveCheck -->|需审核| PendingReview[进入审核队列]
    PostSensitiveCheck -->|拒绝| RejectPost[拒绝发布]
    PublishPost --> UpdateUserStats1[更新用户统计]
    UpdateUserStats1 --> AddExp1[增加经验值]
    
    %% 飞花令流程
    FlyingFlower --> GameMode{选择模式}
    GameMode -->|人机对战| AIMode[AI模式]
    GameMode -->|匹配诗友| PVPMode[PVP模式]
    GameMode -->|查看排行| Leaderboard[飞花令排行榜]
    
    AIMode --> SelectKeyword[选择关键字]
    SelectKeyword --> CreateGame[创建游戏记录]
    CreateGame --> CreatePlayer[创建玩家记录]
    CreatePlayer --> GameStart[游戏开始]
    
    GameStart --> PlayerTurn{轮到谁?}
    PlayerTurn -->|玩家| PlayerSubmit[玩家提交诗句]
    PlayerTurn -->|AI| AISubmit[AI生成诗句]
    
    PlayerSubmit --> ValidatePoem{验证诗句}
    ValidatePoem -->|检查关键字| CheckKeyword{包含关键字?}
    ValidatePoem -->|检查重复| CheckDuplicate{是否重复?}
    ValidatePoem -->|检查来源| CheckSource{是否古诗?}
    
    CheckKeyword -->|否| InvalidPoem[诗句无效]
    CheckDuplicate -->|是| InvalidPoem
    CheckSource -->|否| InvalidPoem
    CheckKeyword -->|是| ValidPoem
    CheckDuplicate -->|否| ValidPoem
    CheckSource -->|是| ValidPoem
    
    InvalidPoem --> GameOver{是否结束?}
    ValidPoem --> SaveRound[保存回合记录]
    SaveRound --> NextTurn[切换玩家]
    NextTurn --> PlayerTurn
    
    AISubmit --> SaveRound
    
    GameOver -->|是| UpdateGameStatus[更新游戏状态]
    UpdateGameStatus --> SaveLeaderboard[更新排行榜]
    SaveLeaderboard --> CheckAchievement[检查成就]
    CheckAchievement --> UnlockAchieve{解锁成就?}
    UnlockAchieve -->|是| SaveAchievement[保存成就记录]
    UnlockAchieve -->|否| GameEnd
    SaveAchievement --> SendAchieveNotify[发送成就通知]
    SendAchieveNotify --> RewardExp[奖励经验值]
    RewardExp --> GameEnd[游戏结束]
    
    PVPMode --> CreateRoom[创建房间]
    CreateRoom --> WaitPlayer[等待玩家加入]
    WaitPlayer --> PlayerJoin{玩家加入?}
    PlayerJoin -->|超时| CancelGame[取消游戏]
    PlayerJoin -->|成功| GameStart
    
    %% 创作流程
    Creation --> CreationAction{选择操作}
    CreationAction -->|新建作品| NewWork[创建作品表单]
    CreationAction -->|我的作品| MyWorks[作品列表]
    
    NewWork --> FillWork[填写标题/内容]
    FillWork --> SelectCipai{选择词牌?}
    SelectCipai -->|是| GetCipai[获取词牌格律]
    SelectCipai -->|否| AICheck
    GetCipai --> ShowPattern[显示格律参考]
    ShowPattern --> AICheck{AI检查?}
    
    AICheck -->|是| CheckMeter[检查平仄押韵]
    AICheck -->|否| SaveWork
    CheckMeter --> ShowSuggestion[显示改进建议]
    ShowSuggestion --> SaveWork{保存操作}
    
    SaveWork -->|保存草稿| SaveDraft[status=draft]
    SaveWork -->|发布作品| PublishWork[status=published]
    
    SaveDraft --> UpdateWork[保存到work表]
    PublishWork --> WorkSensitiveCheck{内容审核}
    WorkSensitiveCheck -->|通过| UpdateWork
    WorkSensitiveCheck -->|拒绝| RejectWork[拒绝发布]
    UpdateWork --> TriggerWork[触发器更新统计]
    TriggerWork --> AddExp2[增加经验值]
    
    MyWorks --> WorkList[获取作品列表]
    WorkList --> WorkOp{选择操作}
    WorkOp -->|编辑| EditWork[编辑作品]
    WorkOp -->|删除| DeleteWork[删除作品]
    WorkOp -->|查看数据| ViewStats[查看统计数据]
    
    EditWork --> FillWork
    DeleteWork --> TriggerDelete[触发器更新统计]
    
    %% 诗友会流程
    Friends --> FriendAction{选择操作}
    FriendAction -->|推荐诗友| GetRecommend[推荐算法]
    FriendAction -->|关注| FollowUser[添加关注记录]
    
    GetRecommend --> CalcSimilarity[计算用户相似度]
    CalcSimilarity --> ShowRecommend[显示推荐列表]
    
    FollowUser --> SaveFollow[保存follow记录]
    SaveFollow --> TriggerFollow[触发器更新统计]
    TriggerFollow --> SendFollowNotify[发送关注通知]
    
    %% 个人中心流程
    Profile --> ProfileNav{选择功能}
    ProfileNav -->|个人信息| ViewProfile[查看资料]
    ProfileNav -->|我的作品| MyWorksList[作品列表]
    ProfileNav -->|我的收藏| MyCollection[收藏列表]
    ProfileNav -->|我的帖子| MyPosts[帖子列表]
    ProfileNav -->|我的关注| MyFollowing[关注列表]
    ProfileNav -->|我的粉丝| MyFollowers[粉丝列表]
    ProfileNav -->|我的成就| MyAchievement[成就列表]
    ProfileNav -->|消息通知| Notification[通知列表]
    
    ViewProfile --> EditProfile{编辑资料?}
    EditProfile -->|是| UpdateProfile[更新用户信息]
    EditProfile -->|否| ProfileNav
    UpdateProfile --> UploadAvatar{上传头像?}
    UploadAvatar -->|是| UploadToOSS
    UploadAvatar -->|否| SaveProfile[保存资料]
    
    MyCollection --> FilterCollection{筛选类型}
    FilterCollection -->|诗词| CollectionPoem[诗词收藏]
    FilterCollection -->|帖子| CollectionPost[帖子收藏]
    FilterCollection -->|作品| CollectionWork[作品收藏]
    
    Notification --> NotifyAction{选择操作}
    NotifyAction -->|查看| ReadNotify[标记已读]
    NotifyAction -->|跳转| GotoTarget[跳转到相关内容]
    
    %% 全局搜索流程
    Search --> SearchType{搜索类型}
    SearchType -->|诗词| SearchPoem[搜索诗词]
    SearchType -->|帖子| SearchPost[搜索帖子]
    SearchType -->|用户| SearchUser[搜索用户]
    SearchType -->|全部| SearchAll[全局搜索]
    
    SearchPoem --> FullTextSearch[全文检索]
    FullTextSearch --> RecordSearchHistory
    SearchPost --> FullTextSearch
    SearchUser --> QueryUser[查询用户]
    QueryUser --> RecordSearchHistory
    SearchAll --> FullTextSearch
    
    %% 管理功能流程
    UserMode -.->|管理员| AdminPanel[管理面板]
    AdminPanel --> AdminFunc{管理功能}
    AdminFunc -->|审核内容| ReviewContent[内容审核]
    AdminFunc -->|处理举报| HandleReport[处理举报]
    AdminFunc -->|用户管理| ManageUser[用户管理]
    AdminFunc -->|敏感词管理| ManageSensitive[敏感词配置]
    
    HandleReport --> ReportAction{处理操作}
    ReportAction -->|删除内容| DeleteContent[删除违规内容]
    ReportAction -->|警告用户| WarnUser[发送警告]
    ReportAction -->|封禁用户| BanUser[封禁账号]
    ReportAction -->|驳回举报| RejectReport[驳回举报]
    
    DeleteContent --> RecordOperation[记录操作日志]
    WarnUser --> RecordOperation
    BanUser --> RecordOperation
    RejectReport --> RecordOperation
    
    %% 经验等级系统
    AddExp1 --> CheckLevelUp{经验是否升级?}
    AddExp2 --> CheckLevelUp
    RewardExp --> CheckLevelUp
    CheckLevelUp -->|是| LevelUp[提升等级]
    CheckLevelUp -->|否| Continue2[继续]
    LevelUp --> SendLevelNotify[发送升级通知]
    SendLevelNotify --> UnlockPrivilege[解锁等级特权]
    
    %% 样式定义
    classDef authClass fill:#e3f2fd,stroke:#1976d2,stroke-width:2px
    classDef moduleClass fill:#f3e5f5,stroke:#7b1fa2,stroke-width:2px
    classDef actionClass fill:#e8f5e9,stroke:#388e3c,stroke-width:2px
    classDef checkClass fill:#fff3e0,stroke:#f57c00,stroke-width:2px
    classDef errorClass fill:#ffebee,stroke:#c62828,stroke-width:2px
    classDef successClass fill:#e0f2f1,stroke:#00897b,stroke-width:2px
    
    class LoginEntry,WechatAuth,PhoneAuth,LoginSuccess authClass
    class Library,Forum,Creation,Profile,Search moduleClass
    class CreatePost,PublishWork,FollowUser,CollectPoem actionClass
    class CheckLogin,SensitiveCheck,ValidatePoem,CheckLevelUp checkClass
    class RejectComment,RejectPost,InvalidPoem errorClass
    class UnlockAchieve,LevelUp,GameEnd successClass