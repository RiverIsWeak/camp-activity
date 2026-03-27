package com.melot.kk.activity.camp.server.model.config;

import com.melot.kk.activity.base.util.client.domain.RewardDTO;
import lombok.Data;

import java.util.List;

/**
 * @author yanqing.zou
 * @date 2026-02-12 09:38
 * Description
 */
@Data
public class CampingExploreConfig {

    private Integer index;

    private String name;

    private Integer pointsRequired;

    private List<RewardDTO> rewards;
}
