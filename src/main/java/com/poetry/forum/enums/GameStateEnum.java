package com.poetry.forum.enums;

/**
 * 游戏状态枚举
 */
public enum GameStateEnum {
    WAITING("waiting", "等待玩家"),
    PLAYING("playing", "进行中"),
    FINISHED("finished", "已结束");

    private final String code;
    private final String desc;

    GameStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
