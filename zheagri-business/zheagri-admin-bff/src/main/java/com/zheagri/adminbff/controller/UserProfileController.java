package com.zheagri.adminbff.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.UserProfile;
import com.zheagri.adminbff.service.serviceinterface.UserProfileService;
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
 * Management APIs for UserProfile.
 */
@RestController
@RequestMapping("/admin-bff/user-profiles")
public class UserProfileController
{
    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService)
    {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return userProfileService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return userProfileService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody UserProfile body)
    {
        return userProfileService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody UserProfile body)
    {
        return userProfileService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return userProfileService.remove(id);
    }
}
