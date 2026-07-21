package com.zheagri.product;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 商品服务启动入口。
 *
 * 负责农产品分类、商品资料、农户发布、商品图片地址和上下架等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriProductApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriProductApplication.class, args);
        System.out.println("zheagri-product-service started successfully.");
    }
}
