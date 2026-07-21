package com.zheagri.statistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.statistics.domain.SellerSalesStat;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for SellerSalesStat.
 */
public interface SellerSalesStatMapper extends BaseMapper<SellerSalesStat>
{
    List<SellerSalesStat> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
