package com.zheagri.order.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.OrderEvent;
import java.util.Map;

/**
 * Service contract for OrderEvent.
 */
public interface OrderEventService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(OrderEvent body);

    AjaxResult update(Long id, OrderEvent body);

    AjaxResult remove(Long id);
}
