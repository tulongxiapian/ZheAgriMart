package com.zheagri.adminbff.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.AccountRole;
import java.util.Map;

/**
 * Service contract for AccountRole.
 */
public interface AccountRoleService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(AccountRole body);

    AjaxResult update(Long id, AccountRole body);

    AjaxResult remove(Long id);
}
