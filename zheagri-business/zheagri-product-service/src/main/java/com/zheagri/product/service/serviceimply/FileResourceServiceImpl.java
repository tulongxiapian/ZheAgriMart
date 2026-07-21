package com.zheagri.product.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.FileResource;
import com.zheagri.product.mapper.FileResourceMapper;
import com.zheagri.product.service.serviceinterface.FileResourceService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * File resource service backed by explicit MyBatis XML statements.
 */
@Service
public class FileResourceServiceImpl implements FileResourceService
{
    private final FileResourceMapper mapper;

    public FileResourceServiceImpl(FileResourceMapper mapper)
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
        FileResource row = mapper.selectActiveById(id);
        return row == null ? AjaxResult.error("FileResource not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(FileResource body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        LocalDateTime now = LocalDateTime.now();
        if (body.getCreateTime() == null)
        {
            body.setCreateTime(now);
        }
        if (body.getUpdateTime() == null)
        {
            body.setUpdateTime(body.getCreateTime());
        }
        if (body.getIsDeleted() == null)
        {
            body.setIsDeleted(0);
        }
        mapper.insertResource(body);
        return AjaxResult.success("FileResource created", body);
    }

    @Override
    public AjaxResult update(Long id, FileResource body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectActiveById(id) == null)
        {
            return AjaxResult.error("FileResource not found");
        }
        body.setFileId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateResource(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectActiveById(id) == null)
        {
            return AjaxResult.error("FileResource not found");
        }
        mapper.softDeleteById(id);
        return AjaxResult.success("FileResource removed");
    }

    private TableDataInfo table(List<FileResource> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
