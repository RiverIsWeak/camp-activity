package com.melot.kk.activity.camp.server.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.dangdang.ddframe.job.api.simple.SimpleJob;
import com.melot.kk.activity.base.util.client.domain.RewardDTO;
import com.melot.kk.activity.base.util.utils.RewardUtil;
import com.melot.kk.activity.camp.server.config.ConfigService;
import com.melot.kk.activity.camp.server.model.config.DailyRewardRankConfig;
import com.melot.kk.activity.camp.server.model.domain.BaseInfo;
import com.melot.kk.activity.camp.server.model.domain.PageResult;
import com.melot.kk.activity.camp.server.redis.EventSource;
import com.melot.kk.activity.camp.server.util.EventUtils;
import com.melot.kkcore.user.service.KkUserService;
import com.melot.module.kkrpc.annotation.RpcConsumer;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import redis.clients.jedis.Tuple;

import java.util.*;

/**
 * @author yanqing.zou
 * @date 2023-11-08 09:55
 * Description
 */
@Slf4j
@Component
@DisallowConcurrentExecution
public class OverallRewardJob implements SimpleJob {

    private static final Long delayTime = 10 * 60 * 1000L;

    @Autowired
    private ConfigService configService;

    @Autowired
    private EventUtils utils;

    @Autowired
    private EventSource eventSource;

    @RpcConsumer(version = "1.1.9-v2")
    private KkUserService kkUserService;


    @Override
    public void execute(ShardingContext shardingContext) {
        try {
            log.info("OverallRewardJob start.............");
            doJob();
            log.info("OverallRewardJob end.............");
        } catch (Exception e) {
            log.error("OverallRewardJob error", e);
        }
    }

    /**
     * 发送总榜
     */
    private void doJob() {
        Date now = new Date();
        String todayTag = EventUtils.getTodayTag(now);
        /*if (configService.isEventTime(now.getTime())) {
            return;
        }*/
        if (!todayTag.equals(configService.getOverallRewardSendDayTag())) {
            return;
        }

        if (eventSource.setLockJob("SEND_OVERALL_REWARD") > 1) {
            return;
        }

        sendUserReward();
        sendTalentReward();
    }


    private void sendUserReward() {
        try {
            List<DailyRewardRankConfig> rewardRankConfigs
                    = JSONArray.parseArray(configService.getOverallUserRewardConfig(), DailyRewardRankConfig.class);

            PageResult<Set<Tuple>> pageResult =
                    eventSource.getBeansTotalSendRank(1, rewardRankConfigs.size());
            if (pageResult == null || pageResult.getT() == null || pageResult.getT().isEmpty()) {
                return;
            }
            Set<Tuple> t = pageResult.getT();

            int rank = 0;
            for (Tuple tuple : t) {
                int userId = Integer.parseInt(tuple.getElement());
                DailyRewardRankConfig dailyRewardRankConfig = rewardRankConfigs.get(rank++);

                List<RewardDTO> rewardList = dailyRewardRankConfig.getRewardList();

                utils.sendRewardHandler(userId, rewardList, "OVERALL_USER_REWARD");

                utils.sendSysNotice(userId, dailyRewardRankConfig.getTitle(), dailyRewardRankConfig.getMsg());

                Map<String, Object> insertMap = new HashMap<>();
                insertMap.put("type", "OVERALL_USER_REWARD");
                insertMap.put("rank", rank);
                insertMap.put("userId", userId);
                insertMap.put("rewardList", rewardList);
                RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));
            }
        } catch (Exception e) {
            log.error("sendTalentReward error", e);
        }
    }


    private void sendTalentReward() {
        try {
            List<DailyRewardRankConfig> rewardRankConfigs
                    = JSONArray.parseArray(configService.getOverallTalentRewardConfig(), DailyRewardRankConfig.class);

            PageResult<Set<Tuple>> pageResult =
                    eventSource.getBeansTotalReceivedRank(1, rewardRankConfigs.size());
            if (pageResult == null || pageResult.getT() == null || pageResult.getT().isEmpty()) {
                return;
            }
            Set<Tuple> t = pageResult.getT();

            int rank = 0;
            for (Tuple tuple : t) {
                int userId = Integer.parseInt(tuple.getElement());
                double score = tuple.getScore();

                DailyRewardRankConfig dailyRewardRankConfig = rewardRankConfigs.get(rank++);
                List<RewardDTO> rewardList = dailyRewardRankConfig.getRewardList();

                if(score < dailyRewardRankConfig.getTarget()){
                    log.info("sendTalentReward send fail: userId:{}, score:{}, target:{}", userId, score, dailyRewardRankConfig.getTarget());

                    Map<String, Object> insertMap = new HashMap<>();
                    insertMap.put("type", "OVERALL_TALENT_REWARD");
                    insertMap.put("rank", rank);
                    insertMap.put("haveSent", false);
                    insertMap.put("userId", userId);
                    insertMap.put("haveSend", true);
                    insertMap.put("rewardList", JSON.toJSONString(rewardList));
                    RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));
                    continue;
                }


                //发送奖励
                utils.sendRewardHandler(userId, rewardList, "OVERALL_TALENT_REWARD");

                utils.sendSysNotice(userId, dailyRewardRankConfig.getTitle(), dailyRewardRankConfig.getMsg());

                log.info("sendTalentReward success: userId:{}, rewards:{}", userId, JSON.toJSONString(rewardList));
                Map<String, Object> insertMap = new HashMap<>();
                insertMap.put("type", "OVERALL_TALENT_REWARD");
                insertMap.put("rank", rank);
                insertMap.put("haveSent", true);
                insertMap.put("userId", userId);
                insertMap.put("haveSend", true);
                insertMap.put("rewardList", JSON.toJSONString(rewardList));
                RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));
            }
        } catch (Exception e) {
            log.error("sendTalentReward error", e);
        }
    }

}
