package com.zheagri.supplier.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.supplier.domain.SellerCertification;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for SellerCertification.
 */
public interface SellerCertificationMapper extends BaseMapper<SellerCertification>
{
    List<SellerCertification> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
