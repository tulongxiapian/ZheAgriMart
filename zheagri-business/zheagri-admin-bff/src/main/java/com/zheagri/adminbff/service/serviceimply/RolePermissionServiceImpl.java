package com.zheagri.adminbff.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.RolePermission;
import com.zheagri.adminbff.mapper.RolePermissionMapper;
import com.zheagri.adminbff.service.serviceinterface.RolePermissionService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for RolePermission.
 */
@Service
public class RolePermissionServiceImpl implements RolePermissionService
{
    private final RolePermissionMapper mapper;

    public RolePermissionServiceImpl(RolePermissionMapper mapper)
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
        RolePermission row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("RolePermission not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(RolePermission body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("RolePermission created", body);
    }

    @Override
    public AjaxResult update(Long id, RolePermission body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("RolePermission not found");
        }
        body.setId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("RolePermission not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("RolePermission removed");
    }

    private QueryWrapper<RolePermission> activeById(Long id)
    {
        return new QueryWrapper<RolePermission>()
                .eq("id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<RolePermission> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
