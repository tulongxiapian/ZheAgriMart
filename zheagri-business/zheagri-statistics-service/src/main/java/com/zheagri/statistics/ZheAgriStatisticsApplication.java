package com.zheagri.statistics;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 统计服务启动入口。
 *
 * 负责销售额、订单量、库存预警、热销商品和经营趋势统计等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriStatisticsApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriStatisticsApplication.class, args);
        System.out.println("zheagri-statistics-service started successfully.");
    }
}
