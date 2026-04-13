package com.melot.kk.activity.camp.server.model.config;

import com.melot.kk.activity.base.util.client.domain.RewardDTO;
import lombok.Data;

import java.util.List;

/**
 * @author yanqing.zou
 * @date 2024-11-22 07:39
 * Description
 */
@Data
public class DailyRewardRankConfig {

    private Integer rank;

    private Double rate;

    private Long target;

    private List<RewardDTO> rewardList;

    private String title;

    private String msg;
}
