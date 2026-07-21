package com.zheagri.adminbff.service.serviceinterface;

import com.ruoyi.common.core.web.page.TableDataInfo;
import java.util.Map;

public interface AdminUsageLogService
{
    TableDataInfo list(Map<String, String> params);

    void record(Map<String, Object> record);
}
