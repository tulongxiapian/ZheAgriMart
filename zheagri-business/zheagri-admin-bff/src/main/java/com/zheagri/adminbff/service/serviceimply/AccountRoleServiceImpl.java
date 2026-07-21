package com.zheagri.adminbff.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.AccountRole;
import com.zheagri.adminbff.mapper.AccountRoleMapper;
import com.zheagri.adminbff.service.serviceinterface.AccountRoleService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for AccountRole.
 */
@Service
public class AccountRoleServiceImpl implements AccountRoleService
{
    private final AccountRoleMapper mapper;

    public AccountRoleServiceImpl(AccountRoleMapper mapper)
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
        AccountRole row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("AccountRole not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(AccountRole body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("AccountRole created", body);
    }

    @Override
    public AjaxResult update(Long id, AccountRole body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("AccountRole not found");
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
            return AjaxResult.error("AccountRole not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("AccountRole removed");
    }

    private QueryWrapper<AccountRole> activeById(Long id)
    {
        return new QueryWrapper<AccountRole>()
                .eq("id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<AccountRole> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
