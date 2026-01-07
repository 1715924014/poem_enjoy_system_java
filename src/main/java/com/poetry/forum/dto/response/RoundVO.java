package com.poetry.forum.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 回合VO
 */
@Data
public class RoundVO {

    private Long id;
    private Integer roundNumber;
    private Long playerId;
    private String playerName;
    private String playerAvatar;
    private Boolean isAi;
    private String content;
    private Boolean isValid;
    private String poemTitle;
    private String poemAuthor;
    private String poemDynasty;
    private String invalidReason;
    private Integer duration;
    private LocalDateTime createdAt;
}
