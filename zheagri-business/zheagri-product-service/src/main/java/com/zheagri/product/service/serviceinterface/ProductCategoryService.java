package com.zheagri.product.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductCategory;
import java.util.Map;

/**
 * Service contract for ProductCategory.
 */
public interface ProductCategoryService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(ProductCategory body);

    AjaxResult update(Long id, ProductCategory body);

    AjaxResult remove(Long id);
}
