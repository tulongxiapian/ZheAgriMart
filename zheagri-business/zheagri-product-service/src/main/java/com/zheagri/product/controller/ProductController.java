package com.zheagri.product.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.product.service.serviceinterface.ProductService;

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
 * 商品服务控制器。
 *
 * 面向后台、商城和农户端提供农产品列表、分类、详情、发布、维护和软删除入口。
 */
@RestController
@RequestMapping("/product")
public class ProductController
{
    private final ProductService productService;

    public ProductController(ProductService productService)
    {
        this.productService = productService;
    }

    /**
     * 分页查询平台商品列表，支持后台按名称、分类、状态等条件筛选。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return productService.list(params);
    }

    /**
     * 分页查询农户已发布的农产品，供农户端管理自己的在售商品。
     */
    @GetMapping("/farmer/list")
    public TableDataInfo listFarmerProducts(@RequestParam Map<String, String> params)
    {
        return productService.listFarmerProducts(params);
    }

    /**
     * 查询商品分类选项，供商品编辑、筛选和前台导航使用。
     */
    @GetMapping("/categories")
    public AjaxResult categories()
    {
        return productService.categories();
    }

    /**
     * 查询农产品详情，包含页面展示和编辑回显所需数据。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return productService.detail(id);
    }

    /**
     * 农户发布农产品，支持提交商品基础信息和本地上传后的图片地址。
     */
    @PostMapping("/farmer/publish")
    public AjaxResult publishByFarmer(@RequestBody Map<String, Object> body)
    {
        return productService.publishByFarmer(body);
    }

    /**
     * 农户修改已发布的农产品。每次修改后强制回到待审核状态。
     */
    @PutMapping("/farmer/{id}")
    public AjaxResult updateByFarmer(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return productService.updateByFarmer(id, body);
    }

    /**
     * 农户主动下架已发布农产品，下架后前台商城不再展示。
     */
    @PutMapping("/farmer/{id}/off-shelf")
    public AjaxResult offShelfByFarmer(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return productService.offShelfByFarmer(id, body);
    }

    /**
     * 后台新增农产品商品，由平台运营人员维护商品资料。
     */
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return productService.create(body);
    }

    /**
     * 后台更新指定农产品商品，适用于价格、库存展示、状态和图片信息调整。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return productService.update(id, body);
    }

    /**
     * 软删除指定农产品商品，保留历史订单和溯源关联。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return productService.remove(id);
    }
}
