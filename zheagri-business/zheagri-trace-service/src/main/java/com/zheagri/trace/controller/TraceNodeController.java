package com.zheagri.trace.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.trace.domain.TraceNode;
import com.zheagri.trace.service.serviceinterface.TraceNodeService;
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
 * Management APIs for TraceNode.
 */
@RestController
@RequestMapping("/trace/nodes")
public class TraceNodeController
{
    private final TraceNodeService traceNodeService;

    public TraceNodeController(TraceNodeService traceNodeService)
    {
        this.traceNodeService = traceNodeService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return traceNodeService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return traceNodeService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody TraceNode body)
    {
        return traceNodeService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody TraceNode body)
    {
        return traceNodeService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return traceNodeService.remove(id);
    }
}
