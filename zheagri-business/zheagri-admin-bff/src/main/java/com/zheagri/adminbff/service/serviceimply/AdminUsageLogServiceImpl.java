package com.zheagri.adminbff.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.mapper.AdminUsageLogMapper;
import com.zheagri.adminbff.service.serviceinterface.AdminUsageLogService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AdminUsageLogServiceImpl implements AdminUsageLogService
{
    private final AdminUsageLogMapper adminUsageLogMapper;

    public AdminUsageLogServiceImpl(AdminUsageLogMapper adminUsageLogMapper)
    {
        this.adminUsageLogMapper = adminUsageLogMapper;
    }

    @Override
    public TableDataInfo list(Map<String, String> params)
    {
        Map<String, Object> query = new LinkedHashMap<>();
        if (params != null)
        {
            query.putAll(params);
        }
        int pageNum = intValue(query.get("pageNum"), 1);
        int pageSize = intValue(query.get("pageSize"), 10);
        query.put("offset", Math.max(pageNum - 1, 0) * pageSize);
        query.put("pageSizeValue", pageSize);

        List<Map<String, Object>> rows;
        long total;
        try
        {
            rows = adminUsageLogMapper.selectUsageRecords(query);
            Long count = adminUsageLogMapper.countUsageRecords(query);
            total = count == null ? 0L : count;
        }
        catch (RuntimeException e)
        {
            rows = List.of();
            total = 0L;
        }
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("查询成功");
        data.setRows(rows);
        data.setTotal(total);
        return data;
    }

    @Override
    public void record(Map<String, Object> record)
    {
        if (record == null || record.isEmpty())
        {
            return;
        }
        adminUsageLogMapper.insertUsageRecord(record);
    }

    private int intValue(Object value, int fallback)
    {
        try
        {
            String text = value == null ? "" : String.valueOf(value).trim();
            return text.isBlank() ? fallback : Integer.parseInt(text);
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }
}
