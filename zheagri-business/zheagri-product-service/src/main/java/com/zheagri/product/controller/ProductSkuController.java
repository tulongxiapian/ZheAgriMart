package com.zheagri.product.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductSku;
import com.zheagri.product.service.serviceinterface.ProductSkuService;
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
 * Management APIs for ProductSku.
 */
@RestController
@RequestMapping("/product/skus")
public class ProductSkuController
{
    private final ProductSkuService productSkuService;

    public ProductSkuController(ProductSkuService productSkuService)
    {
        this.productSkuService = productSkuService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return productSkuService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return productSkuService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody ProductSku body)
    {
        return productSkuService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody ProductSku body)
    {
        return productSkuService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return productSkuService.remove(id);
    }
}
