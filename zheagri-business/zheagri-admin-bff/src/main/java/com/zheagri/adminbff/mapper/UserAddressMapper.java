package com.zheagri.adminbff.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.adminbff.domain.UserAddress;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for UserAddress.
 */
public interface UserAddressMapper extends BaseMapper<UserAddress>
{
    List<UserAddress> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
