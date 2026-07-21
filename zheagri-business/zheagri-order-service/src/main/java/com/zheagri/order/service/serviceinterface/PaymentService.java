package com.zheagri.order.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.Payment;
import java.util.Map;

/**
 * Service contract for Payment.
 */
public interface PaymentService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(Payment body);

    AjaxResult update(Long id, Payment body);

    AjaxResult remove(Long id);
}
