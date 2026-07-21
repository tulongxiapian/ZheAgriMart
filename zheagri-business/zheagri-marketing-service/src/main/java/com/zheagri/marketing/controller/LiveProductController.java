package com.zheagri.marketing.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.LiveProduct;
import com.zheagri.marketing.service.serviceinterface.LiveProductService;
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
 * Management APIs for LiveProduct.
 */
@RestController
@RequestMapping("/marketing/live-products")
public class LiveProductController
{
    private final LiveProductService liveProductService;

    public LiveProductController(LiveProductService liveProductService)
    {
        this.liveProductService = liveProductService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return liveProductService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return liveProductService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody LiveProduct body)
    {
        return liveProductService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody LiveProduct body)
    {
        return liveProductService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return liveProductService.remove(id);
    }
}
