package com.zheagri.adminbff.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.Permission;
import com.zheagri.adminbff.mapper.PermissionMapper;
import com.zheagri.adminbff.service.serviceinterface.PermissionService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for Permission.
 */
@Service
public class PermissionServiceImpl implements PermissionService
{
    private final PermissionMapper mapper;

    public PermissionServiceImpl(PermissionMapper mapper)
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
        Permission row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("Permission not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(Permission body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("Permission created", body);
    }

    @Override
    public AjaxResult update(Long id, Permission body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("Permission not found");
        }
        body.setPermissionId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("Permission not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("Permission removed");
    }

    private QueryWrapper<Permission> activeById(Long id)
    {
        return new QueryWrapper<Permission>()
                .eq("permission_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<Permission> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
