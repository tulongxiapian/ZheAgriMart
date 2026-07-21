package com.zheagri.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.marketing.domain.CouponReceive;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for CouponReceive.
 */
public interface CouponReceiveMapper extends BaseMapper<CouponReceive>
{
    List<CouponReceive> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
