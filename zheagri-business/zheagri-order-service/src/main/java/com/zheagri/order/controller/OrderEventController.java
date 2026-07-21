package com.zheagri.order.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.OrderEvent;
import com.zheagri.order.service.serviceinterface.OrderEventService;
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
 * Management APIs for OrderEvent.
 */
@RestController
@RequestMapping("/order/events")
public class OrderEventController
{
    private final OrderEventService orderEventService;

    public OrderEventController(OrderEventService orderEventService)
    {
        this.orderEventService = orderEventService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return orderEventService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return orderEventService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody OrderEvent body)
    {
        return orderEventService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody OrderEvent body)
    {
        return orderEventService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return orderEventService.remove(id);
    }
}
