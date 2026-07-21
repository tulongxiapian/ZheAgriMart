package com.zheagri.adminbff.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.adminbff.domain.AccountRole;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for AccountRole.
 */
public interface AccountRoleMapper extends BaseMapper<AccountRole>
{
    List<AccountRole> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
