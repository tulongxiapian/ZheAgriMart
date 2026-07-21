package com.zheagri.order.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.CartItem;
import java.util.Map;

/**
 * Service contract for CartItem.
 */
public interface CartItemService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(CartItem body);

    AjaxResult update(Long id, CartItem body);

    AjaxResult remove(Long id);
}
