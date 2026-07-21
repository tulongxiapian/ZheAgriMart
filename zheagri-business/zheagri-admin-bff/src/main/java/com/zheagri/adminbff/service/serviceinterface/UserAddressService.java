package com.zheagri.adminbff.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.UserAddress;
import java.util.Map;

/**
 * Service contract for UserAddress.
 */
public interface UserAddressService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(UserAddress body);

    AjaxResult update(Long id, UserAddress body);

    AjaxResult remove(Long id);
}
