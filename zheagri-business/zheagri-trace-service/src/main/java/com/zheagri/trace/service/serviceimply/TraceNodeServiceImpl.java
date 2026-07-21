package com.zheagri.trace.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.trace.domain.TraceNode;
import com.zheagri.trace.mapper.TraceNodeMapper;
import com.zheagri.trace.service.serviceinterface.TraceNodeService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for TraceNode.
 */
@Service
public class TraceNodeServiceImpl implements TraceNodeService
{
    private final TraceNodeMapper mapper;

    public TraceNodeServiceImpl(TraceNodeMapper mapper)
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
        TraceNode row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("TraceNode not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(TraceNode body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("TraceNode created", body);
    }

    @Override
    public AjaxResult update(Long id, TraceNode body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("TraceNode not found");
        }
        body.setTraceNodeId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("TraceNode not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("TraceNode removed");
    }

    private QueryWrapper<TraceNode> activeById(Long id)
    {
        return new QueryWrapper<TraceNode>()
                .eq("trace_node_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<TraceNode> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
