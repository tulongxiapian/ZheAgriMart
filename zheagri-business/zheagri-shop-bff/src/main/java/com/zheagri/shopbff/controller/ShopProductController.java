package com.zheagri.shopbff.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.zheagri.shopbff.service.serviceinterface.ShopProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城商品聚合控制器。
 *
 * 为消费者商品详情页一次性返回商品基础资料、认证凭证、评价摘要和溯源批次。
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
     * 查询商城商品详情聚合数据。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return shopProductService.detail(id);
    }
}