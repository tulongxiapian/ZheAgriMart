package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.OrderItem;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for OrderItem.
 */
public interface OrderItemMapper extends BaseMapper<OrderItem>
{
    List<OrderItem> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
