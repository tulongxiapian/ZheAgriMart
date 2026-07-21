package com.zheagri.settlement.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.settlement.service.serviceinterface.SettlementService;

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
 * 结算服务控制器。
 *
 * 负责商家账单、结算申请、提现和财务审核等结算管理入口。
 */
@RestController
@RequestMapping("/settlement")
public class SettlementController
{
    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService)
    {
        this.settlementService = settlementService;
    }

    /**
     * 分页查询结算单列表，供后台表格和移动管理端筛选使用。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return settlementService.list(params);
    }

    /**
     * 查询指定结算单详情，用于页面展示、编辑或审核前的数据回显。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return settlementService.detail(id);
    }

    /**
     * 新增结算单记录，由服务层完成业务校验和持久化。
     */
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return settlementService.create(body);
    }

    /**
     * 更新指定结算单记录，保持创建时间和软删除状态不被误改。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return settlementService.update(id, body);
    }

    /**
     * 软删除指定结算单记录，不做物理删除。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return settlementService.remove(id);
    }

    /**
     * 审核指定结算单，供财务人员确认结算结果。
     */
    @PutMapping("/{id}/review")
    public AjaxResult review(@PathVariable Long id)
    {
        return settlementService.review(id);
    }
}
