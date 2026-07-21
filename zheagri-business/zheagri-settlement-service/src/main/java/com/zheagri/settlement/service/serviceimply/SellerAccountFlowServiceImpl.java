package com.zheagri.settlement.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.settlement.domain.SellerAccountFlow;
import com.zheagri.settlement.mapper.SellerAccountFlowMapper;
import com.zheagri.settlement.service.serviceinterface.SellerAccountFlowService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for SellerAccountFlow.
 */
@Service
public class SellerAccountFlowServiceImpl implements SellerAccountFlowService
{
    private final SellerAccountFlowMapper mapper;

    public SellerAccountFlowServiceImpl(SellerAccountFlowMapper mapper)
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
        SellerAccountFlow row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("SellerAccountFlow not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(SellerAccountFlow body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("SellerAccountFlow created", body);
    }

    @Override
    public AjaxResult update(Long id, SellerAccountFlow body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("SellerAccountFlow not found");
        }
        body.setFlowId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("SellerAccountFlow not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("SellerAccountFlow removed");
    }

    private QueryWrapper<SellerAccountFlow> activeById(Long id)
    {
        return new QueryWrapper<SellerAccountFlow>()
                .eq("flow_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<SellerAccountFlow> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
