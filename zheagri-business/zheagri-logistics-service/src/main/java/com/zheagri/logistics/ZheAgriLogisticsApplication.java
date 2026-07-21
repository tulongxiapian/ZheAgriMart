package com.zheagri.logistics;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 物流服务启动入口。
 *
 * 负责发货、物流轨迹、冷链记录和配送异常处理等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriLogisticsApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriLogisticsApplication.class, args);
        System.out.println("zheagri-logistics-service started successfully.");
    }
}
