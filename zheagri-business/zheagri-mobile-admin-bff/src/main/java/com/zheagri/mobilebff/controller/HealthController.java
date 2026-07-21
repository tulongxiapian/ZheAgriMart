package com.zheagri.mobilebff.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 移动管理聚合服务健康检查控制器。
 *
 * 用于网关、Nacos 和运维脚本快速确认服务是否存活。
 */
@RestController
@RequestMapping("/mobile-admin-bff")
public class HealthController
{
    /**
     * 返回当前服务名称和 UP 状态，用于健康检查。
     */
    @GetMapping("/ping")
    public Map<String, String> ping()
    {
        Map<String, String> result = new LinkedHashMap<>();
        result.put("service", "zheagri-mobile-admin-bff");
        result.put("status", "UP");
        return result;
    }
}
