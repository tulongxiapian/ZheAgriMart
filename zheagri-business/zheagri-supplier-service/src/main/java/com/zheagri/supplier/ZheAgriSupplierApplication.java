package com.zheagri.supplier;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 供应商服务启动入口。
 *
 * 负责农户、卖家、供应商、基地和资质审核等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriSupplierApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriSupplierApplication.class, args);
        System.out.println("zheagri-supplier-service started successfully.");
    }
}
