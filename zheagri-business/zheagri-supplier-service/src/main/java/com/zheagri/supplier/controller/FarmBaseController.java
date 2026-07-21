package com.zheagri.supplier.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.supplier.domain.FarmBase;
import com.zheagri.supplier.service.serviceinterface.FarmBaseService;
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
 * Management APIs for FarmBase.
 */
@RestController
@RequestMapping("/supplier/farm-bases")
public class FarmBaseController
{
    private final FarmBaseService farmBaseService;

    public FarmBaseController(FarmBaseService farmBaseService)
    {
        this.farmBaseService = farmBaseService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return farmBaseService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return farmBaseService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody FarmBase body)
    {
        return farmBaseService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody FarmBase body)
    {
        return farmBaseService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return farmBaseService.remove(id);
    }
}
