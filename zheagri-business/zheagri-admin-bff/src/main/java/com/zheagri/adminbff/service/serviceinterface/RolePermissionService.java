package com.zheagri.adminbff.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.RolePermission;
import java.util.Map;

/**
 * Service contract for RolePermission.
 */
public interface RolePermissionService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(RolePermission body);

    AjaxResult update(Long id, RolePermission body);

    AjaxResult remove(Long id);
}
