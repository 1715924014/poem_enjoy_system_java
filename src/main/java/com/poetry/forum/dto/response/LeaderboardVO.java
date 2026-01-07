package com.poetry.forum.dto.response;

import lombok.Data;

/**
 * 排行榜VO
 */
@Data
public class LeaderboardVO {

    /**
     * 排名
     */
    private Integer rank;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 等级
     */
    private Integer level;

    /**
     * 胜利场次
     */
    private Integer wins;

    /**
     * 失败场次
     */
    private Integer losses;

    /**
     * 最高回合数
     */
    private Integer maxRounds;

    /**
     * 总回合数
     */
    private Integer totalRounds;
}
