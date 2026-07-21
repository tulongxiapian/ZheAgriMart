package com.zheagri.statistics.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import java.util.Map;

public interface StatisticsService
{
    AjaxResult dashboard(String range);

    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(Map<String, Object> body);

    AjaxResult update(Long id, Map<String, Object> body);

    AjaxResult remove(Long id);
}