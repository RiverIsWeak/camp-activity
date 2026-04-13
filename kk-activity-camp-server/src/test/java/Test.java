import com.alibaba.fastjson.JSON;
import com.melot.common.melot_jedis.JedisWrapper;
import com.melot.kk.activity.camp.api.domain.UserEventInfo;
import com.melot.kk.activity.camp.api.service.CampService;
import com.melot.kk.activity.camp.server.redis.EventSource;
import com.melot.kk.activity.camp.server.task.BattleJob;
import com.melot.kk.activity.camp.server.task.OverallRewardJob;
import com.melot.kk.activity.camp.server.task.RewardJob;
import com.melot.kk.result.domain.Result;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import redis.clients.jedis.Tuple;

import java.util.Set;

/**
 * @author yanqing.zou
 * @date 2023-09-13 10:36
 * Description
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes =com.melot.kk.activity.camp.server.Application.class)
public class Test {

    @Autowired
    @Qualifier("redis4_6379_0")
    private JedisWrapper redis;

    @Autowired
    private EventSource eventSource;

    @Autowired
    private BattleJob battleJob;

    @Autowired
    private CampService campService;

    @Autowired
    private RewardJob rewardJob;

    @Autowired
    private OverallRewardJob overallRewardJob;


    @org.junit.Test
    public void sendReward(){
        battleJob.execute(null);
    }

    @org.junit.Test
    public void getUserInfo(){
        Result<UserEventInfo> userEventInfo = campService.getUserEventInfo(596492501);
    }


    @org.junit.Test
    public void rewardJob(){
        rewardJob.execute(null);
    }

    @org.junit.Test
    public void sendAllReward(){
        overallRewardJob.execute(null);
    }

}
