package com.zheagri.order;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 订单服务启动入口。
 *
 * 负责订单主数据、订单明细、状态流转和订单消息发布等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriOrderApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriOrderApplication.class, args);
        System.out.println("zheagri-order-service started successfully.");
    }
}
