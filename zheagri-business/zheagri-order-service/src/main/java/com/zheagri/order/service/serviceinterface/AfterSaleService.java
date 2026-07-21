package com.zheagri.order.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.AfterSale;
import java.util.Map;

/**
 * Service contract for AfterSale.
 */
public interface AfterSaleService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(AfterSale body);

    AjaxResult update(Long id, AfterSale body);

    AjaxResult remove(Long id);
}
