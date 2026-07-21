package com.zheagri.logistics.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.logistics.domain.LogisticsTrack;
import com.zheagri.logistics.service.serviceinterface.LogisticsTrackService;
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
 * Management APIs for LogisticsTrack.
 */
@RestController
@RequestMapping("/logistics/tracks")
public class LogisticsTrackController
{
    private final LogisticsTrackService logisticsTrackService;

    public LogisticsTrackController(LogisticsTrackService logisticsTrackService)
    {
        this.logisticsTrackService = logisticsTrackService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return logisticsTrackService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return logisticsTrackService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody LogisticsTrack body)
    {
        return logisticsTrackService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody LogisticsTrack body)
    {
        return logisticsTrackService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return logisticsTrackService.remove(id);
    }
}
