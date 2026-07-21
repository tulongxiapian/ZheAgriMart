package com.zheagri.supplier.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.supplier.domain.FarmBase;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for FarmBase.
 */
public interface FarmBaseMapper extends BaseMapper<FarmBase>
{
    List<FarmBase> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
