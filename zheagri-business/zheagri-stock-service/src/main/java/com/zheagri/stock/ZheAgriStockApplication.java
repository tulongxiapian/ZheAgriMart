package com.zheagri.stock;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 库存服务启动入口。
 *
 * 负责农产品库存、批次、库存预警和库存调整等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriStockApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriStockApplication.class, args);
        System.out.println("zheagri-stock-service started successfully.");
    }
}
