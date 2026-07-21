package com.zheagri.order.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.Review;
import java.util.Map;

/**
 * Service contract for Review.
 */
public interface ReviewService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(Review body);

    AjaxResult update(Long id, Review body);

    AjaxResult remove(Long id);
}
