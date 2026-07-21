package com.zheagri.marketing;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 营销服务启动入口。
 *
 * 负责优惠券、促销活动、满减、团购、预售和节令活动等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriMarketingApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriMarketingApplication.class, args);
        System.out.println("zheagri-marketing-service started successfully.");
    }
}
