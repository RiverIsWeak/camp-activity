package com.melot.kk.activity.camp.server.util;

import com.melot.common.driver.service.MessageService;
import com.melot.kk.multi.interact.api.service.MultiRoomResourceService;
import com.melot.kkcore.actor.service.ActorService;
import com.melot.kkcore.user.service.KkUserService;
import com.melot.module.kkrpc.annotation.RpcConsumer;
import com.melot.module.packagegift.driver.service.CarService;
import com.melot.module.packagegift.driver.service.VipService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * BeanManager.
 * KKRPC bean管理
 * @author junjian.lan@melot.cn
 * description: 管理常见的kkrpc 服务bean 具体基础服务配置见link 骨架仅提供部分
 * @link <a href="http://git.melot.local/KKTV/StreamKar/Server/Activity/kk-activity-baseUtils"> kk-activity-abseUtils</a>
 * path:com.melot.kk.activity.combat.server.util-BeanManager
 * date: 2023/2/10 9:38
 * version: 1.0.0
 */
@Component
@Slf4j
public class BeanManager {
    
    @RpcConsumer
    private MessageService messageService;
    
    @RpcConsumer
    private CarService carService;
    
    @RpcConsumer
    private VipService vipService;
    
    @RpcConsumer
    private MultiRoomResourceService multiRoomResourceService;
    
    @RpcConsumer
    private KkUserService kkUserService;
    
    @RpcConsumer
    private ActorService actorService;
}
