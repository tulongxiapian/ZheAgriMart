package com.zheagri.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.product.domain.ProductCategory;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for ProductCategory.
 */
public interface ProductCategoryMapper extends BaseMapper<ProductCategory>
{
    List<ProductCategory> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
