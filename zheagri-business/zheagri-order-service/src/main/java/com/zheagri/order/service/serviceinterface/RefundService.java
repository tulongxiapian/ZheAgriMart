package com.zheagri.order.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.Refund;
import java.util.Map;

/**
 * Service contract for Refund.
 */
public interface RefundService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(Refund body);

    AjaxResult update(Long id, Refund body);

    AjaxResult remove(Long id);
}
