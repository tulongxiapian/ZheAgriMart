package com.zheagri.product.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductSku;
import java.util.Map;

/**
 * Service contract for ProductSku.
 */
public interface ProductSkuService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(ProductSku body);

    AjaxResult update(Long id, ProductSku body);

    AjaxResult remove(Long id);
}
