package com.zheagri.statistics.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.statistics.domain.SellerSalesStat;
import com.zheagri.statistics.service.serviceinterface.SellerSalesStatService;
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
 * Management APIs for SellerSalesStat.
 */
@RestController
@RequestMapping("/statistics/seller-sales-stats")
public class SellerSalesStatController
{
    private final SellerSalesStatService sellerSalesStatService;

    public SellerSalesStatController(SellerSalesStatService sellerSalesStatService)
    {
        this.sellerSalesStatService = sellerSalesStatService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return sellerSalesStatService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return sellerSalesStatService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody SellerSalesStat body)
    {
        return sellerSalesStatService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody SellerSalesStat body)
    {
        return sellerSalesStatService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return sellerSalesStatService.remove(id);
    }
}
