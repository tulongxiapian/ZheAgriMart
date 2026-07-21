package com.zheagri.order.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.AfterSale;
import com.zheagri.order.service.serviceinterface.AfterSaleService;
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
 * Management APIs for AfterSale.
 */
@RestController
@RequestMapping("/order/after-sales")
public class AfterSaleController
{
    private final AfterSaleService afterSaleService;

    public AfterSaleController(AfterSaleService afterSaleService)
    {
        this.afterSaleService = afterSaleService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return afterSaleService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return afterSaleService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody AfterSale body)
    {
        return afterSaleService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody AfterSale body)
    {
        return afterSaleService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return afterSaleService.remove(id);
    }
}
