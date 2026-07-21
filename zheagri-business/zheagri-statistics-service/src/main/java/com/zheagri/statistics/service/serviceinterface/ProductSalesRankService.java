package com.zheagri.statistics.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.statistics.domain.ProductSalesRank;
import java.util.Map;

/**
 * Service contract for ProductSalesRank.
 */
public interface ProductSalesRankService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(ProductSalesRank body);

    AjaxResult update(Long id, ProductSalesRank body);

    AjaxResult remove(Long id);
}
