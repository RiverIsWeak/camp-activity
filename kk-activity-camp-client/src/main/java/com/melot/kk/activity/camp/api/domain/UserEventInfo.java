package com.melot.kk.activity.camp.api.domain;


import cn.hutool.core.date.DateTime;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author yanqing.zou
 * @date 2023-09-04 17:11
 * Description
 */
@Data
public class UserEventInfo implements Serializable {

    private static final long serialVersionUID = 6448996761557906574L;

    private Long gamePoints;

    private Long talentPoints;
    
    private Map<String, Long> beansPotInfo;

    private Set<String> campingKitInfo;

    private Integer dailyAdventurePoints;

    private Integer totalAdventurePoints;

    private String campBattleStartTime;

    private String campBattleEndTime;

    private Boolean isCampBattleTime;

    private List<RankInfo> campBattleUserInfo;

    private List<RankInfo> preCampBattleUserInfo;

    private Map<String, String> talentCampingInfo;

    private Set<String> milestoneInfo;

    private List<RankInfo> latestBattleWinnerInfo;


}
