package com.zheagri.settlement.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.settlement.domain.SellerAccountFlow;
import com.zheagri.settlement.service.serviceinterface.SellerAccountFlowService;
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
 * Management APIs for SellerAccountFlow.
 */
@RestController
@RequestMapping("/settlement/account-flows")
public class SellerAccountFlowController
{
    private final SellerAccountFlowService sellerAccountFlowService;

    public SellerAccountFlowController(SellerAccountFlowService sellerAccountFlowService)
    {
        this.sellerAccountFlowService = sellerAccountFlowService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return sellerAccountFlowService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return sellerAccountFlowService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody SellerAccountFlow body)
    {
        return sellerAccountFlowService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody SellerAccountFlow body)
    {
        return sellerAccountFlowService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return sellerAccountFlowService.remove(id);
    }
}
