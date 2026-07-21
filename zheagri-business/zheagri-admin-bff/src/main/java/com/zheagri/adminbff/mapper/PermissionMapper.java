package com.zheagri.adminbff.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.adminbff.domain.Permission;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for Permission.
 */
public interface PermissionMapper extends BaseMapper<Permission>
{
    List<Permission> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
