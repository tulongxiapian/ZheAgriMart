package com.zheagri.supplier.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.supplier.domain.FarmBase;
import java.util.Map;

/**
 * Service contract for FarmBase.
 */
public interface FarmBaseService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(FarmBase body);

    AjaxResult update(Long id, FarmBase body);

    AjaxResult remove(Long id);
}
