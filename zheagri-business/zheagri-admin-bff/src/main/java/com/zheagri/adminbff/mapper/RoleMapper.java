package com.zheagri.adminbff.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.adminbff.domain.Role;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for Role.
 */
public interface RoleMapper extends BaseMapper<Role>
{
    List<Role> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
