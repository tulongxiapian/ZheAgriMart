package com.zheagri.supplier.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.supplier.domain.SellerCertification;
import com.zheagri.supplier.service.serviceinterface.SellerCertificationService;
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
 * Management APIs for SellerCertification.
 */
@RestController
@RequestMapping("/supplier/certifications")
public class SellerCertificationController
{
    private final SellerCertificationService sellerCertificationService;

    public SellerCertificationController(SellerCertificationService sellerCertificationService)
    {
        this.sellerCertificationService = sellerCertificationService;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return sellerCertificationService.list(params);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return sellerCertificationService.detail(id);
    }

    @PostMapping
    public AjaxResult create(@RequestBody SellerCertification body)
    {
        return sellerCertificationService.create(body);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody SellerCertification body)
    {
        return sellerCertificationService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return sellerCertificationService.remove(id);
    }
}
