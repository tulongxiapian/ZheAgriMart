package com.zheagri.product.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductImage;
import com.zheagri.product.service.serviceinterface.ProductImageService;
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
 * Management APIs for ProductImage.
 */
@RestController
@RequestMapping("/product/images")
public class ProductImageController
{
    private final ProductImageService productImageService;

    public ProductImageController(ProductImageService productImageService)
    {
        this.productImageService = productImageService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return productImageService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return productImageService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody ProductImage body)
    {
        return productImageService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody ProductImage body)
    {
        return productImageService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return productImageService.remove(id);
    }
}
