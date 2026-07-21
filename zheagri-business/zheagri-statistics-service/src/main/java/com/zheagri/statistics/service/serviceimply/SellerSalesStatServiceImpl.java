package com.zheagri.statistics.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.statistics.domain.SellerSalesStat;
import com.zheagri.statistics.mapper.SellerSalesStatMapper;
import com.zheagri.statistics.service.serviceinterface.SellerSalesStatService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for SellerSalesStat.
 */
@Service
public class SellerSalesStatServiceImpl implements SellerSalesStatService
{
    private final SellerSalesStatMapper mapper;

    public SellerSalesStatServiceImpl(SellerSalesStatMapper mapper)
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
        SellerSalesStat row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("SellerSalesStat not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(SellerSalesStat body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("SellerSalesStat created", body);
    }

    @Override
    public AjaxResult update(Long id, SellerSalesStat body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("SellerSalesStat not found");
        }
        body.setStatId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("SellerSalesStat not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("SellerSalesStat removed");
    }

    private QueryWrapper<SellerSalesStat> activeById(Long id)
    {
        return new QueryWrapper<SellerSalesStat>()
                .eq("stat_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<SellerSalesStat> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
