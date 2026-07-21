package com.zheagri.shopbff.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.zheagri.shopbff.service.serviceinterface.ShopProductService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城前台商品聚合接口。
 *
 * 面向网页端销售平台，提供首页统计、推荐商品、商品列表和商品详情聚合数据。
 */
@RestController
@RequestMapping("/shop-bff/products")
public class ShopProductController
{
    private final ShopProductService shopProductService;

    public ShopProductController(ShopProductService shopProductService)
    {
        this.shopProductService = shopProductService;
    }

    /**
     * 查询商城可售商品列表。
     */
    @GetMapping
    public AjaxResult list(@RequestParam Map<String, String> params)
    {
        return shopProductService.list(params);
    }

    /**
     * 查询首页推荐商品。
     */
    @GetMapping("/featured")
    public AjaxResult featured(@RequestParam(defaultValue = "4") Integer limit)
    {
        return shopProductService.featured(limit);
    }

    /**
     * 查询首页看板统计数据。
     */
    @GetMapping("/home-summary")
    public AjaxResult homeSummary()
    {
        return shopProductService.homeSummary();
    }

    /**
     * 查询商品详情、凭证、评价和溯源信息。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return shopProductService.detail(id);
    }
}