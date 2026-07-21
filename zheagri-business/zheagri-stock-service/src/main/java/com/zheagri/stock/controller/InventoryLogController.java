package com.zheagri.stock.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.stock.domain.InventoryLog;
import com.zheagri.stock.service.serviceinterface.InventoryLogService;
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
 * Management APIs for InventoryLog.
 */
@RestController
@RequestMapping("/stock/inventory-logs")
public class InventoryLogController
{
    private final InventoryLogService inventoryLogService;

    public InventoryLogController(InventoryLogService inventoryLogService)
    {
        this.inventoryLogService = inventoryLogService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return inventoryLogService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return inventoryLogService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody InventoryLog body)
    {
        return inventoryLogService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody InventoryLog body)
    {
        return inventoryLogService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return inventoryLogService.remove(id);
    }
}
