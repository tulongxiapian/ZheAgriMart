package com.zheagri.marketing.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.CouponReceive;
import com.zheagri.marketing.service.serviceinterface.CouponReceiveService;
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
 * Management APIs for CouponReceive.
 */
@RestController
@RequestMapping("/marketing/coupon-receives")
public class CouponReceiveController
{
    private final CouponReceiveService couponReceiveService;

    public CouponReceiveController(CouponReceiveService couponReceiveService)
    {
        this.couponReceiveService = couponReceiveService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return couponReceiveService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return couponReceiveService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody CouponReceive body)
    {
        return couponReceiveService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody CouponReceive body)
    {
        return couponReceiveService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return couponReceiveService.remove(id);
    }
}
