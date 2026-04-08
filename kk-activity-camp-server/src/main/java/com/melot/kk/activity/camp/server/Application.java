package com.melot.kk.activity.camp.server;

import com.melot.kk.activity.base.util.factory.GemRedisSourceConfiguration;
import com.melot.kk.activity.camp.server.mq.EventSink;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableBinding(EventSink.class)
//若需要用到gem发送 需要扫描GemRedisSourceConfiguration 装配bean至spring中 即取消注释即可 若不需要 删除即可
@ComponentScan(basePackageClasses = GemRedisSourceConfiguration.class, basePackages = "com.melot.kk.activity.*.server")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

