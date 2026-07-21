package com.zheagri.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.logistics.domain.LogisticsTrack;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for LogisticsTrack.
 */
public interface LogisticsTrackMapper extends BaseMapper<LogisticsTrack>
{
    List<LogisticsTrack> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
