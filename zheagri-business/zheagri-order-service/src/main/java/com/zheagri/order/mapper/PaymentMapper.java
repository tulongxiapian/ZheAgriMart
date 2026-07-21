package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.Payment;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for Payment.
 */
public interface PaymentMapper extends BaseMapper<Payment>
{
    List<Payment> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
