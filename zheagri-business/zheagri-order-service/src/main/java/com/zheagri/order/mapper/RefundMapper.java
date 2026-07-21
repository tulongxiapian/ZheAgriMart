package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.Refund;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for Refund.
 */
public interface RefundMapper extends BaseMapper<Refund>
{
    List<Refund> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
