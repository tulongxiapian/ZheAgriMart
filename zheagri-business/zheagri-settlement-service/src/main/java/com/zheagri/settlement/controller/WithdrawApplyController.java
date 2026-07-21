package com.zheagri.settlement.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.settlement.domain.WithdrawApply;
import com.zheagri.settlement.service.serviceinterface.WithdrawApplyService;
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
 * Management APIs for WithdrawApply.
 */
@RestController
@RequestMapping("/settlement/withdraw-applies")
public class WithdrawApplyController
{
    private final WithdrawApplyService withdrawApplyService;

    public WithdrawApplyController(WithdrawApplyService withdrawApplyService)
    {
        this.withdrawApplyService = withdrawApplyService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return withdrawApplyService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return withdrawApplyService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody WithdrawApply body)
    {
        return withdrawApplyService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody WithdrawApply body)
    {
        return withdrawApplyService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return withdrawApplyService.remove(id);
    }
}
