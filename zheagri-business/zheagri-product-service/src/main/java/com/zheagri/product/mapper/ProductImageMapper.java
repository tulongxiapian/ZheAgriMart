package com.zheagri.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.product.domain.ProductImage;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for ProductImage.
 */
public interface ProductImageMapper extends BaseMapper<ProductImage>
{
    List<ProductImage> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
