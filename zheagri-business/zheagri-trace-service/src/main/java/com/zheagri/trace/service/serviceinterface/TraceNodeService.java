package com.zheagri.trace.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.trace.domain.TraceNode;
import java.util.Map;

/**
 * Service contract for TraceNode.
 */
public interface TraceNodeService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(TraceNode body);

    AjaxResult update(Long id, TraceNode body);

    AjaxResult remove(Long id);
}
