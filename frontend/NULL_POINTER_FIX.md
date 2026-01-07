# 飞花令游戏 NullPointerException 修复

## 错误信息

```
java.lang.NullPointerException: null
	at com.poetry.forum.service.impl.FlyingFlowerRoundServiceImpl.submitPoem(FlyingFlowerRoundServiceImpl.java:73)
```

## 根本原因

### 问题1: 空指针检查缺失

在 `FlyingFlowerRoundServiceImpl.java:73`，代码直接调用了 `game.getCurrentPlayerId().equals(userId)`：

```java
// ❌ 错误代码
if (!game.getCurrentPlayerId().equals(userId)) {
    throw new BusinessException("还未轮到你");
}
```

当 AI 先手时，`currentPlayerId` 设置为 `null`（表示 AI 的回合），导致 `NullPointerException`。

### 问题2: switchToHumanPlayer 方法不完整

当 AI 先手时，`switchToHumanPlayer` 方法试图从回合记录中查找人类玩家，但此时还没有人类玩家的回合记录，导致无法设置 `currentPlayerId`。

## 修复方案

### ✅ 修复1: 添加空指针检查

**文件**: `FlyingFlowerRoundServiceImpl.java`

```java
// ✅ 修复后
// 3. 验证当前轮到该玩家
Long currentPlayerId = game.getCurrentPlayerId();
if (currentPlayerId == null || !currentPlayerId.equals(userId)) {
    throw new BusinessException("还未轮到你");
}
```

### ✅ 修复2: 完善switchToHumanPlayer方法

**文件**: `AIPoemServiceImpl.java`

**添加导入**:
```java
import com.poetry.forum.entity.FlyingFlowerPlayer;
import com.poetry.forum.mapper.FlyingFlowerPlayerMapper;
```

**注入Mapper**:
```java
@Autowired
private FlyingFlowerPlayerMapper playerMapper;
```

**改进方法逻辑**:
```java
private void switchToHumanPlayer(FlyingFlowerGame game) {
    // 先尝试从回合记录中查找
    QueryWrapper<FlyingFlowerRound> roundWrapper = new QueryWrapper<>();
    roundWrapper.eq("game_id", game.getId())
            .eq("is_ai", false);

    List<FlyingFlowerRound> humanRounds = roundMapper.selectList(roundWrapper);

    if (!humanRounds.isEmpty()) {
        // 获取人类玩家的ID
        game.setCurrentPlayerId(humanRounds.get(0).getPlayerId());
    } else {
        // 如果没有回合记录（AI先手的情况），从玩家表中查询
        QueryWrapper<FlyingFlowerPlayer> playerWrapper = new QueryWrapper<>();
        playerWrapper.eq("game_id", game.getId())
                .eq("is_ai", false);
        FlyingFlowerPlayer humanPlayer = playerMapper.selectOne(playerWrapper);
        if (humanPlayer != null) {
            game.setCurrentPlayerId(humanPlayer.getUserId());
        }
    }
}
```

## 游戏流程说明

### 玩家先手的情况

1. 创建游戏：`currentPlayerId = userId`
2. 玩家提交诗句 → 验证通过
3. AI 出招 → 创建AI回合记录
4. `switchToHumanPlayer` → 从回合记录中找到玩家ID
5. `currentPlayerId = userId`
6. 玩家可以继续提交

### AI先手的情况（已修复）

1. 创建游戏：`currentPlayerId = null` (表示AI回合)
2. AI 出招 → 创建AI回合记录
3. `switchToHumanPlayer` → 从玩家表中找到人类玩家
4. `currentPlayerId = userId`
5. 玩家可以提交诗句

## 测试验证

### 重启后端服务

```bash
# 停止Spring Boot应用
# 重新启动
mvn spring-boot:run
```

### 测试流程

1. **刷新前端页面**
2. **打开飞花令游戏**
3. **选择关键字并创建AI游戏**
4. **提交诗句**

无论玩家先手还是AI先手，都应该可以正常提交诗句了。

## 验证要点

- ✅ 玩家先手：可以提交
- ✅ AI先手：AI出招后玩家可以提交
- ✅ 不会再出现 NullPointerException
- ✅ 错误提示："还未轮到你"（如果不是你的回合）

## 相关文件修改

- ✅ `FlyingFlowerRoundServiceImpl.java` - 添加空指针检查
- ✅ `AIPoemServiceImpl.java` - 导入Player类和Mapper
- ✅ `AIPoemServiceImpl.java` - 注入playerMapper
- ✅ `AIPoemServiceImpl.java` - 改进switchToHumanPlayer方法

---

**修复时间**: 2026-01-06
**影响范围**: 飞花令游戏提交功能
**状态**: ✅ 已修复，需重启后端
