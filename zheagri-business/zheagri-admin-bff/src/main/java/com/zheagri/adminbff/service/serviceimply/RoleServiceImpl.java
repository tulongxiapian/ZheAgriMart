package com.zheagri.adminbff.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.Role;
import com.zheagri.adminbff.mapper.RoleMapper;
import com.zheagri.adminbff.service.serviceinterface.RoleService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for Role.
 */
@Service
public class RoleServiceImpl implements RoleService
{
    private final RoleMapper mapper;

    public RoleServiceImpl(RoleMapper mapper)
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
        Role row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("Role not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(Role body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("Role created", body);
    }

    @Override
    public AjaxResult update(Long id, Role body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("Role not found");
        }
        body.setRoleId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("Role not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("Role removed");
    }

    private QueryWrapper<Role> activeById(Long id)
    {
        return new QueryWrapper<Role>()
                .eq("role_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<Role> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
