package com.melot.kk.activity.camp.api.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yanqing.zou
 * @date 2024-10-30 07:04
 * Description
 */
@Data
public class RankInfo implements Serializable {
    private static final long serialVersionUID = -3180222946037283682L;

    private Integer ranking;

    private Integer userId;

    private Long userScore;

    private String nickname;

    private Integer gender;

    private Integer userLevel;

    private Integer actorLevel;

    private Integer liveType;

    private String portrait;

    private String desc;

    private Long estimateBeans;

    private Boolean isFollow;

    private Date updateTime;

}
