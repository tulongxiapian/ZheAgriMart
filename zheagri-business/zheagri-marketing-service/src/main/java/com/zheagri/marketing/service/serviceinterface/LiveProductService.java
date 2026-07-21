package com.zheagri.marketing.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.LiveProduct;
import java.util.Map;

/**
 * Service contract for LiveProduct.
 */
public interface LiveProductService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(LiveProduct body);

    AjaxResult update(Long id, LiveProduct body);

    AjaxResult remove(Long id);
}
