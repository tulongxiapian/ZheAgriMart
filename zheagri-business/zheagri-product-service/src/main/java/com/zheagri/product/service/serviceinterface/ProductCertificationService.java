package com.zheagri.product.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductCertification;
import java.util.Map;

/**
 * Service contract for ProductCertification.
 */
public interface ProductCertificationService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(ProductCertification body);

    AjaxResult update(Long id, ProductCertification body);

    AjaxResult remove(Long id);
}
