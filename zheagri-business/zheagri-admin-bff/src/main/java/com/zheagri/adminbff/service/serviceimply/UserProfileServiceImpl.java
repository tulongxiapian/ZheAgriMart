package com.zheagri.adminbff.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.domain.UserProfile;
import com.zheagri.adminbff.mapper.UserProfileMapper;
import com.zheagri.adminbff.service.serviceinterface.UserProfileService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for UserProfile.
 */
@Service
public class UserProfileServiceImpl implements UserProfileService
{
    private final UserProfileMapper mapper;

    public UserProfileServiceImpl(UserProfileMapper mapper)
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
        UserProfile row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("UserProfile not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(UserProfile body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("UserProfile created", body);
    }

    @Override
    public AjaxResult update(Long id, UserProfile body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("UserProfile not found");
        }
        body.setProfileId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("UserProfile not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("UserProfile removed");
    }

    private QueryWrapper<UserProfile> activeById(Long id)
    {
        return new QueryWrapper<UserProfile>()
                .eq("profile_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<UserProfile> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
