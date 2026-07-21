package com.zheagri.product.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductImage;
import java.util.Map;

/**
 * Service contract for ProductImage.
 */
public interface ProductImageService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(ProductImage body);

    AjaxResult update(Long id, ProductImage body);

    AjaxResult remove(Long id);
}
