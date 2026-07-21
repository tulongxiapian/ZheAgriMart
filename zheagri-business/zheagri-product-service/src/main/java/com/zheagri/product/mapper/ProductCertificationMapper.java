package com.zheagri.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.product.domain.ProductCertification;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for ProductCertification.
 */
public interface ProductCertificationMapper extends BaseMapper<ProductCertification>
{
    List<ProductCertification> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
