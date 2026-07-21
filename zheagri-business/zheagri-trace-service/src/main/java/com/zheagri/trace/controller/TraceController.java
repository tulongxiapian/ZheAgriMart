package com.zheagri.trace.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.trace.service.serviceinterface.TraceService;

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
 * 溯源服务控制器。
 *
 * 负责溯源批次、溯源节点、检测加工信息维护，并提供一物一码查询入口。
 */
@RestController
@RequestMapping("/trace")
public class TraceController
{
    private final TraceService traceService;

    public TraceController(TraceService traceService)
    {
        this.traceService = traceService;
    }

    /**
     * 分页查询溯源记录列表，供后台表格和移动管理端筛选使用。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return traceService.list(params);
    }

    /**
     * 根据溯源码查询完整溯源信息，供买家扫码查看产地、检测和流转记录。
     */
    @GetMapping("/code/{traceCode}")
    public AjaxResult detailByCode(@PathVariable String traceCode)
    {
        return traceService.detailByCode(traceCode);
    }

    /**
     * 查询指定溯源记录详情，用于页面展示、编辑或审核前的数据回显。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return traceService.detail(id);
    }

    /**
     * 新增溯源记录记录，由服务层完成业务校验和持久化。
     */
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return traceService.create(body);
    }

    /**
     * 更新指定溯源记录记录，保持创建时间和软删除状态不被误改。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return traceService.update(id, body);
    }

    /**
     * 软删除指定溯源记录记录，不做物理删除。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return traceService.remove(id);
    }
}
