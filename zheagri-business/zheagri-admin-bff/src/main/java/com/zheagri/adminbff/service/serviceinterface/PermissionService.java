package com.zheagri.adminbff.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.Permission;
import java.util.Map;

/**
 * Service contract for Permission.
 */
public interface PermissionService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(Permission body);

    AjaxResult update(Long id, Permission body);

    AjaxResult remove(Long id);
}
