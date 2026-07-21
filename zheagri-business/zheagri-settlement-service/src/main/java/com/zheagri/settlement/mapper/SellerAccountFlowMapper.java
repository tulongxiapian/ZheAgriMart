package com.zheagri.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.settlement.domain.SellerAccountFlow;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for SellerAccountFlow.
 */
public interface SellerAccountFlowMapper extends BaseMapper<SellerAccountFlow>
{
    List<SellerAccountFlow> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
