package com.zheagri.supplier.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.supplier.service.serviceinterface.SupplierService;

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
 * 供应商服务控制器。
 *
 * 负责农户、卖家、合作社、供应商、基地和资质审核相关接口。
 */
@RestController
@RequestMapping("/supplier")
public class SupplierController
{
    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService)
    {
        this.supplierService = supplierService;
    }

    /**
     * 分页查询供应商和卖家列表，供后台审核、维护和筛选使用。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return supplierService.list(params);
    }

    /**
     * 分页查询农户列表，供农户管理和移动端人员选择使用。
     */
    @GetMapping("/farmer/list")
    public TableDataInfo listFarmers(@RequestParam Map<String, String> params)
    {
        return supplierService.listFarmers(params);
    }

    /**
     * 提交农户注册申请，保存农户身份、基地和经营信息。
     */
    @PostMapping("/farmer/register")
    public AjaxResult registerFarmer(@RequestBody Map<String, Object> body)
    {
        return supplierService.registerFarmer(body);
    }

    /**
     * 查询农户档案详情，供农户端个人资料和后台审核使用。
     */
    @GetMapping("/farmer/profile/{id}")
    public AjaxResult farmerProfile(@PathVariable Long id)
    {
        return supplierService.farmerProfile(id);
    }

    /**
     * 查询指定供应商详情，用于编辑或审核前的数据回显。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return supplierService.detail(id);
    }

    /**
     * 后台新增供应商或卖家资料。
     */
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return supplierService.create(body);
    }

    /**
     * 更新指定供应商或农户资料，适用于审核状态和基础信息维护。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return supplierService.update(id, body);
    }

    /**
     * 软删除指定供应商记录，不影响历史商品和订单查询。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return supplierService.remove(id);
    }
}
