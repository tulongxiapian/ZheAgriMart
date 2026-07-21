package com.zheagri.adminbff.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.Role;
import java.util.Map;

/**
 * Service contract for Role.
 */
public interface RoleService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(Role body);

    AjaxResult update(Long id, Role body);

    AjaxResult remove(Long id);
}
