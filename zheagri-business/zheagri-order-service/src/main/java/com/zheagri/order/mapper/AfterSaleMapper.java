package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.AfterSale;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for AfterSale.
 */
public interface AfterSaleMapper extends BaseMapper<AfterSale>
{
    List<AfterSale> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
