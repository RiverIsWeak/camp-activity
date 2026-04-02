package com.melot.kk.activity.camp.server.mq;

import com.google.gson.JsonObject;
import com.melot.kk.activity.base.util.utils.MqMsgUtil;
import com.melot.kk.activity.base.util.utils.ProfitUtil;
import com.melot.kk.activity.camp.server.config.ConfigService;
import com.melot.kk.activity.camp.server.model.domain.BaseInfo;
import com.melot.kk.activity.camp.server.model.domain.UserInfo;
import com.melot.kk.activity.camp.server.redis.EventSource;
import com.melot.kk.activity.camp.server.util.EventUtils;
import com.melot.kk.logback.logger.Loggers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * GiftListener.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.camp.server.mq-GiftListener
 * date: 2021/2/5 15:17
 * version: 1.0.0
 */

@Component
@Slf4j
public class GiftListener {

    @Autowired
    private ConfigService configService;

    @Autowired
    private EventSource eventSource;

    @StreamListener("nodeProcess")
    public void giftListener(String receiveMsg) {
        try {
            JsonObject json = MqMsgUtil.nodeProcessProcessor(receiveMsg);

            //校验时间
            long giftSendTime = json.get("time").getAsLong();
            if (!configService.isEventTime(giftSendTime)) {
                return;
            }
            //校验活动礼物ID
            int giftId = json.get("giftId").getAsInt();
            if (!configService.getEventGifts().contains(giftId)) {
                return;
            }
            long consumeMoney = json.get("consumeMoney").getAsLong();
            int receiverId = json.get("dUserId").getAsInt();
            int senderId = json.get("sUserId").getAsInt();

            // 校验ban user
            if (configService.getBanUserList().contains(receiverId)) {
                return;
            }
            String todayTag = EventUtils.getTodayTag(new Date(giftSendTime));
            UserInfo userInfo = new UserInfo();

            //榜单
            eventSource.setBeansTotalSend(senderId, consumeMoney);
            eventSource.setBeansTotalReceive(receiverId, consumeMoney);
            eventSource.setBeansDailySend(todayTag, senderId, consumeMoney);
            eventSource.setBeansDailyReceive(todayTag, receiverId, consumeMoney);

            //game points
            eventSource.setUserInfo(senderId, userInfo.gamePoints, consumeMoney);
            eventSource.setUserInfo(receiverId, userInfo.talentPoints, consumeMoney);

            //增加beans pot
            eventSource.setBeansPotInfo(BaseInfo.DAILY_ADVENTURE_BEANS_POT + todayTag,
                    (long) (configService.getDailyAdventureBeansPotRate() * consumeMoney));
            eventSource.setBeansPotInfo(BaseInfo.DAILY_USER_BEANS_POT + todayTag,
                    (long) (configService.getDailyUserBeansPotRate() * consumeMoney));
            eventSource.setBeansPotInfo(BaseInfo.DAILY_TALENT_BEANS_POT + todayTag,
                    (long) (configService.getDailyTalentGemsPotRate() * consumeMoney));


            if(giftSendTime >= configService.convertToDateTime(configService.getDailyBattleStartTime()).getTime() &&
                   giftSendTime < configService.convertToDateTime(configService.getDailyBattleEndTime()).getTime() &&
                    eventSource.getCampBattleUserList(todayTag).contains(String.valueOf(receiverId))){
                eventSource.setCampBattleUserRankInfo(todayTag, receiverId, consumeMoney);
            }

            //update system profit
            eventSource.updateSysProfit(giftSendTime, consumeMoney);

            ProfitUtil.updateSysInMoney(consumeMoney, giftSendTime);

            log.info("success update point, sendId={}, receiveId={}, giftId={}, beans={}", senderId, receiverId, giftId, consumeMoney);
        } catch (Exception e) {
            Loggers.ExceptionLogger.error("error giftListener(String msg={})", receiveMsg, e);
        }
    }
}
