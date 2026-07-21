package com.zheagri.adminbff.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.UserProfile;
import java.util.Map;

/**
 * Service contract for UserProfile.
 */
public interface UserProfileService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(UserProfile body);

    AjaxResult update(Long id, UserProfile body);

    AjaxResult remove(Long id);
}
