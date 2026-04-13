package com.melot.kk.activity.camp.server.config;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.melot.kk.activity.base.util.factory.ConfigServiceFactory;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * ConfigService.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.camp.server.config-ConfigService
 * date: 2021/2/5 15:21
 * version: 1.0.0
 */
@Component
@Getter
@RefreshScope
public class ConfigService extends ConfigServiceFactory {

    @Value("${fontColor}")
    private String fontColor;

    @Value("${backgroundColor}")
    private String backgroundColor;

    @Value("${httpUrl}")
    private String httpUrl;

    @Value("${playCountLimit}")
    private Integer playCountLimit;

    @Value("${extraTimeCanPlayGameUser}")
    private List<Integer> extraTimeCanPlayGameUser;

    @Value("${extraStartTime}")
    private String extraStartTime;

    @Value("${extraEndTime}")
    private String extraEndTime;

    @Value("${dailyAdventureBeansPotRate}")
    private Double dailyAdventureBeansPotRate;

    @Value("${dailyUserBeansPotRate}")
    private Double dailyUserBeansPotRate;

    @Value("${dailyTalentGemsPotRate}")
    private Double dailyTalentGemsPotRate;


    /**
     * ***********************************************************
     */

    @Value("${roomMsg}")
    private String roomMsg;

    @Value("${campExploreToolConfig}")
    private String campExploreToolConfig;

    @Value("${campAreaNameList}")
    private List<String> campAreaNameList;
    @Value("${campExploreAdventurePoints}")
    private List<Integer> campExploreAdventurePoints;
    @Value("${campExploreGameConfig}")
    private String campExploreGameConfig;
    @Value("${campUnlockTitle}")
    private String campUnlockTitle;
    @Value("${campUnlockMsg}")
    private String campUnlockMsg;
    @Value("${campSinglePlayTitle}")
    private String campSinglePlayTitle;
    @Value("${campSinglePlayMsg}")
    private String campSinglePlayMsg;
    @Value("${campComboPlayTitle}")
    private String campComboPlayTitle;
    @Value("${campComboPlayMsg}")
    private String campComboPlayMsg;

    @Value("${milestoneConfig}")
    private String milestoneConfig;

    @Value("${campSinglePlayMilestoneTitle}")
    private String campSinglePlayMilestoneTitle;
    @Value("${campSinglePlayMilestoneMsg}")
    private String campSinglePlayMilestoneMsg;
    @Value("${campComboPlayMilestoneTitle}")
    private String campComboPlayMilestoneTitle;
    @Value("${campComboPlayMilestoneMsg}")
    private String campComboPlayMilestoneMsg;

    @Value("${talentCampingNeedPoints}")
    private Integer talentCampingNeedPoints;
    @Value("${talentCampingNameList}")
    private List<String> talentCampingNameList;
    @Value("${talentCampingRateList}")
    private List<Double> talentCampingRateList;
    @Value("${talentCampingGameConfig}")
    private String talentCampingGameConfig;
    @Value("${talentCampingSinglePlayTitle}")
    private String talentCampingSinglePlayTitle;
    @Value("${talentCampingSinglePlayMsg}")
    private String talentCampingSinglePlayMsg;
    @Value("${talentCampingComboPlayTitle}")
    private String talentCampingComboPlayTitle;
    @Value("${talentCampingComboPlayMsg}")
    private String talentCampingComboPlayMsg;

    @Value("${talentCampingItemRequired}")
    private Integer talentCampingItemRequired;

    @Value("${talentCampingItemGems}")
    private Integer talentCampingItemGems;

    @Value("${talentCampingSinglePlayBonusTitle}")
    private String talentCampingSinglePlayBonusTitle;

    @Value("${talentCampingSinglePlayBonusMsg}")
    private String talentCampingSinglePlayBonusMsg;

    @Value("${talentCampingComboPlayBonusTitle}")
    private String talentCampingComboPlayBonusTitle;

    @Value("${talentCampingComboPlayBonusMsg}")
    private String talentCampingComboPlayBonusMsg;


    @Value("${dailyBattleGiftId}")
    private Integer dailyBattleGiftId;

    @Value("${dailyBattleUserCount}")
    private Integer dailyBattleUserCount;

    @Value("${dailyBattleNeedPoints}")
    private Integer dailyBattleNeedPoints;

    @Value("${dailyBattleGenerateTime}")
    private String dailyBattleGenerateTime;

    @Value("${dailyBattleStartTime}")
    private String dailyBattleStartTime;

    @Value("${dailyBattleEndTime}")
    private String dailyBattleEndTime;

    @Value("${dailyBattleWinBeans}")
    private Integer dailyBattleWinBeans;

    @Value("${dailyBattleTieBeans}")
    private Integer dailyBattleTieBeans;

    @Value("${dailyBattleStartTitle}")
    private String dailyBattleStartTitle;

    @Value("${dailyBattleStartMsg}")
    private String dailyBattleStartMsg;

    @Value("${dailyBattleWinTitle}")
    private String dailyBattleWinTitle;

    @Value("${dailyBattleWinMsg}")
    private String dailyBattleWinMsg;

    @Value("${dailyBattleTieTitle}")
    private String dailyBattleTieTitle;

    @Value("${dailyBattleTieMsg}")
    private String dailyBattleTieMsg;

    @Value("${dailyRewardConfig}")
    private String dailyRewardConfig;

    @Value("${dailyRankTitle}")
    private String dailyRankTitle;

    @Value("${dailyRankMsg}")
    private String dailyRankMsg;

    @Value("${dailyTalentRewardConfig}")
    private String dailyTalentRewardConfig;

    @Value("${dailyTalentRankTitle}")
    private String dailyTalentRankTitle;

    @Value("${dailyTalentRankMsg}")
    private String dailyTalentRankMsg;

    @Value("${dailyGameRewardConfig}")
    private String dailyGameRewardConfig;

    @Value("${dailyGameRankTitle}")
    private String dailyGameRankTitle;

    @Value("${dailyGameRankMsg}")
    private String dailyGameRankMsg;

    @Value("${overallRewardSendDayTag}")
    private String overallRewardSendDayTag;

    @Value("${overallUserRewardConfig}")
    private String overallUserRewardConfig;

    @Value("${overallTalentRewardConfig}")
    private String overallTalentRewardConfig;


    public boolean isEventTime(long time) {
        return time >= DateUtil.parse(getStartTime()).getTime() && time < DateUtil.parse(getEndTime()).getTime();
    }

    /**
     * 额外游戏时间，包括用户id
     * @param userId
     * @param time
     * @return
     */
    public boolean checkIfGameTime(Integer userId, long time) {
        return !isEventTime(time) && (!isExtraGameTime(time) || !getExtraTimeCanPlayGameUser().contains(userId));
    }

    public boolean isExtraGameTime(long time) {
        return time >= DateUtil.parse(getExtraStartTime()).getTime() && time < DateUtil.parse(getExtraEndTime()).getTime();
    }


    public static Date strFormatToDate(String dateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date parse = null;
        try {
            parse = sdf.parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        return parse;
    }

    public Date convertToDateTime(String timeStr) {
        try {
            // 获取当前日期
            Calendar today = Calendar.getInstance();

            // 解析时间
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
            Date time = timeFormat.parse(timeStr);
            Calendar timeCal = Calendar.getInstance();
            timeCal.setTime(time);

            today.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
            today.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
            today.set(Calendar.SECOND, 0);

            return today.getTime();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String convertToDateTimeStr(String timeStr) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(convertToDateTime(timeStr));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean checkIfEidCelebrationTime(Date now){
        DateTime startTime = DateUtil.parse(convertToDateTimeStr(getDailyBattleStartTime()));
        DateTime endTime = DateUtil.parse(convertToDateTimeStr(getDailyBattleEndTime()));

        if (startTime != null && endTime != null) {
            return now.getTime() >= startTime.getTime() && now.getTime() < endTime.getTime();
        }
        return false;
    }

}
