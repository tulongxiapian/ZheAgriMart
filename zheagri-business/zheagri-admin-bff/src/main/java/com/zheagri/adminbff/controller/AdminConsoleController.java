package com.zheagri.adminbff.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.adminbff.service.serviceinterface.AdminConsoleService;

import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台管理聚合控制器。
 *
 * 面向 PC 后台聚合看板、角色、用户和中间件控制台入口等后台管理数据。
 */
@RestController
@RequestMapping("/admin-bff")
public class AdminConsoleController
{
    private final AdminConsoleService adminConsoleService;

    public AdminConsoleController(AdminConsoleService adminConsoleService)
    {
        this.adminConsoleService = adminConsoleService;
    }

    /**
     * 查询后台首页看板数据，聚合订单、商品、库存、供应商和结算概览。
     */
    @GetMapping("/dashboard")
    public AjaxResult dashboard()
    {
        return adminConsoleService.dashboard();
    }

    /**
     * 查询指定业务模块的真实统计卡片数据，统一从 MySQL 聚合生成。
     */
    @GetMapping("/module-metrics/{module}")
    public AjaxResult moduleMetrics(@PathVariable String module)
    {
        return adminConsoleService.moduleMetrics(module);
    }

    /**
     * 查询后台角色选项，供用户新增、编辑和权限分配使用。
     */
    @GetMapping("/roles")
    public AjaxResult roles()
    {
        return adminConsoleService.roles();
    }

    /**
     * 分页查询后台用户列表，支持后台用户管理页面筛选展示。
     */
    @GetMapping("/users/list")
    public TableDataInfo listUsers(@RequestParam Map<String, String> params)
    {
        return adminConsoleService.listUsers(params);
    }

    /**
     * 创建后台用户，并绑定角色和基础账号资料。
     */
    @PostMapping("/users")
    public AjaxResult createUser(@RequestBody Map<String, Object> body)
    {
        return adminConsoleService.createUser(body);
    }

    /**
     * 更新指定后台用户资料、状态或角色信息。
     */
    @PutMapping("/users/{id}")
    public AjaxResult updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return adminConsoleService.updateUser(id, body);
    }

    /**
     * 软删除指定后台用户，保留操作和登录历史。
     */
    @DeleteMapping("/users/{id}")
    public AjaxResult removeUser(@PathVariable Long id)
    {
        return adminConsoleService.removeUser(id);
    }
}
