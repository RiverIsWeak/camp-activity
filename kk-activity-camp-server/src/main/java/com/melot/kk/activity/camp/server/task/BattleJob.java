package com.melot.kk.activity.camp.server.task;

import com.alibaba.fastjson.JSON;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.dangdang.ddframe.job.api.simple.SimpleJob;
import com.melot.kk.activity.base.util.utils.RewardUtil;
import com.melot.kk.activity.camp.server.config.ConfigService;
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
 * @date 2023-11-08 09:55
 * Description
 */
@Slf4j
@Component
@DisallowConcurrentExecution
public class BattleJob implements SimpleJob {

    private static final Long delayTime = 3 * 60 * 1000L;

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
            log.info("RoomMsgJob start.............");
            doJob();
            log.info("RoomMsgJob end.............");
        } catch (Exception e) {
            log.error("RoomMsgJob error,{}", e.toString());
        }
    }

    private void doJob() {
        Date now = new Date();
        String todayTag = EventUtils.getTodayTag(now);
        if (!configService.isEventTime(now.getTime())) {
            return;
        }

        Date dailyBattleGenerateTime = configService.convertToDateTime(configService.getDailyBattleGenerateTime());
        Date dailyBattleEndTime = configService.convertToDateTime(configService.getDailyBattleEndTime());

        Integer dailyBattleUserCount = configService.getDailyBattleUserCount();
        if (now.getTime() >= dailyBattleGenerateTime.getTime() && now.getTime() <= dailyBattleGenerateTime.getTime() + delayTime) {
            List<String> campBattleUserList = eventSource.getCampBattleUserList(todayTag);
            if (campBattleUserList.size() < dailyBattleUserCount) {
                PageResult<Set<Tuple>> pageResult =
                        eventSource.getDailyAdventureRank(todayTag, 1, dailyBattleUserCount);
                if (pageResult == null || pageResult.getT() == null) {
                    return;
                }

                for (Tuple tuple : pageResult.getT()) {
                    String userId = tuple.getElement();
                    if (!campBattleUserList.contains(userId) && campBattleUserList.size() < dailyBattleUserCount) {
                        campBattleUserList.add(userId);
                        eventSource.setCampBattleUserList(todayTag, Integer.valueOf(userId));
                    }
                }
                //系统消息
                for (String userId : campBattleUserList) {
                    utils.sendSysNotice(Integer.parseInt(userId)
                            , configService.getDailyBattleStartTitle(), configService.getDailyBattleStartMsg());
                }
            }
        }

        //结算
        if (now.getTime() >= dailyBattleEndTime.getTime() && now.getTime() <= dailyBattleEndTime.getTime() + delayTime) {
            if (eventSource.setLockJob("BATTLE_REWARD_" + todayTag) > 1) {
                return;
            }
            log.info("settle battle start");

            List<String> campBattleUserList = eventSource.getCampBattleUserList(todayTag);
            int user1 = Integer.parseInt(campBattleUserList.get(0));
            int user2 = Integer.parseInt(campBattleUserList.get(1));

            PageResult<Set<Tuple>> pageResult = eventSource.getCampBattleUserRankInfoList(todayTag, 1, dailyBattleUserCount);
            if (pageResult != null && pageResult.getT() != null) {
                int top1User = 0;
                double top1Score = 0;
                int top2User = 0;
                double top2Score = 0;

                int rank = 0;
                for (Tuple tuple : pageResult.getT()) {
                    int userId = Integer.parseInt(tuple.getElement());
                    double score = tuple.getScore();
                    if (rank++ == 0) {
                        top1User = userId;
                        top1Score = score;
                    } else {
                        top2User = userId;
                        top2Score = score;
                    }
                }

                if (top1Score > top2Score) {
                    utils.sendBeans(top1User, configService.getDailyBattleWinBeans(), "DAILY_BATTLE");

                    utils.sendSysNotice(top1User, configService.getDailyBattleWinTitle(), configService.getDailyBattleWinMsg());
                } else {
                    if (top1User == 0) {
                        top1User = user1;
                        top2User = user2;
                    } else if (top2User == 0) {
                        if (top1User == user1) {
                            top2User = user2;
                        } else {
                            top2User = user1;
                        }
                    }

                    utils.sendBeans(top1User, configService.getDailyBattleTieBeans(), "DAILY_BATTLE");
                    utils.sendBeans(top2User, configService.getDailyBattleTieBeans(), "DAILY_BATTLE");

                    utils.sendSysNotice(top1User, configService.getDailyBattleTieTitle(), configService.getDailyBattleTieMsg());
                    utils.sendSysNotice(top2User, configService.getDailyBattleTieTitle(), configService.getDailyBattleTieMsg());
                }

                log.info("settle battle: top1User:{}, top2User:{}, top1Score:{}, top2Score:{} ", top1User, top2User, top1Score, top2Score);

            } else {
                log.info("settle battle tie: user1:{}, user2:{}", user1, user2);

                utils.sendBeans(user1, configService.getDailyBattleTieBeans(), "DAILY_BATTLE");
                utils.sendBeans(user2, configService.getDailyBattleTieBeans(), "DAILY_BATTLE");

                utils.sendSysNotice(user1, configService.getDailyBattleTieTitle(), configService.getDailyBattleTieMsg());
                utils.sendSysNotice(user2, configService.getDailyBattleTieTitle(), configService.getDailyBattleTieMsg());
            }
        }
    }
}
