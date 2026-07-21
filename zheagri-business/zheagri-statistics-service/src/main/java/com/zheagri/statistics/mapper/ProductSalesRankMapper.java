package com.zheagri.statistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.statistics.domain.ProductSalesRank;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for ProductSalesRank.
 */
public interface ProductSalesRankMapper extends BaseMapper<ProductSalesRank>
{
    List<ProductSalesRank> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
