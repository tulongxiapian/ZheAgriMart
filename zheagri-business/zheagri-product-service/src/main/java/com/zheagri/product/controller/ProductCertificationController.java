package com.zheagri.product.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductCertification;
import com.zheagri.product.service.serviceinterface.ProductCertificationService;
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
 * Management APIs for ProductCertification.
 */
@RestController
@RequestMapping("/product/certifications")
public class ProductCertificationController
{
    private final ProductCertificationService productCertificationService;

    public ProductCertificationController(ProductCertificationService productCertificationService)
    {
        this.productCertificationService = productCertificationService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return productCertificationService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return productCertificationService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody ProductCertification body)
    {
        return productCertificationService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody ProductCertification body)
    {
        return productCertificationService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return productCertificationService.remove(id);
    }
}
