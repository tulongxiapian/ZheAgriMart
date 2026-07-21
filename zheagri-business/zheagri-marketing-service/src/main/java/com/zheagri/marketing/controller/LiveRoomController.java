package com.zheagri.marketing.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.LiveRoom;
import com.zheagri.marketing.service.serviceinterface.LiveRoomService;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Management APIs for LiveRoom.
 */
@RestController
@RequestMapping("/marketing/live-rooms")
public class LiveRoomController
{
    private final LiveRoomService liveRoomService;

    public LiveRoomController(LiveRoomService liveRoomService)
    {
        this.liveRoomService = liveRoomService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return liveRoomService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return liveRoomService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody LiveRoom body)
    {
        return liveRoomService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody LiveRoom body)
    {
        return liveRoomService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return liveRoomService.remove(id);
    }
}
