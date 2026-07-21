package com.zheagri.product.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import java.util.Map;

public interface ProductService
{
    TableDataInfo list(Map<String, String> params);

    TableDataInfo listFarmerProducts(Map<String, String> params);

    AjaxResult categories();

    AjaxResult detail(Long id);

    AjaxResult publishByFarmer(Map<String, Object> body);

    AjaxResult updateByFarmer(Long id, Map<String, Object> body);

    AjaxResult offShelfByFarmer(Long id, Map<String, Object> body);

    AjaxResult create(Map<String, Object> body);

    AjaxResult update(Long id, Map<String, Object> body);

    AjaxResult remove(Long id);
}
