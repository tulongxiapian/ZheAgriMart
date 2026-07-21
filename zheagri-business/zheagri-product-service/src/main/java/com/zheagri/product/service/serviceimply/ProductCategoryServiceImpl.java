package com.zheagri.product.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.ProductCategory;
import com.zheagri.product.mapper.ProductCategoryMapper;
import com.zheagri.product.service.serviceinterface.ProductCategoryService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for ProductCategory.
 */
@Service
public class ProductCategoryServiceImpl implements ProductCategoryService
{
    private final ProductCategoryMapper mapper;

    public ProductCategoryServiceImpl(ProductCategoryMapper mapper)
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
        ProductCategory row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("ProductCategory not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(ProductCategory body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("ProductCategory created", body);
    }

    @Override
    public AjaxResult update(Long id, ProductCategory body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("ProductCategory not found");
        }
        body.setCategoryId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("ProductCategory not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("ProductCategory removed");
    }

    private QueryWrapper<ProductCategory> activeById(Long id)
    {
        return new QueryWrapper<ProductCategory>()
                .eq("category_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<ProductCategory> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
