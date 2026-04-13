package com.melot.kk.activity.camp.server.redis;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.melot.common.melot_jedis.JedisWrapper;
import com.melot.kk.activity.base.util.client.domain.ProfitDTO;
import com.melot.kk.activity.base.util.utils.ProfitUtil;

import com.melot.kk.activity.camp.server.config.ConfigService;
import com.melot.kk.activity.camp.server.model.constants.RedisKeyEnum;
import com.melot.kk.activity.camp.server.model.constants.TickerTapeKeyEnum;
import com.melot.kk.activity.camp.server.model.domain.PageInfo;
import com.melot.kk.activity.camp.server.model.domain.PageResult;
import com.melot.kk.activity.camp.server.model.domain.UserInfo;
import com.melot.kk.activity.camp.server.util.EventUtils;
import com.melot.kkcore.user.service.KkUserService;
import com.melot.module.kkrpc.annotation.RpcConsumer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Tuple;

import javax.annotation.PostConstruct;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * DemoSource.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.fightChampion.server.redis-DemoSource
 * date: 2021-2-7 16:45
 * version: 1.0.0
 */

@Component
@Slf4j
public class EventSource {

    private static final int EXPIRE_TIME = 3 * 30 * 24 * 60 * 60;

    private final int LOCK_EXPIRE_TIME = 5;

    private static final int ORDER_EXPIRE_TIME = 60 * 60;

    public static String EVENT_DESC;

    @Autowired
    private EventUtils utils;


    @Autowired
    @Qualifier("redis4_6379_0")
    private JedisWrapper redis;

    @Autowired
    private ConfigService configService;

    @RpcConsumer(version = "1.1.9-v2")
    private KkUserService kkUserService;


    @PostConstruct
    public void initCacheRankKey() {
        EVENT_DESC = configService.getEventDesc();

        initAutomationRank();

        ProfitUtil.initEventProfitInfo();
    }

    private static final String BEANS_TOTAL_SEND = RedisKeyEnum.BEANS_TOTAL_SEND;
    public void setBeansTotalSend(Integer userId, long beans) {
        String key = String.format(BEANS_TOTAL_SEND, EVENT_DESC);
        updateZincrby(key, beans, userId.toString());
    }
    public long getBeansTotalSend(Integer userId) {
        String key = String.format(BEANS_TOTAL_SEND, EVENT_DESC);
        Double score = redis.SORTSETS.zscore(key, userId.toString());
        return score == null ? 0L : score.longValue();
    }
    public PageResult<Set<Tuple>> getBeansTotalSendRank(Integer pageNum, Integer pageSize) {
        String key = String.format(BEANS_TOTAL_SEND, EVENT_DESC);
        return getSortedSetPageInfo(key, pageNum, pageSize);
    }

    private static final String BEANS_TOTAL_RECEIVE = RedisKeyEnum.BEANS_TOTAL_RECEIVE;
    public long setBeansTotalReceive(Integer userId, long beans) {
        String key = String.format(BEANS_TOTAL_RECEIVE, EVENT_DESC);
        return (long) updateZincrby(key, beans, userId.toString());
    }
    public long getBeansTotalReceive(Integer userId) {
        String key = String.format(BEANS_TOTAL_RECEIVE, EVENT_DESC);
        Double score = redis.SORTSETS.zscore(key, userId.toString());
        return score == null ? 0L : score.longValue();
    }
    public PageResult<Set<Tuple>> getBeansTotalReceivedRank(Integer pageNum, Integer pageSize) {
        String key = String.format(BEANS_TOTAL_RECEIVE, EVENT_DESC);
        return getSortedSetPageInfo(key, pageNum, pageSize);
    }

    private static final String BEANS_DAILY_SEND = RedisKeyEnum.BEANS_DAILY_SEND;
    public long setBeansDailySend(String dayTag, Integer userId, long beans) {
        String key = String.format(BEANS_DAILY_SEND, EVENT_DESC, dayTag);
        return (long) updateZincrby(key, beans, userId.toString());
    }
    public long getBeansDailySend(String dayTag, Integer userId) {
        String key = String.format(BEANS_DAILY_SEND, EVENT_DESC, dayTag);
        Double score = redis.SORTSETS.zscore(key, userId.toString());
        return score == null ? 0L : score.longValue();
    }
    public PageResult<Set<Tuple>> getBeansDailySendeRank(String dayTag, Integer pageNum, Integer pageSize) {
        String key = String.format(BEANS_DAILY_SEND, EVENT_DESC, dayTag);
        return getSortedSetPageInfo(key, pageNum, pageSize);
    }

    private static final String BEANS_DAILY_RECEIVE = RedisKeyEnum.BEANS_DAILY_RECEIVE;
    public long setBeansDailyReceive(String dayTag, Integer userId, long beans) {
        String key = String.format(BEANS_DAILY_RECEIVE, EVENT_DESC, dayTag);
        return (long) updateZincrby(key, beans, userId.toString());
    }
    public long getBeansDailyReceive(String dayTag, Integer userId) {
        String key = String.format(BEANS_DAILY_RECEIVE, EVENT_DESC, dayTag);
        Double score = redis.SORTSETS.zscore(key, userId.toString());
        return score == null ? 0L : score.longValue();
    }
    public PageResult<Set<Tuple>> getBeansDailyReceiveRank(String dayTag, Integer pageNum, Integer pageSize) {
        String key = String.format(BEANS_DAILY_RECEIVE, EVENT_DESC, dayTag);
        return getSortedSetPageInfo(key, pageNum, pageSize);
    }


    public static final String USER_INFO = RedisKeyEnum.USER_INFO;
    public long setUserInfo(Integer userId, String field, long value) {
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        return updateHincrby(key, field, value);
    }
    public void setUserInfoV2(Integer userId, String field, long value) {
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        updateHash(key, field, String.valueOf(value));
    }
    public void setUserInfoIfStringValue(Integer userId, String field, String value) {
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        updateHash(key, field, String.valueOf(value));
    }
    public void batchSetUserInfo(Integer userId, Map<String, String> map) {
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        redis.HASH.hmset(key, map);
        redis.KEYS.expire(key, getExpireTime());
    }
    public long getUserInfo(Integer userId, String field) {
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        String value = redis.HASH.hget(key, field);
        return StringUtils.isEmpty(value) ? 0L : Long.parseLong(value);
    }
    public String getUserInfoV2(Integer userId, String field) {
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        return redis.HASH.hget(key, field);
    }
    public void delUserInfo(Integer userId, String field){
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        redis.HASH.hdel(key, field);
    }
    public Map<String, Long> getAllUserInfo(Integer userId) {
        String key = String.format(USER_INFO, EVENT_DESC, userId);
        Map<String, String> map = redis.HASH.hgetAll(key);

        Map<String, Long> resultMap = new HashMap<>();

        Class<UserInfo> userInfoClass = UserInfo.class;
        Field[] declaredFields = userInfoClass.getDeclaredFields();

        for (Field declaredField : declaredFields) {
            String name = declaredField.getName();
            String methodName = "get" + name.substring(0, 1).toUpperCase() + name.substring(1);
            Method method;
            String value = null;
            try {
                method = userInfoClass.getDeclaredMethod(methodName);
                Object invoke = method.invoke(new UserInfo());
                value = invoke.toString();
            } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
                e.printStackTrace();
            }

            if (StringUtils.isEmpty(map.get(value))) {
                resultMap.put(value, 0L);
                continue;
            }
            resultMap.put(value, Long.parseLong(map.get(value)));
        }

        return resultMap;
    }


    public static final String DAILY_SCORES = RedisKeyEnum.DAILY_SCORES;
    public long setDailyScores(String dayTag, Integer userId, Integer value){
        String key = String.format(DAILY_SCORES, EVENT_DESC, dayTag);
        return (long) updateZincrby(key, value, userId.toString());
    }
    public Long getDailyScores(String dayTag, Integer userId){
        String key = String.format(DAILY_SCORES, EVENT_DESC, dayTag);
        Double score = redis.SORTSETS.zscore(key, userId.toString());
        return EventUtils.checkWhetherEmpty(score);
    }
    public PageResult<Set<Tuple>> getDailyScoresRank(String dayTag, Integer pageNum, Integer pageSize){
        String key = String.format(DAILY_SCORES, EVENT_DESC, dayTag);
        return getSortedSetPageInfo(key, pageNum, pageSize);
    }

    public static final String DAILY_ADVENTURE_SCORES = RedisKeyEnum.DAILY_ADVENTURE_SCORES;
    public long setDailyAdventureScore(String dayTag, Integer userId, Integer value){
        String key = String.format(DAILY_ADVENTURE_SCORES, EVENT_DESC, dayTag);
        return (long) updateZincrby(key, value, userId.toString());
    }
    public Long getDailyAdventureScore(String dayTag, Integer userId){
        String key = String.format(DAILY_ADVENTURE_SCORES, EVENT_DESC, dayTag);
        Double score = redis.SORTSETS.zscore(key, userId.toString());
        return EventUtils.checkWhetherEmpty(score);
    }
    public PageResult<Set<Tuple>> getDailyAdventureRank(String dayTag, Integer pageNum, Integer pageSize){
        String key = String.format(DAILY_ADVENTURE_SCORES, EVENT_DESC, dayTag);
        return getSortedSetPageInfo(key, pageNum, pageSize);
    }

    public static final String TOTAL_SCORES = RedisKeyEnum.TOTAL_SCORES;
    public long setTotalScores(Integer userId, Integer value){
        String key = String.format(TOTAL_SCORES, EVENT_DESC);
        return (long) updateZincrby(key, value, userId.toString());
    }
    public Long getTotalScores(Integer userId){
        String key = String.format(TOTAL_SCORES, EVENT_DESC);
        Double score = redis.SORTSETS.zscore(key, userId.toString());
        return EventUtils.checkWhetherEmpty(score);
    }

    private static final String BEANS_POT_INFO = RedisKeyEnum.BEANS_POT_INFO;
    public void setBeansPotInfo(String field, Long beans) {
        String key = String.format(BEANS_POT_INFO, EVENT_DESC);
        updateHincrby(key, field, beans);
    }
    public Long getBeansPotInfo(String field) {
        String key = String.format(BEANS_POT_INFO, EVENT_DESC);
        String score = redis.HASH.hget(key, field);
        return StringUtils.isEmpty(score) ? 0L : Long.parseLong(score);
    }
    public Map<String, String> getAllBeansPotInfo() {
        String key = String.format(BEANS_POT_INFO, EVENT_DESC);
        Map<String, String> map = redis.HASH.hgetAll(key);
        return map.isEmpty() ? new HashMap<>() : map;
    }

    private static final String RECORD = RedisKeyEnum.RECORD;
    public void setRecord(Integer userId, Integer type, String record) {
        String key = String.format(RECORD, EVENT_DESC, type, userId);
        updateList(key, record);
    }

    private static final String LOCK_JOB = RedisKeyEnum.LOCK_JOB;

    public int setLockJob(String member) {
        String key = String.format(LOCK_JOB, EVENT_DESC);
        return (int) updateHincrby(key, member, 1);
    }

    public int getLockJobValue(String member) {
        String key = String.format(LOCK_JOB, EVENT_DESC);
        String score = redis.HASH.hget(key, member);
        return StringUtils.isEmpty(score) ? 0 : Integer.parseInt(score);
    }

    public static final String LOCK_GAME_RESET = RedisKeyEnum.LOCK_GAME_RESET;

    public int setLockGameReset(String dayTag, Integer userId) {
        String key = String.format(LOCK_GAME_RESET, EVENT_DESC, dayTag);
        return (int) updateHincrby(key, userId.toString(), 1);
    }

    public static final String MILESTONE_INFO = RedisKeyEnum.MILESTONE_INFO;
    public void setMilestoneInfo(Integer round, Integer userId, Integer id){
        String key = String.format(MILESTONE_INFO, EVENT_DESC, round, userId);
        updateSet(key, String.valueOf(id));
    }
    public Set<String> getMilestoneInfo(Integer round, Integer userId){
        String key = String.format(MILESTONE_INFO, EVENT_DESC, round, userId);
        return redis.SETS.smembers(key);
    }


    public static final String CAMPING_KIT_INFO = RedisKeyEnum.CAMPING_KIT_INFO;
    public void setCampingKitInfo(Integer userId, Integer value){
        String key = String.format(CAMPING_KIT_INFO, EVENT_DESC, userId);
        updateSet(key, String.valueOf(value));
    }
    public boolean checkIfExistCampingKit(Integer userId, Integer value){
        String key = String.format(CAMPING_KIT_INFO, EVENT_DESC, userId);
        return redis.SETS.sismember(key, value.toString());
    }
    public Set<String> getCampingKitInfo(Integer userId){
        String key = String.format(CAMPING_KIT_INFO, EVENT_DESC, userId);
        return redis.SETS.smembers(key);
    }

    public static final String CAMP_BATTLE_USER_LIST = RedisKeyEnum.CAMP_BATTLE_USER_LIST;
    public void setCampBattleUserList(String dayTag, Integer userId){
        String key = String.format(CAMP_BATTLE_USER_LIST, EVENT_DESC, dayTag);
        updateList(key, userId.toString());
    }
    public List<String> getCampBattleUserList(String dayTag){
        String key = String.format(CAMP_BATTLE_USER_LIST, EVENT_DESC, dayTag);
        return redis.LISTS.lrange(key, 0, -1);
    }

    public static final String CAMP_BATTLE_USER_INFO = RedisKeyEnum.CAMP_BATTLE_USER_RANK_INFO;
    public void setCampBattleUserRankInfo(String dayTag, Integer userId, Long score){
        String key = String.format(CAMP_BATTLE_USER_INFO, EVENT_DESC, dayTag);
        updateZincrby(key, score, String.valueOf(userId));
    }
    public Long getCampBattleUserRankInfo(String dayTag, Integer userId){
        String key = String.format(CAMP_BATTLE_USER_INFO, EVENT_DESC, dayTag);
        return EventUtils.checkWhetherEmpty(redis.SORTSETS.zscore(key, userId.toString()));
    }
    public PageResult<Set<Tuple>> getCampBattleUserRankInfoList(String dayTag, Integer pageNum, Integer pageSize){
        String key = String.format(CAMP_BATTLE_USER_INFO, EVENT_DESC, dayTag);
        return getSortedSetPageInfo(key, pageNum, pageSize);
    }

    public Set<Tuple> getCampBattleUserInfoRank(String dayTag){
        String key = String.format(CAMP_BATTLE_USER_INFO, EVENT_DESC, dayTag);
        return redis.SORTSETS.zrevrangeWithScores(key, 0, -1);
    }

    public static final String TALENT_CAMPING_INFO = RedisKeyEnum.TALENT_CAMPING_INFO;
    public long setTalentCampingInfo(String userId, Integer id, Integer value){
        String key = String.format(TALENT_CAMPING_INFO, EVENT_DESC, userId);
        return updateHincrby(key, String.valueOf(id), value);
    }
    public Map<String, String> getTalentCampingInfo(Integer userId){
        String key = String.format(TALENT_CAMPING_INFO, EVENT_DESC, userId);
        return redis.HASH.hgetAll(key);
    }


    public void addWinnerRankInfo(String key, String member, long score) {
        updateZincrby(key, score, member);
    }

    public boolean tryLock(String key) {
        long value = redis.STRINGS.setnx(key, "1");
        redis.expire(key, LOCK_EXPIRE_TIME);
        if (value == 0) {
            return false;
        }
        return true;
    }

    public void unlock(String key) {
        String s = redis.STRINGS.get(key);
        if (StringUtils.isNotEmpty(s)) {
            redis.KEYS.del(key);
        }
    }

    public PageResult<Set<Tuple>> getSortedSetPageInfo(String key, Integer pageNum, Integer pageSize) {
        long len = redis.SORTSETS.zcard(key);
        PageInfo pageInfo = dealPageInfo(len, pageNum, pageSize);
        Integer pageCount = pageInfo.getPageCount();
        Integer start = pageInfo.getStart();
        Integer end = pageInfo.getEnd();
        Set<Tuple> tuples = redis.SORTSETS.zrevrangeWithScores(key, start, end);
        PageResult<Set<Tuple>> pageResult = new PageResult<>((int) len, pageCount, tuples);
        pageResult.setStart(start);
        pageResult.setEnd(end);
        return pageResult;
    }

    /**
     * 用于需要按照时间排序，需要多拿额外的条数
     * @param key
     * @param pageNum
     * @param pageSize
     * @return
     */
    public PageResult<Set<Tuple>> getSortedSetPageInfoWithTime(String key, Integer pageNum, Integer pageSize, Integer offsetRecord) {
        long len = redis.SORTSETS.zcard(key);
        int end = pageNum * pageSize + offsetRecord - 1;
        end = end > len ? (int) len : end;
        int pageCount = (int) Math.ceil((float)len / pageSize);

        Set<Tuple> tuples = redis.SORTSETS.zrevrangeWithScores(key, 0, end);

        return new PageResult<>((int) len, pageCount, tuples);
    }


    public double updateZincrby(String key, double score, String member) {
        double result = redis.SORTSETS.zincrby(key, score, member);
        redis.KEYS.expire(key, getExpireTime());
        return result;
    }

    public double updateZset(String key, double score, String member) {
        double result = redis.SORTSETS.zadd(key, score, member);
        redis.KEYS.expire(key, getExpireTime());
        return result;
    }

    public void updateList(String key, String value) {
        redis.LISTS.lpush(key, value);
        redis.KEYS.expire(key, getExpireTime());
    }

    public long updateSet(String key, String value) {
        long count = redis.SETS.sadd(key, value);
        redis.KEYS.expire(key, getExpireTime());
        return count;
    }

    public void updateHash(String key, String field, String value) {
        redis.HASH.hset(key, field, value);
        redis.KEYS.expire(key, getExpireTime());
    }

    public long updateHincrby(String key, String field, long value) {
        long score = redis.HASH.hincrby(key, field, value);
        redis.KEYS.expire(key, getExpireTime());
        return score;
    }

    public int getExpireTime() {
        return (int) ((DateUtil.parse(configService.getEndTime(), DatePattern.NORM_DATETIME_FORMAT).getTime()
                - System.currentTimeMillis()) / 1000
                + EXPIRE_TIME);
    }

    public PageInfo dealPageInfo(long len, Integer pageNum, Integer pageSize) {
        int pageCount = (int) Math.ceil((float) len / (float) pageSize);
        int start = Math.min((pageNum - 1) * pageSize, Math.max(pageCount - 1, 0) * pageSize);
        int end = Math.min(pageNum * pageSize - 1, (int) len - 1);
        return new PageInfo(pageCount, start, end);
    }


    private static final String SYS_PROFIT = "%s:sys_profit_%s";

    public void updateSysProfit(long giftSendTime, long consumeMoney) {
        String key = String.format(SYS_PROFIT, configService.getEventDesc(), DateUtil.format(new Date(giftSendTime), "yyyy-MM-dd"));
        String field = consumeMoney > 0 ? "sysGetBeans" : "sysSendBeans";
        redis.HASH.hincrby(key, field, Math.abs(consumeMoney));
        redis.KEYS.expire(key, EXPIRE_TIME);
    }

    public void updateSysSendGem(Date now, long gemCount) {
        String key = String.format(SYS_PROFIT, configService.getEventDesc(), DateUtil.format(now, "yyyy-MM-dd"));
        redis.HASH.hincrby(key, "sysSendGem", Math.abs(gemCount));
        redis.KEYS.expire(key, EXPIRE_TIME);
    }


    public List<ProfitDTO> getProfit() {
        List<ProfitDTO> result = new ArrayList<>();

        long deltaDay = DateUtil.betweenDay(DateUtil.parse(configService.getStartTime()), DateUtil.parse(configService.getEndTime()), true);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(DateUtil.parse(configService.getStartTime()).getTime());
        for (int i = 1; i <= deltaDay; i++) {
            String dayTag = DateUtil.format(calendar.getTime(), "yyyy-MM-dd");
            String key = String.format(SYS_PROFIT, configService.getEventDesc(), dayTag);
            Map<String, String> map = redis.HASH.hgetAll(key);
            ProfitDTO dto = new ProfitDTO();
            dto.setDayTag(dayTag);
            dto.setSysGetBean(0L);
            dto.setSysSendBean(0L);
            dto.setSysSendGem(0L);

            if (map.size() > 0) {
                String sendStr = map.get("sysSendBeans");
                long sendBean = sendStr == null ? 0L : Long.parseLong(sendStr);
                if (sendBean >= 0) {
                    dto.setSysSendBean(sendBean);
                    dto.setSysSendDollars(BigDecimal.valueOf(sendBean / 8000d).setScale(3, RoundingMode.UP).doubleValue());
                }

                String getStr = map.get("sysGetBeans");
                long getBean = getStr == null ? 0L : Long.parseLong(getStr);
                if (getBean >= 0) {
                    dto.setSysGetBean(getBean);
                    dto.setSysGetDollars(BigDecimal.valueOf(getBean / 8000d).setScale(3, RoundingMode.UP).doubleValue());
                }

                String gemStr = map.get("sysSendGem");
                dto.setSysSendGem(gemStr == null ? 0L : Long.parseLong(gemStr));
                result.add(dto);
            }
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        //计算总收益
        Long sysSendBean = 0L;
        Double sysSendDollars = 0d;
        Long sysGetBean = 0L;
        Double sysGetDollars = 0d;
        Long sysSendGem = 0L;
        for (ProfitDTO profitShowDTO : result) {
            sysSendBean += profitShowDTO.getSysSendBean();
            sysSendDollars += profitShowDTO.getSysSendDollars();
            sysGetBean += profitShowDTO.getSysGetBean();
            sysGetDollars += profitShowDTO.getSysGetDollars();
            sysSendGem += profitShowDTO.getSysSendGem();
        }
        Collections.reverse(result);
        ProfitDTO profitShowDTO = new ProfitDTO();
        profitShowDTO.setDayTag("total");
        profitShowDTO.setSysSendBean(sysSendBean);
        profitShowDTO.setSysSendDollars(sysSendDollars);
        profitShowDTO.setSysGetBean(sysGetBean);
        profitShowDTO.setSysGetDollars(sysGetDollars);
        profitShowDTO.setSysSendGem(sysSendGem);
        result.add(profitShowDTO);
        Collections.reverse(result);

        return result;
    }


    public void initAutomationRank() {
        try {
            log.info("初始化榜单显示配置key 开始==========");
            String configKey = String.format(TickerTapeKeyEnum.PUSH_RANK_CONFIG_KEY, EVENT_DESC);
            List<String> winnerRankKeys = Arrays.asList(
                    String.format(TickerTapeKeyEnum.TICKER_TAPE_EXPLORE, EVENT_DESC),
                    String.format(TickerTapeKeyEnum.TICKER_TAPE_TALENT_CAMPING, EVENT_DESC)
            );

            List<String> leaderBoardKeys = new ArrayList<>();
            leaderBoardKeys.add(String.format(RedisKeyEnum.BEANS_TOTAL_SEND, EVENT_DESC));
            leaderBoardKeys.add(String.format(RedisKeyEnum.BEANS_TOTAL_RECEIVE, EVENT_DESC));
            leaderBoardKeys.add(String.format(RedisKeyEnum.BEANS_DAILY_SEND, EVENT_DESC, "%s"));
            leaderBoardKeys.add(String.format(RedisKeyEnum.BEANS_DAILY_RECEIVE, EVENT_DESC, "%s"));
            leaderBoardKeys.add(String.format(RedisKeyEnum.DAILY_ADVENTURE_SCORES, EVENT_DESC, "%s"));

            List<String> recordKeys = new ArrayList<>();
            recordKeys.add(String.format(RedisKeyEnum.RECORD, EVENT_DESC, "%s", "%s"));

            for (int i = 1; i <= winnerRankKeys.size(); i++) {
                updateHash(configKey, String.valueOf(i), winnerRankKeys.get(i - 1));
            }
            for (int i = 1; i <= leaderBoardKeys.size(); i++) {
                updateHash(configKey, String.valueOf(i + 10), leaderBoardKeys.get(i - 1));
            }
            for (int i = 1; i <= recordKeys.size(); i++) {
                updateHash(configKey, String.valueOf(i + 20), recordKeys.get(i - 1));
            }
            redis.expire(configKey, EXPIRE_TIME);
            log.info("初始化榜单显示配置key 成功==========  个数={}", winnerRankKeys.size() + leaderBoardKeys.size());
        } catch (Exception e) {
            log.info("初始化榜单显示配置key 失败==========", e);
        }
    }

}
