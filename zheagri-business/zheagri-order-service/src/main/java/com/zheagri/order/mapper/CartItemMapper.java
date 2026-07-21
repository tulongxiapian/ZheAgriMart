package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.CartItem;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for CartItem.
 */
public interface CartItemMapper extends BaseMapper<CartItem>
{
    List<CartItem> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
