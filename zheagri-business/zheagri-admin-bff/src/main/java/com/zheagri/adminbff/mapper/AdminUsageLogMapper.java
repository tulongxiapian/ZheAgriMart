package com.zheagri.adminbff.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface AdminUsageLogMapper
{
    List<Map<String, Object>> selectUsageRecords(@Param("params") Map<String, Object> params);

    Long countUsageRecords(@Param("params") Map<String, Object> params);

    int insertUsageRecord(@Param("record") Map<String, Object> record);
}
