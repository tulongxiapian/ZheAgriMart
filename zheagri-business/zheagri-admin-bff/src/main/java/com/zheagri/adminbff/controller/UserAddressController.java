package com.zheagri.adminbff.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.UserAddress;
import com.zheagri.adminbff.service.serviceinterface.UserAddressService;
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
 * Management APIs for UserAddress.
 */
@RestController
@RequestMapping("/admin-bff/user-addresses")
public class UserAddressController
{
    private final UserAddressService userAddressService;

    public UserAddressController(UserAddressService userAddressService)
    {
        this.userAddressService = userAddressService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return userAddressService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return userAddressService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody UserAddress body)
    {
        return userAddressService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody UserAddress body)
    {
        return userAddressService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return userAddressService.remove(id);
    }
}
