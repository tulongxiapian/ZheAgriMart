package com.zheagri.settlement.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.settlement.domain.WithdrawApply;
import java.util.Map;

/**
 * Service contract for WithdrawApply.
 */
public interface WithdrawApplyService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(WithdrawApply body);

    AjaxResult update(Long id, WithdrawApply body);

    AjaxResult remove(Long id);
}
