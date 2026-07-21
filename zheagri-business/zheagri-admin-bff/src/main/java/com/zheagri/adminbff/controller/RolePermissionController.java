package com.zheagri.adminbff.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.RolePermission;
import com.zheagri.adminbff.service.serviceinterface.RolePermissionService;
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
 * Management APIs for RolePermission.
 */
@RestController
@RequestMapping("/admin-bff/role-permissions")
public class RolePermissionController
{
    private final RolePermissionService rolePermissionService;

    public RolePermissionController(RolePermissionService rolePermissionService)
    {
        this.rolePermissionService = rolePermissionService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return rolePermissionService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return rolePermissionService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody RolePermission body)
    {
        return rolePermissionService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody RolePermission body)
    {
        return rolePermissionService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return rolePermissionService.remove(id);
    }
}
