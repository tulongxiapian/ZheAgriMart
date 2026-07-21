package com.zheagri.supplier.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.supplier.domain.SellerCertification;
import com.zheagri.supplier.mapper.SellerCertificationMapper;
import com.zheagri.supplier.service.serviceinterface.SellerCertificationService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for SellerCertification.
 */
@Service
public class SellerCertificationServiceImpl implements SellerCertificationService
{
    private final SellerCertificationMapper mapper;

    public SellerCertificationServiceImpl(SellerCertificationMapper mapper)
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
        SellerCertification row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("SellerCertification not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(SellerCertification body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("SellerCertification created", body);
    }

    @Override
    public AjaxResult update(Long id, SellerCertification body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("SellerCertification not found");
        }
        body.setCertId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("SellerCertification not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("SellerCertification removed");
    }

    private QueryWrapper<SellerCertification> activeById(Long id)
    {
        return new QueryWrapper<SellerCertification>()
                .eq("cert_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<SellerCertification> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
