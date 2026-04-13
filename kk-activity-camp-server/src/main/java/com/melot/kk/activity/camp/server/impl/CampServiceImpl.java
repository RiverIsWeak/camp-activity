package com.melot.kk.activity.camp.server.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.melot.kk.activity.base.util.client.constants.RewardType;
import com.melot.kk.activity.base.util.client.domain.DrawGameDTO;
import com.melot.kk.activity.base.util.client.domain.DrawMethodResultDTO;
import com.melot.kk.activity.base.util.client.domain.RewardDTO;
import com.melot.kk.activity.base.util.utils.DrawUtil;
import com.melot.kk.activity.base.util.utils.RewardUtil;
import com.melot.kk.activity.camp.api.constants.EventCode;
import com.melot.kk.activity.camp.api.domain.GameResult;
import com.melot.kk.activity.camp.api.domain.RankInfo;
import com.melot.kk.activity.camp.api.domain.UserEventInfo;
import com.melot.kk.activity.camp.api.service.CampService;
import com.melot.kk.activity.camp.server.config.ConfigService;
import com.melot.kk.activity.camp.server.model.config.CampingExploreConfig;
import com.melot.kk.activity.camp.server.model.config.MilestoneConfig;
import com.melot.kk.activity.camp.server.model.constants.RecordType;
import com.melot.kk.activity.camp.server.model.constants.RedisKeyEnum;
import com.melot.kk.activity.camp.server.model.constants.TickerTapeKeyEnum;
import com.melot.kk.activity.camp.server.model.domain.BaseInfo;
import com.melot.kk.activity.camp.server.model.domain.UserInfo;
import com.melot.kk.activity.camp.server.redis.EventSource;
import com.melot.kk.activity.camp.server.util.EventUtils;
import com.melot.kk.logback.logger.Loggers;
import com.melot.kk.result.domain.Result;
import com.melot.kkcore.user.api.UserProfile;
import com.melot.kkcore.user.service.KkUserService;
import com.melot.module.kkrpc.annotation.RpcConsumer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.poi.ss.formula.functions.Rank;
import org.apache.poi.ss.formula.functions.Today;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import redis.clients.jedis.Tuple;

import java.util.*;

/**
 * DemoServiceImpl.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.camp.server.impl-DemoServiceImpl
 * date: 2021-6-16 16:19
 * version: 1.0.0
 */
@Slf4j
@DubboService(version = "1.0.0")
public class CampServiceImpl implements CampService {

    private static final Integer MAX_PAGE_SIZE = 100;

    private static final UserInfo userInfo = new UserInfo();

    @Autowired
    private EventSource eventSource;

    @Autowired
    private ConfigService configService;

    @Autowired
    private EventUtils utils;

    @RpcConsumer(version = "1.1.9-v2")
    private KkUserService kkUserService;


    @Override
    public Result<UserEventInfo> getUserEventInfo(Integer userId) {
        UserInfo userInfo = new UserInfo();

        Date now = new Date();
        String todayTag = EventUtils.getTodayTag(now);
        String yesterdayTag = EventUtils.getYesterdayTag(now);

        String battleEndTime = configService.convertToDateTimeStr(configService.getDailyBattleEndTime());

        Map<String, Long> allUserInfo = eventSource.getAllUserInfo(userId);
        Long gamePoints = allUserInfo.get(userInfo.gamePoints);
        Long talentPoints = allUserInfo.get(userInfo.talentPoints);
        Long adventurePoints = allUserInfo.get(userInfo.adventurePoints);


        Map<String, Long> beansPotMap = new HashMap<>(10);
        beansPotMap.put(BaseInfo.DAILY_ADVENTURE_BEANS_POT + todayTag, eventSource.getBeansPotInfo(BaseInfo.DAILY_ADVENTURE_BEANS_POT + todayTag));
        beansPotMap.put(BaseInfo.DAILY_USER_BEANS_POT + todayTag, eventSource.getBeansPotInfo(BaseInfo.DAILY_USER_BEANS_POT + todayTag));
        beansPotMap.put(BaseInfo.DAILY_TALENT_BEANS_POT + todayTag, eventSource.getBeansPotInfo(BaseInfo.DAILY_TALENT_BEANS_POT + todayTag));

        beansPotMap.put(BaseInfo.DAILY_ADVENTURE_BEANS_POT + yesterdayTag, eventSource.getBeansPotInfo(BaseInfo.DAILY_ADVENTURE_BEANS_POT + yesterdayTag));
        beansPotMap.put(BaseInfo.DAILY_USER_BEANS_POT + yesterdayTag, eventSource.getBeansPotInfo(BaseInfo.DAILY_USER_BEANS_POT + yesterdayTag));
        beansPotMap.put(BaseInfo.DAILY_TALENT_BEANS_POT + yesterdayTag, eventSource.getBeansPotInfo(BaseInfo.DAILY_TALENT_BEANS_POT + yesterdayTag));


        List<String> campBattleUserList = eventSource.getCampBattleUserList(todayTag);
        List<String> preCampBattleUserList = eventSource.getCampBattleUserList(yesterdayTag);
        List<RankInfo> campBattleUserInfoList = new ArrayList<>();
        List<RankInfo> preCampBattleUserInfoList = new ArrayList<>();



        for (String battleUserId : campBattleUserList) {
            UserProfile userProfile = kkUserService.getUserProfile(Integer.parseInt(battleUserId));

            RankInfo rankInfo = new RankInfo();
            rankInfo.setUserId(Integer.valueOf(battleUserId));
            rankInfo.setUserScore(eventSource.getCampBattleUserRankInfo(todayTag, Integer.parseInt(battleUserId)));
            if (userProfile != null) {
                rankInfo.setNickname(userProfile.getNickName());
                if (!ObjectUtil.isEmpty(userProfile.getPortrait())) {
                    rankInfo.setPortrait(configService.getHttpUrl() + userProfile.getPortrait() + "!128");
                }
                if (!ObjectUtil.isEmpty(userProfile.getUserLevel())) {
                    rankInfo.setUserLevel(userProfile.getUserLevel());
                }
                if (!ObjectUtils.isEmpty(userProfile.getActorLevel())) {
                    rankInfo.setActorLevel(userProfile.getActorLevel());
                }
            }

            campBattleUserInfoList.add(rankInfo);
        }

        for (String battleUserId : preCampBattleUserList) {
            UserProfile userProfile = kkUserService.getUserProfile(Integer.parseInt(battleUserId));

            RankInfo rankInfo = new RankInfo();
            rankInfo.setUserId(Integer.valueOf(battleUserId));
            rankInfo.setUserScore(eventSource.getCampBattleUserRankInfo(yesterdayTag, Integer.parseInt(battleUserId)));
            if (userProfile != null) {
                rankInfo.setNickname(userProfile.getNickName());
                if (!ObjectUtil.isEmpty(userProfile.getPortrait())) {
                    rankInfo.setPortrait(configService.getHttpUrl() + userProfile.getPortrait() + "!128");
                }
                if (!ObjectUtil.isEmpty(userProfile.getUserLevel())) {
                    rankInfo.setUserLevel(userProfile.getUserLevel());
                }
                if (!ObjectUtils.isEmpty(userProfile.getActorLevel())) {
                    rankInfo.setActorLevel(userProfile.getActorLevel());
                }
            }

            preCampBattleUserInfoList.add(rankInfo);
        }

        List<RankInfo> latestBattleWinnerList = preCampBattleUserInfoList;
        if(now.after(DateUtil.parse(battleEndTime))){
            latestBattleWinnerList = campBattleUserInfoList;
        }

        //获取MILESTONE round
        List<MilestoneConfig> milestoneConfigs = JSONArray.parseArray(configService.getMilestoneConfig(), MilestoneConfig.class);
        int milestoneRoundId = (int) (adventurePoints / milestoneConfigs.get(milestoneConfigs.size() - 1).getAdventurePoints());

        UserEventInfo result = new UserEventInfo();
        result.setGamePoints(gamePoints);
        result.setTalentPoints(talentPoints);
        result.setBeansPotInfo(beansPotMap);
        result.setCampingKitInfo(eventSource.getCampingKitInfo(userId));
        result.setDailyAdventurePoints(Math.toIntExact(eventSource.getDailyAdventureScore(todayTag, userId)));
        result.setTotalAdventurePoints(Math.toIntExact(adventurePoints));
        result.setCampBattleStartTime(configService.convertToDateTimeStr(configService.getDailyBattleStartTime()));
        result.setCampBattleEndTime(battleEndTime);
        result.setIsCampBattleTime(configService.checkIfEidCelebrationTime(now));
        result.setCampBattleUserInfo(campBattleUserInfoList);
        result.setPreCampBattleUserInfo(preCampBattleUserInfoList);

        result.setTalentCampingInfo(eventSource.getTalentCampingInfo(userId));
        result.setMilestoneInfo(eventSource.getMilestoneInfo(milestoneRoundId, userId));
        result.setLatestBattleWinnerInfo(latestBattleWinnerList);

        return Result.success(result);
    }

    @Override
    public Result<GameResult> playGame(Integer gameType, Integer gameIndex, Integer userId, Integer playCount) {
        Date now = new Date();
        if (!configService.isEventTime(now.getTime()) && !configService.isExtraGameTime(now.getTime())) {
            return new Result<>(EventCode.NOT_GAME_TIME.getCode(), EventCode.NOT_GAME_TIME.getMsg());
        }
        if (playCount == null || playCount <= 0) {
            return new Result<>(EventCode.INVALID_PARAMS.getCode(), EventCode.INVALID_PARAMS.getMsg());
        }

        String lockKey = String.format(RedisKeyEnum.LOCK, EventSource.EVENT_DESC, "GAME", userId);
        boolean lock = eventSource.tryLock(lockKey);
        if (!lock) {
            log.info("playGame tryLock is error");
            return Result.error(EventCode.LOCK_ERROR);
        }
        try {
            if (gameType == BaseInfo.UNLOCK_ADVENTURE) {
                return unlockAdventure(gameIndex, userId);
            } else if (gameType == BaseInfo.EXPLORE) {
                return explore(gameIndex, userId, playCount);
            } else if (gameType == BaseInfo.TALENT_CAMPING) {
                return talentCamping(userId, playCount);
            } else {
                return new Result<>(EventCode.INVALID_PARAMS.getCode(), EventCode.INVALID_PARAMS.getMsg());
            }
        } catch (Exception e) {
            Loggers.ExceptionLogger.error("game has some error occur, the info is", e);
            return new Result<>(EventCode.LOCK_ERROR.getCode(), "");
        } finally {
            eventSource.unlock(lockKey);
        }
    }

    private Result<GameResult> unlockAdventure(Integer gameIndex, Integer userId) {
        Date now = new Date();
        String dayTag = EventUtils.getTodayTag(now);

        List<CampingExploreConfig> freeWaterDateConfigs =
                JSONArray.parseArray(configService.getCampExploreToolConfig(), CampingExploreConfig.class);

        if (gameIndex <= 0 || gameIndex > freeWaterDateConfigs.size()) {
            return new Result<>(EventCode.INVALID_PARAMS.getCode(), EventCode.INVALID_PARAMS.getMsg());
        }
        CampingExploreConfig config = freeWaterDateConfigs.get(gameIndex - 1);

        //判断积分
        int totalNeedPoint = config.getPointsRequired();
        long myPoints = eventSource.getUserInfo(userId, userInfo.gamePoints);
        if (myPoints < totalNeedPoint) {
            log.info(EventCode.GAME_POINT_NOT_ENOUGH.getMsg());
            return new Result<>(EventCode.GAME_POINT_NOT_ENOUGH.getCode(), EventCode.GAME_POINT_NOT_ENOUGH.getMsg());
        }

        //判断是否重复领取
        if (eventSource.checkIfExistCampingKit(userId, gameIndex)) {
            return new Result<>(EventCode.REPEAT_UNLOCK.getCode(), EventCode.REPEAT_UNLOCK.getMsg());
        }
        eventSource.setCampingKitInfo(userId, gameIndex);

        //扣减积分
        eventSource.setUserInfo(userId, userInfo.gamePoints, -totalNeedPoint);

        List<RewardDTO> rewards = config.getRewards();
        String rewardMsg = EventUtils.generateRewardMsg(rewards);

        //发送奖励
        utils.sendRewardHandler(userId, rewards, "UNLOCK_ADVENTURE");
        utils.sendSysNotice(userId, configService.getCampUnlockTitle(),
                String.format(configService.getCampUnlockMsg(), config.getName(), rewardMsg));

        Map<String, String> recordMap = new HashMap<>();
        recordMap.put("gameIndex", String.valueOf(gameIndex));
        recordMap.put("name", config.getName());
        utils.addRecord(userId,
                new Date(),
                RecordType.UNLOCK_ADVENTURE,
                JSON.toJSONString(recordMap),
                JSON.toJSONString(rewards));

        Map<String, Object> insertMap = new HashMap<>();
        insertMap.put("type", "UNLOCK_ADVENTURE");
        insertMap.put("gameIndex", gameIndex);
        insertMap.put("reward", JSON.toJSONString(rewards));
        RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));

        GameResult gameResult1 = new GameResult();
        gameResult1.setRewardList(rewards);
        gameResult1.setRewardContent(rewardMsg);


        return Result.success(gameResult1);
    }

    private Result<GameResult> explore(Integer gameIndex, Integer userId, Integer playCount) {
        Date now = new Date();
        String todayTag = EventUtils.getTodayTag(now);
        UserInfo userInfo = new UserInfo();

        List<String> campingExploreConfig = configService.getCampAreaNameList();

        List<DrawGameDTO> gameRewardsConfig = JSONArray.parseArray(configService.getCampExploreGameConfig(), DrawGameDTO.class);
        DrawGameDTO drawGameDTO = gameRewardsConfig.get(gameIndex - 1);

        //判断积分
        int totalNeedPoint = drawGameDTO.getNeedPoint() * playCount;
        long myPoints = eventSource.getUserInfo(userId, userInfo.gamePoints);
        if (myPoints < totalNeedPoint) {
            log.info(EventCode.GAME_POINT_NOT_ENOUGH.getMsg());
            return new Result<>(EventCode.GAME_POINT_NOT_ENOUGH.getCode(), EventCode.GAME_POINT_NOT_ENOUGH.getMsg());
        }
        //扣减积分
        eventSource.setUserInfo(userId, userInfo.gamePoints, -totalNeedPoint);

        //抽奖
        DrawMethodResultDTO gameResult = DrawUtil.getDrawResult(drawGameDTO, playCount);
        List<RewardDTO> sendRewardList = gameResult.getSendRewardList();

        String rewardMsg = EventUtils.generateRewardMsg(sendRewardList);

        int adventurePoints = configService.getCampExploreAdventurePoints().get(gameIndex - 1) * playCount;

        //排行榜、发奖
        utils.sendRewardHandler(userId, sendRewardList, "GAME_EXPLORE");
        long dailyAdventurePoints = eventSource.setDailyAdventureScore(todayTag, userId, adventurePoints);
        if(now.getTime() < configService.convertToDateTime(configService.getDailyBattleGenerateTime()).getTime()
                && dailyAdventurePoints - adventurePoints < configService.getDailyBattleNeedPoints()
                && dailyAdventurePoints >= configService.getDailyBattleNeedPoints()){
             if(eventSource.getCampBattleUserList(todayTag).size() < configService.getDailyBattleUserCount()){
                 eventSource.setCampBattleUserList(todayTag, userId);
             }
        }

        long totalAdventurePoints = eventSource.setUserInfo(userId, userInfo.adventurePoints, adventurePoints);

        List<MilestoneConfig> milestoneConfigs = JSONArray.parseArray(configService.getMilestoneConfig(), MilestoneConfig.class);
        int maxAdventureRequired = milestoneConfigs.get(milestoneConfigs.size() - 1).getAdventurePoints();

        int totalRound = (int) (totalAdventurePoints / maxAdventureRequired);
        long tempAdventurePoints = totalAdventurePoints % maxAdventureRequired;

        int bonus = 0;
        int mileStoneId = 0;
        for (int i = 0; i <= totalRound ; i++) {
            Set<String> milestoneInfo = eventSource.getMilestoneInfo(i, userId);
            for (MilestoneConfig milestoneConfig : milestoneConfigs) {
                Integer index = milestoneConfig.getIndex();
                if(i == totalRound && tempAdventurePoints < milestoneConfig.getAdventurePoints()){
                    break;
                }
                if((i < totalRound || tempAdventurePoints > milestoneConfig.getAdventurePoints()) && !milestoneInfo.contains(index.toString())){
                    mileStoneId = index;
                    eventSource.setMilestoneInfo(i, userId, index);
                    milestoneInfo.add(String.valueOf(index));
                    bonus += milestoneConfig.getBeans();

                    Map<String, String> recordMap = new HashMap<>();
                    recordMap.put("mileStoneId", String.valueOf(mileStoneId));
                    recordMap.put("beans", String.valueOf(milestoneConfig.getBeans()));
                    utils.addRecord(userId,
                            new Date(),
                            RecordType.MILESTONE,
                            JSON.toJSONString(recordMap),
                            JSON.toJSONString(sendRewardList));
                }
            }
        }

        utils.sendBeans(userId, bonus, "MILESTONE");


        RewardDTO rewardDTO = sendRewardList.stream().filter(v -> v.getType().equals(RewardType.BEAN.getType())).findFirst().orElse(null);
        if (rewardDTO != null) {
            //winner榜
            String key = String.format(TickerTapeKeyEnum.TICKER_TAPE_EXPLORE, EventSource.EVENT_DESC);
            utils.addWinnerRank(key, userId, gameIndex, JSON.toJSONString(Collections.singletonList(rewardDTO)));
        }

        String areaName = campingExploreConfig.get(gameIndex - 1);
        if (playCount == 1) {
            if(bonus == 0) {
                utils.sendSysNotice(userId, configService.getCampSinglePlayTitle(),
                        String.format(configService.getCampSinglePlayMsg(), areaName, adventurePoints, rewardMsg));
            }else{
                utils.sendSysNotice(userId, configService.getCampSinglePlayMilestoneTitle(),
                        String.format(configService.getCampSinglePlayMilestoneMsg(),
                                areaName, adventurePoints, mileStoneId, bonus,  rewardMsg));
            }
        } else {
            if(bonus == 0) {
                utils.sendSysNotice(userId, configService.getCampComboPlayTitle(),
                    String.format(configService.getCampComboPlayMsg(), areaName + " " + playCount,
                            adventurePoints, rewardMsg));
            }else{
                utils.sendSysNotice(userId, configService.getCampComboPlayMilestoneTitle(),
                        String.format(configService.getCampComboPlayMilestoneMsg(), areaName + " " + playCount,
                                adventurePoints, mileStoneId, bonus, rewardMsg));
            }

        }

        Map<String, String> recordMap = new HashMap<>();
        recordMap.put("gameIndex", String.valueOf(gameIndex));
        recordMap.put("name", areaName);
        recordMap.put("adventurePoints", String.valueOf(adventurePoints));
        recordMap.put("playCount", String.valueOf(playCount));
        utils.addRecord(userId,
                new Date(),
                RecordType.EXPLORE,
                JSON.toJSONString(recordMap),
                JSON.toJSONString(sendRewardList));

        Map<String, Object> insertMap = new HashMap<>();
        insertMap.put("type", "EID_CELEBRATION");
        insertMap.put("playCount", playCount);
        insertMap.put("gameIndex", gameIndex);
        insertMap.put("adventurePoints", adventurePoints);
        insertMap.put("reward", JSON.toJSONString(sendRewardList));
        RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));

        GameResult gameResult1 = new GameResult();
        gameResult1.setRewardList(sendRewardList);
        gameResult1.setRewardContent(rewardMsg);
        gameResult1.setAdventurePoints(adventurePoints);
        gameResult1.setTotalBonus(bonus);
        gameResult1.setMilestoneId(mileStoneId);

        return Result.success(gameResult1);
    }

    private Result<GameResult> talentCamping(Integer userId, Integer playCount) {
        Date now = new Date();
        String todayTag = EventUtils.getTodayTag(now);
        UserInfo userInfo = new UserInfo();

        //判断积分
        int totalNeedPoint = configService.getTalentCampingNeedPoints() * playCount;
        long myPoints = eventSource.getUserInfo(userId, userInfo.talentPoints);
        if (myPoints < totalNeedPoint) {
            log.info(EventCode.TALENT_POINT_NOT_ENOUGH.getMsg());
            return new Result<>(EventCode.TALENT_POINT_NOT_ENOUGH.getCode(), EventCode.TALENT_POINT_NOT_ENOUGH.getMsg());
        }
        //扣减积分
        eventSource.setUserInfo(userId, userInfo.talentPoints, -totalNeedPoint);

        Map<Integer, Integer> resultMap = new HashMap<>();
        Random random = new Random();
        for (int i = 0; i < playCount; i++) {
            double tempRate = random.nextDouble();
            int index = 0;
            for (Double rate : configService.getTalentCampingRateList()) {
                index++;
                tempRate -= rate;
                if (tempRate <= 0) {
                    if (resultMap.containsKey(index)) {
                        resultMap.put(index, resultMap.get(index) + 1);
                    } else {
                        resultMap.put(index, 1);
                    }
                    break;
                }
            }
        }

        //抽奖
        List<RewardDTO> totalSendRewardList = new ArrayList<>();

        String campingItemName = "";
        String firstItemName = "";
        StringBuilder sb = new StringBuilder();
        StringBuilder bonusItemName = new StringBuilder();
        int totalGems = 0;
        for (Map.Entry<Integer, Integer> entry : resultMap.entrySet()) {
            Integer itemId = entry.getKey();
            Integer value = entry.getValue();

            firstItemName = configService.getTalentCampingNameList().get(itemId - 1);
            sb.append(configService.getTalentCampingNameList().get(itemId - 1)).append(" ")
                    .append(entry.getValue()).append(" times").append(" + ");

            List<DrawGameDTO> gameRewardsConfig = JSONArray.parseArray(configService.getTalentCampingGameConfig(), DrawGameDTO.class);
            DrawMethodResultDTO gameResult = DrawUtil.getDrawResult(gameRewardsConfig.get(itemId - 1), entry.getValue());
            totalSendRewardList = EventUtils.mergeTwoRewardListByDesc(totalSendRewardList, gameResult.getSendRewardList());

            long total = eventSource.setTalentCampingInfo(String.valueOf(userId), itemId, value);
            int completeTimes = (int) (total / configService.getTalentCampingItemRequired()
                                - (total - value) / configService.getTalentCampingItemRequired());
            if(completeTimes > 0){
                totalGems += completeTimes * configService.getTalentCampingItemGems();
                bonusItemName.append(completeTimes * configService.getTalentCampingItemRequired()).append(" ").append(configService.getTalentCampingNameList().get(itemId - 1))
                        .append(" + ");
            }
        }

        if (sb.length() > 3) {
            campingItemName = sb.substring(0, sb.length() - 3);
        }
        String bonusName = "";
        if (bonusItemName.length() > 3) {
            bonusName = bonusItemName.substring(0, bonusItemName.length() - 3);
        }

        String rewardMsg = EventUtils.generateRewardMsg(totalSendRewardList);


        //排行榜、发奖
        utils.sendRewardHandler(userId, totalSendRewardList, "TALENT_CAMPING");
        if(totalGems > 0) {
            utils.sendGems(userId, totalGems, "BONUS");
        }
        //winner榜
        String key = String.format(TickerTapeKeyEnum.TICKER_TAPE_TALENT_CAMPING, EventSource.EVENT_DESC);
        utils.addWinnerRank(key, userId, playCount, JSON.toJSONString(Collections.singletonList(totalSendRewardList)));


        if (playCount == 1) {
            if(totalGems > 0){
                utils.sendSysNotice(userId, configService.getTalentCampingSinglePlayBonusTitle(),
                        String.format(configService.getTalentCampingSinglePlayBonusMsg(), firstItemName, rewardMsg, firstItemName));
            }else {
                utils.sendSysNotice(userId, configService.getTalentCampingSinglePlayTitle(),
                        String.format(configService.getTalentCampingSinglePlayMsg(), firstItemName, rewardMsg));
            } } else {
            if(totalGems > 0){
                utils.sendSysNotice(userId, configService.getTalentCampingComboPlayBonusTitle(),
                        String.format(configService.getTalentCampingComboPlayBonusMsg(), campingItemName, rewardMsg, bonusName, totalGems));
            }else{
                utils.sendSysNotice(userId, configService.getTalentCampingComboPlayTitle(),
                        String.format(configService.getTalentCampingComboPlayMsg(), campingItemName, rewardMsg));
            }

        }

        Map<String, String> recordMap = new HashMap<>();
        recordMap.put("playCount", String.valueOf(playCount));
        recordMap.put("resultMap", JSON.toJSONString(resultMap));
        recordMap.put("campingItemName", campingItemName);
        recordMap.put("totalBonus", String.valueOf(totalGems));
        utils.addRecord(userId,
                new Date(),
                RecordType.TALENT_CAMPING,
                JSON.toJSONString(recordMap),
                JSON.toJSONString(totalSendRewardList));

        Map<String, Object> insertMap = new HashMap<>();
        insertMap.put("type", "TALENT_CAMPING");
        insertMap.put("playCount", playCount);
        insertMap.put("totalBonus", totalGems);
        insertMap.put("resultMap", JSON.toJSONString(resultMap));
        insertMap.put("reward", JSON.toJSONString(totalSendRewardList));
        RewardUtil.insertUserJoinRecord(userId, JSON.toJSONString(insertMap));

        GameResult gameResult1 = new GameResult();
        gameResult1.setRewardList(totalSendRewardList);
        gameResult1.setRewardContent(rewardMsg);
        gameResult1.setTalentCampingResultMap(resultMap);
        gameResult1.setCampingItemName(campingItemName);
        gameResult1.setTotalBonus(totalGems);

        return Result.success(gameResult1);
    }
}
