 package com.melot.kk.activity.camp.server.model.constants;

/**
 * @author yanqing.zou
 * @date 2023-09-04 14:45
 * Description
 */
public class RedisKeyEnum {

    public static final String BEANS_TOTAL_SEND="%s:beans_total_send";

    public static final String BEANS_TOTAL_RECEIVE = "%s:beans_total_receive";

    public static final String BEANS_DAILY_SEND = "%s:beans_daily_send_%s";

    public static final String BEANS_DAILY_RECEIVE = "%s:beans_daily_receive_%s";

    /**
     * 用户信息
     * GAME_POINTS
     */
    public static final String USER_INFO = "%s:USER_INFO_%s";


    public static final String DAILY_SCORES = "%s:daily_scores_%s";

    public static final String TOTAL_SCORES = "%s:total_scores";

    public static final String BEANS_POT_INFO = "%s:beans_pot_info";

    public static final String RECORD = "%s:record_%s_%s";

    public static final String LOCK_GAME = "%s:lock_game_%s";

    public static final String LOCK = "%s:lock_%s_%s";

    public static final String LOCK_JOB = "%s:lock_job";

    public static final String LOCK_GAME_RESET = "%s:lock_game_reset_%s";

    public static final String MILESTONE_INFO = "%s:mileStone_info_%s_%s";

    public static final String CAMPING_KIT_INFO = "%s:camping_kit_info_%s";

    public static final String CAMP_BATTLE_USER_LIST = "%s:camp_battle_user_List_%s";

    public static final String CAMP_BATTLE_USER_RANK_INFO = "%s:camp_battle_user_rank_info_%s";

    public static final String TALENT_CAMPING_INFO = "%s:talent_camping_info_%s";

    public static final String DAILY_ADVENTURE_SCORES = "%s:daily_adventure_scores_%s";


}
