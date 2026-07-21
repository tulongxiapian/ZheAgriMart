package com.zheagri.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.product.domain.ProductSku;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for ProductSku.
 */
public interface ProductSkuMapper extends BaseMapper<ProductSku>
{
    List<ProductSku> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
