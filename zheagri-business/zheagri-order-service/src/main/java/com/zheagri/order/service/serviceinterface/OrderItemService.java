package com.zheagri.order.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.OrderItem;
import java.util.Map;

/**
 * Service contract for OrderItem.
 */
public interface OrderItemService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(OrderItem body);

    AjaxResult update(Long id, OrderItem body);

    AjaxResult remove(Long id);
}
