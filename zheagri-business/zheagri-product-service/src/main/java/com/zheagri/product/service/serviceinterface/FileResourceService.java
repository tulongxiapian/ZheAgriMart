package com.zheagri.product.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.FileResource;
import java.util.Map;

/**
 * Service contract for FileResource.
 */
public interface FileResourceService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(FileResource body);

    AjaxResult update(Long id, FileResource body);

    AjaxResult remove(Long id);
}
