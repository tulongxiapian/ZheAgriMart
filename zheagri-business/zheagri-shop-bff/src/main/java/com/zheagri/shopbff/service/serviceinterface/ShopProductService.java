package com.zheagri.shopbff.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import java.util.Map;

public interface ShopProductService
{
    AjaxResult list(Map<String, String> params);

    AjaxResult featured(Integer limit);

    AjaxResult homeSummary();

    AjaxResult detail(Long id);
}