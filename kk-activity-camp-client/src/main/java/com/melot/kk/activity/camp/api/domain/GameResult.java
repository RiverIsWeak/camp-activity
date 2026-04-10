package com.melot.kk.activity.camp.api.domain;


import com.melot.kk.activity.base.util.client.domain.RewardDTO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author yanqing.zou
 * @date 2023-09-06 19:19
 * Description
 */
@Data
public class GameResult implements Serializable {

    private static final long serialVersionUID = -4472212072895885280L;

    private List<RewardDTO> rewardList;

    private String rewardContent;

    private Integer adventurePoints;

    private Map<Integer, Integer> talentCampingResultMap;

    private String campingItemName;

    private Integer totalBonus;

    private Integer milestoneId;
}
