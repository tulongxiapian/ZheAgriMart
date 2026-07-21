package com.zheagri.logistics.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.logistics.service.serviceinterface.LogisticsService;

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
 * 物流服务控制器。
 *
 * 负责发货单、物流轨迹、冷链记录和配送异常处理等物流管理入口。
 */
@RestController
@RequestMapping("/logistics")
public class LogisticsController
{
    private final LogisticsService logisticsService;

    public LogisticsController(LogisticsService logisticsService)
    {
        this.logisticsService = logisticsService;
    }

    /**
     * 分页查询物流记录列表，供后台表格和移动管理端筛选使用。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return logisticsService.list(params);
    }

    /**
     * 查询指定物流记录详情，用于页面展示、编辑或审核前的数据回显。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return logisticsService.detail(id);
    }

    /**
     * 新增物流记录记录，由服务层完成业务校验和持久化。
     */
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return logisticsService.create(body);
    }

    /**
     * 更新指定物流记录记录，保持创建时间和软删除状态不被误改。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return logisticsService.update(id, body);
    }

    /**
     * 软删除指定物流记录记录，不做物理删除。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return logisticsService.remove(id);
    }
}
