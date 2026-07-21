package com.zheagri.supplier.service.serviceinterface;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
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

public interface SupplierService
{
    TableDataInfo list(Map<String, String> params);

    TableDataInfo listFarmers(Map<String, String> params);

    AjaxResult registerFarmer(Map<String, Object> body);

    AjaxResult farmerProfile(Long id);

    AjaxResult detail(Long id);

    AjaxResult create(Map<String, Object> body);

    AjaxResult update(Long id, Map<String, Object> body);

    AjaxResult remove(Long id);
}
