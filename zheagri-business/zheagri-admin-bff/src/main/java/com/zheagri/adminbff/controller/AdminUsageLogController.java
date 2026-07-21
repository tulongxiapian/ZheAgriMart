package com.zheagri.adminbff.controller;

import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.adminbff.service.serviceinterface.AdminUsageLogService;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台使用记录控制器。
 *
 * 提供后台管理系统使用记录查询入口，数据由 AOP 在请求进入后台接口时统一记录。
 */
@RestController
@RequestMapping("/admin-bff/usage-records")
public class AdminUsageLogController
{
    private final AdminUsageLogService adminUsageLogService;

    public AdminUsageLogController(AdminUsageLogService adminUsageLogService)
    {
        this.adminUsageLogService = adminUsageLogService;
    }

    /**
     * 分页查询后台使用记录，支持按用户、接口、时间和结果筛选。
     */
    @GetMapping({"", "/list"})
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return adminUsageLogService.list(params);
    }
}
