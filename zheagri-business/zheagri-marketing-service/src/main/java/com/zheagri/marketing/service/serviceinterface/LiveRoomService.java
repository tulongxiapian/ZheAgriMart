package com.zheagri.marketing.service.serviceinterface;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.LiveRoom;
import java.util.Map;

/**
 * Service contract for LiveRoom.
 */
public interface LiveRoomService
{
    TableDataInfo list(Map<String, String> params);

    AjaxResult detail(Long id);

    AjaxResult create(LiveRoom body);

    AjaxResult update(Long id, LiveRoom body);

    AjaxResult remove(Long id);
}
