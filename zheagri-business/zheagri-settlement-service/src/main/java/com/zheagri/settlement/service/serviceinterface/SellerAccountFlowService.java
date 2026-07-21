package com.zheagri.settlement.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.settlement.domain.SellerAccountFlow;
import java.util.Map;

/**
 * Service contract for SellerAccountFlow.
 */
public interface SellerAccountFlowService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(SellerAccountFlow body);

    AjaxResult update(Long id, SellerAccountFlow body);

    AjaxResult remove(Long id);
}
