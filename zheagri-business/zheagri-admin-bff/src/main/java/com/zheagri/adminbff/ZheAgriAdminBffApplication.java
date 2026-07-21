package com.zheagri.adminbff;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 后台管理聚合服务启动入口。
 *
 * 面向 PC 后台聚合看板、用户、角色、控制台入口和系统使用记录等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriAdminBffApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriAdminBffApplication.class, args);
        System.out.println("zheagri-admin-bff started successfully.");
    }
}
