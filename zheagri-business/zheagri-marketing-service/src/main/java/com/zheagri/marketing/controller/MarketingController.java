package com.zheagri.marketing.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.marketing.service.serviceinterface.MarketingService;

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
 * 营销服务控制器。
 *
 * 负责优惠券、满减、团购、预售和节令活动等营销内容管理入口。
 */
@RestController
@RequestMapping("/marketing")
public class MarketingController
{
    private final MarketingService marketingService;

    public MarketingController(MarketingService marketingService)
    {
        this.marketingService = marketingService;
    }

    /**
     * 分页查询营销活动列表，供后台表格和移动管理端筛选使用。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return marketingService.list(params);
    }

    /**
     * 查询指定营销活动详情，用于页面展示、编辑或审核前的数据回显。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return marketingService.detail(id);
    }

    /**
     * 新增营销活动记录，由服务层完成业务校验和持久化。
     */
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return marketingService.create(body);
    }

    /**
     * 更新指定营销活动记录，保持创建时间和软删除状态不被误改。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return marketingService.update(id, body);
    }

    /**
     * 软删除指定营销活动记录，不做物理删除。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return marketingService.remove(id);
    }
}
