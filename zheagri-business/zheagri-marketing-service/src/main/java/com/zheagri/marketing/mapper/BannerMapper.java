package com.zheagri.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.marketing.domain.Banner;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for Banner.
 */
public interface BannerMapper extends BaseMapper<Banner>
{
    List<Banner> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
