package com.zheagri.mobilebff.service.serviceinterface;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

public interface MobileConsoleService
{
    AjaxResult summary();

    AjaxResult tasks();

    AjaxResult profile();

    TableDataInfo listOrders(Map<String, String> params);

    TableDataInfo listProducts(Map<String, String> params);

    TableDataInfo listStocks(Map<String, String> params);

    TableDataInfo listTraces(Map<String, String> params);

    TableDataInfo listSuppliers(Map<String, String> params);

    TableDataInfo listSettlements(Map<String, String> params);

    AjaxResult updateOrder(Long id, Map<String, Object> body);

    AjaxResult updateProduct(Long id, Map<String, Object> body);

    AjaxResult updateSupplier(Long id, Map<String, Object> body);

    AjaxResult reviewSettlement(Long id);
}
