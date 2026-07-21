package com.zheagri.marketing.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.CouponReceive;
import java.util.Map;

/**
 * Service contract for CouponReceive.
 */
public interface CouponReceiveService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(CouponReceive body);

    AjaxResult update(Long id, CouponReceive body);

    AjaxResult remove(Long id);
}
