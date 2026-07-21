package com.zheagri.statistics.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.statistics.service.serviceinterface.StatisticsService;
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
 * 统计服务控制器。
 *
 * 负责经营看板、销售额、订单量、城市排行、品类贡献等统计数据入口。
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController
{
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService)
    {
        this.statisticsService = statisticsService;
    }

    /**
     * 查询经营看板汇总数据，供后台首页可视化图表使用。
     */
    @GetMapping("/dashboard")
    public AjaxResult dashboard(@RequestParam(defaultValue = "sevenDays") String range)
    {
        return statisticsService.dashboard(range);
    }

    /**
     * 分页查询统计记录列表，供后台表格和移动管理端筛选使用。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return statisticsService.list(params);
    }

    /**
     * 查询指定统计记录详情，用于页面展示、编辑或审核前的数据回显。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return statisticsService.detail(id);
    }

    /**
     * 新增统计记录，由服务层完成业务校验和持久化。
     */
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return statisticsService.create(body);
    }

    /**
     * 更新指定统计记录，保持创建时间和软删除状态不被误改。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return statisticsService.update(id, body);
    }

    /**
     * 软删除指定统计记录，不做物理删除。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return statisticsService.remove(id);
    }
}