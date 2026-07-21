package com.zheagri.settlement;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 结算服务启动入口。
 *
 * 负责商家账单、结算申请、提现和财务审核等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriSettlementApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriSettlementApplication.class, args);
        System.out.println("zheagri-settlement-service started successfully.");
    }
}
