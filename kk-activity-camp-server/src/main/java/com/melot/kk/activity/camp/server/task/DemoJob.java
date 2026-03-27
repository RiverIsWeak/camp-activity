package com.melot.kk.activity.camp.server.task;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.dangdang.ddframe.job.api.simple.SimpleJob;
import com.melot.kk.logback.logger.Loggers;

/**
 * DemoJob.
 *
 * @author junjian.lan@melot.cn
 * description:
 * date: 2021-6-16 16:14
 * version: 1.0.0
 */
public class DemoJob implements SimpleJob {
    
    @Override
    public void execute(ShardingContext shardingContext) {
        try {
            //todo check time
            
            //todo 业务逻辑
            doJob();
        } catch (Exception e) {
            Loggers.ExceptionLogger.error("DemoJob error", e);
        }
    }
    
    private void doJob() {
    
    
    }
}
