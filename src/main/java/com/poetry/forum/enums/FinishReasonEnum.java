package com.poetry.forum.enums;

/**
 * 游戏结束原因枚举
 */
public enum FinishReasonEnum {
    INVALID_POEM("invalid_poem", "诗句无效"),
    TIMEOUT("timeout", "超时"),
    RESIGN("resign", "认输"),
    MAX_ROUNDS("max_rounds", "达到最大回合数");

    private final String code;
    private final String desc;

    FinishReasonEnum(String code, String desc) {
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
