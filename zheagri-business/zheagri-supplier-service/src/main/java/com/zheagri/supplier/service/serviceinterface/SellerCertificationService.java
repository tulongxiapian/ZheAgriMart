package com.zheagri.supplier.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.supplier.domain.SellerCertification;
import java.util.Map;

/**
 * Service contract for SellerCertification.
 */
public interface SellerCertificationService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(SellerCertification body);

    AjaxResult update(Long id, SellerCertification body);

    AjaxResult remove(Long id);
}
