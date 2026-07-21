package com.zheagri.adminbff.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.adminbff.domain.UserProfile;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for UserProfile.
 */
public interface UserProfileMapper extends BaseMapper<UserProfile>
{
    List<UserProfile> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
