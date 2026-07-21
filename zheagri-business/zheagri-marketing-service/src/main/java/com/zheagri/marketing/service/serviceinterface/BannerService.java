package com.zheagri.marketing.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.Banner;
import java.util.Map;

/**
 * Service contract for Banner.
 */
public interface BannerService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(Banner body);

    AjaxResult update(Long id, Banner body);

    AjaxResult remove(Long id);
}
