package com.zheagri.trace;

import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 溯源服务启动入口。
 *
 * 负责溯源批次、溯源节点、检测加工信息和一物一码查询等能力。
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class ZheAgriTraceApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ZheAgriTraceApplication.class, args);
        System.out.println("zheagri-trace-service started successfully.");
    }
}
