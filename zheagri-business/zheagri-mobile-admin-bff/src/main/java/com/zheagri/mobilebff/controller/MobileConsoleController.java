package com.zheagri.mobilebff.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;

import com.zheagri.mobilebff.service.serviceinterface.MobileConsoleService;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 移动管理端聚合控制器。
 *
 * 面向农户、卖家、仓库和运营人员聚合移动端首页、待办和常用业务列表。
 */
@RestController
@RequestMapping("/mobile-admin-bff")
public class MobileConsoleController
{
    private final MobileConsoleService mobileConsoleService;

    public MobileConsoleController(MobileConsoleService mobileConsoleService)
    {
        this.mobileConsoleService = mobileConsoleService;
    }

    /**
     * 查询移动管理端首页汇总数据，展示订单、商品、库存和待处理事项。
     */
    @GetMapping("/summary")
    public AjaxResult summary()
    {
        return mobileConsoleService.summary();
    }

    /**
     * 查询移动管理端待办任务，帮助现场人员快速处理发货、审核和库存事项。
     */
    @GetMapping("/tasks")
    public AjaxResult tasks()
    {
        return mobileConsoleService.tasks();
    }

    /**
     * 查询当前移动端用户资料，用于个人中心展示。
     */
    @GetMapping("/profile")
    public AjaxResult profile()
    {
        return mobileConsoleService.profile();
    }

    /**
     * 分页查询移动端订单列表，供卖家或运营人员处理订单。
     */
    @GetMapping("/orders/list")
    public TableDataInfo listOrders(@RequestParam Map<String, String> params)
    {
        return mobileConsoleService.listOrders(params);
    }

    /**
     * 分页查询移动端商品列表，供农户或卖家管理在售农产品。
     */
    @GetMapping("/products/list")
    public TableDataInfo listProducts(@RequestParam Map<String, String> params)
    {
        return mobileConsoleService.listProducts(params);
    }

    /**
     * 分页查询移动端库存列表，供仓库人员查看批次和预警。
     */
    @GetMapping("/stocks/list")
    public TableDataInfo listStocks(@RequestParam Map<String, String> params)
    {
        return mobileConsoleService.listStocks(params);
    }

    /**
     * 分页查询移动端溯源记录，供农户补充生产、检测和流转信息。
     */
    @GetMapping("/traces/list")
    public TableDataInfo listTraces(@RequestParam Map<String, String> params)
    {
        return mobileConsoleService.listTraces(params);
    }

    /**
     * 分页查询移动端供应商列表，供运营人员审核农户和卖家资料。
     */
    @GetMapping("/suppliers/list")
    public TableDataInfo listSuppliers(@RequestParam Map<String, String> params)
    {
        return mobileConsoleService.listSuppliers(params);
    }

    /**
     * 分页查询移动端结算列表，供商家查看账单和审核进度。
     */
    @GetMapping("/settlements/list")
    public TableDataInfo listSettlements(@RequestParam Map<String, String> params)
    {
        return mobileConsoleService.listSettlements(params);
    }

    /**
     * 移动端更新订单状态或业务信息，例如发货、备注和处理结果。
     */
    @PutMapping("/orders/{id}")
    public AjaxResult updateOrder(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return mobileConsoleService.updateOrder(id, body);
    }

    /**
     * 移动端更新商品资料，支持农户维护价格、图片和上下架状态。
     */
    @PutMapping("/products/{id}")
    public AjaxResult updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return mobileConsoleService.updateProduct(id, body);
    }

    /**
     * 移动端更新供应商或农户资料，支持资料补充和审核处理。
     */
    @PutMapping("/suppliers/{id}")
    public AjaxResult updateSupplier(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return mobileConsoleService.updateSupplier(id, body);
    }

    /**
     * 移动端审核结算单，供有权限的财务或运营人员处理。
     */
    @PutMapping("/settlements/{id}/review")
    public AjaxResult reviewSettlement(@PathVariable Long id)
    {
        return mobileConsoleService.reviewSettlement(id);
    }
}
