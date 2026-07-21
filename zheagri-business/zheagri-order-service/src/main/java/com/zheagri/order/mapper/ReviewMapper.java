package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.Review;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for Review.
 */
public interface ReviewMapper extends BaseMapper<Review>
{
    List<Review> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
