package com.zheagri.logistics.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.logistics.domain.LogisticsTrack;
import java.util.Map;

/**
 * Service contract for LogisticsTrack.
 */
public interface LogisticsTrackService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(LogisticsTrack body);

    AjaxResult update(Long id, LogisticsTrack body);

    AjaxResult remove(Long id);
}
