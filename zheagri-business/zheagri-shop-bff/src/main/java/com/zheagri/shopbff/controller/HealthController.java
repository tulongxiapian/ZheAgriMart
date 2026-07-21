package com.zheagri.shopbff.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城前台聚合服务健康检查入口。
 */
@RestController
@RequestMapping("/shop-bff")
public class HealthController
{
    /**
     * 返回服务存活状态，供网关、Nacos 和运维脚本检查。
     */
    @GetMapping("/ping")
    public Map<String, String> ping()
    {
        Map<String, String> result = new LinkedHashMap<>();
        result.put("service", "zheagri-shop-bff");
        result.put("status", "UP");
        return result;
    }
}