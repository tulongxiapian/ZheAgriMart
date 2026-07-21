package com.zheagri.stock.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.stock.domain.InventoryLog;
import com.zheagri.stock.mapper.InventoryLogMapper;
import com.zheagri.stock.service.serviceinterface.InventoryLogService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for InventoryLog.
 */
@Service
public class InventoryLogServiceImpl implements InventoryLogService
{
    private final InventoryLogMapper mapper;

    public InventoryLogServiceImpl(InventoryLogMapper mapper)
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
        InventoryLog row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("InventoryLog not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(InventoryLog body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("InventoryLog created", body);
    }

    @Override
    public AjaxResult update(Long id, InventoryLog body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("InventoryLog not found");
        }
        body.setLogId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("InventoryLog not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("InventoryLog removed");
    }

    private QueryWrapper<InventoryLog> activeById(Long id)
    {
        return new QueryWrapper<InventoryLog>()
                .eq("log_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<InventoryLog> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
