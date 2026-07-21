package com.zheagri.shopbff.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.shopbff.domain.ShopProductQuery;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * 商城 BFF 商品聚合查询 Mapper。
 */
public interface ShopProductMapper extends BaseMapper<ShopProductQuery>
{
    List<Map<String, Object>> selectShopProducts(@Param("keyword") String keyword,
                                                 @Param("category") String category,
                                                 @Param("limit") Integer limit);

    Map<String, Object> selectHomeSummary();

    Map<String, Object> selectShopProduct(@Param("productId") Long productId);

    List<Map<String, Object>> selectCertifications(@Param("productId") Long productId);

    List<Map<String, Object>> selectReviews(@Param("productId") Long productId);

    Map<String, Object> selectTraceBatch(@Param("productId") Long productId);

    List<Map<String, Object>> selectTraceNodes(@Param("traceBatchId") Long traceBatchId);
}