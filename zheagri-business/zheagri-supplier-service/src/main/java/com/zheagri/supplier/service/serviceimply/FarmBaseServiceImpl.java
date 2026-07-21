package com.zheagri.supplier.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.supplier.domain.FarmBase;
import com.zheagri.supplier.mapper.FarmBaseMapper;
import com.zheagri.supplier.service.serviceinterface.FarmBaseService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for FarmBase.
 */
@Service
public class FarmBaseServiceImpl implements FarmBaseService
{
    private final FarmBaseMapper mapper;

    public FarmBaseServiceImpl(FarmBaseMapper mapper)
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
        FarmBase row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("FarmBase not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(FarmBase body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("FarmBase created", body);
    }

    @Override
    public AjaxResult update(Long id, FarmBase body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("FarmBase not found");
        }
        body.setBaseId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("FarmBase not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("FarmBase removed");
    }

    private QueryWrapper<FarmBase> activeById(Long id)
    {
        return new QueryWrapper<FarmBase>()
                .eq("base_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<FarmBase> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
