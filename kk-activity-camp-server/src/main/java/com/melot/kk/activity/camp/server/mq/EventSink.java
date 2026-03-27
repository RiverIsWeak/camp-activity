package com.melot.kk.activity.camp.server.mq;

import org.springframework.cloud.stream.annotation.Input;
import org.springframework.messaging.SubscribableChannel;

/**
 * GiftSink.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.camp.server.mq-GiftSink
 * date: 2021/2/5 15:17
 * version: 1.0.0
 */
public interface EventSink {

    /**
     * 送礼流式订阅管道
     * @return 订阅实例
     */
    @Input(value = "nodeProcess")
    SubscribableChannel giftInput();
}
