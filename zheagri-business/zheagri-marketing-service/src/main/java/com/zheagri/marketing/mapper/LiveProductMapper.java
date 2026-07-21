package com.zheagri.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.marketing.domain.LiveProduct;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for LiveProduct.
 */
public interface LiveProductMapper extends BaseMapper<LiveProduct>
{
    List<LiveProduct> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
