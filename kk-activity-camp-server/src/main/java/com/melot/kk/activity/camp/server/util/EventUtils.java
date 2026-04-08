package com.melot.kk.activity.camp.server.util;


import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.melot.common.driver.service.MessageService;
import com.melot.kk.activity.base.util.client.constants.RewardType;
import com.melot.kk.activity.base.util.client.domain.RewardDTO;
import com.melot.kk.activity.base.util.utils.RewardUtil;
import com.melot.kk.activity.base.util.utils.RoomMsgUtil;
import com.melot.kk.activity.camp.server.config.ConfigService;
import com.melot.kk.activity.camp.server.redis.EventSource;
import com.melot.module.kkrpc.annotation.RpcConsumer;
import com.melot.redenvelopers.driver.service.RedEnvelopersService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * EventUtils.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.shiningStar.server.util-EventUtils
 * date: 2021-2-7 16:45
 * version: 1.0.0
 */

@Component
@Slf4j
public class EventUtils {

    private static final int OTHER_TYPE = 99;

    @Resource
    private ConfigService configService;
    
    @Autowired
    private EventSource eventSource;

    @RpcConsumer
    private MessageService messageService;

    @RpcConsumer
    private RedEnvelopersService redEnvelopersService;

    public void sendBeans(int userId, int beansCount, String desc){
        if(beansCount <= 0){
            return;
        }
        RewardUtil.sendBeans(userId, beansCount, desc);
        eventSource.updateSysProfit(System.currentTimeMillis(), -beansCount);
    }

    public void sendGems(int userId, int rewardCount, String desc){
        RewardUtil.sendGem(userId, rewardCount, desc);
        eventSource.updateSysSendGem(new Date(), rewardCount);
    }
    
    public void sendRewardHandler(int userId, List<RewardDTO> rewardList, String desc) {
        Date now = new Date();
        String todayTag = getTodayTag(now);

        for (RewardDTO rewardDTO : rewardList) {
            Integer rewardType = rewardDTO.getType();
            if (rewardType.equals(0)) {
                continue;
            }
            
            int rewardCount = rewardDTO.getCount();

            if (rewardType.equals(RewardType.BEAN.getType())) {
                RewardUtil.sendBeans(userId, rewardCount, desc);
                eventSource.updateSysProfit(now.getTime(), -rewardCount);
            } else if (rewardType.equals(RewardType.THEME.getType())) {
                int rewardId = rewardDTO.getId();
                RewardUtil.sendTheme(0, userId, rewardId, rewardCount, desc);
            } else if (rewardType.equals(RewardType.FRAME.getType())) {
                int rewardId = rewardDTO.getId();
                RewardUtil.sendFrame(0, userId, rewardId, rewardCount, desc);
            } else if (rewardType.equals(RewardType.Entrance.getType())) {
                int rewardId = rewardDTO.getId();
                RewardUtil.sendEntrance(userId, rewardId, rewardCount, desc);
            } else if (rewardType.equals(RewardType.GEM.getType())) {
                RewardUtil.sendGem(userId, rewardCount, desc);
                eventSource.updateSysSendGem(now, rewardCount);
            } else if (rewardType.equals(RewardType.VIP.getType()) || rewardType.equals(RewardType.S_VIP.getType())) {
                int rewardId = rewardDTO.getId();
                RewardUtil.sendVip(userId, rewardId, rewardCount, desc);
            } else if (rewardType.equals(RewardType.BADGE.getType())) {
                int rewardId = rewardDTO.getId();
                RewardUtil.sendBadge(userId, rewardId, rewardCount, rewardCount, desc);
            }
        }
    }

    public static String getTodayTag (Date now){
        return DateUtil.format(now, DatePattern.NORM_DATE_PATTERN);
    }
    public static String getYesterdayTag(Date now){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.DATE, -1);
        Date time = calendar.getTime();
        return DateUtil.format(time, DatePattern.NORM_DATE_PATTERN);
    }
    public static String getHourlyTag(Date now){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        return DateUtil.format(now, DatePattern.NORM_DATE_PATTERN)+"_"+hour;
    }
    public static String getLastHourlyTag(Date now){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.HOUR_OF_DAY, -1);

        Date time = calendar.getTime();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        return DateUtil.format(time, DatePattern.NORM_DATE_PATTERN)+"_"+hour;
    }
    public static String getMinuteTag(Date now){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);


        return DateUtil.format(now, DatePattern.NORM_DATE_PATTERN)+"_"+hour+"_"+minute;
    }
    public static String getHourMinuteTag(Date now){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        return hour + ":" + minute;
    }


    public void sendSysNotice(int userId, String title, String content) {
        try {
            messageService.addSystemMessageV2(userId, null, 20, title, content, configService.getEventUrl());
            log.info("addSystemMessageV2(userId = " + userId
                    + ", msgType = " + 20
                    + ", title = " + title
                    + ", content = " + content
                    + "), eventUrl= " + configService.getEventUrl());
        } catch (Exception e) {
            log.error("fail messageService.addSystemMessage(" + userId + ", null, 1005, " + content + ")", e);
        }
    }

    public static String generateRewardMsg(List<RewardDTO> list) {
        StringBuilder sb = new StringBuilder();
        for (RewardDTO rewardDTO : list) {
            String desc = rewardDTO.getDesc();
            Integer count = rewardDTO.getCount();
            Integer rewardType = rewardDTO.getType();
            if (rewardType.equals(RewardType.BEAN.getType())
                    || rewardType.equals(RewardType.GEM.getType())) {
                sb.append(count).append(" ").append(desc).append(" + ");
            } else {
                String dayStr = count > 1 ? "days" : "day";
                sb.append(desc).append(" x ").append(count).append(" ").append(dayStr).append(" + ");
            }
        }
        if (CollectionUtils.isEmpty(list)) {
            return "";
        } else if (sb.length() < 3) {
            return sb.toString();
        }
        return sb.substring(0, sb.length() - 3);
    }

    public static String generateRewardMsgWithoutDiamonds(List<RewardDTO> list) {
        StringBuilder sb = new StringBuilder();
        for (RewardDTO rewardDTO : list) {
            String desc = rewardDTO.getDesc();
            Integer count = rewardDTO.getCount();
            Integer rewardType = rewardDTO.getType();

            if (rewardType.equals(RewardType.BEAN.getType()) || rewardType.equals(RewardType.GEM.getType()) || rewardType >= 99) {
                sb.append(count).append(" ").append(desc).append(" + ");
            } else {
                String dayStr = count > 1 ? "days" : "day";
                sb.append(desc).append(" x ").append(count).append(" ").append(dayStr).append(" + ");
            }
        }
        if (CollectionUtils.isEmpty(list)) {
            return "";
        } else if (sb.length() < 3) {
            return sb.toString();
        }
        return sb.substring(0, sb.length() - 3);
    }



    public void addWinnerRank(String winnerRankKey, Integer userId, Integer score, String desc) {
        String member = userId + "=" + IdUtil.fastSimpleUUID() + "=" + score + "=" + desc;
        eventSource.addWinnerRankInfo(winnerRankKey, member, new Date().getTime());
    }

    /**
     * timestamp=type=score=desc 形式
     */
    public void addRecord(Integer userId, Date now, Integer type, Long score, String desc) {
        //add record
        eventSource.setRecord(userId, type, now.getTime() + "=" + type + "=" + score + "=" + desc);
    }
    public void addRecord(Integer userId, Date now, Integer type, String score, String desc) {
        //add record
        eventSource.setRecord(userId, type, now.getTime() + "=" + type + "=" + score + "=" + desc);
    }

    public static int parseToInt(String s){
        return StringUtils.isEmpty(s) ? 0 : Integer.parseInt(s);
    }

    public void sendColorRoomMsg(String content) {
        JsonObject msgJson = new JsonObject();
        msgJson.addProperty("MsgTag", 10010368);
        msgJson.addProperty("type", 2);
        JsonArray contents = new JsonArray();
        JsonObject j = new JsonObject();

        j.addProperty("content", content);
        j.addProperty("type", 4);
        j.addProperty("mobileUrl", configService.getEventUrl());
        j.addProperty("backgroundColor", configService.getBackgroundColor());
        j.addProperty("color", configService.getFontColor());
        contents.add(j);
        msgJson.add("contents", contents);

        RoomMsgUtil.sendMsgToRoom(1, 0, 0, 0, 1, msgJson.toString(), configService.getRunWayUrl());
    }

    public void sendBigThing(String msg){
        RoomMsgUtil.sendBigThingNotice(1, msg, configService.getEventUrl(), configService.getRunWayUrl());
    }

    public static List<RewardDTO> mergeTwoRewardListByDesc(List<RewardDTO> list, List<RewardDTO> list1) {
        if (CollectionUtils.isEmpty(list)) {
            return list1;
        }
        if (CollectionUtils.isEmpty(list1)) {
            return list;
        }

        List<RewardDTO> rewardList = new ArrayList<>();

        //时间复杂度O(n+n+n)
        Map<String, RewardDTO> sourceMap = new HashMap<>();
        for (RewardDTO rewardDTO : list) {
            String desc = rewardDTO.getDesc();
            sourceMap.put(desc, rewardDTO);
        }

        for (RewardDTO rewardDTO : list1) {
            String desc = rewardDTO.getDesc();

            if (sourceMap.containsKey(desc)) {
                RewardDTO reward = sourceMap.get(desc);

                RewardDTO tempReward = new RewardDTO();
                BeanUtils.copyProperties(reward, tempReward);
                tempReward.setCount(reward.getCount() + rewardDTO.getCount());

                sourceMap.put(desc, tempReward);
            } else {
                sourceMap.put(desc, rewardDTO);
            }
        }

        for (Map.Entry<String, RewardDTO> map : sourceMap.entrySet()) {
            rewardList.add(map.getValue());
        }

        return rewardList;
    }

    public static List<RewardDTO> mergeOneRewardListByDesc(List<RewardDTO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<RewardDTO> rewardList = new ArrayList<>();

        Map<String, RewardDTO> sourceMap = new HashMap<>();
        for (RewardDTO rewardDTO : list) {
            String desc = rewardDTO.getDesc();

            if (sourceMap.containsKey(desc)) {
                RewardDTO reward = sourceMap.get(desc);

                RewardDTO tempReward = new RewardDTO();
                BeanUtils.copyProperties(reward, tempReward);
                tempReward.setCount(reward.getCount() + rewardDTO.getCount());

                sourceMap.put(desc, tempReward);
            } else {
                sourceMap.put(desc, rewardDTO);
            }
        }

        for (Map.Entry<String, RewardDTO> map : sourceMap.entrySet()) {
            rewardList.add(map.getValue());
        }

        return rewardList;
    }



    public static Long checkWhetherEmpty(Object obj){
        if (obj == null) {
            return 0L;
        }
        if (obj instanceof String) {
            return Long.parseLong((String) obj);
        } else if (obj instanceof Double) {
            return ((Double) obj).longValue();
        }

        return 0L;
    }

}
