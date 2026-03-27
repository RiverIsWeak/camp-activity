package com.melot.kk.activity.camp.api.service;

import com.melot.kk.activity.camp.api.domain.GameResult;
import com.melot.kk.activity.camp.api.domain.UserEventInfo;
import com.melot.kk.result.domain.Result;

/**
 * DemoService.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.camp.api.service-DemoService
 * date: 2021-6-16 16:19
 * version: 1.0.0
 */
public interface CampService {

    Result<UserEventInfo> getUserEventInfo(Integer userId);

    Result<GameResult> playGame(Integer gameType, Integer gameIndex, Integer userId, Integer playCount);

}
