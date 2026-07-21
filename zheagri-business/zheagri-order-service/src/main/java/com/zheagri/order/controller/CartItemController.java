package com.zheagri.order.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.CartItem;
import com.zheagri.order.service.serviceinterface.CartItemService;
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
 * Management APIs for CartItem.
 */
@RestController
@RequestMapping("/order/cart-items")
public class CartItemController
{
    private final CartItemService cartItemService;

    public CartItemController(CartItemService cartItemService)
    {
        this.cartItemService = cartItemService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return cartItemService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return cartItemService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody CartItem body)
    {
        return cartItemService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody CartItem body)
    {
        return cartItemService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return cartItemService.remove(id);
    }
}
