package com.zheagri.marketing.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.domain.CouponReceive;
import com.zheagri.marketing.mapper.CouponReceiveMapper;
import com.zheagri.marketing.service.serviceinterface.CouponReceiveService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for CouponReceive.
 */
@Service
public class CouponReceiveServiceImpl implements CouponReceiveService
{
    private final CouponReceiveMapper mapper;

    public CouponReceiveServiceImpl(CouponReceiveMapper mapper)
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
        CouponReceive row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("CouponReceive not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(CouponReceive body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("CouponReceive created", body);
    }

    @Override
    public AjaxResult update(Long id, CouponReceive body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("CouponReceive not found");
        }
        body.setReceiveId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("CouponReceive not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("CouponReceive removed");
    }

    private QueryWrapper<CouponReceive> activeById(Long id)
    {
        return new QueryWrapper<CouponReceive>()
                .eq("receive_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<CouponReceive> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
