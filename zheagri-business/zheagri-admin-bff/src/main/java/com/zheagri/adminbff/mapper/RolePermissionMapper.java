package com.zheagri.adminbff.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.adminbff.domain.RolePermission;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for RolePermission.
 */
public interface RolePermissionMapper extends BaseMapper<RolePermission>
{
    List<RolePermission> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
