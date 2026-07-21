package com.zheagri.mobilebff;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 移动管理聚合服务启动入口。
 *
 * 面向移动管理端聚合首页、待办、订单、商品、库存、溯源、供应商和结算等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriMobileAdminBffApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriMobileAdminBffApplication.class, args);
        System.out.println("zheagri-mobile-admin-bff started successfully.");
    }
}
