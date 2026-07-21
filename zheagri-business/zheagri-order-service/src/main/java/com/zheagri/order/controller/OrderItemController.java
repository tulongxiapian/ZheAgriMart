package com.zheagri.order.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.OrderItem;
import com.zheagri.order.service.serviceinterface.OrderItemService;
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
 * Management APIs for OrderItem.
 */
@RestController
@RequestMapping("/order/items")
public class OrderItemController
{
    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService)
    {
        this.orderItemService = orderItemService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return orderItemService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return orderItemService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody OrderItem body)
    {
        return orderItemService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody OrderItem body)
    {
        return orderItemService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return orderItemService.remove(id);
    }
}
