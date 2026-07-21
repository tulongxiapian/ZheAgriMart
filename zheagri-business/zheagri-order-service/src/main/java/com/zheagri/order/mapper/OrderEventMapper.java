package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.OrderEvent;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for OrderEvent.
 */
public interface OrderEventMapper extends BaseMapper<OrderEvent>
{
    List<OrderEvent> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
