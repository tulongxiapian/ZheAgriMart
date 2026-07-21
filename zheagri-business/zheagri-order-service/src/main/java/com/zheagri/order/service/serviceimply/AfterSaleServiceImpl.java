package com.zheagri.order.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.AfterSale;
import com.zheagri.order.mapper.AfterSaleMapper;
import com.zheagri.order.service.serviceinterface.AfterSaleService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for AfterSale.
 */
@Service
public class AfterSaleServiceImpl implements AfterSaleService
{
    private final AfterSaleMapper mapper;

    public AfterSaleServiceImpl(AfterSaleMapper mapper)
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
        AfterSale row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("AfterSale not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(AfterSale body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("AfterSale created", body);
    }

    @Override
    public AjaxResult update(Long id, AfterSale body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("AfterSale not found");
        }
        body.setAfterSaleId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("AfterSale not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("AfterSale removed");
    }

    private QueryWrapper<AfterSale> activeById(Long id)
    {
        return new QueryWrapper<AfterSale>()
                .eq("after_sale_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<AfterSale> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
