package com.melot.kk.activity.camp.api.constants;

import com.melot.kk.result.constants.CodeInterface;

/**
 * CupidResultCode.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.cupid.client.constants-CupidResultCode
 * date: 2021/1/22 14:36
 * version: 1.0.0
 */
public enum EventCode implements CodeInterface {

    /**
     * 成功
     */
    /**
     * 成功
     */
    SUCCESS(0L, "SUCCESS"),
    ERROR(1000L,"ERROR"),
    GAME_ERROR(2000,"GAME_ERROR"),
    SERVER_ERROR(10000000L,"SERVER_ERROR"),
    LOCK_ERROR(10000001L,"SERVICE IS BUSY, PLEASE TRY AGAIN"),
    INVALID_PARAMS(10000002L, "INVALID_PARAMS"),
    GAME_POINT_NOT_ENOUGH(10000004L, "GAME_POINT_NOT_ENOUGH"),
    TALENT_POINT_NOT_ENOUGH(10000005L, "GAME_POINT_NOT_ENOUGH"),
    MORE_THAN_PLAY_LIMIT(10000006L, "MORE_THAN_PLAY_LIMIT"),
    NOT_EVENT_TIME(10000007L,"NOT_EVENT_TIME"),
    REPEAT_RECEIVE_REWARD(10000008L, "REPEAT_RECEIVE_REWARD"),
    CONFIG_ERROR(10000009L, "CONFIG_ERROR"),
    TASK_NOT_COMPLETE(1000010L, "TASK_NOT_COMPLETE"),
    NOT_GAME_TIME(1000011L, "NOT_GAME_TIME"),
    REPEAT_UNLOCK(1000012L, "REPEAT_UNLOCK"),
    ;

    private Long code;

    private String msg;


    /**
     * 获取对应module code枚举
     * @param code 模块code
     * @param msg 结果信息
     */
    EventCode(long code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public Long getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}
