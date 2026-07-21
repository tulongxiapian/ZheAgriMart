package com.zheagri.shopbff;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 商城前台聚合服务启动入口。
 *
 * 面向消费者端组合商品详情、质量凭证、买家评价和批次溯源信息。
 */
@EnableCustomConfig
@EnableRyFeignClients
@MapperScan("com.zheagri.shopbff.mapper")
@SpringBootApplication
public class ZheAgriShopBffApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriShopBffApplication.class, args);
        System.out.println("zheagri-shop-bff started successfully.");
    }
}