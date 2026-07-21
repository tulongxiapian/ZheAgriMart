package com.zheagri.product.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductSku;
import com.zheagri.product.mapper.ProductSkuMapper;
import com.zheagri.product.service.serviceinterface.ProductSkuService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for ProductSku.
 */
@Service
public class ProductSkuServiceImpl implements ProductSkuService
{
    private final ProductSkuMapper mapper;

    public ProductSkuServiceImpl(ProductSkuMapper mapper)
    {
        this.mapper = mapper;
    }

    @Override
    public TableDataInfo list(Map<String, String> params)
    {
        Map<String, String> filters = params == null ? Collections.emptyMap() : params;
        return table(mapper.selectActiveList(filters.get("keyword"), filters));
    }

    @Override
    public AjaxResult detail(Long id)
    {
        ProductSku row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("ProductSku not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(ProductSku body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("ProductSku created", body);
    }

    @Override
    public AjaxResult update(Long id, ProductSku body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("ProductSku not found");
        }
        body.setSkuId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("ProductSku not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("ProductSku removed");
    }

    private QueryWrapper<ProductSku> activeById(Long id)
    {
        return new QueryWrapper<ProductSku>()
                .eq("sku_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<ProductSku> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
