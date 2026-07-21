package com.zheagri.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.stock.domain.InventoryLog;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for InventoryLog.
 */
public interface InventoryLogMapper extends BaseMapper<InventoryLog>
{
    List<InventoryLog> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
