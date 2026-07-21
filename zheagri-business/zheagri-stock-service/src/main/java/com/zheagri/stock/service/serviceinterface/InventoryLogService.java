package com.zheagri.stock.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.stock.domain.InventoryLog;
import java.util.Map;

/**
 * Service contract for InventoryLog.
 */
public interface InventoryLogService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(InventoryLog body);

    AjaxResult update(Long id, InventoryLog body);

    AjaxResult remove(Long id);
}
