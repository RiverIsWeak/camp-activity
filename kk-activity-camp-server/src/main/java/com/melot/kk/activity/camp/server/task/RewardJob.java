package com.melot.kk.activity.camp.server.task;

import cn.hutool.core.date.DateUtil;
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
import redis.clients.jedis.Tuple;

import java.util.*;

/**
 * @author yanqing.zou
 * @date 2023-11-09 02:40
 * Description
 */
@Slf4j
@Component
@DisallowConcurrentExecution
public class RewardJob implements SimpleJob {

    private static final Long delayTime = 5 * 60 * 1000L;

    private static final Integer PAGE_SIZE = 50;

    @Autowired
    private EventSource eventSource;

    @Autowired
    private ConfigService configService;

    @Autowired
    private EventUtils utils;


    @RpcConsumer(version = "1.1.9-v2")
    private KkUserService kkUserService;



    @Override
    public void execute(ShardingContext shardingContext) {
        try {
            log.info("DailyRewardJob start.............");
            sendDailyReward();
            log.info("DailyRewardJob end.............");
        } catch (Exception e) {
            log.error("DailyRewardJob error", e);
        }
    }


    private void sendDailyReward(){
        Date now = new Date();
        String todayTag = EventUtils.getTodayTag(now);
        String yesterdayTag = EventUtils.getYesterdayTag(now);
        if (now.before(DateUtil.parse(configService.getStartTime()))
                || now.getTime() >= DateUtil.parse(configService.getEndTime()).getTime() + delayTime) {
            return;
        }
        if (eventSource.setLockJob("daily_reward_" + yesterdayTag) > 1) {
            return;
        }

        sendDailyGameReward(yesterdayTag);
        sendDailyUserReward(yesterdayTag);
        sendDailyTalentReward(yesterdayTag);

    }

    private void sendDailyGameReward(String yesterdayTag){
        try {
            Long beansPotInfo = eventSource.getBeansPotInfo(BaseInfo.DAILY_ADVENTURE_BEANS_POT + yesterdayTag);

            List<DailyRewardRankConfig> dailyRewardRankConfigs
                    = JSONArray.parseArray(configService.getDailyGameRewardConfig(), DailyRewardRankConfig.class);

            PageResult<Set<Tuple>> pageResult =
                    eventSource.getDailyAdventureRank(yesterdayTag, 1, dailyRewardRankConfigs.size());
            if (pageResult == null || pageResult.getT() == null || pageResult.getT().isEmpty()) {
                return;
            }
            Set<Tuple> t = pageResult.getT();


            int rank = 0;
            for (Tuple tuple : t) {
                int userId = Integer.parseInt(tuple.getElement());

                DailyRewardRankConfig dailyRewardRankConfig = dailyRewardRankConfigs.get(rank++);

                int sendBeans = (int) Math.ceil(beansPotInfo * dailyRewardRankConfig.getRate());
                utils.sendBeans(userId, sendBeans, "DAILY_USER");

                List<RewardDTO> rewardList = dailyRewardRankConfig.getRewardList();
                String rewardMsg = EventUtils.generateRewardMsg(rewardList);
                utils.sendRewardHandler(userId, rewardList, "DAILY_GAME");

                utils.sendSysNotice(userId, configService.getDailyGameRankTitle(),
                        String.format(configService.getDailyGameRankMsg(), rank, sendBeans, rewardMsg));

                log.info("sendDailyGameReward success: userId:{}, sendBeans:{}", userId, sendBeans);
                Map<String, Object> insertMap = new HashMap<>();
                insertMap.put("type", "DAILY_ADVENTURE");
                insertMap.put("userId", userId);
                insertMap.put("rank", rank);
                insertMap.put("sendBeans", sendBeans);
                RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));
            }
        }catch (Exception e){
            log.error("sendDailyGameReward error", e);
        }
    }

    private void sendDailyUserReward(String yesterdayTag){
        try {
        Long beansPotInfo = eventSource.getBeansPotInfo(BaseInfo.DAILY_USER_BEANS_POT + yesterdayTag);

        List<DailyRewardRankConfig> dailyRewardRankConfigs
                = JSONArray.parseArray(configService.getDailyRewardConfig(), DailyRewardRankConfig.class);

        PageResult<Set<Tuple>> pageResult =
                eventSource.getBeansDailySendeRank(yesterdayTag,1, dailyRewardRankConfigs.size());
        if(pageResult == null || pageResult.getT() == null || pageResult.getT().isEmpty()){
            return;
        }
        Set<Tuple> t = pageResult.getT();


        int rank = 0;
        for (Tuple tuple : t) {
            int userId = Integer.parseInt(tuple.getElement());

            DailyRewardRankConfig dailyRewardRankConfig = dailyRewardRankConfigs.get(rank++);

            int sendBeans = (int)Math.ceil(beansPotInfo * dailyRewardRankConfig.getRate());
            utils.sendBeans(userId, sendBeans, "DAILY_USER");

            List<RewardDTO> rewardList = dailyRewardRankConfig.getRewardList();
            String rewardMsg = EventUtils.generateRewardMsg(rewardList);
            utils.sendRewardHandler(userId, rewardList, "DAILY_USER");

            utils.sendSysNotice(userId, configService.getDailyRankTitle(),
                    String.format(configService.getDailyRankMsg(), rank, rewardMsg, sendBeans));

            log.info("sendDailyReward success: userId:{}, sendBeans:{}", userId, sendBeans);
            Map<String, Object> insertMap = new HashMap<>();
            insertMap.put("type", "DAILY_USER");
            insertMap.put("userId", userId);
            insertMap.put("rank", rank);
            insertMap.put("sendBeans", sendBeans);
            RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));
        }
        }catch (Exception e){
            log.error("sendDailyUserReward error", e);
        }
    }

    private void sendDailyTalentReward(String yesterdayTag) {
        try {
            Long beansPotInfo = eventSource.getBeansPotInfo(BaseInfo.DAILY_TALENT_BEANS_POT + yesterdayTag);

            List<DailyRewardRankConfig> rewardRankConfigs
                    = JSONArray.parseArray(configService.getDailyTalentRewardConfig(), DailyRewardRankConfig.class);

            PageResult<Set<Tuple>> pageResult = eventSource.getBeansDailyReceiveRank(yesterdayTag, 1, rewardRankConfigs.size());
            if (pageResult == null || pageResult.getT() == null || pageResult.getT().isEmpty()) {
                return;
            }
            Set<Tuple> t = pageResult.getT();

            int rank = 0;
            for (Tuple tuple : t) {
                int userId = Integer.parseInt(tuple.getElement());

                DailyRewardRankConfig dailyRewardRankConfig = rewardRankConfigs.get(rank++);

                int sendGems = (int) Math.ceil(beansPotInfo * dailyRewardRankConfig.getRate());

                List<RewardDTO> rewardList = dailyRewardRankConfig.getRewardList();
                if (sendGems > 0) {
                    RewardDTO rewardDTO = new RewardDTO();
                    rewardDTO.setType(2);
                    rewardDTO.setCount(sendGems);
                    rewardDTO.setDesc("Gems");

                    rewardList.add(rewardDTO);
                }

                String rewardMsg = EventUtils.generateRewardMsg(rewardList);

                utils.sendRewardHandler(userId, rewardList, "DAILY_TALENT");
                utils.sendSysNotice(userId, configService.getDailyTalentRankTitle(),
                        String.format(configService.getDailyTalentRankMsg(), rank, rewardMsg));


                log.info("sendDailyTalentReward success: userId:{}, rewardList:{}", userId, JSON.toJSONString(rewardList));
                Map<String, Object> insertMap = new HashMap<>();
                insertMap.put("type", "DAILY_TALENT");
                insertMap.put("userId", userId);
                insertMap.put("rank", rank);
                insertMap.put("rewardList", rewardList);
                RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));
            }
        } catch (Exception e){
            log.error("sendDailyTalentReward error", e);
        }
    }
}
