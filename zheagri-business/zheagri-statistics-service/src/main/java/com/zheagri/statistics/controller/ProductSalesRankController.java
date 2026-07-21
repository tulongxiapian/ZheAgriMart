package com.zheagri.statistics.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.statistics.domain.ProductSalesRank;
import com.zheagri.statistics.service.serviceinterface.ProductSalesRankService;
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
 * Management APIs for ProductSalesRank.
 */
@RestController
@RequestMapping("/statistics/product-sales-ranks")
public class ProductSalesRankController
{
    private final ProductSalesRankService productSalesRankService;

    public ProductSalesRankController(ProductSalesRankService productSalesRankService)
    {
        this.productSalesRankService = productSalesRankService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return productSalesRankService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return productSalesRankService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody ProductSalesRank body)
    {
        return productSalesRankService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody ProductSalesRank body)
    {
        return productSalesRankService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return productSalesRankService.remove(id);
    }
}
