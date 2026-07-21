package com.zheagri.statistics.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.statistics.domain.SellerSalesStat;
import java.util.Map;

/**
 * Service contract for SellerSalesStat.
 */
public interface SellerSalesStatService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(SellerSalesStat body);

    AjaxResult update(Long id, SellerSalesStat body);

    AjaxResult remove(Long id);
}
